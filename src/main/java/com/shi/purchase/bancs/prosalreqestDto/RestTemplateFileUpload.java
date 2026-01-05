package com.shi.purchase.bancs.prosalreqestDto;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.entity.UploadDocumentEntity;
import com.shi.purchase.bancs.repo.UploadDocumentRepo;
import com.shi.purchase.bancs.uploaddocumentDetails.DocumentData;
import com.shi.purchase.bancs.uploaddocumentDetails.DocumentDetail;
import com.shi.purchase.bancs.uploaddocumentDetails.DocumentDetailService;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.bancs.util.ResponseObj;
import com.shi.purchase.constant.BancsConstant;
import com.shi.purchase.constant.BancsMiddleWareConstant;

@Component
public class RestTemplateFileUpload {
	public static final int DEFAULT_BUFFER_SIZE = 8192;
	@Autowired
	BancsMiddleWareConstant props;
	@Autowired
	ProposalUtil proposalUtil;
	@Autowired
	UploadDocumentRepo documentRepo;
	
	@Value("${bancs.client.id}")
    private String clientId;

    @Value("${bancs.api.key}")
    private String apiKey;
    
    @Value("${spring.profiles.active:}")
   	private String activeProfiles;
    
	private static final Logger logger = LoggerFactory.getLogger(DocumentDetailService.class);

	public ResponseObj fileUploadUtil(String base64, String fileName, String jsonData, String url,
			GenerateProposalEntity generateProposalEntity, DocumentTypes doc) throws IOException {
		// Create RestTemplate instance
		RestTemplate restTemplate = new RestTemplate(setconnectionTimeOut("DOCCONNECTIONTIMEOUT"));
		ResponseObj resobj = new ResponseObj();
		try {
			logger.info("documnet name ****" + fileName);
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.MULTIPART_FORM_DATA);
			if (StringUtils.isNotBlank(activeProfiles) && StringUtils.isNotBlank(clientId) && StringUtils.isNotBlank(apiKey) && !"PROD".equalsIgnoreCase(activeProfiles)) {
				
				logger.info("RestTemplateFileUpload.fileUploadUtil(), activeProfile :{} - clientId :{} - apiKey :{} ",activeProfiles.trim(),clientId.trim(),apiKey.trim());
				headers.add("client_Id", clientId.trim());
				headers.add("x_api_key", apiKey.trim());
			}
			MultiValueMap<String, Object> map = new LinkedMultiValueMap<>();
			byte[] fileBytes = Base64.getDecoder().decode(base64);

			FileOutputStream fileOutputStream = new FileOutputStream(fileName);
			fileOutputStream.write(fileBytes);
			fileOutputStream.close();
			map.add("documents", new FileSystemResource(fileName));
			map.add("documentDetails", jsonData);
			HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(map, headers);
			ResponseEntity responseEntity = restTemplate.exchange(url, HttpMethod.POST, requestEntity, String.class);
			HttpStatus statusCode = responseEntity.getStatusCode();
			if (responseEntity.getStatusCode().is2xxSuccessful()) {
				String responseBody = (String) responseEntity.getBody();
				logger.info("documnet Response body: " + responseBody);
				resobj.setCoreResponse(responseBody);
				resobj.setIsSuccess(true);
			} else {
				String responseBody = (String) responseEntity.getBody();
				logger.info("document Response body: " + responseBody);
				resobj.setCoreResponse(responseBody);
				resobj.setIsSuccess(false);
			}
			saveData(jsonData, resobj, fileName, generateProposalEntity, doc);

		} catch (Exception e) {
			resobj.setCoreResponse(e.getMessage());
			resobj.setIsSuccess(false);
			e.printStackTrace();
		}
		return resobj;
	}

	public ResponseObj fileUploadUtilproposal(String base64, String fileName,
			GenerateProposalEntity generateProposalEntity) throws IOException {
		// Create RestTemplate instance
		RestTemplate restTemplate = new RestTemplate(setconnectionTimeOut("DOCCONNECTIONTIMEOUT"));
		ResponseObj resobj = new ResponseObj();
		try {
			logger.info("documnet name ****" + fileName);
			String url = props.getBaseurl().concat(props.getUploadocuments());
			ArrayList<DocumentDetail> documentDetails = new ArrayList<>();
			DocumentDetail docDetails = new DocumentDetail();
			DocumentData documentdata = new DocumentData();
			documentdata.setServiceTransactionId(generateProposalEntity.getProposalNumber());
			documentdata.setBusinessChannel(props.getBussinesscode());
			documentdata.setUserCode(props.getBussinesschanel());
			documentdata.setRoleCode(props.getRolecode());
			documentdata.setLevel("POLICY");
			documentdata.setProposalNumber(generateProposalEntity.getProposalNumber());
			documentdata.setRiskSerialNumber("");
			documentdata.setCoverCode("");
			documentdata.setPartyCode("");

			//
			docDetails.setDocumentCode("");
			docDetails.setOperationCode("ADD");
			docDetails.setDocumentType("Proposal Form");
			docDetails.setDocumentCode("");
			docDetails.setFileName(fileName);
			documentDetails.add(docDetails);
			documentdata.setDocumentDetails(documentDetails);

			ObjectMapper obj = new ObjectMapper();
			
			String jsonData = obj.writeValueAsString(documentdata);
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.MULTIPART_FORM_DATA);
			if (StringUtils.isNotBlank(activeProfiles) && StringUtils.isNotBlank(clientId) && StringUtils.isNotBlank(apiKey) && !"PROD".equalsIgnoreCase(activeProfiles)) {

				logger.info("RestTemplateFileUpload.fileUploadUtilproposal(), activeProfile :{} - clientId :{} - apiKey :{} ",activeProfiles.trim(),clientId.trim(),apiKey.trim());
				headers.add("client_Id", clientId.trim());
				headers.add("x_api_key", apiKey.trim());
			}
			MultiValueMap<String, Object> map = new LinkedMultiValueMap<>();
			byte[] fileBytes = Base64.getDecoder().decode(base64);

			FileOutputStream fileOutputStream = new FileOutputStream(fileName);
			fileOutputStream.write(fileBytes);
			fileOutputStream.close();
			map.add("documents", new FileSystemResource(fileName));
			map.add("documentDetails", jsonData);
			logger.info("document jsondata***"+jsonData);
			HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(map, headers);
			ResponseEntity responseEntity = restTemplate.exchange(url, HttpMethod.POST, requestEntity, String.class);
			HttpStatus statusCode = responseEntity.getStatusCode();
			if (responseEntity.getStatusCode().is2xxSuccessful()) {
				String responseBody = (String) responseEntity.getBody();
				logger.info("documnet Response body: " + responseBody);
				resobj.setCoreResponse(responseBody);
				resobj.setIsSuccess(true);
			} else {
				String responseBody = (String) responseEntity.getBody();
				logger.info("document Response body: " + responseBody);
				resobj.setCoreResponse(responseBody);
				resobj.setIsSuccess(false);
			}

			DocumentTypes doc = new DocumentTypes();
			doc.setDocFilePath("");
			doc.setDocType("");
			doc.setMemberCode("");
			doc.setMemberName("");
			saveData(jsonData, resobj, fileName, generateProposalEntity, doc);

		} catch (Exception e) {
			resobj.setCoreResponse(e.getMessage());
			resobj.setIsSuccess(false);
			e.printStackTrace();
		}
		return resobj;
	}
	public ResponseObj fileUploadUtilFormA(String base64, String fileName,
			GenerateProposalEntity generateProposalEntity) throws IOException {
		// Create RestTemplate instance
		RestTemplate restTemplate = new RestTemplate(setconnectionTimeOut("DOCCONNECTIONTIMEOUT"));
		ResponseObj resobj = new ResponseObj();
		try {
			logger.info("documnet name ****" + fileName);
			String url = props.getBaseurl().concat(props.getUploadocuments());
			ArrayList<DocumentDetail> documentDetails = new ArrayList<>();
			DocumentDetail docDetails = new DocumentDetail();
			DocumentData documentdata = new DocumentData();
			documentdata.setServiceTransactionId(generateProposalEntity.getProposalNumber());
			documentdata.setBusinessChannel(props.getBussinesscode());
			documentdata.setUserCode(props.getBussinesschanel());
			documentdata.setRoleCode(props.getRolecode());
			documentdata.setLevel("POLICY");
			documentdata.setProposalNumber(generateProposalEntity.getProposalNumber());
			documentdata.setRiskSerialNumber("");
			documentdata.setCoverCode("");
			documentdata.setPartyCode("");

			//
			docDetails.setDocumentCode("");
			docDetails.setOperationCode("ADD");
			docDetails.setDocumentType("FORM-A");
			docDetails.setDocumentCode("");
			docDetails.setFileName(fileName);
			documentDetails.add(docDetails);
			documentdata.setDocumentDetails(documentDetails);

			ObjectMapper obj = new ObjectMapper();

			String jsonData = obj.writeValueAsString(documentdata);
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.MULTIPART_FORM_DATA);
			if (StringUtils.isNotBlank(activeProfiles) && StringUtils.isNotBlank(clientId) && StringUtils.isNotBlank(apiKey) && !"PROD".equalsIgnoreCase(activeProfiles)) {

				logger.info("RestTemplateFileUpload.fileUploadUtilFormA(), activeProfile :{} - clientId :{} - apiKey :{} ",activeProfiles.trim(),clientId.trim(),apiKey.trim());
				headers.add("client_Id", clientId.trim());
				headers.add("x_api_key", apiKey.trim());
			}
			MultiValueMap<String, Object> map = new LinkedMultiValueMap<>();
			byte[] fileBytes = Base64.getDecoder().decode(base64);

			FileOutputStream fileOutputStream = new FileOutputStream(fileName);
			fileOutputStream.write(fileBytes);
			fileOutputStream.close();
			map.add("documents", new FileSystemResource(fileName));
			map.add("documentDetails", jsonData);
			logger.info("document jsondata***"+jsonData);
			HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(map, headers);
			ResponseEntity responseEntity = restTemplate.exchange(url, HttpMethod.POST, requestEntity, String.class);
			HttpStatus statusCode = responseEntity.getStatusCode();
			if (responseEntity.getStatusCode().is2xxSuccessful()) {
				String responseBody = (String) responseEntity.getBody();
				logger.info("documnet Response body: " + responseBody);
				resobj.setCoreResponse(responseBody);
				resobj.setIsSuccess(true);
			} else {
				String responseBody = (String) responseEntity.getBody();
				logger.info("document Response body: " + responseBody);
				resobj.setCoreResponse(responseBody);
				resobj.setIsSuccess(false);
			}

			DocumentTypes doc = new DocumentTypes();
			doc.setDocFilePath("");
			doc.setDocType("");
			doc.setMemberCode("");
			doc.setMemberName("");
			saveData(jsonData, resobj, fileName, generateProposalEntity, doc);

		} catch (Exception e) {
			resobj.setCoreResponse(e.getMessage());
			resobj.setIsSuccess(false);
			e.printStackTrace();
		}
		return resobj;
	}
	

	public HttpComponentsClientHttpRequestFactory setconnectionTimeOut(String connectionTimeoutCode) {
		HttpComponentsClientHttpRequestFactory httpRequestFactory = null;
		try {
			String connectiontimeoutJson = proposalUtil.getCommonMessage(connectionTimeoutCode, BancsConstant.COMMON);
			HashMap<String, String> connectionMap = proposalUtil.jsonTohasMap(connectiontimeoutJson);
			httpRequestFactory = new HttpComponentsClientHttpRequestFactory();
			httpRequestFactory.setConnectionRequestTimeout(Integer.parseInt(connectionMap.get("connectiontimeout")));
			httpRequestFactory.setConnectTimeout(Integer.parseInt(connectionMap.get("ReadTimeOut")));
			httpRequestFactory.setReadTimeout(Integer.parseInt(connectionMap.get("RequestTimeout")));

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return httpRequestFactory;

	}

	public void saveData(String jsonData, ResponseObj responseObject, String fileName,
			GenerateProposalEntity generateProposalEntity, DocumentTypes doc) {
		try {

			UploadDocumentEntity docEntity = new UploadDocumentEntity();
			docEntity.setRequestId(generateProposalEntity.getRequestId());
			docEntity.setPolicyNumber(generateProposalEntity.getProposalNumber());
			docEntity.setRequest(jsonData);
			docEntity.setMemberCode(doc.getMemberCode());
			docEntity.setMemberName(doc.getMemberName());
			docEntity.setDocType(doc.getDocType());
			docEntity.setResponse(responseObject.getCoreResponse());
			docEntity.setLeadId(generateProposalEntity.getLeadId());
			String isSucccess = BancsConstant.FAIL;
			if (responseObject.getIsSuccess()) {
				isSucccess = BancsConstant.SUCCESS;
			}
			docEntity.setStatus(isSucccess);
			docEntity.setCreatedDate(new java.sql.Date(new java.util.Date().getTime()));
			docEntity.setUpdateDate(new java.sql.Date(new java.util.Date().getTime()));
			documentRepo.save(docEntity);
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

}
