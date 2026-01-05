package com.shi.purchase.bancs.nstp;

import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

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
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.entity.NSTPEntityData;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;
import com.shi.purchase.bancs.repo.NSTPRepo;
import com.shi.purchase.bancs.smarthealthpro.SmartHealthProRequest;
import com.shi.purchase.bancs.smarthealthpro.SmartHealthResponse;
import com.shi.purchase.bancs.util.HttpConnection;
import com.shi.purchase.bancs.util.ResponseObj;
import com.shi.purchase.constant.BancsConstant;
import com.shi.purchase.constant.BancsMiddleWareConstant;
import com.shi.purchase.controller.AppConstants;
import com.shi.purchase.model.response.ProposalCoreResDet;
@Component
public class SmartHealthProNstp {
	@Autowired
	NSTPRepo nstprepo;
	@Autowired
	HttpConnection httpConnection;
	@Autowired
	BancsMiddleWareConstant props;
	@Autowired
	GenerateProposalRepo generateProsalRepo;
	@Value("${shi.purchase.webui.user.id}")
	private String webUiUserId;
	@Value("${shi.purchase.webui.pwd}")
	private String webUiPassword;

	private static final Logger logger = LoggerFactory.getLogger(GetPolicyStatusService.class);

	
	public String getSmartHealthProNstp() {

		List<NSTPEntityData> nstpDataLsit = nstprepo.getNSTPData("N");
		logger.info("smart health nstpDataLsit start***");
		logger.info("smart health nstpDataLsit size***" + nstpDataLsit.size());
		String NstStatus = BancsConstant.FAIL;
		ObjectMapper objectMapper = new ObjectMapper();
		List<NSTPEntityData> smartProHealthNstpList = nstpDataLsit.stream()
				.filter(s -> s.getProductId().equals(BancsConstant.HSHPSTD1)).collect(Collectors.toList());
		logger.info("smart health nstpDataLsit size***" + smartProHealthNstpList.toString());
		for (NSTPEntityData nstpEntityData : smartProHealthNstpList) {
			logger.info("smart health nstpDataLsit proposalNumber***" + nstpEntityData.getProposalNumber());	
			try {
				
				SmartHealthProRequest smartRequest = new SmartHealthProRequest();
				
				smartRequest.setBusinessChannel(props.getBussinesscode());
				smartRequest.setUserCode(props.getUsercode());
				smartRequest.setRoleCode(props.getRolecode());
				smartRequest.setProposalNumber(nstpEntityData.getProposalNumber());
				String url = props.getBaseurl().concat(props.proposalstatus);
				
				String jsonData = objectMapper.writeValueAsString(smartRequest);
				logger.info("smart health pro Request***" + jsonData);
				ResponseObj resultobj = httpConnection.getResponsefrmApi(url, jsonData, false, "SMARTHEALTTMEOUT");
				logger.info("smart health core Response***"+resultobj.getCoreResponse());
				SmartHealthResponse reqMap = new SmartHealthResponse();
				if (resultobj.getIsSuccess()) {

					reqMap = objectMapper.readValue(resultobj.getCoreResponse(), SmartHealthResponse.class);

					if (reqMap.getErrorCode() == BancsConstant.ZERO_INT_0
							&& reqMap.getErrorDescription().equals(BancsConstant.ErrDescription)) {

						NstStatus = BancsConstant.SUCCESS;
						// sending response to fornt end client

					}
					GenerateProposalEntity generateProposalEntity = generateProsalRepo
							.getProsalObject(nstpEntityData.getLeadId());
					saveNSTPData(NstStatus, reqMap, nstpEntityData, resultobj.getCoreResponse(), jsonData,
							generateProposalEntity);
					pedLoadingProposal(generateProposalEntity, reqMap);
				}

			} catch (Exception e) {
				e.printStackTrace();
			}

		}

		return "";
	}

	public void saveNSTPData(String nstStatus, SmartHealthResponse reqMap, NSTPEntityData data, String response,
			String jsonData, GenerateProposalEntity generateProposalEntity) {

		data.setErrorDesc(reqMap.getErrorDescription());
		data.setRequest(jsonData);
		data.setResponse(response);
		if (BancsConstant.SUCCESS.equals(nstStatus)) {

			String policyNumber = reqMap.getPolicyNumber();
			if (!StringUtils.isEmpty(policyNumber)) {
				data.setStatus(BancsConstant.SUCCESS);
				data.setIS_PatchCompleted(BancsConstant.Y);
				data.setPolicyNumber(policyNumber);
				// updating the policy number

				generateProposalEntity.setPolicyNumber(policyNumber);
				generateProposalEntity.setUpdateDate(new java.sql.Date(new java.util.Date().getTime()));

			} else {
				data.setStatus(BancsConstant.FAIL);
				data.setIS_PatchCompleted(BancsConstant.N);
				data.setPolicyNumber(null);
			}
			logger.info("policy Nymber****" + policyNumber);
		} else {
			data.setStatus(BancsConstant.FAIL);
			data.setIS_PatchCompleted(BancsConstant.N);
			data.setPolicyNumber(null);
		}

		data.setCreatedDate(new java.sql.Date(new java.util.Date().getTime()));
		data.setUpdateDate(new java.sql.Date(new java.util.Date().getTime()));
		try {
			nstprepo.save(data);
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public void pedLoadingProposal(GenerateProposalEntity generateProposalEntity, SmartHealthResponse reqMap) {
		logger.info("Setting Value for Proposal Starts");
		ObjectMapper om = new ObjectMapper();
		try {
			ClientRequestRoot clientobject = om.readValue(generateProposalEntity.getClientRequest(),
					ClientRequestRoot.class);
			ProposalCoreResDet proresbean = new ProposalCoreResDet();
			proresbean.setServiceType(AppConstants.PROCESS_PROPOSAL);
			proresbean.setCode("200");
			proresbean.setPolsysId("");
			proresbean.setProposalNumber(generateProposalEntity.getProposalNumber());
			proresbean.setLeadId(generateProposalEntity.getLeadId());
			proresbean.setQuoteId(generateProposalEntity.getQuoteId());
			JSONObject jsonObj = new JSONObject(proresbean);
			jsonObj.put("extraPremium", reqMap.getTotalDueAmount());
			jsonObj.put("TotalAmountWithPed", reqMap.getTotalPremiumAfterDiscount());
			String callbackResponse = updateCoreResponseToVendor(jsonObj.toString(), clientobject.getCallBackUrl(),
					clientobject.getSourceSystem());
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public String updateCoreResponseToVendor(String responseString, String callBackUrl, String sourceSystem) {
		ResponseEntity<String> respObj = null;
		try {
		logger.info("request String is ****"+responseString);
			RestTemplate restTemplate = new RestTemplate();
			HttpHeaders coreheaders = new HttpHeaders();
			coreheaders.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
			coreheaders.set("Content-Type", "application/json");
			if (StringUtils.isNotEmpty(sourceSystem) && sourceSystem.equals("STAR_PURCHASE")) {
				String credentialEncoding = Base64.getEncoder()
						.encodeToString((webUiUserId + ":" + webUiPassword).getBytes());
				coreheaders.add("Authorization", "Basic " + credentialEncoding);
			}
			logger.info("call back url ****"+callBackUrl);
			HttpEntity<String> decriptEntity = new HttpEntity<>(responseString, coreheaders);
			respObj = restTemplate.postForEntity(callBackUrl, decriptEntity, String.class);
			logger.info("Vendor Response Status Code {}", respObj);

		} catch (Exception e) {
			e.printStackTrace();
			respObj = ResponseEntity.ok("Error While Sending Response to Vendor");
		}
		return respObj.toString();
	}

}
