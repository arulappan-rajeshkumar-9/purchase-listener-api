package com.shi.purchase.serviceImpl;

import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang.StringUtils;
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

import com.shi.purchase.model.common.RequestPayload;
import com.shi.purchase.model.common.ResponsePayload;
import com.shi.purchase.model.entity.PayuScoreApiEntity;
import com.shi.purchase.repo.PayuScoreRepo;
import com.shi.purchase.service.PayuService;

@Service("PayuService")
public class PayuServiceImpl implements PayuService {

	private static final Logger logger = LoggerFactory.getLogger(PayuServiceImpl.class);

	@Value("${shi.payu.url}")
	private String payuURL;

	@Value("${shi.payu.key}")
	private String payuKey;

	@Value("${shi.payu.token}")
	private String payuToken;

	@Autowired
	PayuScoreRepo payurepo;

	@Override
	public ResponseEntity<ResponsePayload> getPayuScoreDetails(RequestPayload req) {
		ResponseEntity<ResponsePayload> response = null;
		Long id = null;
		try {
			PayuScoreApiEntity DTO = new PayuScoreApiEntity();
			DTO.setMobile(req.getMobile());
			DTO.setEmail(req.getEmail());

			JSONObject appJson = new JSONObject(req);
			DTO.setRequest(appJson.toString());

			RestTemplate restTemplate = new RestTemplate();
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
			headers.add("API-KEY", payuKey);
			headers.add("API-TOKEN", payuToken);

			MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
			map.add("mobile", !StringUtils.isBlank(req.getMobile()) ? DigestUtils.sha256Hex(req.getMobile()) : "");
			map.add("email", !StringUtils.isBlank(req.getEmail()) ? DigestUtils.sha256Hex(req.getEmail()) : "");

			// map.add("mobile",
			// "da7f5240ff54b5cdbaa9e99be6fd84b26cd6887abdaecfe818cc0b6edf2d4444");
			// map.add("email",
			// "59cc86ead166eb8f999645de4fd302ad6ecda445ade3303577eb175a57fe131a");

			HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(map, headers);
//			logger.info("entity Request==>{}", entity);
			// DTO.setRequest(payuKey);
			DTO.setConvert_request(entity.toString());
			java.sql.Date createdDate = new java.sql.Date(new java.util.Date().getTime());
			DTO.setCreatedDate(createdDate);
			Long reqid = payurepo.save(DTO).getReqId();
			id = reqid;
			response = restTemplate.exchange(payuURL, HttpMethod.POST, entity, ResponsePayload.class);
//			logger.info("entity response==>{}", response);
			payurepo.updateResponse(response.getBody().getData().getAffluence_index(),
					response.getBody().getData().getEngagement_bucket(),
					response.getBody().getData().getGi_propensity_tier(), response.toString(), reqid);
		} catch (Exception e) {
			payurepo.updateResponse(e.getMessage(), id);
			ResponsePayload res = new ResponsePayload();
			res.setMessage("Payu Service Response is: " + e.getMessage());
			response = ResponseEntity.ok(res);
		}
		return response;
	}

}
