package com.shi.purchase.staremi;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.entity.EmiPaymentStatusToCRM;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.entity.StarEmiBancsEntity;
import com.shi.purchase.bancs.entity.UICallBackEntity;
import com.shi.purchase.bancs.installment.service.BancsEmiUtils;
import com.shi.purchase.bancs.repo.EmiPaymentStatusToCRMRepo;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;
import com.shi.purchase.bancs.repo.StarInstallmentBancsRepo;
import com.shi.purchase.bancs.repo.UICallbackRepo;
import com.shi.purchase.bancs.util.PIIEncryption;
import com.shi.purchase.controller.AppConstants;
import com.shi.purchase.renewal.pojo.ZohoRenewalAddOnEtt;
import com.shi.purchase.renewal.pojo.ZohoRenewalDataAddOn;
import com.shi.purchase.renewal.pojo.ZohoRenewalDataAddOnOPI;
import com.shi.purchase.renewal.pojo.ZohoRenewalEttOPI;
import com.shi.purchase.repo.ApprovalRepo;
import com.shi.purchase.repo.PayURLRepo;
import com.shi.purchase.repo.PaymentReciptRepo;
import com.shi.purchase.repo.ProposalRepo;
import com.shi.purchase.repo.RenewalRepo;
import com.shi.purchase.staremipojo.ZohoEMIDataEtt;
import com.shi.purchase.staremipojo.ZohoEMIFailure;
import com.shi.purchase.staremipojo.ZohoPojo;

@Component
public class ZohoService {
	private static final Logger logger = LoggerFactory.getLogger(ZohoService.class);

	private static Instant tokenTiming;
	
	private static String tokenStr;

	@Autowired
	EmiPaymentStatusToCRMRepo emiPayRepo;

	@Autowired
	BancsEmiUtils emiUtils;

	@Autowired
	StarInstallmentBancsRepo bancsEmiRepo;

	@Autowired
	ApprovalRepo approvalRepo;

	@Autowired
	RenewalRepo renewalRepo;
	
	@Autowired
	UICallbackRepo uiCallBackRepo;
	
	@Autowired
	GenerateProposalRepo generateProposalRepo; 

	@Value("${shi.zoho.refresh}")
	private String refreshToken;

	@Value("${shi.zoho.clientId}")
	private String clientId;

	@Value("${shi.zoho.clientSecret}")
	private String clientSecret;

	@Value("${shi.zoho.url.oauth.token}")
	private String oAuthurl;

	@Value("${shi.zoho.url.callback}")
	private String zohoUrlBase;

	@Value("${shi.zoho.url.callbackRenewal}")
	private String zohoUrlBaseRenewal;

	@Autowired
	PayURLRepo paymentHisRepo;

	@Autowired
	PaymentReciptRepo paymentRepo;

	@Autowired
	ProposalRepo proposalRepo;

	@Autowired
	StaremiFailureRepo staremiFailureRepo;
	
	@Autowired
	private StringRedisTemplate redisTemplate;
	
	@Autowired
	private PIIEncryption piiEncryption;
	
	@Autowired
	ObjectMapper obj;
	
	@Autowired
	RestTemplate restemplate;
	
	private HttpHeaders getHeader() {
		int timeEx = 3600;
		HttpHeaders headers = new HttpHeaders();
		headers.set(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
 
		String tokenStr = redisTemplate.opsForValue().get("zoho_token");
		String tokenTimeStr = redisTemplate.opsForValue().get("zoho_token_time");
 
		logger.info("tokenStr,tokenTimeStr :: {} :: {}", tokenStr, tokenTimeStr);
 
		Instant tokenTime = tokenTimeStr != null ? Instant.parse(tokenTimeStr) : null;
 
		if (tokenStr == null || tokenTime == null || Instant.now().minusSeconds(timeEx).isAfter(tokenTime)) {
			tokenStr = getToken();
		}
 
		headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + tokenStr);
		logger.info("Zoho token: {}", tokenStr);
		return headers;
	}
 
	private String getToken() {
		logger.info("Zoho Token generate Start!");
		String url = oAuthurl + refreshToken + "&client_id=" + clientId + "&client_secret=" + clientSecret
				+ "&grant_type=refresh_token";
		JSONObject resp = new JSONObject();
 
		try {
			HttpHeaders headers = new HttpHeaders();
			headers.set(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE);
			HttpEntity<?> entity = new HttpEntity<>(headers);
			RestTemplate restTemplate = new RestTemplate();
			HttpEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
			resp = new JSONObject(response.getBody());
 
			String token = resp.get("access_token").toString();
			redisTemplate.opsForValue().set("zoho_token", token);
			redisTemplate.opsForValue().set("zoho_token_time", Instant.now().toString());
 
			logger.info("Zoho Token stored in Redis");
			return token;
		} catch (Exception e) {
			logger.error("Zoho Token generate Error -->{}", e.getMessage());
			return null;
		}
	}

	public void zohoApiBancs(ZohoPojo request, StarEmiBancsEntity requestEtt, String method) {
		logger.info("Zoho EMI Callback api Request!");
		try {
			ObjectMapper mapper = new ObjectMapper();
			requestEtt.setZohoReceiptRequest(mapper.writeValueAsString(request));
			requestEtt.setZohoReceiptReqDate(emiUtils.getDateTime());
			HttpHeaders headers = getHeader();
			HttpEntity<?> entity = new HttpEntity<>(request, headers);
			RestTemplate restemplate = new RestTemplate(customClientHttpRequestFactory());
			HttpEntity<String> response;
			if (method.equalsIgnoreCase("PUT")) {
				response = restemplate.exchange(zohoUrlBase, HttpMethod.PUT, entity, String.class);
			} else {
				response = restemplate.exchange(zohoUrlBase, HttpMethod.POST, entity, String.class);
			}
			logger.info("Response of status sent API ==> {}", response);
			if (response.hasBody()) {
				requestEtt.setZohoReceiptResponse(response.getBody());
			} else {
				requestEtt.setZohoReceiptResponse(response.toString());
			}
			requestEtt.setZohoReceiptResDate(emiUtils.getDateTime());
			requestEtt.setZohoReceiptStatus("Success");
			logger.info("Zoho EMI Callback api response Done!");
		} catch (Exception e) {
			logger.error("Zoho EMI CallBack api Error -->{} : {}", e.getMessage(),e.getStackTrace());
			requestEtt.setZohoReceiptStatus("Failure");
		} finally {
			bancsEmiRepo.save(requestEtt);
		}

	}

	public void zohoPaymentHisBancs(ZohoEMIDataEtt request, StarEmiBancsEntity requestEtt, String method) {
		logger.info("Zoho Auto debit Request Initiated!");
		try {
			ObjectMapper mapper = new ObjectMapper();
			requestEtt.setZohoPayRequest(mapper.writeValueAsString(request));
			requestEtt.setZohoPayReqDate(emiUtils.getDateTime());
			HttpHeaders headers = getHeader();
			HttpEntity<ZohoEMIDataEtt> entity = new HttpEntity<>(request, headers);
			RestTemplate restemplate = new RestTemplate(customClientHttpRequestFactory());
			HttpEntity<String> response;
			if (method.equalsIgnoreCase("PUT")) {
				response = restemplate.exchange(zohoUrlBaseRenewal, HttpMethod.PUT, entity, String.class);
			} else {
				response = restemplate.exchange(zohoUrlBaseRenewal, HttpMethod.POST, entity, String.class);
			}
			logger.info("Response of status sent API ==> {}", response);
			if (response.hasBody()) {
				requestEtt.setZohoPayResponse(response.getBody());
			} else {
				requestEtt.setZohoPayResponse(response.toString());
			}
			requestEtt.setZohoPayResDate(emiUtils.getDateTime());
			requestEtt.setZohoPayStatus("Success");
			logger.info("Zoho Autop debit Response Done!");
		} catch (Exception e) {
			logger.error("Zoho Autop debit Error -->{}", e.getMessage());
			requestEtt.setZohoPayStatus("Failure");
		} finally {
			bancsEmiRepo.save(requestEtt);
		}
	}

	public void installmentStatusCallback(ZohoPojo request, Long payid, String method) {
		logger.info("Zoho Installment Info Passing Initiated!");
		EmiPaymentStatusToCRM payEtt = emiPayRepo.getReferenceById(payid);
		try {
			ObjectMapper mapper = new ObjectMapper();
			payEtt.setRequestPayload(mapper.writeValueAsString(request));
			payEtt.setRequestDate(emiUtils.getDateTime());
			HttpHeaders headers = getHeader();
			HttpEntity<?> entity = new HttpEntity<>(request, headers);
			RestTemplate restemplate = new RestTemplate(customClientHttpRequestFactory());
			HttpEntity<String> response;
			if (method.equalsIgnoreCase("PUT")) {
				response = restemplate.exchange(zohoUrlBase, HttpMethod.PUT, entity, String.class);
			} else {
				response = restemplate.exchange(zohoUrlBase, HttpMethod.POST, entity, String.class);
			}
			logger.info("callback response ==> {}", response);
			if (response.hasBody()) {
				payEtt.setResponsePayload(response.getBody());
				payEtt.setResponsePayload(response.getBody());
				JSONObject jsonObject = new JSONObject(response.getBody());
				JSONArray dataArray = jsonObject.getJSONArray("data");
				JSONObject details = dataArray.getJSONObject(0).getJSONObject("details");
				String id = details.getString("id");
				payEtt.setZohoId(id);
			} else {
				payEtt.setResponsePayload(response.toString());
			}
			payEtt.setResponseDate(emiUtils.getDateTime());
			payEtt.setStatus("Success");
			payEtt.setError_desc("Success");
			logger.info("Zoho Installment Info Passing response Done!");
		} catch (Exception e) {
			logger.error("Zoho Installment Info Passing Error -->{}", e.getMessage());
			payEtt.setStatus("Failed");
			payEtt.setError_desc(e.getMessage().toString());
		} finally {
			emiPayRepo.saveAndFlush(payEtt);
		}

	}

	public void autoDebitInfoCallback(ZohoEMIDataEtt request, Long payid, String method) {
		logger.info("Zoho Auto debit Payment Info Passing Initiated!");
		EmiPaymentStatusToCRM payEtt = emiPayRepo.getReferenceById(payid);
		try {
			ObjectMapper mapper = new ObjectMapper();
			payEtt.setRequestPayload(piiEncryption.getZohoCallbackEncryptRequest(mapper.writeValueAsString(request)).toString());
			payEtt.setRequestDate(emiUtils.getDateTime());
			HttpHeaders headers = getHeader();
			HttpEntity<ZohoEMIDataEtt> entity = new HttpEntity<>(request, headers);
			RestTemplate restemplate = new RestTemplate(customClientHttpRequestFactory());
			HttpEntity<String> response;
			if (method.equalsIgnoreCase("PUT")) {
				response = restemplate.exchange(zohoUrlBaseRenewal, HttpMethod.PUT, entity, String.class);
			} else {
				response = restemplate.exchange(zohoUrlBaseRenewal, HttpMethod.POST, entity, String.class);
			}
			logger.info("callback response ==> {}", response);
			if (response.hasBody()) {
				payEtt.setResponsePayload(response.getBody());
				JSONObject jsonObject = new JSONObject(response.getBody());
				JSONArray dataArray = jsonObject.getJSONArray("data");
				JSONObject details = dataArray.getJSONObject(0).getJSONObject("details");
				String id = details.getString("id");
				payEtt.setZohoId(id);
			} else {
				payEtt.setResponsePayload(response.toString());
			}
			payEtt.setResponseDate(emiUtils.getDateTime());
			payEtt.setStatus("Success");
			payEtt.setError_desc("Success");
			logger.info("Zoho Auto debit Payment Info Passing Done!");
		} catch (Exception e) {
			logger.error("Zoho Autop debit Payment Error -->{}", e.getMessage());
			payEtt.setStatus("Failed");
			payEtt.setError_desc(e.getMessage().toString());
		} finally {
			emiPayRepo.saveAndFlush(payEtt);
		}
	}

	public void zohoPaymentMandate(ZohoEMIFailure request, String id) {
		logger.info("Zoho Mandate failure Request processing :: {}",id);
		StaremiFailure requestEtt = staremiFailureRepo.getReferenceById(Long.valueOf(id));
		try {
			requestEtt.setZohoPayReq(obj.writeValueAsString(request));
			HttpHeaders headers = getHeader();
			HttpEntity<ZohoEMIFailure> entity = new HttpEntity<>(request, headers);
			HttpEntity<String> response = restemplate.exchange(zohoUrlBaseRenewal, HttpMethod.POST, entity,
					String.class);
			if (response.hasBody()) {
				requestEtt.setZohoPayRes(response.getBody());
			} else {
				requestEtt.setZohoPayRes(response.toString());
			}
			requestEtt.setStatus("Completed");
			logger.info("Zoho Mandate failure Response Done :: {}",id);
		} catch (Exception e) {
			logger.error("Zoho Mandate failure error :: {} :: {} :: {}",id,e.getMessage(),e.getStackTrace());
		}finally {
			try {
				requestEtt.setRequestPayload(piiEncryption.getEmiBancsEncryptRequest(requestEtt.getRequestPayload()).toString());
				requestEtt.setZohoPayReq(piiEncryption.getZohoCallbackEncryptRequest(obj.writeValueAsString(request)).toString());
			} catch (Exception e) {
				logger.error("Zoho Mandate failure Encryption error :: {} :: {} :: {}",id,e.getMessage(),e.getStackTrace());
			}
			staremiFailureRepo.save(requestEtt);
		}
	}

	private ClientHttpRequestFactory customClientHttpRequestFactory() {
		HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory();
		factory.setConnectTimeout(AppConstants.ZOHO_CONNECT_TIMEOUT);
		factory.setReadTimeout(AppConstants.ZOHO_READ_TIMEOUT);
		return factory;

	}
	
	public void addOnZohoCallBack(GenerateProposalEntity proposal)
	{
		ZohoRenewalDataAddOn renewalAddOn = new ZohoRenewalDataAddOn();
		ZohoRenewalDataAddOnOPI renewalAddOnOPI = new ZohoRenewalDataAddOnOPI();
		UICallBackEntity data = new UICallBackEntity();
		HttpEntity<?> entity = null;
		JSONObject obj = new JSONObject(proposal.getClientRequest());
		JSONObject proposalReq = obj.getJSONObject("objPolicyEntryETT");
		JSONArray riskInfoArray = proposalReq.getJSONArray("riskInfo"); 
		JSONObject riskObj = riskInfoArray.getJSONObject(0);
		String zohoUrlQuery = obj.getString("zohoUrlQuery");
		data.setCreateDate(LocalDateTime.now());
		try {
			logger.info("Zoho Renewal Resquest Started !");
			if(StringUtils.isNotBlank(zohoUrlQuery)) {
				JSONObject urlObj = new JSONObject(zohoUrlQuery);
				if(urlObj.has("ptoken")&& !urlObj.isNull("ptoken")) {
					byte[] decodedBytes = Base64.getDecoder().decode(urlObj.getString("ptoken"));
					String decodedString = new String(decodedBytes);
					renewalAddOn.setId(decodedString);
					renewalAddOnOPI.setId(decodedString);
				}
				else {
					renewalAddOn.setId("");
					renewalAddOnOPI.setId("");
				}
				
				if (proposal.getProductCode().equals("AACCIND2")) {
					renewalAddOn.setAdd_on_Proposal_Number(proposal.getProposalNumber());
					renewalAddOn.setAdd_on_Policy_Number(proposal.getPolicyNumber());
					renewalAddOn.setIs_Add_On("Yes");
					renewalAddOn.setAdd_on_Product_Code(proposal.getProductCode());
					
					renewalAddOn.setAdd_on_Sum_Insured(
							riskObj.getString("table2CoverSI"));
					renewalAddOn.setAdd_on_Total_Premium(proposalReq.getString("totalPremium"));
					renewalAddOn.setNumber_of_Add_On("1");
					ArrayList<ZohoRenewalDataAddOn> zohoPojoDataAddOn = new ArrayList<>();
					zohoPojoDataAddOn.add(renewalAddOn);
					ZohoRenewalAddOnEtt zohoPojoAddOn = new ZohoRenewalAddOnEtt();
					zohoPojoAddOn.setData(zohoPojoDataAddOn);
					ObjectMapper mapper = new ObjectMapper();
					data.setLeadId(proposal.getLeadId());
					data.setReqest(mapper.writeValueAsString(zohoPojoAddOn));
					HttpHeaders headers = getHeader();
					headers.add("Content-Type", "application/json");
					entity = new HttpEntity<>(zohoPojoAddOn, headers);
				} else {
					renewalAddOnOPI.setAdd_on2_Proposal_Number(proposal.getProposalNumber());
					renewalAddOnOPI.setAdd_on2_Policy_Number(proposal.getPolicyNumber());
					renewalAddOnOPI.setIs_Add_On("Yes");
					renewalAddOnOPI.setAdd_on2_Product_Code(proposal.getProductCode());

					renewalAddOnOPI.setAdd_on2_Sum_Insured(
							riskObj.getString("sumInsured"));
					renewalAddOnOPI.setAdd_on2_Total_Premium(proposalReq.getString("totalPremium"));
					renewalAddOnOPI.setNumber_of_Add_On("2");
					ArrayList<ZohoRenewalDataAddOnOPI> zohoPojoDataAddOnOPI = new ArrayList<>();
					zohoPojoDataAddOnOPI.add(renewalAddOnOPI);
					ZohoRenewalEttOPI zohoPojoAddOnOPI = new ZohoRenewalEttOPI();
					zohoPojoAddOnOPI.setData(zohoPojoDataAddOnOPI);
					ObjectMapper mapper = new ObjectMapper();
					data.setLeadId(proposal.getLeadId());
					data.setReqest(mapper.writeValueAsString(zohoPojoAddOnOPI));
					HttpHeaders headers = getHeader();
					headers.add("Content-Type", "application/json");
					entity = new HttpEntity<>(zohoPojoAddOnOPI, headers);
				}
				
				RestTemplate template = new RestTemplate();
				HttpEntity<String> response = template.exchange(zohoUrlBaseRenewal, HttpMethod.PUT, entity, String.class);
				if(response.hasBody())
				{
					data.setResponse(response.getBody());
				}
				else {
					data.setResponse(response.toString());
				}
				uiCallBackRepo.save(data);
			}
			logger.info("Zoho Renewal Response Done!");
		}
		catch (Exception e) {
			logger.error("Zoho Renewal Error -->{}", e.getMessage());
			uiCallBackRepo.save(data);
			e.printStackTrace();
		}		
	}
}
