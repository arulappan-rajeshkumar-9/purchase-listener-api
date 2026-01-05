package com.shi.purchase.bancs.installment.service;

import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.apache.commons.lang.StringUtils;
import org.json.JSONObject;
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
import com.shi.purchase.bancs.entity.CheckEmiMandate;
import com.shi.purchase.bancs.installment.req.GetInstallmentDetailsReq;
import com.shi.purchase.bancs.installment.res.GetInstallmentDetailsRes;
import com.shi.purchase.bancs.installment.res.InstallmentDetails;
import com.shi.purchase.bancs.repo.CheckEmiMandateRepo;
import com.shi.purchase.controller.AppConstants;

@Component
public class BancsEmiMandateCheck {

	private static final Logger logger = LoggerFactory.getLogger(BancsEmiMandateCheck.class);

	@Autowired
	BancsEmiUtils emiUtils;

	@Autowired
	CheckEmiMandateRepo checkemiRepo;

	@Value("${bancsprops.baseurl.emi}")
	private String baseUrl;

	@Value("${bancs.getInstallmentDetails.URL}")
	private String getInstallmentDetails;
	
	@Value("${bancs.client.id}")
    private String clientId;

    @Value("${bancs.api.key}")
    private String apiKey;
    
    @Value("${spring.profiles.active:}")
   	private String activeProfiles;

	public Map<String, String> updateResponse(String desc, String mandId, String amount, String polStt,
			String instStt) {
		Map<String, String> resultmap = new HashMap<>();
		resultmap.put("description", desc);
		resultmap.put("mandateId", mandId);
		resultmap.put("amount", amount);
		resultmap.put("policyStatus", polStt);
		resultmap.put("instStatus", instStt);
		return resultmap;
	}

	public Map<String, String> checkEmiMandate(Long id) {
		Map<String, String> resultmap = new HashMap<>();
		Optional<CheckEmiMandate> mandateEttOptional = checkemiRepo.findById(id);

		if (!mandateEttOptional.isPresent()) {
			resultmap = updateResponse(AppConstants.STATUS_FAILURE, AppConstants.NA, "", "", "");
			return resultmap;
		}

		CheckEmiMandate mandateEtt = mandateEttOptional.get();
		GetInstallmentDetailsRes getInstallmentDetailsRes = new GetInstallmentDetailsRes();
		try {
			GetInstallmentDetailsReq getInstallmentDetailsReq = prepareInstallmentDetailsRequest(mandateEtt);
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			if (StringUtils.isNotBlank(activeProfiles) && StringUtils.isNotBlank(clientId) && StringUtils.isNotBlank(apiKey) && !"PROD".equalsIgnoreCase(activeProfiles)) {

				logger.info("BancsEmiMandateCheck.checkEmiMandate(), activeProfile :{} - clientId :{} - apiKey :{} ",activeProfiles.trim(),clientId.trim(),apiKey.trim());
				headers.add("client_Id", clientId.trim());
				headers.add("x_api_key", apiKey.trim());
			}
			URI uri = new URI(baseUrl + getInstallmentDetails);
			JSONObject reqJson = new JSONObject(getInstallmentDetailsReq);
			String bancsReq = reqJson.toString();
			mandateEtt.setBancsRequest(bancsReq);
			HttpEntity<String> httpEntity = new HttpEntity<>(bancsReq, headers);
			RestTemplate customRestTemplate = new RestTemplate(customClientHttpRequestFactory());
			getInstallmentDetailsRes = customRestTemplate.postForObject(uri, httpEntity,
					GetInstallmentDetailsRes.class);
			mandateEtt.setBancsResponse(getInstallmentDetailsRes.toString());
			mandateEtt.setBancsResDate(emiUtils.getDateTime());

			if (emiUtils.isValidResponse(getInstallmentDetailsRes)) {
				String polStatus = Objects.toString(getInstallmentDetailsRes.getPolicyStatus(), "");
				List<InstallmentDetails> installmentDetailsList = getInstallmentDetailsRes.getInstallmentDetails();
				String instNo = mandateEtt.getInstNo();
				Optional<InstallmentDetails> instDet = installmentDetailsList.stream()
						.filter(details -> Objects.equals(details.getInstNumber(), instNo)).findFirst();
				if (instDet.isPresent()) {
					String mandateId = Objects.toString(instDet.get().getMandateId(), "");
					String amount = Objects.toString(instDet.get().getTotalInstAmount(), "");
					String instStatus = Objects.toString(instDet.get().getInstStatus(), "");
					if (StringUtils.isNotBlank(mandateId)) {
						resultmap = updateResponse(AppConstants.STATUS_SUCCESS, mandateId, amount, polStatus,
								instStatus);
						mandateEtt.setMandateId(mandateId);
					} else {
						resultmap = updateResponse(AppConstants.STATUS_FAILURE, AppConstants.NA, amount, polStatus,
								instStatus);
					}
				} else {
					resultmap = updateResponse(AppConstants.STATUS_FAILURE, AppConstants.NA, "", polStatus, "");
				}
			} else {
				resultmap = updateResponse(AppConstants.STATUS_FAILURE, AppConstants.NA, "", "", "");
			}

		} catch (Exception e) {
			logger.error("check Mandate Id error: {}", e.getMessage(), e);
			resultmap = updateResponse(AppConstants.STATUS_FAILURE, AppConstants.NA, "", "", "");
		} finally {
			mandateEtt.setSPayResponse(resultmap.toString());
			mandateEtt.setSPayResDate(emiUtils.getDateTime());
			checkemiRepo.saveAndFlush(mandateEtt);
		}

		return resultmap;
	}

	private GetInstallmentDetailsReq prepareInstallmentDetailsRequest(CheckEmiMandate mandateEtt) {
		GetInstallmentDetailsReq request = new GetInstallmentDetailsReq();
		request.setServiceTransactionId("12345678");
		request.setRoleCode(AppConstants.ROLE_CODE);
		request.setPolicyNumber(Objects.toString(mandateEtt.getPolicyNo()));
		request.setUserCode(AppConstants.USER_CODE);
		request.setBusinessChannel(AppConstants.BUSINESS_CHANNEL);
		return request;
	}

	private ClientHttpRequestFactory customClientHttpRequestFactory() {
		HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory();
		factory.setConnectTimeout(AppConstants.CONNECT_TIMEOUT);
		factory.setReadTimeout(AppConstants.READ_TIMEOUT);
		return factory;

	}

}
