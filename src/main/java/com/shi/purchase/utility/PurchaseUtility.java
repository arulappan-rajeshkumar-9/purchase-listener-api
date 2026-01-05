package com.shi.purchase.utility;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

import javax.xml.soap.SOAPMessage;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.TransformerFactoryConfigurationError;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.apache.tomcat.util.codec.binary.Base64;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.json.JsonReadFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shi.purchase.aws.s3.AuthenticateS3;
import com.shi.purchase.bancs.dmsfileupload.DMSFileUploadRequest;
import com.shi.purchase.bancs.util.PIIDecryption;
import com.shi.purchase.bancs.util.PIIEncryption;
import com.shi.purchase.ckyc.PincodeLocation;
import com.shi.purchase.ckyc.PincodeResDto;
import com.shi.purchase.controller.AppConstants;
import com.shi.purchase.dao.PurchseJourneyDAO;
import com.shi.purchase.model.entity.ApprovalHistory;
import com.shi.purchase.model.entity.PaymentHistory;
import com.shi.purchase.model.entity.PaymentRecipt;
import com.shi.purchase.model.entity.PaymentRequestURLGenerate;
import com.shi.purchase.model.entity.PropCkycDocDetails;
import com.shi.purchase.model.entity.ProposalHistory;
import com.shi.purchase.oauth2.entity.OauthResponse;
import com.shi.purchase.repo.PayURLRepo;
import com.shi.purchase.repo.PaymentReciptRepo;
import com.shi.purchase.repo.PaymentRepo;
import com.shi.purchase.service.PurchaseJourneyService;

import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;

@Component
public class PurchaseUtility {

	private static final Logger logger = LoggerFactory.getLogger(PurchaseUtility.class);
	private static final DecimalFormat dfZero = new DecimalFormat("0.00");
	private static final String POLICY_ETT = "objPolicyEntryETT";
	private static final String POLICY_INDI = "INDIVIDUAL";
	private static final String POLICY_FLOATER = "FLOATER";
	@Value("${shi.purchase.whatsapp.url}")
	private String whatsAppUrl;

	@Value("${aws.s3.web.bucket.name}")
	private String webBucketName;

	@Value("${aws.s3.posp.bucket.name}")
	private String pospBucketName;

	@Value("${shi.purchase.oauth.url}")
	private String whatsAppOauthUrl;

	@Value("${basic.auth.whatsapp.username}")
	private String whatsAppOauthUser;

	@Value("${basic.auth.whatsapp.password}")
	private String whatsAppOauthPwd;

	@Value("${shi.purchase.env}")
	private String currentEnv;

	@Value("${shi.purchase.webui.user.id}")
	private String webUiUserId;

	@Value("${shi.purchase.webui.pwd}")
	private String webUiPassword;

	@Autowired
	private PurchseJourneyDAO purchaseDAO;

	@Autowired
	RestTemplate restTemplate;

	@Autowired
	private AuthenticateS3 authenticateS3;

	@Autowired
	private PaymentReciptRepo payRepo;

	@Autowired
	private PaymentRepo paymentHis;

	@Value("${shi.purchase.alfresco.upload.url}")
	private String alfrecoUploadUrl;

	@Value("${shi.purchase.alfresco.clientId}")
	private String alfrecoClientId;

	@Value("${shi.purchase.alfresco.x-api-key}")
	private String alfrecoXapiKey;

	@Value("${shi.purchase.alfresco.uploadnew.url}")
	private String alfrecoNewUploadUrl;

	@Autowired
	PurchaseJourneyService srvc;

	@Autowired
	PayURLRepo paymentRequestRepo;
	
	@Autowired
	private PIIEncryption piiEncryption;

	@Autowired
	private PIIDecryption piiDecryption;

	// Pincode
	@Value("${shi.pincode.url.base}")
	private String baseurl;
	@Value("${shi.pincode.status.inquiry}")
	private String getpincode;
	@Value("${shi.pincode.oauth.token}")
	private String oauthToken;
	@Value("${shi.pincode.oauth.username}")
	private String basicUName;
	@Value("${shi.pincode.oauth.password}")
	private String basicPWord;
	@Value("${shi.pincode.client.username}")
	private String clienUName;
	@Value("${shi.pincode.client.password}")
	private String clientPWord;

	public String calculateBmi(JSONObject jsonObj, String productCode) {
		logger.info("BMI Calculation Starts ! ");
		try {
			if (productCode != null) {
				JSONObject policyETT = jsonObj.getJSONObject(POLICY_ETT);
				JSONArray jsonArr = policyETT.getJSONArray("riskInfo");
				for (Object obj : jsonArr) {
					JSONObject riskObj = (JSONObject) obj;
					double height = riskObj.getDouble("height");
					double weight = riskObj.getDouble("weight");
					if (height != 0 && weight != 0) {
						logger.info("BMI calculation proceeds...");
						double bmi = weight / (height * height);
						String bmiStr = dfZero.format(bmi);
						riskObj.put("bmi", bmiStr);
					}
					if(productCode.equalsIgnoreCase("OMP-PRD-001")) {
						riskObj.put("bmi","");
						riskObj.put("height","");
						riskObj.put("weight","");
					}
				}

			}
		} catch (JSONException e) {
			logger.error("Error in BMI Calculation ->{}", e.getMessage());
			e.printStackTrace();
		}
		logger.info("BMI Calculation Ends ! ");
		return jsonObj.toString();
	}

	public String customAadharGst(JSONObject jsonObj, String productCode) {
		String finalString = null;
		logger.info("Setting Aadhar and Pan Starts !");
		try {
			if ((productCode != null) && !(productCode.equals(""))) {
				JSONObject policyETT = jsonObj.getJSONObject(POLICY_ETT);
				String aadharYN = policyETT.getString("aadharYN");
				String gstIdYN = policyETT.getString("gstIdYN");
				String panReqYN = policyETT.getString("panReqYN");
				// AADHAR
				if (aadharYN.equals("Y")) {
					policyETT.put("aadharYN_No", "0");
					policyETT.put("adharYN_Yes", "1");
				} else {
					policyETT.put("aadharYN_No", "1");
					policyETT.put("adharYN_Yes", "0");
				}
				// GSTID
				if (gstIdYN.equals("Y")) {
					policyETT.put("gstIdYN_No", "0");
					policyETT.put("gstIdYN_Yes", "1");
				} else {
					policyETT.put("gstIdYN_No", "1");
					policyETT.put("gstIdYN_Yes", "0");
				}
				// PAN
				if (panReqYN.equals("Y")) {
					policyETT.put("panReqYN_No", "0");
					policyETT.put("panReqYN_Yes", "1");
				} else {
					policyETT.put("panReqYN_No", "1");
					policyETT.put("panReqYN_Yes", "0");
				}
			}

			finalString = calculateBmi(jsonObj, productCode);
		} catch (JSONException e) {
			logger.error("Error in Aadhar/Pan ->{}", e.getMessage());
			e.printStackTrace();
		}
		logger.info("Setting Aadhar and Pan Ends !");
		return finalString;
	}

	public void sendWhatsApp(ApprovalHistory approvalHistory, ProposalHistory proposalHistory) {
		String responseStatus = "Failed";
		try {
			logger.info("Sending Whats App and Mail Starts");
			HttpHeaders whatsAppHeader = new HttpHeaders();
			whatsAppHeader.setAccept(Arrays.asList(MediaType.ALL));
			whatsAppHeader.set("Content-Type", "application/json");
			whatsAppHeader.set("Authorization", "Bearer " + getToken());
			JSONObject whatsAppJson = new JSONObject();
			whatsAppJson.put("policynumber", approvalHistory.getPolnumber());
			// whatsAppJson.put("mobile", "8667033781");
			whatsAppJson.put("reqSource", "Web");

			if (currentEnv.equalsIgnoreCase("uat")) {
				whatsAppJson.put("mobile", "9094923250");
				whatsAppJson.put("email", "nebash.pradhan@starhealth.in");
			} else {
				whatsAppJson.put("email", proposalHistory.getMailId());
				whatsAppJson.put("mobile", proposalHistory.getMobileNo());
			}
			// whatsAppJson.put("email", "sivaperumal.c@starhealth.in");
			logger.info("Whatsapp/Mail Json Request - > {}", whatsAppJson);
			approvalHistory.setWhatsAppRequest(whatsAppJson.toString());
			purchaseDAO.updateApprovalDet(approvalHistory);
			HttpEntity<String> whatsAppEntity = new HttpEntity<>(whatsAppJson.toString(), whatsAppHeader);
			ResponseEntity<String> whatsAppResponse = restTemplate.postForEntity(whatsAppUrl, whatsAppEntity,
					String.class);
			logger.info("Whatsapp/Mail Response - >{}", whatsAppResponse.getBody());
			JSONObject jsonObj = new JSONObject(whatsAppResponse.getBody());
			responseStatus = jsonObj.getString("success");
			Long responseId = jsonObj.getLong("responseId");
			approvalHistory.setWhatsAppStatus(responseStatus);
			approvalHistory.setWhatsAppStatusId(String.valueOf(responseId));
			purchaseDAO.updateApprovalDet(approvalHistory);
			logger.info("Sending Whats App and Mail Ends");
		} catch (RestClientException | JSONException e) {
			logger.error("Error While Sending Mail/WhatsApp - >{}", e.getMessage());
			e.printStackTrace();
		}
	}

	public String getFileFromS3(String fileName, String sourceSystem) throws IOException {
		String image = null;
		S3Client s3Client = null;
		logger.info("PurchaseUtility.getFileFromS3(), Get File From S3 Bucket Starts - >{}", sourceSystem);
		try {
			if (null != sourceSystem && sourceSystem.equalsIgnoreCase("STAR_POSP")) {
				s3Client = authenticateS3.s3PospConfig();
			} else if ((null != sourceSystem && sourceSystem.equalsIgnoreCase("STAR_PURCHASE")
					|| (null != sourceSystem && sourceSystem.equalsIgnoreCase("STAR_VENDOR_PURCHASE")))) {
				s3Client = authenticateS3.s3Config();
			} else if (null != sourceSystem && sourceSystem.equalsIgnoreCase("STAR_RENEWAL")) {
				s3Client = authenticateS3.s3Config();
			}
			if (null != s3Client) {
				
				String bucketName = getBucketName(sourceSystem);
				logger.info("PurchaseUtility.getFileFromS3(), fileName:{} - bucketName:{}",fileName,bucketName);
				
				 GetObjectRequest getObjectRequest = GetObjectRequest.builder()
			                .bucket(bucketName)
			                .key(fileName)
			                .build();
		
				try (ResponseInputStream<GetObjectResponse> responseInputStream = s3Client.getObject(getObjectRequest);
				             ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {
	
					ReadableByteChannel channel = Channels.newChannel(responseInputStream);
				    byte[] buffer = new byte[1024]; // Buffer size
				    int bytesRead;
	
				    while ((bytesRead = channel.read(java.nio.ByteBuffer.wrap(buffer))) != -1) {
				    	byteArrayOutputStream.write(buffer, 0, bytesRead);
				    }
	
				    image = Base64.encodeBase64String(byteArrayOutputStream.toByteArray());
				}
	
				logger.info("PurchaseUtility.getFileFromS3(), Get File From S3 Bucket Ends - >{}", sourceSystem);
			}
		} catch (IOException e) {
			logger.error("Error while accessing file from S3 Bucket sourceSystem : {} - image : {}", sourceSystem, image);
			e.printStackTrace();
		}

		return image;

	}

	public String getBucketName(String sourceSystem) {
		String s3Bucket = "";
		try {
			if (null != sourceSystem && sourceSystem.equalsIgnoreCase("STAR_POSP")) {
				s3Bucket = pospBucketName;
			} else if ((null != sourceSystem && sourceSystem.equalsIgnoreCase("STAR_PURCHASE"))
					|| (null != sourceSystem && sourceSystem.equalsIgnoreCase("STAR_VENDOR_PURCHASE"))) {
				s3Bucket = webBucketName;
			} else if (null != sourceSystem && sourceSystem.equalsIgnoreCase("STAR_RENEWAL")) {
				s3Bucket = webBucketName;
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return s3Bucket;
	}

	public PropCkycDocDetails uploadToAlfresco(String base64String, String s3FileName, Long propReqId) {
		PropCkycDocDetails docDetails = purchaseDAO.getCkycDocDetailsById(String.valueOf(propReqId));
		ResponseEntity<String> response = null;
		String responseBody = "";
		try {
			logger.info("Uploading to Alfresco ! !");
			byte[] decodeStr = Base64.decodeBase64(base64String);
			ByteArrayResource contentsAsResource = new ByteArrayResource(decodeStr) {
				@Override
				public String getFilename() {
					return s3FileName;
				}
			};
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.MULTIPART_FORM_DATA);
			LinkedMultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
			body.add("uploadFile", contentsAsResource);
			HttpEntity<LinkedMultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

			response = restTemplate.exchange(alfrecoUploadUrl, HttpMethod.POST, requestEntity, String.class);
			logger.info("Alfresco Response {} for file {} ! !", response, s3FileName);
			if (null != response.getBody()) {
				responseBody = response.getBody();
				docDetails.setCkycReqId(propReqId);
				docDetails.setAlfrescoResponse(responseBody);
			}

			JSONObject responseObj = new JSONObject(responseBody);
			JSONObject innerObj = responseObj.getJSONObject("result");
			if (innerObj.has("key") && (!"".equals(innerObj.getString("key")))) {
				docDetails.setAlfrescoFileName(innerObj.getString("key"));
				docDetails.setRemarks("SUCCESS");

			} else {
				docDetails.setRemarks(AppConstants.FAILURE);
			}

			logger.info("Uploading to Alfresco Done! !");
		} catch (Exception e) {
			docDetails.setCkycReqId(propReqId);
			docDetails.setAlfrescoResponse(String.valueOf(response));
			docDetails.setRemarks("FAILURE");
			e.printStackTrace();
		}
		return docDetails;
	}

	public PropCkycDocDetails uploadToDmsNew(String base64String, String s3FileName, Long propReqId) throws Exception {
		PropCkycDocDetails docDetails = purchaseDAO.getCkycDocDetailsById(String.valueOf(propReqId));
		ResponseEntity<String> response = null;
		String responseBody = "";
		String fileType = "";
		if (s3FileName != "") {
			fileType = s3FileName.substring(s3FileName.lastIndexOf('.') + 1);
		}
		logger.info(fileType);
		Random rand = new Random();
		int rand1 = rand.nextInt(1000);
		int lastot = s3FileName.lastIndexOf(".");
		String docName = s3FileName.substring(0, lastot);
		try {
			logger.info("Uploading to New DMS Alfresco ! !");
			DMSFileUploadRequest dmsRequest = new DMSFileUploadRequest();
			dmsRequest.setCategory("OTHERS");
			dmsRequest.setSubCategory("OTHERS");
			dmsRequest.setFileType(fileType);
			dmsRequest.setDocumentName(docName + rand1);
			dmsRequest.setSource("CMP");
			dmsRequest.setDocumentImage(base64String);

			RestTemplate restTemplate = new RestTemplate();
			ObjectMapper obj = new ObjectMapper();
			String request = obj.writeValueAsString(dmsRequest);
			logger.info("new dms upload request ={}", request);
			HttpHeaders header = new HttpHeaders();
			header.add("client-id", alfrecoClientId);
			header.add("x-api-key", alfrecoXapiKey);
			header.add("Content-Type", "application/json");
			HttpEntity<String> httpEntity = new HttpEntity<>(request, header);
			response = restTemplate.exchange(alfrecoNewUploadUrl, HttpMethod.POST, httpEntity, String.class);
			if (null != response.getBody()) {
				responseBody = response.getBody();
				docDetails.setCkycReqId(propReqId);
				docDetails.setAlfrescoResponse(responseBody);
			}
			JSONObject responseObj = new JSONObject(responseBody);
			JSONObject dataObj = responseObj.getJSONObject("data");
			if (dataObj.has("documentId") && (!"".equals(dataObj.getString("documentId")))) {
				docDetails.setAlfrescoFileName(dataObj.getString("documentId"));
				docDetails.setRemarks("SUCCESS");
			} else {
				docDetails.setRemarks(AppConstants.FAILURE);
			}
			logger.info("response={}", responseBody);
		} catch (Exception e) {
			docDetails.setCkycReqId(propReqId);
			docDetails.setAlfrescoResponse(String.valueOf(response));
			docDetails.setRemarks("FAILURE");
			e.printStackTrace();
		}
		return docDetails;
	}

	public String setPedValues(String pedObject) {
		logger.info("PED Values Check Starts ! ");
		JSONObject pedJsonObj = new JSONObject(pedObject);
		try {

			JSONObject policyETT = pedJsonObj.getJSONObject(POLICY_ETT);
			JSONArray jsonArr = policyETT.getJSONArray("riskInfo");
			for (Object obj : jsonArr) {
				JSONObject riskObj = (JSONObject) obj;
				String tempData = riskObj.getString("preExstDisease");
				if (!"".equals(tempData) && !("NONE".equalsIgnoreCase(tempData))) {
					String hyperTensionStr = tempData.split("~")[1].equalsIgnoreCase("Y") ? "HYPERTENSION" : "N";
					String diabetesStr = tempData.split("~")[2].equalsIgnoreCase("Y") ? "DIABETES" : "N";
					String otherDisease = tempData.split("~")[3].equalsIgnoreCase("NONE") ? "" : tempData.split("~")[3];
					String preExtDisease = hyperTensionStr + "~" + diabetesStr + "~" + otherDisease;
					riskObj.put("preExstDisease", preExtDisease);
				}

			}

		} catch (JSONException e) {
			logger.error("Error in PED  ->{}", e.getMessage());
			e.printStackTrace();
		}
		logger.info("PED Values Check Ends ! ");
		return pedJsonObj.toString();
	}

	public String setPedValuesMER(String pedObject) {
		logger.info("MER Status Values Check Starts ! ");
		JSONObject pedJsonObj = new JSONObject(pedObject);
		try {

			JSONObject policyETT = pedJsonObj.getJSONObject(POLICY_ETT);
			JSONArray jsonArr = policyETT.getJSONArray("riskInfo");
			for (Object obj : jsonArr) {
				JSONObject riskObj = (JSONObject) obj;
				String tempData = riskObj.getString("preExstDisease");
				if (!"".equals(tempData) && !("NONE".equalsIgnoreCase(tempData))) {
					String merDocs = tempData.split("~")[0].equalsIgnoreCase("Y") ? "Y" : "N";
					String hyperTensionStr = tempData.split("~")[1].equalsIgnoreCase("Y") ? "Y" : "N";
					String diabetesStr = tempData.split("~")[2].equalsIgnoreCase("Y") ? "Y" : "N";
					String otherDisease = tempData.split("~")[3].equalsIgnoreCase("NONE") ? ""
							: "~" + tempData.split("~")[3];
					String preExtDisease = "";
					if (merDocs != null && merDocs.equalsIgnoreCase("Y")
							&& tempData.split("~")[3].equalsIgnoreCase("NONE")) {
						preExtDisease = merDocs + "~" + hyperTensionStr + "~" + diabetesStr + "~" + "NONE";
					} else {
						preExtDisease = merDocs + "~" + hyperTensionStr + "~" + diabetesStr + otherDisease;
					}
					if (riskObj.getString("buyBackPedyn").equalsIgnoreCase("Y") && !merDocs.equalsIgnoreCase("Y")
							&& otherDisease.equals("")) {
						String buyBackPed = merDocs + "~" + hyperTensionStr + "~" + diabetesStr + "~" + "NONE";
						riskObj.put("preExstDisease", buyBackPed);
					} else {
						riskObj.put("preExstDisease", preExtDisease);
					}
				}

			}

		} catch (JSONException e) {
			logger.error("Error in MER Status Values Check Starts  ->{}", e.getMessage());
			e.printStackTrace();
		}
		logger.info("MER Status Values Check Ends ! ");
		return pedJsonObj.toString();
	}

	public String setSchemeCode(String pedObject) {
		logger.info("Setting Scheme Code Check Starts ! ");
		JSONObject pedJsonObj = new JSONObject(pedObject);
		try {

			int parentCount = pedJsonObj.getInt("parentCount");
			int adultCount = pedJsonObj.getInt("adultCount");
			int childCount = pedJsonObj.getInt("childCount");
			String quoteId = pedJsonObj.getString("quoteId");
			JSONObject policyETT = pedJsonObj.getJSONObject(POLICY_ETT);
			String schemeCode = policyETT.getString("scheme");
			if (parentCount != 0 && adultCount != 0 && childCount != 0)
				schemeCode = String.valueOf(adultCount + "A+" + childCount + "C");
			else if (parentCount != 0 && adultCount != 0)
				schemeCode = String.valueOf(adultCount + "A");

			policyETT.put("scheme", schemeCode);

			logger.info("Scheme Code for Quote_Id -> {} is ->{}", quoteId, schemeCode);

		} catch (JSONException e) {
			logger.error("Error in Scheme Code  ->{}", e.getMessage());
			e.printStackTrace();
		}
		logger.info("Setting Scheme Code Check Ends ! ");
		return pedJsonObj.toString();
	}

	public String setSchemeCodeArogya(String pedObject) {
		logger.info("Setting arogya sanjeevani Scheme Code Check Starts ! ");
		JSONObject pedJsonObj = new JSONObject(pedObject);
		try {
			int parentCount = pedJsonObj.getInt("parentCount");
			int adultCount = pedJsonObj.getInt("adultCount");
			int childCount = pedJsonObj.getInt("childCount");
			String quoteId = pedJsonObj.getString("quoteId");
			JSONObject policyETT = pedJsonObj.getJSONObject(POLICY_ETT);
			String schemeCode = policyETT.getString("scheme");

			if (parentCount != 0 && adultCount == 0)
				schemeCode = String.valueOf(parentCount + "P");
			else if (adultCount != 0 && parentCount != 0)
				schemeCode = String.valueOf(adultCount + "A");
			else if (adultCount != 0 && parentCount == 0 && childCount != 0)
				schemeCode = String.valueOf(adultCount + "A");

			policyETT.put("scheme", schemeCode);

			logger.info("Arogya Sanjeevani Scheme Code for Quote_Id -> {} is ->{}", quoteId, schemeCode);

		} catch (JSONException e) {
			logger.error("Error in arogya sanjeevani Scheme Code  ->{}", e.getMessage());
			e.printStackTrace();
		}
		logger.info("Setting arogya sanjeevani Scheme Code Check Ends ! ");
		return pedJsonObj.toString();
	}

	public String getToken() {
		String token = "";
		logger.info("Get Token Access for Whats App Starts !");
		try {
			String encoding = java.util.Base64.getEncoder()
					.encodeToString((whatsAppOauthUser + ":" + whatsAppOauthPwd).getBytes());

			HttpHeaders headers = new HttpHeaders();
			headers.add("Authorization", "Basic " + encoding);
			HttpEntity<String> request = new HttpEntity<>(headers);
			ResponseEntity<OauthResponse> response = restTemplate.exchange(whatsAppOauthUrl, HttpMethod.POST, request,
					OauthResponse.class);
			OauthResponse responseBody = response.getBody();
			if (null != responseBody) {
				token = response.getBody().getAccess_token();
			}
			logger.info("Get Token Access for Whats App Ends");

		} catch (RestClientException e) {
			logger.error("Error While Creating Token for Whats App");
			e.printStackTrace();
		}
		return token;
	}

	public String printSOAPResponse(SOAPMessage soapResponse) throws TransformerException {
		StringWriter sw = new StringWriter();
		try {
			TransformerFactory.newInstance().newTransformer().transform(new DOMSource(soapResponse.getSOAPPart()),
					new StreamResult(sw));
		} catch (TransformerException | TransformerFactoryConfigurationError e) {
			logger.error("Error in printSOAPResponse - > {}", e.getMessage());
			e.printStackTrace();
		}

		return sw.toString();
	}

	public <T> T deMarshallingJson(String jsonMessage, Class<T> classObj) {
		T obj = null;
		try {
			ObjectMapper objMapper = JsonMapper.builder()
					.enable(new JsonReadFeature[] { JsonReadFeature.ALLOW_UNESCAPED_CONTROL_CHARS }).build();
			obj = objMapper.readValue(jsonMessage, classObj);
		} catch (JsonProcessingException e) {
			logger.error("Error in deMarshallingJson- >{}", e.getMessage());
			e.printStackTrace();
		}

		return obj;
	}

	public String setInstallment(String request) {
		logger.info("Star EMI Values Check Starts ! ");
		JSONObject installmentJsonObj = new JSONObject(request);
		try {
			JSONObject policyETT = installmentJsonObj.getJSONObject(POLICY_ETT);
			if (policyETT.get("installmentYN").toString() != null
					&& policyETT.get("installmentYN").toString().equalsIgnoreCase("Y")) {
				if (policyETT.get("installMethod").toString() != null
						&& policyETT.get("installMethod").toString().equalsIgnoreCase("halfyearly")) {
					policyETT.put("installMethod", "04");
				} else if (policyETT.get("installMethod").toString() != null
						&& policyETT.get("installMethod").toString().equalsIgnoreCase("quaterly")) {
					policyETT.put("installMethod", "03");
				} else if (policyETT.get("installMethod").toString() != null
						&& policyETT.get("installMethod").toString().equalsIgnoreCase("monthly")) {
					policyETT.put("installMethod", "01");
				}
			} else {
				logger.info("Star EMI Installment is No ! ");
			}
		} catch (JSONException e) {
			logger.error("Error in Star EMI Values Check ->{}", e.getMessage());
			e.printStackTrace();
		}
		logger.info("Star EMI Values Check Ends ! ");
		return installmentJsonObj.toString();
	}

	public String checkaddOnCover(String request) {
		logger.info("Star addOnCover Check Starts ! ");
		JSONObject addOnCoverJsonObj = new JSONObject(request);
		try {
			if (addOnCoverJsonObj != null
					&& addOnCoverJsonObj.getString("productType").toString().equalsIgnoreCase(POLICY_INDI)) {
				JSONObject policyETT = addOnCoverJsonObj.getJSONObject(POLICY_ETT);
				JSONArray policyArray = policyETT.getJSONArray("riskInfo");
				JSONObject childETT = policyArray.getJSONObject(0);
				if (policyETT.get("addOnCvrSec1YN") != null
						&& policyETT.get("addOnCvrSec1YN").toString().equalsIgnoreCase("Y")
						|| !policyETT.get("addOnCvrSec1YN").toString().equalsIgnoreCase("null")) {
					childETT.put("addOnCvrSec1YN", policyETT.get("addOnCvrSec1YN").toString());
				}
				if (policyETT.get("deduction") != null
						&& !policyETT.get("deduction").toString().equalsIgnoreCase("null")) {
					childETT.put("deduction", policyETT.get("deduction").toString());
				}
				if (addOnCoverJsonObj != null
						&& addOnCoverJsonObj.getString("productCode").toString().equalsIgnoreCase("MED-PRD-113")) {
					if (childETT.get("hospitalCashYN") != null
							&& childETT.get("hospitalCashYN").toString().equalsIgnoreCase("Y")) {
						childETT.put("hospitalCashYN", "1");
					} else if (childETT.get("hospitalCashYN") != null
							&& childETT.get("hospitalCashYN").toString().equalsIgnoreCase("N")) {
						childETT.put("hospitalCashYN", "0");
					}
				}
			} else {
				logger.info("Star addOnCover not there ! ", addOnCoverJsonObj.getString("productType").toString());
			}
		} catch (JSONException e) {
			logger.error("Error in Star addOnCover Check ->{}", e.getMessage());
			e.printStackTrace();
		}
		logger.info("Star addOnCover Check Ends ! ");
		return addOnCoverJsonObj.toString();
	}

	public String updateCoreResponseToVendor(String responseString, String callBackUrl, String sourceSystem) {
		ResponseEntity<String> respObj = null; // There is Used in Bancs Collect premium callback response
		try {

			HttpHeaders coreheaders = new HttpHeaders();
			coreheaders.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
			coreheaders.set("Content-Type", "application/json");

			String credentialEncoding = java.util.Base64.getEncoder()
					.encodeToString((webUiUserId + ":" + webUiPassword).getBytes());
			coreheaders.add("Authorization", "Basic " + credentialEncoding);

			HttpEntity<String> decriptEntity = new HttpEntity<>(responseString, coreheaders);
			respObj = restTemplate.postForEntity(callBackUrl, decriptEntity, String.class);
			logger.info("Vendor Response Status Code {}", respObj);

		} catch (Exception e) {
			e.printStackTrace();
			respObj = ResponseEntity.ok("Error While Sending Response to Vendor");
		}
		return respObj.getBody().toString();
	}

	public String chechSmartHealthPro(String request) {
		logger.info("Star Smart Health Pro Check Starts ! ");
		JSONObject addOnCoverJsonObj = new JSONObject(request);
		try {
			if (addOnCoverJsonObj != null
					&& addOnCoverJsonObj.getString("productType").toString().equalsIgnoreCase(POLICY_INDI)) {
				JSONObject policyETT = addOnCoverJsonObj.getJSONObject(POLICY_ETT);
				JSONArray policyArray = policyETT.getJSONArray("riskInfo");
				JSONObject childETT = policyArray.getJSONObject(0);
				if (policyETT.get("roomRentCatg") != null && !policyETT.get("roomRentCatg").equals(""))
					childETT.put("roomRentCatg", policyETT.get("roomRentCatg"));
				if (policyETT.get("coverNonMobileItems") != null && !policyETT.get("coverNonMobileItems").equals(""))
					childETT.put("coverNonMobileItems", policyETT.get("coverNonMobileItems"));
				if (policyETT.get("cumBonus") != null && !policyETT.get("cumBonus").equals(""))
					childETT.put("cumBonus", policyETT.get("cumBonus"));
				if (policyETT.get("unLimitRestoration") != null && !policyETT.get("unLimitRestoration").equals(""))
					childETT.put("unLimitRestoration", policyETT.get("unLimitRestoration"));
				if (policyETT.get("familyPhyName") != null && !policyETT.get("familyPhyName").equals(""))
					childETT.put("familyPhyName", policyETT.get("familyPhyName"));
				if (policyETT.get("phyPhoneNo") != null && !policyETT.get("phyPhoneNo").equals(""))
					childETT.put("phyPhoneNo", policyETT.get("phyPhoneNo"));
				ArrayList<Object> healthArray = new ArrayList<>();
				healthArray.add(childETT.get("hlthInfo"));
				childETT.put("hlthInfo", healthArray);
			} else if (addOnCoverJsonObj != null
					&& addOnCoverJsonObj.getString("productType").toString().equalsIgnoreCase(POLICY_FLOATER)) {
				JSONObject policyETT = addOnCoverJsonObj.getJSONObject(POLICY_ETT);
				JSONArray policyArray = policyETT.getJSONArray("riskInfo");
				for (int i = 0; i < policyArray.length(); i++) {
					ArrayList<Object> healthArray = new ArrayList<>();
					healthArray.add(policyArray.getJSONObject(i).get("hlthInfo"));
					policyArray.getJSONObject(i).put("hlthInfo", healthArray);
				}
			}
		} catch (JSONException e) {
			logger.error("Error in Smart Health Pro Check ->{}", e.getMessage());
			e.printStackTrace();
		}
		logger.info("Star Smart Health Pro Check Ends ! ");
		return addOnCoverJsonObj.toString();
	}

	public String checkDiabetes(String request) {
		logger.info("Star Diabetes Check Starts ! ");
		JSONObject addOnCoverJsonObj = new JSONObject(request);
		try {
			JSONObject policyETT = addOnCoverJsonObj.getJSONObject(POLICY_ETT);
			String plan = policyETT.getString("plan").toString();
			if (plan != null && plan.equals("PLAN A")) {
				policyETT.put("plan", "Plan A");
			} else if (plan != null && plan.equals("PLAN B")) {
				policyETT.put("plan", "Plan B");
			}
			if (addOnCoverJsonObj.get("productType").toString().equalsIgnoreCase("FLOATER")) {
				JSONObject policyET = addOnCoverJsonObj.getJSONObject(POLICY_ETT);
				JSONArray childEtt = policyET.getJSONArray("riskInfo");
				for (int i = 0; i < childEtt.length(); i++) {
					if (childEtt.getJSONObject(i).getString("diabetes").equalsIgnoreCase("Y")) {
						childEtt.getJSONObject(i).put("diabetes", "1");
					} else {
						childEtt.getJSONObject(i).put("diabetes", "0");
					}
				}
			}
		} catch (JSONException e) {
			logger.error("Error in Diabetes Check ->{}", e.getMessage());
			e.printStackTrace();
		}
		logger.info("Star Diabetes Check Ends ! ");
		return addOnCoverJsonObj.toString();
	}

	public String setPAmonthlyIncome(String request) {
		logger.info("PA INDIVIDUAL Values Check Starts ! ");
		JSONObject installmentJsonObj = new JSONObject(request);
		try {
			JSONObject policyETT = installmentJsonObj.getJSONObject(POLICY_ETT);
			JSONArray policyArray = policyETT.getJSONArray("riskInfo");
			if (policyETT.has("proposerAnnualIncome") && policyETT.get("proposerAnnualIncome").toString() != null) {
				JSONObject childETT = policyArray.getJSONObject(0);
				childETT.put("nomineeDtlList", "");
				childETT.put("monthlyIncome", Integer
						.toString(Integer.parseInt(policyETT.getString("proposerAnnualIncome").toString()) / 12));
			} else {
				logger.info("PA INDIVIDUAL is No ! ");
			}
		} catch (JSONException e) {
			logger.error("Error in PA INDIVIDUAL Values Check ->{}", e.getMessage());
			e.printStackTrace();
		}
		logger.info("Star EMI Values Check Ends ! ");
		return installmentJsonObj.toString();
	}

	public void receiptCreate(ProposalHistory proposal) {
		PaymentRequestURLGenerate transbean = purchaseDAO.findByAllleadIds(proposal.getLeadId(),
				proposal.getSourceSystem());
		PaymentRecipt paymentTranId = payRepo.findByquoteIdAll(transbean.getQuoteId());
		JSONObject jsonRequest = new JSONObject();
		jsonRequest.put("paymentType", "insta");
		JSONObject jsoninstaobj = new JSONObject();
		jsoninstaobj.put("firstName", transbean.getFirstName());
		jsoninstaobj.put("lastName", transbean.getLasttName());
		jsoninstaobj.put("dateOfBirth", transbean.getDateOfBirth());
		jsoninstaobj.put("mobileNo", transbean.getMobileNo());
		jsoninstaobj.put("email", transbean.getEmail());
		jsoninstaobj.put("address1", transbean.getAddress1());
		jsoninstaobj.put("address2", transbean.getAddress2());
		jsoninstaobj.put("pincode", transbean.getPincode());
		jsoninstaobj.put("state", transbean.getState());
		jsoninstaobj.put("city", transbean.getCity());
		jsoninstaobj.put("district", transbean.getDistrict());
		jsoninstaobj.put("subDistrict", transbean.getSubDistrict());
		jsoninstaobj.put("intMdryCode", transbean.getIntMdryCode());
		jsoninstaobj.put("ffCode", transbean.getFfCode());
		jsoninstaobj.put("divnCode", transbean.getDivnCode());
		jsoninstaobj.put("pymtRecdDate", transbean.getPaymentReceivedDate());
		jsoninstaobj.put("custId", proposal.getCustid());
		jsoninstaobj.put("tranId", paymentTranId.getTranId());
		jsoninstaobj.put("cardNo", paymentTranId.getTranId());
		jsoninstaobj.put("cardType", paymentTranId.getCardType());
		jsoninstaobj.put("bankName", paymentTranId.getCardType());
		jsoninstaobj.put("merchantId", transbean.getMerchantId() + "_" + paymentTranId.getTranId());
		jsoninstaobj.put("createdBy", "Web_700002");
		jsoninstaobj.put("receiptAmt", transbean.getReceiptAmount());
		jsoninstaobj.put("proposalNumber", "");
//		if (proposal.getProductcode().equalsIgnoreCase("MED-PRD-121")) {
//			jsoninstaobj.put("proposalNumber", "Y");
//		} else {
//			jsoninstaobj.put("proposalNumber", "");
//		}
		jsonRequest.put("instantBuyInfo", jsoninstaobj);
		jsoninstaobj.put("multiPolicyYN", transbean.getAddOnProductYN());
		PaymentHistory payentity = new PaymentHistory();
		payentity.setStatus("Pending");
		payentity.setCallBackUrl(transbean.getCallBackUrl());
		payentity.setProductType(transbean.getProductType());
		payentity.setQuoteId(transbean.getQuoteId());
		payentity.setProductCode(transbean.getProductCode());
		
		ObjectNode payData = null;

		try {
			payData = piiEncryption.getPaymentClientRequestEncrptDataPremia(jsonRequest.toString());
		} catch (Exception e) {
			logger.error("Error generating encrypted request data :: {} :: {}", e.getMessage(),
					e.getStackTrace());
		}

		if (payData != null) {
			payentity.setRequest_payload(payData.toString());
		} else {
			payentity.setRequest_payload(jsonRequest.toString());
		}
		
		java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());
		payentity.setRequested_date(sqlDate);
		payentity.setQuotno(transbean.getQuoteId());
		Long id = paymentHis.save(payentity).getPay_reqid();
		String request = jsonRequest.toString();
		request = request + AppConstants.SEGGREGATION_VALUE + id;
		if (request != null) {
			srvc.receivePaymentproposal(request);
		}
	}

	public JSONArray checkSkipAddOnAfterPayment(String request) {
		JSONObject findLeadId = new JSONObject(request);
		JSONObject findLeadId1 = findLeadId.getJSONObject("objPolicyEntryETT");
		JSONArray addLead = findLeadId1.getJSONArray("addOnProduct");
		return addLead;
	}

	private String getAuthToken() {
		String url = baseurl.concat(oauthToken);
		HttpHeaders headers = new HttpHeaders();
		headers.set(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE);
		headers.set(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
		headers.set(HttpHeaders.AUTHORIZATION,
				"Basic " + java.util.Base64.getEncoder().encodeToString((basicUName + ":" + basicPWord).getBytes()));
		HttpEntity<?> entity = new HttpEntity<>(headers);
		String urlTemplate = UriComponentsBuilder.fromHttpUrl(url).queryParam("username", clienUName)
				.queryParam("password", clientPWord).queryParam("grant_type", "password").encode().toUriString();
		Map<String, String> params = new HashMap<>();
		params.put("username", clienUName);
		params.put("password", clientPWord);
		params.put("grant_type", "password");
		logger.info("Pincode Token params ->{}", params);
		HttpEntity<String> response = restTemplate.exchange(urlTemplate, HttpMethod.POST, entity, String.class, params);
		logger.info("Pincode Token response ->{}", response.getBody());
		JSONObject jsonRes = new JSONObject(response.getBody());
		return jsonRes.getString("access_token");
	}

	public PincodeLocation enquirePincode(String pincode) {
		logger.info("Pincode Request -> {}", pincode);
		PincodeLocation res = null;
		String url = baseurl.concat(getpincode);
		HttpHeaders headers = new HttpHeaders();
		headers.set(HttpHeaders.AUTHORIZATION, "Bearer ".concat(getAuthToken()));
		HttpEntity<?> entity = new HttpEntity<>(headers);
		String urlTemplate = UriComponentsBuilder.fromHttpUrl(url).queryParam("pincode", pincode).encode()
				.toUriString();
		Map<String, String> params = new HashMap<>();
		params.put("pincode", pincode);
		HttpEntity<PincodeResDto> response = restTemplate.exchange(urlTemplate, HttpMethod.GET, entity,
				PincodeResDto.class, params);
		logger.info("Pincode details response ->{} : ", response.getBody());
		if (response.hasBody()) {
			if (response.getBody().getPincodeLocation() != null && response.getBody().getPincodeLocation().size() > 0) {
				res = response.getBody().getPincodeLocation().get(0);
			} else {
				logger.info("Pincode Details is not there->{} : ", response.getBody());
			}
		} else {
			logger.info("Pincode Details body response ->{} : ", response);
		}
		return res;
	}

	public InputStream getInputStreamFileFromS3(String fileName, String sourceSystem) throws IOException {
		
		logger.info("Get File From S3 Bucket Starts - >{}", sourceSystem);
		S3Client s3Client = null;
		InputStream is = null;
		if (null != sourceSystem && sourceSystem.equalsIgnoreCase("STAR_POSP")) {
			s3Client = authenticateS3.s3PospConfig();
		} else if (null != sourceSystem && sourceSystem.equalsIgnoreCase("STAR_PURCHASE")) {
			s3Client = authenticateS3.s3Config();
		}
		if (Objects.nonNull(s3Client)) {
			
			String bucketName = getBucketName(sourceSystem);
			
			logger.info("PurchaseUtility.getInputStreamFileFromS3(), fileName:{} - bucketName:{}",fileName,bucketName);
			
			GetObjectRequest getObjectRequest = GetObjectRequest.builder()
	                .bucket(bucketName)
	                .key(fileName)
	                .build();
			
			ResponseInputStream<GetObjectResponse> responseInputStream = s3Client.getObject(getObjectRequest);
			is = responseInputStream;
			logger.info("Get File From S3 Bucket Ends - >{}", sourceSystem);
		}
		return is;
	}

	public String mulitiplePayments(String request, String leadId, String quoteId) {
		PaymentRecipt payentityss = payRepo.findByquoteIdAll(quoteId);
		PaymentRequestURLGenerate payentitys = paymentRequestRepo.findByAllquoteId(quoteId);
		JSONObject payentitysEtt = new JSONObject(payentitys.getRequest_payload());
		ProposalHistory proposal = purchaseDAO.getLeadID(leadId);
		JSONObject transbean = new JSONObject(request);
		JSONObject jsoninstaobj = new JSONObject();
		JSONArray paymentInstrument = new JSONArray();
		JSONObject payment1 = new JSONObject();
		JSONObject payment2 = new JSONObject();
		int firstPremium = (int) Double.parseDouble(payentityss.getReceiptAmt());
		int secondPremium = (int) Double.parseDouble(transbean.getJSONObject("instantBuyInfo").getString("receiptAmt"));
		int totalAmount = firstPremium + secondPremium;
		jsoninstaobj.put("paymentType", "INSTAMER");
		jsoninstaobj.put("proposalNo", proposal.getPropNumber());
		jsoninstaobj.put("polSysId", proposal.getPolsysid());
		jsoninstaobj.put("createdBy", "Web_70002");
		jsoninstaobj.put("receiptAmt", String.valueOf(totalAmount));
		jsoninstaobj.put("receiptDocNo", "");
		jsoninstaobj.put("acntYear", "");
		jsoninstaobj.put("pymtRecdDate", payentitysEtt.getString("paymentReceivedDate"));
		jsoninstaobj.put("multiPolicyYN", payentitysEtt.getString("addOnProductYN"));
		payment2.put("modeOfPay", payentityss.getCardType());
		payment2.put("tranId", transbean.getJSONObject("instantBuyInfo").getString("tranId"));
		payment2.put("instAmount", transbean.getJSONObject("instantBuyInfo").getString("receiptAmt"));
		payment2.put("cardNo", transbean.getJSONObject("instantBuyInfo").getString("tranId"));
		payment2.put("cardType", transbean.getJSONObject("instantBuyInfo").getString("cardType"));
		payment2.put("bankName", transbean.getJSONObject("instantBuyInfo").getString("cardType"));
		payment2.put("merchantId", transbean.getJSONObject("instantBuyInfo").getString("merchantId"));
		payment2.put("premiaTranId", payentityss.getTranId());
		payment1.put("modeOfPay", payentityss.getCardType());
		payment1.put("tranId", payentityss.getTranId());
		payment1.put("instAmount", payentitysEtt.getString("receiptAmount"));
		payment1.put("cardNo", payentityss.getTranId());
		payment1.put("cardType", payentityss.getCardType());
		payment1.put("bankName", payentityss.getCardType());
		payment1.put("merchantId", payentitysEtt.getString("merchantId") + "_" + payentityss.getTranId());
		payment1.put("premiaTranId", payentityss.getTranId());
		paymentInstrument.put(payment2);
		paymentInstrument.put(payment1);
		jsoninstaobj.put("instantBuyInfo", paymentInstrument);
		return jsoninstaobj.toString();
	}

	public String checkCardiac(String request) {
		logger.info("Star Cardiac Check Starts ! ");
		JSONObject addOnCoverJsonObj = new JSONObject(request);
		try {
			JSONObject policyETT = addOnCoverJsonObj.getJSONObject(POLICY_ETT);
			JSONArray nominee = policyETT.getJSONArray("proposerNominee");
			JSONObject riskIfo = policyETT.getJSONArray("riskInfo").getJSONObject(0).put("proposerNominee", nominee);
			if (riskIfo.has("ptcaYN") && riskIfo.getString("ptcaYN").equalsIgnoreCase("Y")) {
				riskIfo.put("ptcaYN", "1");
			} else {
				riskIfo.put("ptcaYN", "0");
			}
			if (riskIfo.has("cabgYN") && riskIfo.getString("cabgYN").equalsIgnoreCase("Y")) {
				riskIfo.put("cabgYN", "1");
			} else {
				riskIfo.put("cabgYN", "0");
			}
			if (riskIfo.has("asdYN") && riskIfo.getString("asdYN").equalsIgnoreCase("Y")) {
				riskIfo.put("asdYN", "1");
			} else {
				riskIfo.put("asdYN", "0");
			}
			if (riskIfo.has("vsdYN") && riskIfo.getString("vsdYN").equalsIgnoreCase("Y")) {
				riskIfo.put("vsdYN", "1");
			} else {
				riskIfo.put("vsdYN", "0");
			}
			if (riskIfo.has("pdaYN") && riskIfo.getString("pdaYN").equalsIgnoreCase("Y")) {
				riskIfo.put("pdaYN", "1");
			} else {
				riskIfo.put("pdaYN", "0");
			}
			if (riskIfo.has("rfaYN") && riskIfo.getString("rfaYN").equalsIgnoreCase("Y")) {
				riskIfo.put("rfaYN", "1");
			} else {
				riskIfo.put("rfaYN", "0");
			}
			if (riskIfo.has("caYN") && riskIfo.getString("caYN").equalsIgnoreCase("Y")) {
				riskIfo.put("caYN", "1");
			} else {
				riskIfo.put("caYN", "0");
			}
			if (riskIfo.has("plan") && riskIfo.getString("plan").equalsIgnoreCase("GOLD")) {
				riskIfo.put("plan", "G");
			} else if (riskIfo.has("plan") && riskIfo.getString("plan").equalsIgnoreCase("SILVER")) {
				riskIfo.put("plan", "SL");
			}
			if (riskIfo.has("preExstDisease") && riskIfo.getString("preExstDisease").equalsIgnoreCase("NONE")) {
				riskIfo.put("preExstDisease", "0");
			} else {
				riskIfo.put("preExstDisease", "1");
			}
			policyETT.remove("riskInfo");
			policyETT.put("riskInfo", riskIfo);
		} catch (JSONException e) {
			logger.error("Error in Cardiac Check ->{}", e.getMessage());
			e.printStackTrace();
		}
		logger.info("Star Cardiac Check Ends ! ");
		return addOnCoverJsonObj.toString();
	}

	public String setDomesticTravel(String request) {
		logger.info("Domestic Travel Values Check Starts ! ");
		JSONObject installmentJsonObj = new JSONObject(request);
		try {
			JSONObject policyETT = installmentJsonObj.getJSONObject(POLICY_ETT);
			if (policyETT.has("plan") && policyETT.get("plan").toString().equalsIgnoreCase("PLATINUM")) {
				policyETT.put("plan", "Platinum");
			} else if (policyETT.has("plan") && policyETT.get("plan").toString().equalsIgnoreCase("SILVER")) {
				policyETT.put("plan", "Silver");
			} else if (policyETT.has("plan") && policyETT.get("plan").toString().equalsIgnoreCase("GOLD")) {
				policyETT.put("plan", "Gold");
			}
		} catch (JSONException e) {
			logger.error("Error in Domestic Travel Values Check ->{}", e.getMessage());
			e.printStackTrace();
		}
		logger.info("Domestic Travel Values Check Ends ! ");
		return installmentJsonObj.toString();
	}

	public String checkWCF(String request) {
		logger.info("Star WCF Check Starts ! ");
		JSONObject addOnCoverJsonObj = new JSONObject(request);
		try {
			JSONObject policyET = addOnCoverJsonObj.getJSONObject(POLICY_ETT);
			JSONArray childEtt = policyET.getJSONArray("riskInfo");
			for (int i = 0; i < childEtt.length(); i++) {
				if (childEtt.getJSONObject(i).getString("pregnantYN").equalsIgnoreCase("Y")) {
					childEtt.getJSONObject(i).put("pregnantYN", "YES");
				} else {
					childEtt.getJSONObject(i).put("pregnantYN", "NO");
				}
				if (childEtt.getJSONObject(i).getString("preExstDisease").equalsIgnoreCase("NONE")) {
					childEtt.getJSONObject(i).put("preExstDisease", "N~N~N~NONE");
				}
			}
		} catch (JSONException e) {
			logger.error("Error in WCF Values Check ->{}", e.getMessage());
			e.printStackTrace();
		}
		logger.info("Star WCF Check Ends ! ");
		return addOnCoverJsonObj.toString();
	}

	public String checkCardiacPlatinum(String request) {
		logger.info("Star Cardiac Platinum Check Starts ! ");
		JSONObject addOnCoverJsonObj = new JSONObject(request);
		try {
			JSONObject policyETT = addOnCoverJsonObj.getJSONObject(POLICY_ETT);
			addOnCoverJsonObj.put("objCardiacPlatinumProposalEntryETT", policyETT);
			JSONObject riskIfo = policyETT.getJSONArray("riskInfo").getJSONObject(0);
			addOnCoverJsonObj.getJSONObject("objCardiacPlatinumProposalEntryETT").put("riskInfo", riskIfo);
			policyETT.remove("objPolicyEntryETT");
		} catch (JSONException e) {
			logger.error("Error in Cardiac Platinum Check ->{}", e.getMessage());
			e.printStackTrace();
		}
		logger.info("Star Cardiac Platinum Check Ends ! ");
		return addOnCoverJsonObj.toString();
	}

	public String setPedValueOPI(String pedObject) {
		logger.info("PED Values Check Starts ! ");
		JSONObject pedJsonObj = new JSONObject(pedObject);
		try {
			JSONObject policyETT = pedJsonObj.getJSONObject(POLICY_ETT);
			JSONArray jsonArr = policyETT.getJSONArray("riskInfo");
			for (Object obj : jsonArr) {
				JSONObject riskObj = (JSONObject) obj;
				String tempData = riskObj.getString("preExstDisease");
				if (!"".equals(tempData) && !("NONE".equalsIgnoreCase(tempData))) {
					String hyperTensionStr = tempData.split("~")[1].equalsIgnoreCase("Y") ? "HYPERTENSION," : "";
					String diabetesStr = tempData.split("~")[2].equalsIgnoreCase("Y") ? "DIABETES," : "";
					String otherDisease = tempData.split("~")[3].equalsIgnoreCase("NONE") ? "" : tempData.split("~")[3];
					String preExtDisease = hyperTensionStr + diabetesStr + otherDisease;
					riskObj.put("preExstDisease", preExtDisease);
				}
			}
		} catch (JSONException e) {
			logger.error("Error in PED  ->{}", e.getMessage());
			e.printStackTrace();
		}
		logger.info("PED Values Check Ends ! ");
		return pedJsonObj.toString();
	}

	public URL soapAPICall(String coreUrl, int timeOut) {
		logger.info("Soap Api Call Start!");
		URL endpoint = null;
		try {
			endpoint = new URL(null, coreUrl, new URLStreamHandler() {
				@Override
				protected URLConnection openConnection(URL url) throws IOException {
					URL clone_url = new URL(url.toString());
					HttpURLConnection clone_urlconnection = (HttpURLConnection) clone_url.openConnection();
					clone_urlconnection.setConnectTimeout(AppConstants.API_TIME_OUT);
					clone_urlconnection.setReadTimeout(timeOut);
					return (clone_urlconnection);
				}
			});
		} catch (MalformedURLException e) {
			logger.error("Error in MalformedURLException -> {}", e.getMessage());
			e.printStackTrace();
			return endpoint;
		} catch (Exception e) {
			logger.error("Soap APi connection time out -> {}", e.getMessage());
			e.printStackTrace();
			return endpoint;
		}
		logger.info("URL endpoint ==>{}", endpoint);
		logger.info("Soap Api Call end!");
		return endpoint;
	}

	public URL soapAPICallnew(String coreUrl, int readTimeout) {
		logger.info("Soap Api Call Start!");
		URL endpoint = null;
		try {
			endpoint = new URL(null, coreUrl, new URLStreamHandler() {
				@Override
				protected URLConnection openConnection(URL url) throws IOException {
					HttpURLConnection connection = (HttpURLConnection) url.openConnection();
					connection.setConnectTimeout(AppConstants.API_TIME_OUT);
					connection.setReadTimeout(readTimeout);
					return connection;
				}
			});
		} catch (MalformedURLException e) {
			logger.error("MalformedURLException occurred: {}", e.getMessage());
		} catch (IOException e) {
			logger.error("IOException occurred: {}", e.getMessage());
		} catch (Exception e) {
			logger.error("Exception occurred: {}", e.getMessage());
		}
		logger.info("URL endpoint ==>{}", endpoint);
		logger.info("Soap Api Call End!");
		return endpoint;
	}

}