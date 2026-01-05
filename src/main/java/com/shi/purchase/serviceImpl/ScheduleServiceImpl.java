package com.shi.purchase.serviceImpl;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;

import com.shi.purchase.controller.AppConstants;
import com.shi.purchase.model.WhatsAppRequest;
import com.shi.purchase.model.entity.ApprovalHistory;
import com.shi.purchase.model.entity.ProposalHistory;
import com.shi.purchase.model.entity.RetryCountInfo;
import com.shi.purchase.model.entity.WhatsappAndEmailDetails;
import com.shi.purchase.oauth2.entity.OauthResponse;
import com.shi.purchase.repo.ApprovalRepo;
import com.shi.purchase.repo.ProposalRepo;
import com.shi.purchase.repo.RetryCountRepo;
import com.shi.purchase.repo.WhatsappAndEmailDetailsRepo;
import com.shi.purchase.sql.DashBoardRepo;

@Service("ScheduleService")
public class ScheduleServiceImpl implements ScheduleService {

	private static final Logger logger = LoggerFactory.getLogger(ScheduleService.class);

	@Autowired
	ApprovalRepo appRepo;

	@Autowired
	ProposalRepo repo;

	@Autowired
	DashBoardRepo dashrepo;

	@Autowired
	RetryCountRepo retryrepo;

	@Value("${custom.email.resttemplate.timeout}")
	private int customEmailRestTemplateTimeout;

	@Value("${shi.purchase.whatsapp.url}")
	private String whatsAppUrl;

	@Value("${shi.purchase.oauth.url}")
	private String whatsAppOauthUrl;

	@Value("${basic.auth.whatsapp.username}")
	private String whatsAppOauthUser;

	@Value("${basic.auth.whatsapp.password}")
	private String whatsAppOauthPwd;

	@Value("${shi.purchase.webui.user.id}")
	private String webUiUserId;

	@Value("${shi.purchase.webui.pwd}")
	private String webUiPassword;

	@Value("${shi.premia.approval.url}")
	private String PremiaApprovalUrl;

	@Value("${shi.premia.fullpolicydet.url}")
	private String FullpolicyDetURL;

	@Value("${shi.purchase_journey.url}")
	private String PurchaseJourneyCallbackUrl;

	@Value("${shi.purchase.env}")
	private String currentEnv;

	@Autowired
	RestTemplate restTemplate;

	@Autowired
	WhatsappAndEmailDetailsRepo whatsapprepo;

	/*
	 * Batch used to update the Retry_count in whatsappAndEmailDetails Table to 0
	 * and try again
	 */
	public void emailSendRetry() {
		RetryCountInfo retry = retryrepo.findByBatch(AppConstants.EMAIL_RETRY);
		whatsapprepo.updateFailedRecordsStatus(Integer.parseInt(retry.getRetry_count()));
	}

	/*
	 * Batch used to Retry sending Policy Details to customer Email and Mobilenumber
	 */
	/* Based on Retry_count in whatsappAndEmailDetails Table */
	/* Maximum retry count 3 */
	public void emailSend() {
		RetryCountInfo retry = retryrepo.findByBatch(AppConstants.EMAIL_SEND);
		List<WhatsappAndEmailDetails> retryList = whatsapprepo
				.findByRetryCount(Integer.parseInt(retry.getRetry_count()));
		logger.info("retryList===>{}", retryList.size());

		if (!retryList.isEmpty()) {
			retryList.parallelStream().forEach(retryBean -> {
				if (retryBean.getRetryCount() != null && !retryBean.getRetryCount().equalsIgnoreCase("Completed")
						&& !retryBean.getRetryCount().equalsIgnoreCase("Failed")) {
					System.out.println(Thread.currentThread().getName() + ": " + retryBean);
					try {
						logger.info("Retry Sending Whats App and Mail Starts");
						HttpHeaders whatsAppHeader = new HttpHeaders();
						whatsAppHeader.setAccept(Arrays.asList(MediaType.ALL));
						whatsAppHeader.set("Content-Type", "application/json");
						whatsAppHeader.set("Authorization", "Bearer " + getToken());
						JSONObject whatsAppJson = new JSONObject();
						whatsAppJson.put("policynumber", retryBean.getPolNumber());
						whatsAppJson.put("reqSource", "Web");
						whatsAppJson.put("polSysId", retryBean.getPolSysId());
						if (currentEnv.equalsIgnoreCase("uat") || currentEnv.equalsIgnoreCase("sit")) {
							whatsAppJson.put("mobile", "9940790671");
							whatsAppJson.put("email", "mvignesh@starhealth.in");
						} else if (currentEnv.equalsIgnoreCase("dev")) {
							whatsAppJson.put("mobile", "9047471014");
							whatsAppJson.put("email", "sundaravel.s@starhealth.in");
						} else {
							whatsAppJson.put("email", retryBean.getMailId());
							whatsAppJson.put("mobile", retryBean.getMobNumber());
						}
						logger.info("Retry Whatsapp/Mail Json Request - > {}", whatsAppJson);

						HttpEntity<String> whatsAppEntity = new HttpEntity<>(whatsAppJson.toString(), whatsAppHeader);
						RestTemplate customRestTemplate = new RestTemplate(customClientHttpRequestFactory());
						ResponseEntity<String> whatsAppResponse = customRestTemplate.postForEntity(whatsAppUrl,
								whatsAppEntity, String.class);
						logger.info("Retry Whatsapp/Mail Response - >{}", whatsAppResponse.getBody());
						JSONObject jsonObj = new JSONObject(whatsAppResponse.getBody());
						String responseStatus = jsonObj.optString("success");
						Long responseId = jsonObj.optLong("responseId");
						java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());

						if ("success".equals(responseStatus)) {
							retryBean.setDescription(responseStatus);
							retryBean.setRequestPayload(whatsAppJson.toString());
							retryBean.setResponsePayload(whatsAppResponse.toString());
							retryBean.setResponseDate(sqlDate);
							retryBean.setRetryCount("Completed");
							logger.info("retry count updated to Completed");
							appRepo.updateProposalEmailStatus(responseStatus, retryBean.getAprovalReqid());
						} else {
							String countFinal = setCount(retryBean.getRetryCount());
							retryBean.setDescription(responseStatus);
							retryBean.setRequestPayload(whatsAppJson.toString());
							retryBean.setResponsePayload(whatsAppResponse.toString());
							retryBean.setResponseDate(sqlDate);
							retryBean.setRetryCount(countFinal);
							appRepo.updateProposalEmailStatus("Failed", retryBean.getAprovalReqid());
						}
						whatsapprepo.saveAndFlush(retryBean);
					} catch (Exception e) {
						logger.info("Error in email_retry_batch == >{}", e.getMessage());
						String countFinal = setCount(retryBean.getRetryCount());
						retryBean.setRetryCount(countFinal);
						retryBean.setDescription("Error in EmailSend");
						appRepo.updateProposalEmailStatus("Failed", retryBean.getAprovalReqid());
						whatsapprepo.saveAndFlush(retryBean);
					}

				} else {
					logger.info("Retry count is not valid");
				}
			});

		}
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

	@Override
	public void policyconvertionStatusUpdate() {

		logger.info("Policy converion update Starts - >{}", new Date());

		List<ProposalHistory> propLists = repo.findByPolicyNotUpdatedRecords();
		logger.info("Policy converion update prop size - >{}", propLists.size());
		if (!propLists.isEmpty()) {

			propLists.parallelStream().forEachOrdered(prop -> {

				gettingPolicyDetails(prop);

			});

		}

		logger.info("Policy converion update Starts Ends - >{}", new Date());

	}

	public void gettingPolicyDetails(ProposalHistory prop) {
		StringBuffer response = new StringBuffer();
		String responseStatus = "";
		String docsDet = "";
		try {

			// logger.info("Proposal det - >{}",prop);
			// String url=premiapolicydocurl;
			// String url =
			// "https://portal.starhealth.in/PolicyService/Service.asmx?op=GetApprovedPolicyDetails";
			URL obj = new URL(PremiaApprovalUrl);
			HttpURLConnection con = (HttpURLConnection) obj.openConnection();
			con.setRequestMethod("POST");
			con.setRequestProperty("Content-Type", "text/xml");

			String urlParameters = "<?xml version=\"1.0\" encoding=\"utf-8\"?><soap:Envelope xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\"><soap:Body><GetApprovedPolicyDetails xmlns=\"http://starhealth.in/\"><OLD_POL_NO>"
					+ prop.getPropNumber() + "</OLD_POL_NO><OLD_POL_SYS_ID>" + prop.getPolsysid()
					+ "</OLD_POL_SYS_ID></GetApprovedPolicyDetails></soap:Body></soap:Envelope>";
			logger.info("request ={}", urlParameters);
			con.setDoOutput(true);
			DataOutputStream wr = new DataOutputStream(con.getOutputStream());
			wr.writeBytes(urlParameters);
			wr.flush();
			wr.close();
			responseStatus = con.getResponseMessage();
			BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
			String inputLine;
			response = new StringBuffer();
			while ((inputLine = in.readLine()) != null) {
				response.append(inputLine);
			}
			in.close();

			DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
			InputSource src = new InputSource();
			src.setCharacterStream(new StringReader(response.toString()));
			logger.info("response ={}", response);

			Document doc = builder.parse(src);
			policyinformationfetch(doc, prop);

		} catch (Exception e) {
			logger.error("Premia policy approval status check ={}", e.getMessage());
		}
	}

	public void policyinformationfetch(Document doc, ProposalHistory prop) {

		String polnumber = doc.getElementsByTagName("APPRV_POL_NO").item(0).getTextContent();

		if (polnumber.contains("P/")) {

			StringBuffer response = new StringBuffer();
			String responseStatus = "";
			String docsDet = "";
			try {
				// String url=premiapolicydocurl;
				// String url =
				// "https://portal.starhealth.in/PolicyService/Service.asmx?op=GetFullPolicyDetails";
				URL obj = new URL(FullpolicyDetURL);
				HttpURLConnection con = (HttpURLConnection) obj.openConnection();
				con.setRequestMethod("POST");
				con.setRequestProperty("Content-Type", "text/xml");

				String urlParameters = "<?xml version=\"1.0\" encoding=\"utf-8\"?><soap:Envelope xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\"><soap:Body><GetFullPolicyDetails xmlns=\"http://starhealth.in/\"><PolicyNo>"
						+ polnumber + "</PolicyNo></GetFullPolicyDetails></soap:Body></soap:Envelope>";
				logger.info("request ={}", urlParameters);
				con.setDoOutput(true);
				DataOutputStream wr = new DataOutputStream(con.getOutputStream());
				wr.writeBytes(urlParameters);
				wr.flush();
				wr.close();
				responseStatus = con.getResponseMessage();
				BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
				String inputLine;
				response = new StringBuffer();
				while ((inputLine = in.readLine()) != null) {
					response.append(inputLine);
				}
				in.close();

				DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
				InputSource src = new InputSource();
				src.setCharacterStream(new StringReader(response.toString()));
				logger.info("response ={}", response);

				Document docs = builder.parse(src);
				String inceptiondate = docs.getElementsByTagName("PolicyInceptionDate").item(0).getTextContent();
				logger.info("inceptiondate ={}", inceptiondate);

				String ProductCode = docs.getElementsByTagName("ProductCode").item(0).getTextContent();
				String Custid = docs.getElementsByTagName("ProposerCode").item(0).getTextContent();
				String ReceiptNo = docs.getElementsByTagName("ReceiptNo").item(0).getTextContent();
				String OfficeCode = docs.getElementsByTagName("OfficeCode").item(0).getTextContent();

				DateTimeFormatter originalFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy");
				DateTimeFormatter targetFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd");

				LocalDate date = LocalDate.parse(inceptiondate, originalFormat);
				String polDate = date.format(targetFormat);
				polDate = polDate + " 00:00:00";

				SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

				java.util.Date parsedDate = format.parse(polDate);
				java.sql.Date sqlDate = new java.sql.Date(parsedDate.getTime());

				String receiptNo = doc.getElementsByTagName("RECEIPT_DOC_NO").item(0).getTextContent();
				String antYear = doc.getElementsByTagName("ACNT_YEAR").item(0).getTextContent();

				String aprPolsysid = doc.getElementsByTagName("APPRV_POL_SYS_ID").item(0).getTextContent();
				String merchanid = doc.getElementsByTagName("MERCHANT_ID").item(0).getTextContent();

				ApprovalHistory aprDTO = new ApprovalHistory();
				// String
				// callbackurl="https://int-api.starhealth.in/purchase-frontend-api/api/v2/captureProposalStatus";
				aprDTO.setAppr_polsysid(aprPolsysid);
				aprDTO.setCallBackUrl(PurchaseJourneyCallbackUrl);
				aprDTO.setReceipt_no(receiptNo);
				aprDTO.setPolnumber(polnumber);
				aprDTO.setCustid(Custid);
				aprDTO.setConvert_date(sqlDate);
				aprDTO.setCore_post_date(sqlDate);
				aprDTO.setCore_response_date(sqlDate);
				aprDTO.setAppr_polsysid(aprPolsysid);
				aprDTO.setErr_description("Policy converted manually updated..");
				aprDTO.setLeadId(prop.getLeadId());
				aprDTO.setProductCode(ProductCode);
				aprDTO.setProductType(ProductCode);
				aprDTO.setProp_number(prop.getPropNumber());
				aprDTO.setQuoteId(prop.getQuoteId());
				aprDTO.setSourceSystem("STAR_PURCHASE");
				aprDTO.setStatus("Completed");
				aprDTO.setTransid(prop.getQuoteId());
				aprDTO.setDivisionCode(OfficeCode);

				JSONObject fronendrequest = new JSONObject();
				fronendrequest.put("serviceType", "APPROVAL");
				fronendrequest.put("paymentRecDate", "");
				fronendrequest.put("code", "200");
				fronendrequest.put("transId", "");
				fronendrequest.put("proposalNumber", aprDTO.getProp_number());
				fronendrequest.put("cardType", "");
				fronendrequest.put("description", "Proposal approved successfully ......");
				fronendrequest.put("backDate_yn", "");
				fronendrequest.put("quoteId", aprDTO.getQuoteId());
				fronendrequest.put("approvePolsysId", aprDTO.getAppr_polsysid());
				fronendrequest.put("recAmount", "");
				fronendrequest.put("paymentInitDate", "");
				fronendrequest.put("createdBy", "");
				fronendrequest.put("merchantId", "");
				fronendrequest.put("receiptDocNo", aprDTO.getReceipt_no());
				fronendrequest.put("acntYear", antYear);
				fronendrequest.put("approvePolNumber", aprDTO.getPolnumber());
				fronendrequest.put("cardNumber", "");
				fronendrequest.put("leadId", aprDTO.getLeadId());
				aprDTO.setSend_core_resp_to_frontend(fronendrequest.toString());
				Long apprId = appRepo.save(aprDTO).getAproval_reqid();

				repo.updatepolicyResponse(polnumber, prop.getId());

				ResponseEntity<String> respObj = null;
				try {
					HttpHeaders coreheaders = new HttpHeaders();
					coreheaders.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
					coreheaders.set("Content-Type", "application/json");
					String credentialEncoding = Base64.getEncoder()
							.encodeToString((webUiUserId + ":" + webUiPassword).getBytes());
					coreheaders.add("Authorization", "Basic " + credentialEncoding);

					logger.info("front end requestpayload {}", fronendrequest.toString());

					HttpEntity<String> decriptEntity = new HttpEntity<>(fronendrequest.toString(), coreheaders);
					respObj = restTemplate.postForEntity(PurchaseJourneyCallbackUrl, decriptEntity, String.class);
					logger.info("Response Status Code {}", respObj);
				} catch (Exception e) {
					respObj = ResponseEntity.ok("Error While Sending Response  ==>" + e.getMessage());
				}

				appRepo.updateResponse(respObj.toString(), apprId);

			} catch (Exception e) {
				logger.error("policy doc preparation ={}", e.getMessage());
			}

		} else {
			logger.error("Policy details not getting ===>{}", prop.getPropNumber());
		}

	}

	public String setCount(String count) {
		Integer countInt = Integer.parseInt(count);
		if (countInt == 0 || countInt == 1) {
			countInt++;
			logger.info("retry count updated to {}", countInt.toString());
			return countInt.toString();
		} else {
			logger.info("retry count updated to Failed");
			return "Failed";
		}
	}

	private ClientHttpRequestFactory customClientHttpRequestFactory() {
		HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory();
		factory.setConnectTimeout(customEmailRestTemplateTimeout);
		factory.setReadTimeout(customEmailRestTemplateTimeout);
		return factory;
	}

}
