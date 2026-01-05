package com.shi.purchase.bancs.emiCancel;

import java.util.Base64;
import java.util.Objects;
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
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.emiCancel.dto.StarPayRes;
import com.shi.purchase.bancs.entity.CancelEmiEntity;
import com.shi.purchase.controller.AppConstants;

@Service
public class CancelEmiStarpayService {

	private static final Logger log = LoggerFactory.getLogger(CancelEmiStarpayService.class);

	@Value("${shi.pg.spay.channelid}")
	private String channelidPg;
	@Value("${shi.pg.spay.channelid15}")
	private String channelidPg15;
	@Value("${shi.pg.spay.sourcesystem}")
	private String sourcesystemPg;
	@Value("${shi.pg.spay.sourcesystem15}")
	private String sourcesystemPg15;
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
	ObjectMapper obj;

	@Autowired
	CancelEmiUtils emiUtils;

	public CancelEmiEntity fetchTransDetails(CancelEmiEntity ett) {
		String orderId = Objects.toString(ett.getOrderId(), "");
		log.info("Cancel Emi policy starpay order status starts for order id " + orderId);
		String polSysId = Objects.toString(ett.getPolicySysId(), "");
		String url = "";
		if (!polSysId.isEmpty() && polSysId.equalsIgnoreCase("CH05")) {
			url = baseurl.concat(statusEP)
					.concat("?orderId=" + orderId + "&channelId=" + channelidPg + "&sourceSystem=" + sourcesystemPg);
		} else {
			url = baseurl.concat(statusEP).concat(
					"?orderId=" + orderId + "&channelId=" + channelidPg15 + "&sourceSystem=" + sourcesystemPg15);
		}
		try {
			HttpHeaders headers = new HttpHeaders();
			headers.set(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE);
			headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + getNewAuthToken());
			HttpEntity<?> entity = new HttpEntity<>(headers);
			RestTemplate resttemplate = new RestTemplate(emiUtils.customClientHttpRequestFactory());
			ett.setStarpayReqDate(emiUtils.getDateTime());
			ResponseEntity<String> responseDto = resttemplate.exchange(url, HttpMethod.GET, entity, String.class);
			ett.setStarpayResDate(emiUtils.getDateTime());
			log.info("SPay Service Order({}) Status response: {}", orderId, responseDto.getBody().toString());

			if (responseDto.getStatusCode().is2xxSuccessful()) {
				StarPayRes res = obj.readValue(responseDto.getBody().toString(), StarPayRes.class);
				ett.setStarpayRes(responseDto.getBody().toString());
				ett.setCardType(Objects.toString(res.getPgType(), ""));
				ett.setOriginalTransId(Objects.toString(res.getPaymentId(), ""));
				ett.setErrorDesc(AppConstants.ORDER_STATUS_SUCCESS);
			} else {
				ett.setStarpayRes(responseDto.getBody().toString());
				ett.setErrorDesc(AppConstants.ORDER_STATUS_FAILURE);
			}
		} catch (Exception e) {
			log.info("Exception in Starpay Order status :: {} :: {}", e.getMessage(), e.getStackTrace());
			ett.setErrorDesc(AppConstants.ORDER_STATUS_FAILURE);
		}
		return ett;
	}

	private String getNewAuthToken() {
		JSONObject jsonRes = null;
		try {
			RestTemplate restTemplate = new RestTemplate();
			String url = baseurl.concat(oauthEP);
			HttpHeaders headers = new HttpHeaders();
			headers.set(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE);
			headers.set(HttpHeaders.CONTENT_TYPE, "application/x-www-form-urlencoded");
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

}
