package com.shi.purchase.bancs.ploicypaymentdetails;

import java.util.Base64;
import java.util.HashMap;

import org.apache.commons.lang.StringUtils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import com.shi.purchase.bancs.retry.BancsRetryUtil;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.bancs.util.ResponseObj;
import com.shi.purchase.constant.BancsConstant;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class StarPaymentService {

	@Value("${shi.pg.spay.channelid}")
	private String channelidPg;
	@Value("${shi.pg.spay.sourcesystem}")
	private String sourcesystemPg;
	@Value("${shi.pg.spay.url.base}")
	private String baseurl;
	@Value("${shi.pg.spay.ep.status.inquiry}")
	private String statusEP;
	@Value("${shi.pg.spay.ep.oauth.token}")
	private String oauthEP;
	@Value("${shi.pg.spay.ep.oauth.username}")
	private String basicUName;
	@Value("${shi.pg.spay.ep.oauth.password}")
	private String basicPWord;
	@Value("${shi.pg.spay.ep.client.username}")
	private String clienUName;
	@Value("${shi.pg.spay.ep.client.password}")
	private String clientPWord;

	@Autowired
	ProposalUtil proposalUtil;
     
	@Autowired
	BancsRetryUtil bancsRetryUtil;
	
	private String oAuthToken = null;
	
	private int retryCounter = 0;
	
	public ResponseObj getServiceCall(String orderId) throws Exception {
		
		log.info("order id****" + orderId);
		
		String url = baseurl.concat(statusEP).concat("?orderId=" + orderId + "&channelId=" + channelidPg + "&sourceSystem=" + sourcesystemPg);
		
		ResponseObj responseObj = new ResponseObj();
		
		try {
			
			if( StringUtils.isBlank( oAuthToken ) ) {
				
				oAuthToken = getNewAuthToken();
			}
			
			log.info("StarPaymentService.getServiceCall(), oAuthToken = " + oAuthToken);

			HttpHeaders headers = new HttpHeaders();
			headers.set(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE);
			headers.set(HttpHeaders.AUTHORIZATION, "Bearer "+oAuthToken);
			HttpEntity<?> entity = new HttpEntity<>(headers);
			RestTemplate resttemplate = new RestTemplate(setconnectionTimeOut("COLLECTIMEOUT"));
			ResponseEntity<String> responseDto = resttemplate.exchange(url, HttpMethod.GET, entity, String.class);

			log.info("StarPaymentService Order({}) Status response: {}", orderId, responseDto.getBody().toString());
			log.info("StarPaymentService api response status code****" + responseDto.getStatusCode());
			responseObj.setRequest(url);
			
			if (responseDto.getStatusCode().is2xxSuccessful()) {
				responseObj.setIsSuccess(true);
				responseObj.setCoreResponse(responseDto.getBody());
				log.info("StarPaymentService api succcess response" + responseDto.getBody());
			} else {
				log.info("StarPaymentService api failure response" + responseDto.getBody());
				responseObj.setIsSuccess(false);
				responseObj.setCoreResponse(responseDto.getBody());
			}
		} catch (Exception e) {
			
			e.printStackTrace();
			String errorMsg = e.getMessage();
			
			if( errorMsg.contains( "401" ) && errorMsg.contains( "error" ) && errorMsg.contains( "invalid_token" ) && retryCounter < 3) {
				
				log.error("StarPaymentService.getServiceCall(), errorMsg = " + errorMsg);
				retryCounter++;
				Thread.sleep(1000);
				oAuthToken = getNewAuthToken();
				
				return getServiceCall( orderId );
			} else {
				
				responseObj.setIsSuccess(false);
				responseObj.setCoreResponse(errorMsg);
			}
		}
		finally
		{
			retryCounter = 0;
		}
		
		log.info("StarPaymentService.getServiceCall(), responseObj :{} ", responseObj);
		
		return responseObj;
	}

	private String getNewAuthToken() {
		JSONObject jsonRes = null;
		try {
			RestTemplate restTemplate = new RestTemplate(setconnectionTimeOut("COLLECTIMEOUT"));
			// String url = "https://uat-shapi.starhealth.in/starpay/oauth/token";
			String url = baseurl.concat(oauthEP);
			HttpHeaders headers = new HttpHeaders();
			headers.set(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE);
			headers.set(HttpHeaders.CONTENT_TYPE, "application/x-www-form-urlencoded");
			// String authStr = basicUName1.concat(":").concat(basicPWord1);
			// headers.set(HttpHeaders.AUTHORIZATION, "Basic
			// cHVyY2hhc2V1c2VyOiRUYXIkM2NyM1Qx");
			String authStr = basicUName.concat(":").concat(basicPWord);
			headers.set(HttpHeaders.AUTHORIZATION, "Basic " + getBase64Encoded(authStr));
			MultiValueMap<String, String> body = new LinkedMultiValueMap<String, String>();
			body.set("username", clienUName);
			body.set("password", clientPWord);
			body.set("grant_type", "password");

			HttpEntity<?> httpEntity = new HttpEntity<Object>(body, headers);
			ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, httpEntity, String.class);
			jsonRes = new JSONObject(response.getBody());
		} catch (Exception e) {
			e.printStackTrace();
		}
		return jsonRes.getString("access_token");
	}

	public static String getBase64Encoded(String encodeme) {
		return Base64.getEncoder().encodeToString(encodeme.getBytes());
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

}