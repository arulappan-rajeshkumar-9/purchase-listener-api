package com.shi.purchase.bancs.util;
import java.util.HashMap;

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

import com.shi.purchase.constant.BancsConstant;
import com.shi.purchase.constant.BancsMiddleWareConstant;

@Component
public class HttpConnection {
	private static final Logger logger = LoggerFactory.getLogger(HttpConnection.class);
	@Autowired
	BancsMiddleWareConstant props;
	@Autowired
	ProposalUtil proposalUtil;
	
	@Value("${bancs.client.id}")
    private String clientId;

    @Value("${bancs.api.key}")
    private String apiKey;
    
    @Value("${spring.profiles.active:}")
   	private String activeProfiles;

	public ResponseObj getResponsefrmApi(String url, String request, Boolean isTokeRequired, String connectionTimeout) {
		ResponseObj responseObj = new ResponseObj();
		try {
			responseObj.setIsoccureEexcptionCathBlock(false);
			RestTemplate restTemplate = new RestTemplate(setconnectionTimeOut(connectionTimeout));
			HttpEntity<String> httpEntity = new HttpEntity<>(request, getHeader(isTokeRequired));
			ResponseEntity<String> responseDto = restTemplate.postForEntity(url, httpEntity, String.class);
			logger.info("api sataus code****" + responseDto.getStatusCode().toString());
			logger.info("****" + request);
			responseObj.setHttpStatusCode(responseDto.getStatusCode().toString());
			if (responseDto.getStatusCode().is2xxSuccessful()) {
				responseObj.setIsSuccess(true);
				responseObj.setCoreResponse(responseDto.getBody());

				logger.info("api respose" + responseDto.getBody());
			} else {
				logger.info("api failure  response" + responseDto.getBody());
				responseObj.setIsSuccess(false);
				responseObj.setCoreResponse(responseDto.getBody());

			}
		} catch (Exception e) {
			responseObj.setIsSuccess(false);
			responseObj.setCoreResponse(e.getMessage());
			responseObj.setErroCodeDesc(e.getMessage());
			responseObj.setIsoccureEexcptionCathBlock(true);
			e.printStackTrace();
		}
		return responseObj;
	}

	public ResponseObj getGetMethodApiCall(String url, Boolean isTokenRequired, String connectionTimeoutCode) {
		RestTemplate restTemplate = new RestTemplate();
		HttpEntity<String> entity = new HttpEntity<>(getHeader(isTokenRequired));
		ResponseEntity<String> responseDto = null;
		ResponseObj responseObj = new ResponseObj();
		try {

			responseDto = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
			logger.info("api response status code****" + responseDto.getStatusCode());
			if (responseDto.getStatusCode().is2xxSuccessful()) {

				responseObj.setIsSuccess(true);
				responseObj.setCoreResponse(responseDto.getBody());
				logger.info("api succcess response" + responseDto.getBody());
			} else {
				logger.info("api failure response" + responseDto.getBody());
				responseObj.setIsSuccess(false);
				responseObj.setCoreResponse(responseDto.getBody());

			}

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		// JSONObject response = new JSONObject(responseDto.getBody());
		//
		return responseObj;
	}

	private HttpHeaders getHeader(Boolean token) {
		
		
		
		HttpHeaders header = new HttpHeaders();
		header.add(HttpHeaders.CONTENT_TYPE, "application/json");
		if (StringUtils.isNotBlank(activeProfiles) && StringUtils.isNotBlank(clientId) && StringUtils.isNotBlank(apiKey) && !"PROD".equalsIgnoreCase(activeProfiles)) {
			
			logger.info("HttpConnection.getHeader(), activeProfile :{} - clientId :{} - apiKey :{} ",activeProfiles.trim(),clientId.trim(),apiKey.trim());
			header.add("client_Id", clientId.trim());
			header.add("x_api_key", apiKey.trim());
		}
		if (token) {
			logger.info("token ****");
			header.add(HttpHeaders.AUTHORIZATION, "Bearer ".concat(getAuthToken()));
		}
		logger.info(header.toString());
		return header;
	}

	private String getAuthToken() {
//		RestTemplate restTemplate = new RestTemplate();
//		String url = props.getOauthurl();
//		HttpHeaders headers = new HttpHeaders();
//		headers.set(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE);
//		headers.set(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
//		// String authStr = basicUName1.concat(":").concat(basicPWord1);
//		headers.set(HttpHeaders.AUTHORIZATION, props.getAuthkey());
//		HttpEntity<?> entity = new HttpEntity<>(headers);
//		/*
//		 * String urlTemplate =
//		 * UriComponentsBuilder.fromHttpUrl(url).queryParam("username", "website_uat")
//		 * .queryParam("password", "$t@r$3cre3T@2023").queryParam("grant_type",
//		 * "password").encode().toUriString();
//		 */
//		Map<String, String> params = new HashMap<>();
//		params.put("username", props.getUser_name());
//		params.put("password", props.getPassword());
//		params.put("grant_type", props.getPassword_type());
//		HttpEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class, params);
//		JSONObject jsonRes = new JSONObject(response.getBody());

		return "";
	}

	public ResponseEntity<String> getResponse(String request, String url, HttpHeaders header,
			String connectionTimeout) {
		ResponseEntity<String> responseDto = null;

		RestTemplate restTemplate = new RestTemplate(setconnectionTimeOut(connectionTimeout));
		HttpEntity<String> httpEntity = new HttpEntity<>(request, header);
		responseDto = restTemplate.postForEntity(url, httpEntity, String.class);

		return responseDto;
	}

	public HttpComponentsClientHttpRequestFactory setconnectionTimeOut(String connectionTimeoutCode) {
		HttpComponentsClientHttpRequestFactory httpRequestFactory = null;
		try {
			logger.info("connection time out message is ****"+connectionTimeoutCode);
			
			String connectiontimeoutJson = proposalUtil.getCommonMessage(connectionTimeoutCode, BancsConstant.COMMON);
			logger.info("connection timneout ******"+connectiontimeoutJson);
			HashMap<String, String> connectionMap = proposalUtil.jsonTohasMap(connectiontimeoutJson);
			httpRequestFactory = new HttpComponentsClientHttpRequestFactory();                  
			httpRequestFactory.setConnectionRequestTimeout(Integer.parseInt(connectionMap.get("RequestTimeout")));
			httpRequestFactory.setConnectTimeout(Integer.parseInt(connectionMap.get("connectiontimeout")));
			httpRequestFactory.setReadTimeout(Integer.parseInt(connectionMap.get("ReadTimeOut")));

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return httpRequestFactory;

	}

}
