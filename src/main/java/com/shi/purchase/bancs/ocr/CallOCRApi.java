package com.shi.purchase.bancs.ocr;

import java.io.File;
import java.io.FileOutputStream;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

import org.json.JSONObject;
import org.json.XML;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.entity.UICallBackEntity;
import com.shi.purchase.bancs.ocr.pojo.AadhaarDetails;
import com.shi.purchase.bancs.ocr.pojo.BaseErrorResponse;
import com.shi.purchase.bancs.ocr.pojo.BaseResponse;
import com.shi.purchase.bancs.ocr.pojo.BaseSuccessResponse;
import com.shi.purchase.bancs.ocr.pojo.BaseSyncAsyncResponse;
import com.shi.purchase.bancs.ocr.pojo.DocReq;
import com.shi.purchase.bancs.ocr.pojo.DocRes;
import com.shi.purchase.bancs.ocr.pojo.InputData;
import com.shi.purchase.bancs.ocr.pojo.OCRData;
import com.shi.purchase.bancs.ocr.pojo.ResponseMessage;
import com.shi.purchase.bancs.ocr.pojo.UIDocumentReq;
import com.shi.purchase.bancs.repo.UICallbackRepo;
import com.shi.purchase.bancs.util.PIIEncryption;
import com.shi.purchase.model.entity.RenewalHistory;
import com.shi.purchase.repo.RenewalRepo;
import com.shi.purchase.utility.PurchaseUtility;

import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.utils.StringUtils;

@Service
@Slf4j
public class CallOCRApi {

	@Value("${shi.purchase.ocr.client.id}")
	private String clientId;
	@Value("${shi.purchase.ocr.user.case.id}")
	private String userCaseId;
	@Value("${shi.purchase.ocr.flowname}")
	private String flowName;
	@Value("${shi.purchase.ocr.doc.type}")
	private String expectedDocType;
	@Value("${shi.purchase.ocr.auth.client.id}")
	private String authClientid;
	@Value("${shi.purchase.ocr.auth.apikey}")
	private String authApiKey;
	@Value("${shi.purchase.ocr.url}")
	private String ocrUrl;
	@Value("${shi.purchase.ocr.supported.docdetails}")
	private String docDetails;
	@Value("${shi.purchase.ocr.otherdoc.user.case.id}")
	private String otherUserCaseId;
	@Value("${shi.purchase.ocr.otherdoc.flowname}")
	private String otherFlowName;

	private ExecutorService service = Executors.newFixedThreadPool(20);

	@Autowired
	UICallbackRepo callbackRepo;

	@Autowired
	PurchaseUtility utility;

	@Autowired
	OcrUtils utils;

	@Autowired
	RenewalRepo repo;

	@Autowired
	PIIEncryption encryption;

	public BaseResponse processReq(UIDocumentReq req) {
		RenewalHistory ocrData = new RenewalHistory();
		BaseResponse response = new BaseResponse();
		List<DocReq> docReqList = new ArrayList<>();

		ObjectMapper mapper = new ObjectMapper();

		ocrData.setCoreSysIdReqDate(Timestamp.valueOf(LocalDateTime.now()));
		ocrData.setAddOnCount(docReqList.size());
		ocrData.setCallBackUrl(ocrUrl);
		ocrData.setLeadId(req.getLeadId());

		try {
			String uiReq = mapper.writeValueAsString(req);
			ocrData.setCoreSysIdReq(uiReq);

			List<String> files = req.getFiles();

			// Validation for Aadhaar (DocId 105)
			if ("105".equals(req.getDocId()) && files.size() < 2) {
				String error = "Please upload two files of type .jpg or .pdf only";
				response.setStatusCode("105");
				response.setStatusDesc(error);
				response.setError((ArrayList<String>) Arrays.asList(error));

				ocrData.setCoreSysIdres(mapper.writeValueAsString(response));
				ocrData.setErr_description(error);
				repo.save(ocrData);

				return response;
			}

			// Build DocReq list efficiently
			files.forEach(file -> {
				DocReq docReq = new DocReq();
				docReq.setDocId(req.getDocId());
				docReq.setLeadId(req.getLeadId());
				docReq.setFileName(file);

				String uniqueName = utils.createUniqueuploadId();
				String extension = file.endsWith(".jpg") ? ".jpg" : ".pdf";
				docReq.setModifiedName(req.getLeadId() + "_" + uniqueName + extension);

				docReqList.add(docReq);
			});

			// Parallel OCR requests
			List<CompletableFuture<DocRes>> futures = docReqList.stream()
					.map(doc -> CompletableFuture.supplyAsync(() -> ocrRequestFormation(doc), service))
					.collect(Collectors.toList());

			CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

			List<DocRes> results = futures.stream().map(CompletableFuture::join).collect(Collectors.toList());

			response = utils.finalResponse(results, req);

			log.info("OCR Response :: {}", response);

			String uiRes = mapper.writeValueAsString(response);
			String encryptedUIRes = encryption.encryptOcrCallBackResponse(uiRes);
			log.info("OCR Encrypt UI Response :: {}", encryptedUIRes);

			ocrData.setCoreSysIdres(encryptedUIRes);

			Optional.ofNullable(response.getError()).filter(errors -> !errors.isEmpty())
					.ifPresent(errors -> ocrData.setErr_description(errors.toString()));

		} catch (Exception e) {
			log.error("Error processing OCR request :: {} :: {}", e.getMessage(), e.getStackTrace());
		} finally {
			ocrData.setCoreSysIdResDate(Timestamp.valueOf(LocalDateTime.now()));
			repo.save(ocrData);
		}

		return response;
	}

	public DocRes ocrRequestFormation(DocReq docReq) {
		try {
			String s3File = utility.getFileFromS3(docReq.getFileName(), "STAR_PURCHASE");

			if (StringUtils.isNotBlank(s3File)) {
				docReq.setFile(s3File);
			} else {
				log.warn("S3 file is empty for file: {}", docReq.getFileName());
				return buildErrorResponse("101", "File is Not Present in s3 bucket");
			}

		} catch (Exception e) {
			log.error("Error fetching file from S3 for file :: {}, :: {} :: {}", docReq.getFileName(), e.getMessage(),
					e.getStackTrace());
			return buildErrorResponse("100",
					e.getMessage() != null ? e.getMessage() : "File is Not Present in s3 bucket");
		}

		return getMaskedDmsId(docReq);
	}

	private DocRes buildErrorResponse(String statusCode, String message) {
		DocRes response = new DocRes();
		response.setStatusCode(statusCode);
		response.setStatusDesc(message);
		response.setError((ArrayList<String>) Collections.singletonList(message));
		return response;
	}

	public DocRes getMaskedDmsId(DocReq req) {
		DocRes response = new DocRes();
		String fileName = req.getModifiedName();
		ObjectMapper mapper = new ObjectMapper();
		ArrayList<String> errorList = new ArrayList<>();

		try {
			Map<String, String> supportedDocs = utils.fetchSupportedDocList(docDetails);

			if (!supportedDocs.containsKey(req.getDocId())) {
				response.setStatusCode("600");
				response.setStatusDesc("DocId not supported");
				response.setError((ArrayList<String>) Collections.singletonList("DocId not supported"));
				return response;
			}

			String docType = supportedDocs.get(req.getDocId());

			// Decode Base64 and write to file safely
			byte[] fileBytes = Base64.getDecoder().decode(req.getFile());
			try (FileOutputStream fos = new FileOutputStream(fileName)) {
				fos.write(fileBytes);
			}

			File pdfFile = new File(fileName);
			String maskedRes = doMaskingApi(req, pdfFile, docType);

			if (StringUtils.isBlank(maskedRes)) {
				response.setStatusCode("701");
				response.setStatusDesc("Empty response from masking API");
				response.setError((ArrayList<String>) Collections.singletonList("Empty response from masking API"));
				return response;
			}

			// Handle Sync/Async error response
			if (maskedRes.contains("BaseSyncAsyncResponse")) {
				JSONObject xmlObj = XML.toJSONObject(maskedRes);
				BaseSyncAsyncResponse asyncResponse = mapper.readValue(xmlObj.toString(), BaseSyncAsyncResponse.class);

				String errMsg = asyncResponse.getBaseSyncAsyncResponse().getBaseErrorResponse().getErrorMessage();

				response.setStatusCode("806");
				response.setStatusDesc("Re-Upload");
				response.setError((ArrayList<String>) Collections.singletonList(errMsg));
				return response;
			}

			// Handle JSON response
			JSONObject responseObj = new JSONObject(maskedRes);

			if (responseObj.has("baseSuccessResponse") && !responseObj.isNull("baseSuccessResponse")) {
				BaseSuccessResponse baseSuccessResponse = mapper.readValue(responseObj.toString(),
						BaseSuccessResponse.class);
				String responseMessage = baseSuccessResponse.getBaseSuccessResponse().getResponseMessage();
				ResponseMessage message = mapper.readValue(responseMessage, ResponseMessage.class);

				AadhaarDetails aadhaarDetails = null;
				if ("105".equals(req.getDocId())) {
					aadhaarDetails = utils.getAadhaarDetails(message);
				}

				String dmsId = message.getDocumentUpload().get(0).getDmsUploadID();
				response.setDmsId(dmsId);
				response.setAadhaarDetails(aadhaarDetails);
				response.setStatusCode("200");
				response.setStatusDesc("Success");

			} else if (responseObj.has("baseErrorResponse") && !responseObj.isNull("baseErrorResponse")) {
				BaseErrorResponse baseErrorResponse = mapper.readValue(responseObj.toString(), BaseErrorResponse.class);
				String errMsg = baseErrorResponse.getBaseErrorResponse().getErrorMessage();

				if (errMsg.contains("FAILED, DOCUMENT_MASKING, Error Message: null")) {
					errorList.add("Invalid Document!!!");
				} else if (errMsg.contains(
						"FAILED, DOCUMENT_VALIDATE, Error Message: NOT VALID DOC PLEASE TRY WITH RIGHT DOCUMENT")) {
					errorList.add("NOT VALID DOC PLEASE TRY WITH RIGHT DOCUMENT");
				} else {
					errorList.add(errMsg);
				}

				response.setStatusCode(baseErrorResponse.getBaseErrorResponse().getErrorCode());
				response.setStatusDesc(baseErrorResponse.getBaseErrorResponse().getDisplayMessage());
				response.setError(errorList);
			}

		} catch (Exception e) {
			log.error("Error in OCR getMaskedDmsId for file :: {} :: {} :: {}", fileName, e.getMessage(),
					e.getStackTrace());
			String error = e.getMessage() != null ? e.getMessage() : "Unknown error";

			if (error.contains("A JSONObject text must begin with ")) {
				error = "I/O error Retry Again!!";
			}

			response.setStatusCode("700");
			response.setStatusDesc(error);
			response.setError((ArrayList<String>) Collections.singletonList(error));

		} finally {
			File file = new File(fileName);
			if (file.exists() && !file.delete()) {
				log.warn("Failed to delete temp file: {}", fileName);
			}
		}

		return response;
	}

	public String doMaskingApi(DocReq req, File file, String docType)
			throws JsonMappingException, JsonProcessingException, InterruptedException {

		log.info("CallOCRApi.doMaskingApi(), - clientId :{} - apiKey :{} ", authClientid, authApiKey);

		String resObj = "";
		ObjectMapper mapper = new ObjectMapper();
		UICallBackEntity callBackEntity = new UICallBackEntity();
		String uploadId = utils.createUniqueuploadId();

		try {
			// Fetch supported doc types
			Map<String, String> supportedDocs = utils.fetchSupportedDocList(expectedDocType);
			String docTypeExpected = supportedDocs.get(req.getDocId());

			// Flow selection based on docId
			String expectedFlowName = "105".equals(req.getDocId()) ? flowName : otherFlowName;
			String expectedUserCaseId = "105".equals(req.getDocId()) ? userCaseId : otherUserCaseId;

			callBackEntity.setCallBackUrl(ocrUrl);
			callBackEntity.setLeadId(req.getLeadId());

			// Prepare OCR request payload
			OCRData data = new OCRData();
			data.setClientId(clientId);
			data.setUseCaseId(expectedUserCaseId);

			InputData inputData = new InputData();
			inputData.setUploadId(uploadId);
			inputData.setFlowname(expectedFlowName);
			inputData.setExpectedDocType(docTypeExpected);
			inputData.setExpectedDocSubType(docType);

			data.setInputData(inputData);

			String requestJson = mapper.writeValueAsString(data);
			log.info("OCR request body: {}", requestJson);
			callBackEntity.setReqest(requestJson);

			// Prepare headers
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.MULTIPART_FORM_DATA);
			headers.set("clientid", authClientid);
			headers.set("apikey", authApiKey);

			HttpHeaders jsonHeaders = new HttpHeaders();
			jsonHeaders.setContentType(MediaType.APPLICATION_JSON);

			HttpEntity<String> jsonEntity = new HttpEntity<>(requestJson, jsonHeaders);

			MultiValueMap<String, Object> multipartMap = new LinkedMultiValueMap<>();
			multipartMap.add("files", new FileSystemResource(file));
			multipartMap.add("data", jsonEntity);

			log.info("OCR Map request : {}", multipartMap);

			HttpEntity<MultiValueMap<String, Object>> httpEntity = new HttpEntity<>(multipartMap, headers);
			RestTemplate restTemplate = new RestTemplate(utils.setconnectionTimeOut());

			log.info("OCR call uploadId : {} -- starting time : {}", uploadId, LocalDateTime.now());

			ResponseEntity<String> response = restTemplate.postForEntity(ocrUrl, httpEntity, String.class);

			log.info("OCR call uploadId : {} -- ending time : {}", uploadId, LocalDateTime.now());

			resObj = response.getBody();
			log.info("OCR response body: {}", resObj);

			String encryptResp = encryption.encryptOcrData(resObj);
			log.info("OCR encrypted response body: {}", encryptResp);
			callBackEntity.setResponse(encryptResp);

		} catch (HttpServerErrorException e) {
			log.error("Server error during OCR call, uploadId :: {} :: {} :: {}", uploadId, e.getMessage(),
					e.getStackTrace());
			resObj = e.getResponseBodyAsString();
			callBackEntity.setResponse(resObj);

		} catch (HttpClientErrorException e) {
			log.error("Client error during OCR call, uploadId: {}:: {} :: {}", uploadId, e.getMessage(),
					e.getStackTrace());
			resObj = e.getResponseBodyAsString();
			callBackEntity.setResponse(resObj);

		} catch (Exception e) {
			log.error("Unexpected error during OCR call, uploadId: {}:: {} :: {}", uploadId, e.getMessage(),
					e.getStackTrace());
			resObj = e.getMessage() != null ? e.getMessage() : "Unknown error";
			callBackEntity.setResponse(resObj);

		} finally {
			callBackEntity.setCreateDate(LocalDateTime.now());
			callbackRepo.save(callBackEntity);
		}

		return resObj;
	}
}
