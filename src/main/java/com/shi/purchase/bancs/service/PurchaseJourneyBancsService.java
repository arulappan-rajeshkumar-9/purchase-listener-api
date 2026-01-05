package com.shi.purchase.bancs.service;

import java.util.List;
import org.apache.commons.lang.StringUtils;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.shi.purchase.bancs.entity.PaymentHisBancs;
import com.shi.purchase.bancs.repo.PaymentHisRepo;
import com.shi.purchase.bancs.req.dto.PaymentRequest;
import com.shi.purchase.bancs.res.dto.PaymentResponse;
import com.shi.purchase.controller.AppConstants;
import com.shi.purchase.model.entity.KafkaRetryMaster;
import com.shi.purchase.repo.KafkaRetryMasterRepo;

@Service
public class PurchaseJourneyBancsService {

	private static final Logger logger = LoggerFactory.getLogger(PurchaseJourneyBancsService.class);

	@Autowired
	private PaymentHisRepo payrepobancs;

	@Autowired
	KafkaRetryMasterRepo retryRepo;

	@Autowired
	RestTemplate restTemplate;

	@Value("${shi.purchase.bancs.base.url}")
	private String baseUrl;

	@Value("${shi.purchase.bancs.payment.usercode}")
	private String userCode;

	@Value("${shi.purchase.bancs.payment}")
	private String collectRecipt;

	@Value("${shi.purchase.bancs.getPolicy}")
	private String getPolicy;

	@Value("${bancs.client.id}")
	private String clientId;

	@Value("${bancs.api.key}")
	private String apiKey;

	@Value("${spring.profiles.active:}")
	private String activeProfiles;

//	public void receivePaymentMessage0(String paymentMessage) {
//		try {
//			String[] msg = paymentMessage.split(AppConstants.SEGGREGATION_VALUE);
//			String requestid = msg[1];
//			paymentMessage = msg[0];
//			String errorDesc = "";
//			String errorCode = "";
//			paymentMessage = paymentMessage.replaceAll(AppConstants.SEGGREGATION_VALUE + requestid, "");
//			JsonMapper mapResponse = new JsonMapper();
//			PaymentRequest request = mapResponse.readValue(paymentMessage, PaymentRequest.class);
//			request.setPaymentDate(request.getCreditedOn());
//			request.setRoleCode(roleCode);
//			request.setUserCode(userCode);
//			request.setSubCollectionMode(subCollection);
//			request.setBusinessChannel(businessChannel);
//			HttpHeaders headers = new HttpHeaders();
//			headers.setContentType(MediaType.APPLICATION_JSON);
//			if (StringUtils.isNotBlank(activeProfiles) && !"PROD".equalsIgnoreCase(activeProfiles)
//					&& StringUtils.isNotBlank(clientId) && StringUtils.isNotBlank(apiKey)) {
//
//				logger.info("ProcessReceipt.receivePaymentMessage(), activeProfile :{} - clientId :{} - apiKey :{} ",
//						activeProfiles.trim(), clientId.trim(), apiKey.trim());
//				headers.add("client_Id", clientId.trim());
//				headers.add("x_api_key", apiKey.trim());
//			}
//			JSONObject reqJson = new JSONObject(request);
//			HttpEntity<String> httpEntity = new HttpEntity<>(reqJson.toString(), headers);
//			logger.info(baseUrl + collectRecipt);
//			HttpEntity<PaymentResponse> response = restTemplate.postForEntity(baseUrl.concat(collectRecipt), httpEntity,
//					PaymentResponse.class);
//			String coreResponse = mapResponse.writeValueAsString(response.getBody());
//			logger.info("Response :: {}", coreResponse);
//			List<KafkaRetryMaster> coreErrDescList = new ArrayList<>();
//			PaymentHisBancs entity = payrepobancs.getReferenceById(Long.parseLong(requestid));
//			entity.setCoreResPayload(coreResponse);
//			entity.setCoreReqPayload(mapResponse.writeValueAsString(request));
//			entity.setReceiptNo(response.getBody().getReceiptNumber());
//			entity.setErrDescription(response.getBody().getErrorDescription());
//			errorCode = response.getBody().getErrorCode();
//			errorDesc = response.getBody().getErrorDescription();
//			java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());
//			entity.setCoreResDate(sqlDate);
//			if (errorDesc.equalsIgnoreCase(AppConstants.SUCCESS) && errorCode.equalsIgnoreCase("0")) {
//				entity.setReceiptNo(response.getBody().getReceiptNumber());
//				if (null != entity.getKafkaRetry() && entity.getKafkaRetry().equals("Y")) {
//					entity.setKafkaRetryStatus(AppConstants.COMPLETED);
//				} else {
//					entity.setKafkaRetryStatus("N");
//				}
//			} else {
//				coreErrDescList = retryRepo.findAllByerrDescLike(errorDesc);
//			}
//			if (null != coreErrDescList && !coreErrDescList.isEmpty()) {
//				entity.setKafkaRetry("Y");
//				entity.setKafkaRetryStatus("Pending");
//			}
//			payrepobancs.save(entity);
//		} catch (Exception e) {
//			e.printStackTrace();
//			logger.error("Error While Sending Bancs Response to Vendor :: {} :: {}", e.getMessage(), e.getStackTrace());
//
//		}
//
//	}
	
	public void receivePaymentMessage(String rawMessage) {
	    try {
	        String[] parts = rawMessage.split(AppConstants.SEGGREGATION_VALUE);
	        if (parts.length < 2) {
	            logger.error("Invalid payment message format: {}", rawMessage);
	            return;
	        }

	        String payload = parts[0];
	        String requestId = parts[1];

	        payload = payload.replace(AppConstants.SEGGREGATION_VALUE + requestId, "");

	        JsonMapper mapper = new JsonMapper();
	        PaymentRequest request = mapper.readValue(payload, PaymentRequest.class);
	        enrichRequest(request);

	        HttpHeaders headers = buildHeaders();

	        JSONObject reqJson = new JSONObject(request);
	        HttpEntity<String> httpEntity = new HttpEntity<>(reqJson.toString(), headers);

	        logger.info("Calling external API: {}{}", baseUrl, collectRecipt);
	        ResponseEntity<PaymentResponse> responseEntity =
	                restTemplate.postForEntity(baseUrl.concat(collectRecipt), httpEntity, PaymentResponse.class);

	        PaymentResponse response = responseEntity.getBody();
	        if (response == null) {
	            logger.error("Received null response from external API for requestId {}", requestId);
	            return;
	        }

	        String coreResponse = mapper.writeValueAsString(response);
	        logger.info("Core Response: {}", coreResponse);

	        PaymentHisBancs entity = payrepobancs.getReferenceById(Long.parseLong(requestId));
	        updateEntity(entity, request, response, coreResponse);

	        payrepobancs.save(entity);

	    } catch (Exception e) {
	        logger.error("Error while processing payment message: {}", rawMessage, e);
	    }
	}

	private void enrichRequest(PaymentRequest request) {
	    request.setPaymentDate(request.getCreditedOn());
	    request.setRoleCode(request.getRoleCode());
	    request.setUserCode(userCode);
	    request.setSubCollectionMode(request.getSubCollectionMode());
	    request.setBusinessChannel(request.getBusinessChannel());
	}

	private HttpHeaders buildHeaders() {
	    HttpHeaders headers = new HttpHeaders();
	    headers.setContentType(MediaType.APPLICATION_JSON);

	    if (StringUtils.isNotBlank(activeProfiles) && !"PROD".equalsIgnoreCase(activeProfiles)
	            && StringUtils.isNotBlank(clientId) && StringUtils.isNotBlank(apiKey)) {
	        logger.info("ActiveProfile: {} | clientId: {} | apiKey: {}", activeProfiles.trim(), clientId.trim(), apiKey.trim());
	        headers.add("client_Id", clientId.trim());
	        headers.add("x_api_key", apiKey.trim());
	    }
	    return headers;
	}

	private void updateEntity(PaymentHisBancs entity, PaymentRequest request,
	                          PaymentResponse response, String coreResponse) throws JsonProcessingException {

	    JsonMapper mapper = new JsonMapper();
	    entity.setCoreResPayload(coreResponse);
	    entity.setCoreReqPayload(mapper.writeValueAsString(request));
	    entity.setReceiptNo(response.getReceiptNumber());
	    entity.setErrDescription(response.getErrorDescription());
	    entity.setCoreResDate(new java.sql.Date(System.currentTimeMillis()));

	    String errorCode = response.getErrorCode();
	    String errorDesc = response.getErrorDescription();

	    if (AppConstants.SUCCESS.equalsIgnoreCase(errorDesc) && "0".equalsIgnoreCase(errorCode)) {
	        entity.setReceiptNo(response.getReceiptNumber());
	        entity.setKafkaRetryStatus("Y".equals(entity.getKafkaRetry()) ? AppConstants.COMPLETED : "N");
	    } else {
	        List<KafkaRetryMaster> retryList = retryRepo.findAllByerrDescLike(errorDesc);
	        if (retryList != null && !retryList.isEmpty()) {
	            entity.setKafkaRetry("Y");
	            entity.setKafkaRetryStatus("Pending");
	        }
	    }
	}


}
