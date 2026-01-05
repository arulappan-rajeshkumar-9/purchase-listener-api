package com.shi.purchase.bancs.util;

import java.util.Arrays;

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
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;
import com.shi.purchase.oauth2.entity.OauthResponse;

@Component
public class WhatsappUtil {
	private static final Logger logger = LoggerFactory.getLogger(WhatsappUtil.class);
	@Value("${shi.purchase.whatsapp.url}")
	private String whatsAppUrl;

	@Value("${shi.purchase.oauth.url}")
	private String whatsAppOauthUrl;

	@Value("${basic.auth.whatsapp.username}")
	private String whatsAppOauthUser;

	@Value("${basic.auth.whatsapp.password}")
	private String whatsAppOauthPwd;
	@Autowired
	GenerateProposalRepo propsalhistory;
	@Value("${shi.purchase.env}")
	private String currentEnv;

	public void sendMsg(String LeadId, String policyNumber) {
		RestTemplate restTemplate = new RestTemplate();
		GenerateProposalEntity proposalHistory = propsalhistory.getProsalObject(LeadId);
		HttpHeaders whatsAppHeader = new HttpHeaders();
		whatsAppHeader.setAccept(Arrays.asList(MediaType.ALL));
		whatsAppHeader.set("Content-Type", "application/json");
		whatsAppHeader.set("Authorization", "Bearer " + getToken());
		JSONObject whatsAppJson = new JSONObject();
		whatsAppJson.put("policynumber", policyNumber);
		whatsAppJson.put("reqSource", "Web");
		JSONObject jsonObj = new JSONObject(proposalHistory.getClientRequest());
		JSONObject objETT = jsonObj.getJSONObject("objPolicyEntryETT");
		String mobileNo = objETT.getString("mobileNo");
		String mailId = objETT.getString("mailId");
		if (currentEnv.equalsIgnoreCase("uat")) {
			whatsAppJson.put("mobile", "9094923250");
			whatsAppJson.put("email", "nebash.pradhan@starhealth.in");
		} else {
			whatsAppJson.put("email", mailId);
			whatsAppJson.put("mobile", mobileNo);
		}
		logger.info("Whatsapp/Mail Json Request - > {}", whatsAppJson);
		HttpEntity<String> whatsAppEntity = new HttpEntity<>(whatsAppJson.toString(), whatsAppHeader);
		ResponseEntity<String> whatsAppResponse = restTemplate.postForEntity(whatsAppUrl, whatsAppEntity, String.class);
		logger.info("Whatsapp/Mail Response - >{}", whatsAppResponse.getBody());
	}

	public String getToken() {
		String token = "";
		logger.info("Get Token Access for Whats App Starts !");
		try {
			RestTemplate restTemplate = new RestTemplate();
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

}
