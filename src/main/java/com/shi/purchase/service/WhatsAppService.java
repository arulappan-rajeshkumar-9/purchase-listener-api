package com.shi.purchase.service;

import java.util.Arrays;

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
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.shi.purchase.dao.PurchseJourneyDAO;
import com.shi.purchase.model.entity.ApprovalHistory;
import com.shi.purchase.model.entity.ProposalHistory;
import com.shi.purchase.oauth2.entity.OauthResponse;

@Service
public class WhatsAppService {
	private static final Logger logger = LoggerFactory.getLogger(WhatsAppService.class);

	@Value("${shi.purchase.whatsapp.url}")
	private String whatsAppUrl;

	@Value("${shi.purchase.oauth.url}")
	private String whatsAppOauthUrl;

	@Value("${basic.auth.whatsapp.username}")
	private String whatsAppOauthUser;

	@Value("${basic.auth.whatsapp.password}")
	private String whatsAppOauthPwd;

	@Value("${shi.purchase.env}")
	private String currentEnv;

	@Autowired
	private PurchseJourneyDAO purchaseDAO;

	@Autowired
	RestTemplate restTemplate;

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

	public void sendWhatsApp(String approvePolicyId) {
		String responseStatus = "Failed";
		long startTime = System.currentTimeMillis();
		try {
			logger.info("Sending Whats App and Mail Starts");
			HttpHeaders whatsAppHeader = new HttpHeaders();
			whatsAppHeader.setAccept(Arrays.asList(MediaType.ALL));
			whatsAppHeader.set("Content-Type", "application/json");
			whatsAppHeader.set("Authorization", "Bearer " + getToken());
			JSONObject whatsAppJson = new JSONObject();
			ApprovalHistory approvEtt = purchaseDAO.getApprovalRequestDet(approvePolicyId);
			approvEtt.setWhatsAppQueue("In-Progress");
			whatsAppJson.put("policynumber", approvEtt.getPolnumber());
			whatsAppJson.put("reqSource", "Web");

			if (currentEnv.equalsIgnoreCase("uat")) {
				whatsAppJson.put("mobile", "9094923250");
				whatsAppJson.put("email", "nebash.pradhan@starhealth.in");
			} else {
				ProposalHistory proposalEtt = purchaseDAO.getProposalBypropNumber(approvEtt.getProp_number(),
						approvEtt.getSourceSystem());
				whatsAppJson.put("email", proposalEtt.getMailId());
				whatsAppJson.put("mobile", proposalEtt.getMobileNo());
			}
			logger.info("Whatsapp/Mail Json Request - > {}", whatsAppJson);
			approvEtt.setWhatsAppRequest(whatsAppJson.toString());
			purchaseDAO.updateApprovalDet(approvEtt);
			HttpEntity<String> whatsAppEntity = new HttpEntity<>(whatsAppJson.toString(), whatsAppHeader);
			ResponseEntity<String> whatsAppResponse = restTemplate.postForEntity(whatsAppUrl, whatsAppEntity,
					String.class);
			logger.info("Whatsapp/Mail Response - >{}", whatsAppResponse.getBody());
			JSONObject jsonObj = new JSONObject(whatsAppResponse.getBody());
			responseStatus = jsonObj.getString("success");
			Long responseId = jsonObj.getLong("responseId");
			approvEtt.setWhatsAppStatus(responseStatus);
			approvEtt.setWhatsAppStatusId(String.valueOf(responseId));
			approvEtt.setWhatsAppQueue("Completed");
			purchaseDAO.updateApprovalDet(approvEtt);
			logger.info("Sending Whats App and Mail Ends");
			long endTime = System.currentTimeMillis();
			float sec = (endTime - startTime) / 1000F;
			logger.info("ConnectCore Ends in seconds :: {} ", sec);
		} catch (RestClientException | JSONException e) {
			logger.error("Error While Sending Mail/WhatsApp - >{}", e.getMessage());
			e.printStackTrace();
		}
	}

}
