package com.shi.purchase.bancs.policycreation;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;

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
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.entity.UICallBackEntity;
import com.shi.purchase.bancs.generateProsal.Response;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.repo.UICallbackRepo;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.constant.BancsConstant;
import com.shi.purchase.controller.AppConstants;
import com.shi.purchase.model.response.ApprovalCoreResDet;
import com.shi.purchase.model.response.PaymentCoreResDet;
import com.shi.purchase.model.response.ProposalCoreResDet;

@Component
public class CreateCallback {
	// private final Logger logger = LoggerFactory.getLogger(CreateCallback.class);
	@Autowired

	@Value("${shi.purchase.webui.user.id}")
	private String webUiUserId;
	@Value("${shi.purchase.webui.pwd}")
	private String webUiPassword;
	@Autowired
	ObjectMapper objectMapper;
	@Autowired
	ProposalUtil proposalUtil;
	@Autowired
	UICallbackRepo uiCallBackRepo;
	private static final Logger logger = LoggerFactory.getLogger(CreateCallback.class);

	public void setProposalData(GenerateProposalEntity generateProposal, String apiRemarks) {
		try {
			// logger.info("Setting Value for Proposal Starts");
			Response propStatus = objectMapper.readValue(generateProposal.getCoreResponse(), Response.class);
			ProposalCoreResDet proresbean = new ProposalCoreResDet();
			proresbean.setServiceType(AppConstants.PROCESS_PROPOSAL);
			proresbean.setCode("200");
			if (null != propStatus && null != propStatus.getProposalNumber()) {
				proresbean.setPolsysId("");
				proresbean.setProposalNumber(propStatus.getProposalNumber());
				proresbean.setGrossPremium(propStatus.getPolicyPremium());
				proresbean.setServiceTax(propStatus.getTaxAmountSingle());
				proresbean.setTotalPremium(propStatus.getTotalPremiumSingle());
				proresbean.setStampduty(propStatus.getStampDuty());
				proresbean.setCustId(generateProposal.getLeadId());
				proresbean.setDescription(generateProposal.getProposalErrorDesc());
				proresbean.setInstallmentPremium(propStatus.getFirstInstallmentPremium());
				proresbean.setInstallmentGrossPremium(propStatus.getFirstInstallmentPremium());
				proresbean.setInstallmentPremiumTax(propStatus.getTaxAmountSingle());
				proresbean.setLeadId(generateProposal.getLeadId());
				proresbean.setQuoteId(generateProposal.getQuoteId());
				proresbean.setApiRemarks(apiRemarks);
				JSONObject jsonObj = new JSONObject(proresbean);
				// String callbackResponse = null;
				// logger.info("call back String is ***" + jsonObj.toString());
				String sourceSystem = generateProposal.getSourceSystem();
				if (sourceSystem.equalsIgnoreCase("STAR_PURCHASE")) {
					updateCoreResponseToVendor(jsonObj.toString(), generateProposal.getCallBackUrl(), sourceSystem,
							generateProposal.getLeadId());
				}

			}

			// logger.info("Setting Value for Proposal Ends");
		} catch (Exception e) {
			// logger.error("NumberFormatException in setProposalData - > {}",
			// e.getMessage());
			e.printStackTrace();
		}

	}

	public void setProposalFailed(GenerateProposalEntity generateProposal, String apiRemarks) {
		try {
			// logger.info("Setting Value failed for Proposal Starts" + generateProposal);

			ProposalCoreResDet proresbean = new ProposalCoreResDet();
			proresbean.setServiceType(AppConstants.PROCESS_PROPOSAL);
			proresbean.setCode("200");
			if (null != generateProposal) {
				proresbean.setPolsysId("");
				proresbean.setProposalNumber(generateProposal.getProposalNumber());
				proresbean.setGrossPremium("");
				proresbean.setServiceTax("");
				proresbean.setTotalPremium("");
				proresbean.setStampduty("");
				proresbean.setCustId("");
				proresbean.setDescription("");
				proresbean.setInstallmentPremium("");
				proresbean.setInstallmentGrossPremium("");
				proresbean.setInstallmentPremiumTax("");
				proresbean.setLeadId(generateProposal.getLeadId());
				proresbean.setQuoteId(generateProposal.getQuoteId());
				proresbean.setApiRemarks(generateProposal.getProposalErrorDesc());
				proresbean.setDescription(generateProposal.getProposalErrorDesc());
				JSONObject jsonObj = new JSONObject(proresbean);
				// String callbackResponse = null;
				// logger.info("call back String is ***" + jsonObj.toString());
				String sourceSystem = "STAR_PURCHASE";// propStatus.getCleintPayloadObject().getSourceSystem();

				if (sourceSystem.equalsIgnoreCase("STAR_PURCHASE")) {
					updateCoreResponseToVendor(jsonObj.toString(), generateProposal.getCallBackUrl(),
							generateProposal.getSourceSystem(), generateProposal.getLeadId());
				}

			}

			// logger.info("Setting Value for Proposal Ends");
		} catch (NumberFormatException e) {
			// logger.error("NumberFormatException in setProposalData - > {}",
			// e.getMessage());
			e.printStackTrace();
		}

	}

	public void setApprovalData(GenerateProposalEntity generateProposal, String apiRequest, String apiResponse,
			String isNstp) {
		ApprovalCoreResDet aprbean = new ApprovalCoreResDet();
		aprbean.setCode("200");
		// aprbean.setApiRequest(apiRequest);
		// aprbean.setApiResponse(apiResponse);
		aprbean.setServiceType("");
		aprbean.setDescription(apiResponse);
		aprbean.setPaymentInitDate("");
		aprbean.setPaymentRecDate("");
		aprbean.setRecAmount("");
		aprbean.setProposalNumber("" + generateProposal.getProposalNumber());
		aprbean.setReceiptDocNo("");
		aprbean.setAcntYear("");
		aprbean.setApprovePolNumber(generateProposal.getPolicyNumber());
		aprbean.setApprovePolsysId("");
		aprbean.setBackDate_yn("");
		aprbean.setTransId("");
		aprbean.setCardNumber("");
		aprbean.setCardType("");
		aprbean.setMerchantId("");
		aprbean.setCreatedBy("");
		if (BancsConstant.Y.equals(isNstp)) {
			aprbean.setPolicydetails("NSTP");
		} else {
			aprbean.setPolicydetails("");
		}
		aprbean.setQuoteId(generateProposal.getLeadId());
		aprbean.setLeadId(generateProposal.getLeadId());
		JSONObject jsonObj = new JSONObject(aprbean);
		// logger.info("call json response" + generateProposal.getPolicyNumber());
		// logger.info("call json response" + jsonObj.toString());
		// logger.info("call backurl ***" + generateProposal.getCallBackUrl());

		updateCoreResponseToVendor(jsonObj.toString(), generateProposal.getCallBackUrl(), "STAR_PURCHASE",
				generateProposal.getLeadId());
	}

	public void setApprovalNstpData(GenerateProposalEntity generateProposal, String apiRequest, String apiResponse,
			String isNstp) {
		ApprovalCoreResDet aprbean = new ApprovalCoreResDet();
		aprbean.setCode("200");
		// aprbean.setApiRequest(apiRequest);
		// aprbean.setApiResponse(apiResponse);
		aprbean.setServiceType("");
		aprbean.setDescription(apiResponse);
		aprbean.setPaymentInitDate("");
		aprbean.setPaymentRecDate("");
		aprbean.setRecAmount("");
		aprbean.setProposalNumber("" + generateProposal.getProposalNumber());
		aprbean.setReceiptDocNo("");
		aprbean.setAcntYear("");
		aprbean.setApprovePolNumber(generateProposal.getPolicyNumber());
		aprbean.setApprovePolsysId("");
		aprbean.setBackDate_yn("");
		aprbean.setTransId("");
		aprbean.setCardNumber("");
		aprbean.setCardType("");
		aprbean.setMerchantId("");
		aprbean.setCreatedBy("");

		aprbean.setQuoteId(generateProposal.getLeadId());
		aprbean.setLeadId(generateProposal.getLeadId());
		JSONObject jsonObj = new JSONObject(aprbean);
		// logger.info("call json response" + generateProposal.getPolicyNumber());
		// logger.info("call json response" + jsonObj.toString());
		// logger.info("call backurl ***" + generateProposal.getCallBackUrl());

		updateCoreResponseToVendor(jsonObj.toString(), generateProposal.getCallBackUrl(), "STAR_PURCHASE",
				generateProposal.getLeadId());
	}

	public void setApprovalDataPayment(String recepitNumber, String transcationNumber, String callBackurl,
			String quoteId, String isnstallment, String errorDesc, String LeadId) {
		PaymentCoreResDet payDTO = new PaymentCoreResDet();
		payDTO.setCode("200");
		payDTO.setServiceType("PAYMENT");
		payDTO.setCustId(recepitNumber);
		payDTO.setReceiptNo(recepitNumber);
		payDTO.setAcntYear("");
		payDTO.setDescription(errorDesc);
		payDTO.setQuotNo(quoteId);
		payDTO.setPaytransId(transcationNumber);
		payDTO.setQuoteId(quoteId);
		// payDTO.setExtraPremium(extraAmount);
		JSONObject jsonObj = new JSONObject(payDTO);

		logger.info("call backurl ***" + callBackurl);

		logger.info("Payment Call back Json ******" + jsonObj.toString());
		updateCoreResponseToVendor(jsonObj.toString(), callBackurl, "STAR_PURCHASE", LeadId);
	}

	public void pedLoadingProposal(GenerateProposalEntity generateProposalEntity, String diffAmount) {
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
			jsonObj.put("extraPremium", diffAmount);
			jsonObj.put("TotalAmountWithPed", generateProposalEntity.getFirstInstallmentAmout());
			String callbackResponse = updateCoreResponseToVendor(jsonObj.toString(), clientobject.getCallBackUrl(),
					clientobject.getSourceSystem(), generateProposalEntity.getLeadId());
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public String updateCoreResponseToVendor(String responseString, String callBackUrl, String sourceSystem,
			String leadId) {
		ResponseEntity<String> respObj = null;
		UICallBackEntity data = new UICallBackEntity();
		try {
			data.setCallBackUrl(callBackUrl);
			data.setLeadId(leadId);
			data.setReqest(responseString);
			data.setCreateDate(LocalDateTime.now());
			RestTemplate restTemplate = new RestTemplate(setconnectionTimeOut("CONNECTIMEOUTUI"));
			logger.info(leadId, "request=====>" + responseString);
			HttpHeaders coreheaders = new HttpHeaders();
			coreheaders.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
			coreheaders.set("Content-Type", "application/json");
			if (StringUtils.isNotEmpty(sourceSystem) && sourceSystem.equals("STAR_PURCHASE")) {
				String credentialEncoding = Base64.getEncoder()
						.encodeToString((webUiUserId + ":" + webUiPassword).getBytes());
				coreheaders.add("Authorization", "Basic " + credentialEncoding);
				// logger.info("Authorization is******"+"Basic " + credentialEncoding);
			}

			HttpEntity<String> decriptEntity = new HttpEntity<>(responseString, coreheaders);
			respObj = restTemplate.postForEntity(callBackUrl, decriptEntity, String.class);
			logger.info(leadId, "response=====>" + respObj);
			if (respObj == null) {
				data.setResponse("getting null response");
				logger.info("Vendor Response Status Code {}", respObj);
			} else {
				logger.info(leadId, "response 222=====>" + respObj.getBody());
				data.setResponse(respObj.getBody());
			}

		} catch (Exception e) {
			data.setResponse(e.getMessage());
			e.printStackTrace();
			respObj = ResponseEntity.ok("Error While Sending Response to Vendor");
		} finally {
			uiCallBackRepo.save(data);
		}
		return respObj.toString();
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
