package com.shi.purchase.bancs.installment.service;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.entity.GetEmiBalanceAmt;
import com.shi.purchase.bancs.installment.req.GetEmiBalanceReq;
import com.shi.purchase.bancs.installment.req.GetPolicyInstAmountReq;
import com.shi.purchase.bancs.installment.res.GetPolicyInstAmountRes;
import com.shi.purchase.bancs.repo.GetEmiBalanceAmtRepo;
import com.shi.purchase.controller.AppConstants;
import com.shi.purchase.controller.PurchaseController;

@Component
public class BalanceAmtCheck {

	private static final Logger logger = LoggerFactory.getLogger(PurchaseController.class);

	@Autowired
	ObjectMapper obj;

	@Autowired
	BancsEmiUtils emiUtils;

	@Value("${bancs.client.id}")
	private String clientId;

	@Value("${bancs.api.key}")
	private String apiKey;

	@Value("${spring.profiles.active:}")
	private String activeProfiles;

	@Value("${bancsprops.baseurl.emi}")
	private String bancsBaseUrl;

	@Value("${bancs.getPolicyInstAmount.URL}")
	private String getPolicyInstAmount;

	@Value("${custom.email.resttemplate.timeout}")
	private int customEmailRestTemplateTimeout;

	@Autowired
	GetEmiBalanceAmtRepo getEmiBalAmtRepo;

	public Map<String, String> checkBalAmtbancs(GetEmiBalanceReq request) {
		Map<String, String> resultMap = new HashMap<>();
		try {
			URI uri = new URI(bancsBaseUrl + getPolicyInstAmount);
			String reqest = obj.writeValueAsString(request);
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);

			if (StringUtils.isNotBlank(activeProfiles) && StringUtils.isNotBlank(clientId)
					&& StringUtils.isNotBlank(apiKey) && !"PROD".equalsIgnoreCase(activeProfiles)) {

				logger.info("PurchaseController.getEmiBalanceAmount(), activeProfile :{} - clientId :{} - apiKey :{} ",
						activeProfiles.trim(), clientId.trim(), apiKey.trim());
				headers.add("client_Id", clientId.trim());
				headers.add("x_api_key", apiKey.trim());
			}
			
			GetEmiBalanceAmt emiBalEtt = obj.readValue(reqest, GetEmiBalanceAmt.class);
			emiBalEtt.setRequest(reqest);
			emiBalEtt.setReqDate(emiUtils.getDateTime());
			GetPolicyInstAmountReq emiReq = prepareInstallmentDetailsRequest(emiBalEtt);
			String bancsReq = obj.writeValueAsString(emiReq);
			logger.info("Bancs service request :: {}", bancsReq);
			emiBalEtt.setBancsRequest(bancsReq);
			
			HttpEntity<String> httpEntity = new HttpEntity<>(bancsReq, headers);
			RestTemplate customRestTemplate = new RestTemplate(customClientHttpRequestFactory());
			GetPolicyInstAmountRes bancsRes = customRestTemplate.postForObject(uri, httpEntity,
					GetPolicyInstAmountRes.class);
			String res = obj.writeValueAsString(bancsRes);
			logger.info("Bancs service response :: {}", res);
			emiBalEtt.setBancsResponse(obj.writeValueAsString(res));
			emiBalEtt.setBancsResDate(new java.sql.Date(new java.util.Date().getTime()));
			
			String balAmt = bancsRes.getPendingInstallmentAmount();

			if (balAmt != null && balAmt != "") {
				resultMap.put("description", "Success");
				resultMap.put("Balance Amount", balAmt);
			} else {
				resultMap.put("description", "Failed");
				resultMap.put("Balance Amount", "NA");
			}

			emiBalEtt.setResponse(resultMap.toString());
			emiBalEtt.setResDate(emiUtils.getDateTime());
			getEmiBalAmtRepo.saveAndFlush(emiBalEtt);
		} catch (Exception e) {
			logger.error("Exception in emi balance amt check :: {} :: {}", request.getPolicyNo(), e.getStackTrace());
			resultMap.put("description", "Failed");
			resultMap.put("Balance Amount", "NA");
		}
		return resultMap;
	}

	private GetPolicyInstAmountReq prepareInstallmentDetailsRequest(GetEmiBalanceAmt emiBalEtt) {
		GetPolicyInstAmountReq request = new GetPolicyInstAmountReq();
		request.setRoleCode(AppConstants.ROLE_CODE);
		request.setPolicyNumber(Objects.toString(emiBalEtt.getPolicyNo()));
		request.setUserCode(AppConstants.USER_CODE);
		request.setBusinessChannel(AppConstants.BUSINESS_CHANNEL);
		return request;
	}

	private ClientHttpRequestFactory customClientHttpRequestFactory() {
		HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory();
		factory.setConnectTimeout(customEmailRestTemplateTimeout);
		factory.setReadTimeout(customEmailRestTemplateTimeout);
		return factory;

	}

}
