package com.shi.purchase.bancs.dmsfileupload;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.entity.BancsCKYCDocEntity;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.getckyc.apiDto.CkycGetDataResponse;
import com.shi.purchase.bancs.ocr.OcrUtils;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.prosalreqestDto.Image;
import com.shi.purchase.bancs.prosalreqestDto.ImageDetails;
import com.shi.purchase.bancs.repo.BancsCkycDocRepo;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.constant.BancsConstant;
import com.shi.purchase.constant.BancsMiddleWareConstant;
import com.shi.purchase.utility.PurchaseUtility;

@Component
public class DMSFileUpload {

	@Autowired
	BancsMiddleWareConstant props;

	@Autowired
	private PurchaseUtility purchaseUtility;

	@Autowired
	private BancsCkycDocRepo docRepo;
	@Autowired
	ProposalUtil proposalUtil;
	
	@Autowired
	OcrUtils ocrUtils;
	
	@Value("${shi.purchase.ocr.supported.docdetails}")
	private String docDetails;

	private static final Logger logger = LoggerFactory.getLogger(DMSFileUpload.class);

//	public ResponseEntity<String> uploadToDms(String fileName, String base64String) throws Exception {
//
//		ResponseEntity<String> response = null;
//
//		RestTemplate restTemplate = new RestTemplate(setconnectionTimeOut("DMSFILEUPLOADCONNECTION"));
//		byte[] decodeStr = Base64.getDecoder().decode(base64String);
//		ByteArrayResource contentsAsResource = new ByteArrayResource(decodeStr) {
//			@Override
//			public String getFilename() {
//				return fileName;
//			}
//		};
//		HttpHeaders headers = new HttpHeaders();
//		headers.setContentType(MediaType.MULTIPART_FORM_DATA);
//		LinkedMultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
//		body.add("uploadFile", contentsAsResource);
//		HttpEntity<LinkedMultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
//		response = restTemplate.exchange(props.getDmsurl(), HttpMethod.POST, requestEntity, String.class);
//
//		logger.info("result is ******" + response.getBody());
//
//		return response;
//	}
//
//	public ResponseEntity<String> uploadAlreadyCkycToDms(String fileName, String base64String) throws Exception {
//		// props.getDmsurl();
//		ResponseEntity<String> response = null;
//
//		byte[] fileBytes = Base64.getDecoder().decode(base64String);
//		// Write the decoded bytes to a file
//		// logger.info("fileName****" + fileName);
//		FileOutputStream fileOutputStream = new FileOutputStream("image." + fileName);
//		fileOutputStream.write(fileBytes);
//		fileOutputStream.close();
//
//		RestTemplate restTemplate = new RestTemplate(setconnectionTimeOut("DMSFILEUPLOADCONNECTION"));
//		LinkedMultiValueMap<String, Object> map = new LinkedMultiValueMap<>();
//		map.add("uploadFile", new FileSystemResource("image." + fileName));
//		HttpHeaders headers = new HttpHeaders();
//		headers.setContentType(MediaType.MULTIPART_FORM_DATA);
//		HttpEntity<LinkedMultiValueMap<String, Object>> requestEntity = new HttpEntity<>(map, headers);
//		response = restTemplate.exchange(props.getDmsurl(), HttpMethod.POST, requestEntity, String.class);
//		logger.info("File uploaded, response: " + response.getBody());
//
//		return response;
//	}

	public ResponseEntity<String> uploadToDmsNew(String filetype, String base64String,
			GenerateProposalEntity policyobj1) throws Exception {
		// props.getDmsurl();
		RestTemplate restTemplate = new RestTemplate(setconnectionTimeOut("DMSFILEUPLOADCONNECTION"));

		DMSFileUploadRequest dmsRequest = new DMSFileUploadRequest();
		dmsRequest.setCategory("OTHERS");
		dmsRequest.setSubCategory("OTHERS");
		dmsRequest.setFileType(filetype);
		Random rand = new Random();

		// Generate random integers in range 0 to 999
		int rand_int1 = rand.nextInt(1000);
		dmsRequest.setDocumentName(generateRandomString() + "_" + rand_int1 + policyobj1.getProposalNumber());
		dmsRequest.setSource("CMP");
		dmsRequest.setDocumentImage(base64String);
		ObjectMapper obj = new ObjectMapper();
		String request = obj.writeValueAsString(dmsRequest);
		logger.info("DMS File Upload json request&&&&&*****8" + request);
		HttpHeaders header = new HttpHeaders();
		header.add("client-id", props.getDmsuploadclientid());
		header.add("x-api-key", props.getDmsuploadapikey());
		header.add("Content-Type", "application/json");
		HttpEntity<String> httpEntity = new HttpEntity<>(request, header);
		ResponseEntity<String> response = restTemplate.exchange(props.getDmsurl(), HttpMethod.POST, httpEntity,
				String.class);
		return response;
	}

	public HashMap<String, String> getDocIdDetails(GenerateProposalEntity policyobj) {
		HashMap<String, String> hm = new HashMap<>();
		ObjectMapper obj = new ObjectMapper();
		// ClientRequestRoot clientobject = policyobj.getClinetObject();
		// ObjectMapper obj = new ObjectMapper();
		ClientRequestRoot requestPayload = null;
		try {
			requestPayload = obj.readValue(policyobj.getClientRequest(), ClientRequestRoot.class);
		} catch (Exception e) {
			e.printStackTrace();
		}
		ImageDetails docList = requestPayload.getObjPolicyEntryETT().getCkycDetails().getRequestData()
				.getImageDetails();

		ArrayList<Image> docImageList = docList.getImages();

		for (Image image : docImageList) {
			BancsCKYCDocEntity docDB = new BancsCKYCDocEntity();
			try {

				String imagetypesconfig = proposalUtil.getCommonMessage("ALLOWED_IMAGE_TYPES", BancsConstant.COMMON);
				List<String> imageList = Arrays.asList(imagetypesconfig.split(","));
				logger.info("ckyc Doc Path***" + image.getDocId());
				List<String> splitImageListPath = Arrays.asList(image.getDocId().split("/"));
				int lastIndex = splitImageListPath.size() - 1;
				String imageType = splitImageListPath.get(lastIndex).split("\\.")[1];
				logger.info("data***" + imageType);
				docDB.setLeadId(policyobj.getLeadId());
				docDB.setDocId(image.getDocId());
				if (StringUtils.isNotBlank(imageType) && imageList.contains(imageType.replace("tif", "jpg"))) {
					
//					//OCR Masking Data
					String dmsDocId = image.getDmsUploadId();
					Map<String, String> list = ocrUtils.fetchSupportedDocList(docDetails);
					if(list.containsKey(image.getDocCode()) && StringUtils.isNotBlank(dmsDocId)){
						continue;
					} else {
						String s3File = purchaseUtility.getFileFromS3(image.getDocId(), "STAR_PURCHASE");
						ResponseEntity<String> response = uploadToDmsNew(imageType, s3File, policyobj);
						if (response.getBody() != null) {
							docDB.setResoponse(response.getBody());
							DMSFileUploadResponse responsobj = obj.readValue(response.getBody(),
									DMSFileUploadResponse.class);
							logger.info("object is***" + responsobj.getResponseCode());
							if ("200".equals(responsobj.getResponseCode())) {
								String docId = responsobj.getData().getDocumentId();
								hm.put(image.getDocCode(), docId);
							}
						}
					}
				} else {
					docDB.setResoponse("invalid File Types");
				}
			} catch (Exception e) {
				docDB.setResoponse(e.getMessage());
				e.printStackTrace();
				continue;

			} finally {
				docDB.setCreatedDate(new java.sql.Date(new java.util.Date().getTime()));
				docDB.setModifiedDate(new java.sql.Date(new java.util.Date().getTime()));
				docRepo.save(docDB);
			}

		}
		logger.info("final Map****" + hm);

		return hm;
	}

	public HashMap<String, String> getDocIdDetailsExitingCkyc(CkycGetDataResponse ckycresponse,
			GenerateProposalEntity policyobj1) {
		HashMap<String, String> hm = new HashMap<>();
		ObjectMapper obj = new ObjectMapper();

		com.shi.purchase.bancs.getckyc.apiDto.ImageDetails imageData = ckycresponse.getResults().get(0)
				.getResponseData().getPersonalDetails().getImageDetails();
		ArrayList<com.shi.purchase.bancs.getckyc.apiDto.Image> docImageList = imageData.getImages();

		for (com.shi.purchase.bancs.getckyc.apiDto.Image image : docImageList) {
			BancsCKYCDocEntity docDB = new BancsCKYCDocEntity();
			try {
				// logger.info("ckdy doc ddddocList*****" + image.getCode());
				// logger.info("DMS images****** " + image.getData());
				docDB.setLeadId(policyobj1.getLeadId());
				String imagetypesconfig = proposalUtil.getCommonMessage("ALLOWED_IMAGE_TYPES", BancsConstant.COMMON);
				List<String> imageList = Arrays.asList(imagetypesconfig.split(","));
				logger.info("ckyc already flow image types" + image.getType());
				if ("tif".equals(image.getType())) {
					image.setType("jpg");
				}
				if (!imageList.contains(image.getType())) {
					image.setType("jpg");
				}
				if (StringUtils.isNotBlank(image.getType()) && imageList.contains(image.getType())) {
					ResponseEntity<String> response = uploadToDmsNew(image.getType(), image.getData(), policyobj1);

					if (response.getBody() != null) {
						docDB.setResoponse(response.getBody());
						DMSFileUploadResponse responsobj = obj.readValue(response.getBody(),
								DMSFileUploadResponse.class);
						logger.info("object is***" + responsobj.getResponseCode());
						if ("200".equals(responsobj.getResponseCode())) {
							String docId = responsobj.getData().getDocumentId();
							hm.put(image.getCode(), docId);
						}
					}

				} else {
					docDB.setResoponse("invalid File Types");
				}
			} catch (Exception e) {
				docDB.setResoponse(e.getMessage());
				e.printStackTrace();
				continue;

			} finally {
				docDB.setCreatedDate(new java.sql.Date(new java.util.Date().getTime()));
				docDB.setModifiedDate(new java.sql.Date(new java.util.Date().getTime()));
				docRepo.save(docDB);
			}

		}
		logger.info("final Map****" + hm);

		return hm;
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

	public String generateRandomString() {
		String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
		int LENGTH = 10; // Desired length of the random string

		SecureRandom random = new SecureRandom();
		StringBuilder sb = new StringBuilder(LENGTH);

		for (int i = 0; i < LENGTH; i++) {
			int index = random.nextInt(CHARACTERS.length());
			sb.append(CHARACTERS.charAt(index));
		}

		return sb.toString();
	}

}
