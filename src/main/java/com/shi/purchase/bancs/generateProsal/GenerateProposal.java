package com.shi.purchase.bancs.generateProsal;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import org.apache.commons.lang.StringUtils;
import org.apache.poi.util.StringUtil;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shi.purchase.bancs.apiDto.PolicyGenerationRoot;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.entity.ProsalHistoryEntity;
import com.shi.purchase.bancs.policycreation.CreateCallback;
import com.shi.purchase.bancs.policycreation.GenerateProsal;
import com.shi.purchase.bancs.policycreation.UICallBackThread;
import com.shi.purchase.bancs.prosalreqestDto.AddOnProduct;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.prosalreqestDto.GenerateProsalData;
import com.shi.purchase.bancs.prosalreqestDto.ProductCodeUtil;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;
import com.shi.purchase.bancs.repo.ProsalHistoryRepo;
import com.shi.purchase.bancs.retry.BancsRetryUtil;
import com.shi.purchase.bancs.util.AddonProduct;
import com.shi.purchase.bancs.util.BancsThreadPoolConfigUtil;
import com.shi.purchase.bancs.util.GenereateProposalUtil;
import com.shi.purchase.bancs.util.HttpConnection;
import com.shi.purchase.bancs.util.PIIDecryption;
import com.shi.purchase.bancs.util.PIIEncryption;
import com.shi.purchase.bancs.util.ResponseObj;
import com.shi.purchase.constant.BancsConstant;
import com.shi.purchase.constant.BancsMiddleWareConstant;

@Component
public class GenerateProposal {
	private static final Logger logger = LoggerFactory.getLogger(GenerateProsal.class);
	private static String Status = "Success";
	private static int SuccessCode = 0;
	@Autowired
	GenerateProposalRepo generateProsalRepo;
	@Autowired
	ProsalHistoryRepo prosalHistoryRepo;
	@Autowired
	GenerateProsalData generateProsalData;
	@Autowired
	BancsMiddleWareConstant bancsMiddleWareConstant;
	@Autowired
	HttpConnection httpConnection;
	@Autowired
	ProductCodeUtil productUtil;
	@Autowired
	GenereateProposalUtil generateProposalUtil;
	@Autowired
	AddonProduct addonProduct;
	@Autowired
	CreateCallback createCallback;
	@Autowired
	BancsRetryUtil bancsRetry;
	@Autowired
	UICallBackThread uiThreadCallBack;
	
	@Autowired	
	private PIIDecryption piiDecryption;

	@Autowired	
	private PIIEncryption piiEncryption;

	public GenerateProposalEntity creatPolicy(String id) {
		GenerateProposalEntity generateProposalEntity = null;
		Response generateProsalCoreResponse = null;
		ResponseObj apiresposeobj = null;
		ProsalHistoryEntity propsoalReq = null;
		Boolean isBankdetailsUpdate = false;
		String leadId = "";
		try {
			logger.info(leadId + "Bancs Proposal Request Id***" + id);

			propsoalReq = prosalHistoryRepo.findById(Long.parseLong(id)).get();
			
			JSONObject clientRequest = new JSONObject(propsoalReq.getClientRequest());
			JSONObject objPolicyEntryETT = clientRequest.optJSONObject("objPolicyEntryETT");
			String dateOfBirth = objPolicyEntryETT.optString("dateOfBirth", "");

			logger.info("GenerateProposal.creatPolicy(), dateOfBirth :{}",dateOfBirth);
						
			if(StringUtils.isNotBlank(dateOfBirth) && !isValidDate(dateOfBirth, "dd/MM/yyyy")) {
				
				propsoalReq.setClientRequest(getClientRequestDecryptData(propsoalReq.getClientRequest()));
			}
			
			// insert the request
			if (inserTheRecord(propsoalReq)) {
				String proposalRequest = propsoalReq.getClientRequest();
				// logger.info(leadId + "Bancs Proposal LeadId*****", proposalRequest);
				leadId = propsoalReq.getLeadId();
				// logger.info(leadId + "Bancs Proposal LeadId", proposalRequest);
				logger.info(leadId + "Bancs Proposal leadId: {}", leadId);
				ObjectMapper om = new ObjectMapper();
				logger.info("Bancs start forming the client object" + propsoalReq.getLeadId());
				ClientRequestRoot clientobject = null;
				try {
					clientobject = om.readValue(proposalRequest, ClientRequestRoot.class);
				} catch (Exception e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}

				generateProposalEntity = generateProsalRepo.getProsalObject(String.valueOf(clientobject.getLeadId()));
				if (generateProposalEntity == null) {
					logger.info("Bancs generate Proposal is null******" + leadId);
					generateProposalEntity = new GenerateProposalEntity();
				} else {
					/** considering the already proposal submiteed **/
					isBankdetailsUpdate = true;
				}
				String memberCode = "";
				String scrollNumber = "";

				if (StringUtils.isEmpty(memberCode)) {
					if (StringUtils.isNotBlank(propsoalReq.getProposeCode())) {
						memberCode = propsoalReq.getProposeCode();
					}
				}
				if (StringUtils.isNotBlank(propsoalReq.getScrollNumber())) {
					scrollNumber = propsoalReq.getScrollNumber();
				}
				PolicyGenerationRoot policReqObj = generateProsalData.getGenerateProsalData(clientobject, memberCode,
						scrollNumber, isBankdetailsUpdate);
				String coreRequest = om.writeValueAsString(policReqObj);
				
				/** checking the proposal already present or not **/
				Boolean isproposalAlreadyPresent = generateProposalUtil
						.isAlreadyProposalPresent(generateProposalEntity);
				if (isproposalAlreadyPresent) {
					generateProposalUtil.saveTheErrorLogs(propsoalReq);
					logger.info(leadId + "same combination of proposal already present in DB....");
					generateProposalEntity.setIsGenerateProsalSuccess(false);
					return generateProposalEntity;
				}

				String url = bancsMiddleWareConstant.getBaseurl() + bancsMiddleWareConstant.getGenerateprosalUrl();
				
				String dateOfBirthStr = clientobject.getObjPolicyEntryETT().getDateOfBirth();
				
				logger.info("GenerateProposal.creatPolicy(), dateOfBirthStr :{}",dateOfBirth);
				
				if(StringUtils.isNotBlank(dateOfBirthStr) && isValidDate(dateOfBirthStr, "dd/MM/yyyy")) {
					
					propsoalReq.setClientRequest(getClientRequestEncryptData(proposalRequest));
					propsoalReq.setCoreRequest(getCoreRequestEncryptData(coreRequest));
					
					generateProposalEntity.setClientRequest(getClientRequestEncryptData(proposalRequest));
					generateProposalEntity.setCoreRequest(getCoreRequestEncryptData(coreRequest));									
				} else {
					
					propsoalReq.setClientRequest(proposalRequest);
					propsoalReq.setCoreRequest(coreRequest);
					
					generateProposalEntity.setClientRequest(proposalRequest);
					generateProposalEntity.setCoreRequest(coreRequest);
				}
				generateProposalEntity.setRecepitAmount(propsoalReq.getReceiptAmount());
				generateProposalEntity.setRequestId(id);				
				generateProposalEntity.setLeadId(String.valueOf(clientobject.getLeadId()));
				generateProposalEntity.setQuoteId(clientobject.getQuoteId());
				generateProposalEntity.setPolicyStaus(BancsConstant.I);
				generateProposalEntity.setIsGenerateProsalSuccess(false);
				generateProposalEntity.setSourceSystem(clientobject.getSourceSystem());
				generateProposalEntity.setCallBackUrl(clientobject.getCallBackUrl());
				generateProposalEntity.setDivnCode(clientobject.objPolicyEntryETT.getDivnCode());
				generateProposalEntity.setProductCode(productUtil.getData().getProductId());
				generateProposalEntity.setProductDesc(productUtil.getData().getProductDesc());
				generateProposalEntity.setProductType(clientobject.getProductType());
				
				if(BancsConstant.SUPERSTARPRODUCT.equals(clientobject.getProductCode()) && StringUtils.isNotBlank(clientobject.getFlexiAddons())) {
					
					generateProposalEntity.setIsFlexiAddOn("Y");
				}
//			if (generateProposalEntity.getCreatedDate() == null) {
//				generateProposalEntity.setCreatedDate(LocalDateTime.now());
//			}

				apiresposeobj = httpConnection.getResponsefrmApi(url, coreRequest, false,
						"GENPROPOSALCONNECTIONTIMEOUT");
				generateProposalEntity.setUpdateDate(new java.sql.Date(new java.util.Date().getTime()));
				logger.info(leadId + "core Response***" + apiresposeobj.getCoreResponse());
				logger.info(leadId + "response from api  " + apiresposeobj.getIsSuccess());
				if (apiresposeobj.getIsSuccess()) {
					
					if(StringUtil.isNotBlank(dateOfBirthStr) && isValidDate(dateOfBirthStr, "dd/MM/yyyy")) {
					
						propsoalReq.setCoreResponse(getCoreResponseEncryptData(apiresposeobj.getCoreResponse()));
						generateProposalEntity.setCoreResponse(getCoreResponseEncryptData(apiresposeobj.getCoreResponse()));
					} else {
						
						propsoalReq.setCoreResponse(apiresposeobj.getCoreResponse());
						generateProposalEntity.setCoreResponse(apiresposeobj.getCoreResponse());
					}

					generateProsalCoreResponse = om.readValue(apiresposeobj.getCoreResponse(), Response.class);
					// generateProposalEntity.setGenerateProposalRes(generateProsalCoreResponse);
					int errorCode = generateProsalCoreResponse.getErrorCode();
					String errorDesc = generateProsalCoreResponse.getErrorDescription();
					logger.info("error code***" + errorCode);
					logger.info("error errorDesc***" + errorDesc);
					if (errorCode == SuccessCode && Status.equals(errorDesc)) {
						/** insert the success response in the databse **/

						String isAddonProduct = clientobject.getObjPolicyEntryETT().getAddOnProductYN();
						logger.info("Addon product Entering******" + isAddonProduct);

						if (StringUtils.isEmpty(memberCode)) {

							memberCode = generateProsalCoreResponse.getProposerCode();
						}
						generateProposalEntity.setProposerCode(memberCode);

						if (StringUtils.isNotBlank(isAddonProduct) && BancsConstant.Y.equals(isAddonProduct)) {

							ArrayList<AddOnProduct> addonArrayList = clientobject.getObjPolicyEntryETT()
									.getAddOnProduct();
							String leadIds = addonArrayList.stream().map(s -> Integer.toString(s.getLeadId()))
									.collect(Collectors.joining(","));
							generateProposalEntity.setAddProductLeadIDs(leadIds);
							generateProposalEntity.setIsAddonProduct(BancsConstant.Y);
							addonProduct.sendAddonProductkafa(proposalRequest, memberCode, scrollNumber, policReqObj);
						}
						generateProposalEntity
								.setFirstInstallmentAmout(generateProsalCoreResponse.getFirstInstallmentPremium());
						logger.info("producct id******" + productUtil.getData().getProductId());
						if (productUtil.getData().getProductId() != null
								&& BancsConstant.AACCIND2.equals(productUtil.getData().getProductId())) {
							String amount = generateProsalCoreResponse.getTotalPremiumAfterDiscount();
							generateProposalEntity.setFirstInstallmentAmout(amount);

						}

						generateProposalEntity.setProposalErrorDesc(errorDesc);
						generateProposalEntity.setProposalStausCode(apiresposeobj.getHttpStatusCode());
						generateProposalEntity.setProposalNumber(generateProsalCoreResponse.getProposalNumber());
						generateProposalEntity.setIsGenerateProsalSuccess(true);

					} else {
						generateProposalEntity.setFirstInstallmentAmout("");
						generateProposalEntity.setProposerCode("");
						generateProposalEntity.setProposalErrorDesc(errorDesc);
						generateProposalEntity.setProposalStausCode(apiresposeobj.getHttpStatusCode());
						generateProposalEntity.setIsGenerateProsalSuccess(false);
					}
				} else {
					if (apiresposeobj.getIsoccureEexcptionCathBlock()) {
						generateProposalEntity.setProposerCode("");
						generateProposalEntity.setCoreResponse(apiresposeobj.getCoreResponse());
						generateProposalEntity.setProposalErrorDesc(apiresposeobj.getErroCodeDesc());
						generateProposalEntity.setIsGenerateProsalSuccess(false);
					}
				}

			} else {
				logger.info("reocord insert failed******" + leadId);
			}

		} catch (Exception e) {

			generateProposalEntity.setIsGenerateProsalSuccess(false);
			generateProposalEntity.setProposalErrorDesc(e.getMessage());
			e.printStackTrace();
		} finally {
			logger.info(leadId + "is genereate Proposal empty***" + generateProposalEntity);
			generateProsalRepo.save(generateProposalEntity);
			String status = BancsConstant.SUCCESS;
			if (propsoalReq != null) {				
				propsoalReq.setErrorDesc(generateProposalEntity.getProposalErrorDesc());
				propsoalReq.setUpdateDate(new java.sql.Date(new java.util.Date().getTime()));
				prosalHistoryRepo.save(propsoalReq);
			}
			if (!generateProposalEntity.getIsGenerateProsalSuccess()) {
				bancsRetry.insertRetry(BancsConstant.GENRATE_PROPOSAL, generateProposalEntity.getProposalErrorDesc(),
						generateProposalEntity.getLeadId(), generateProposalEntity.getRequestId());
			}

			final GenerateProposalEntity generateProposalEntity1 = generateProposalEntity;
			CompletableFuture.runAsync(() -> uiThreadCallBack.dotTheUICallBack(generateProposalEntity1, status),
					BancsThreadPoolConfigUtil.uiThread).join();
		}

		return generateProposalEntity;
	}

	public Boolean inserTheRecord(ProsalHistoryEntity propsoalReq) {
		logger.info("GenerateProposal.inserTheRecord(), clientRequest :{}",propsoalReq.getClientRequest());
		Boolean isInsertSuccess = true;
		ObjectMapper om = new ObjectMapper();
		ClientRequestRoot clientobject = null;
		try {
			clientobject = om.readValue(propsoalReq.getClientRequest(), ClientRequestRoot.class);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		logger.info("is the Proposal retry*****" + clientobject.getIsRetry());
		if (StringUtils.isNotBlank(clientobject.getIsRetry()) && BancsConstant.Y.equals(clientobject.getIsRetry())) {
			logger.info("Retry prosal is true*****" + propsoalReq.getLeadId());
			return true;
		}
		logger.info("insert the request*****" + propsoalReq.getLeadId());
		try {

			GenerateProposalEntity generateProposalEntity = new GenerateProposalEntity();
			generateProposalEntity.setCreatedDate(LocalDateTime.now());
			generateProposalEntity.setLeadId(propsoalReq.getLeadId());
			generateProposalEntity.setRequestId(String.valueOf(propsoalReq.getId()));
			generateProsalRepo.save(generateProposalEntity);
		} catch (Exception e) {
			isInsertSuccess = false;
			e.printStackTrace();
		}
		logger.info("insert the Success*****" + isInsertSuccess);
		return isInsertSuccess;
	}
	
	private String getClientRequestEncryptData(String clientRequest) {
		
		logger.info("GenerateProposal.getClientRequestEncryptData(), clientRequest :{}",clientRequest);
		
		try {
			
			ObjectNode objectNode = piiEncryption.getGenerateProposalClientRequestEncrptData(clientRequest);
			return objectNode.toString();
		} catch (Exception ex) {
			logger.error("GenerateProposal.getClientRequestEncryptData(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return clientRequest;
		}
	}
	
	private String getClientRequestDecryptData(String clientRequest) {
		
		logger.info("GenerateProposal.getClientRequestDecryptData(), clientRequest :{}",clientRequest);
		
		try {
			
			ObjectNode objectNode = piiDecryption.getGenerateProposalClientRequestDecrptData(clientRequest);
			return objectNode.toString();
		} catch (Exception ex) {
			logger.error("GenerateProposal.getClientRequestDecryptData(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return clientRequest;
		}
	}
	
	private String getCoreRequestEncryptData(String clientRequest) {
		
		logger.info("GenerateProposal.getCoreRequestEncryptData(), clientRequest :{}",clientRequest);
		
		try {
			
			ObjectNode objectNode = piiEncryption.getGenerateProposalCoreRequestEncrptData(clientRequest);
			return objectNode.toString();
		} catch (Exception ex) {
			logger.error("GenerateProposal.getCoreRequestEncryptData(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return clientRequest;
		}
	}
	
	private String getCoreResponseEncryptData(String clientRequest) {
		
		logger.info("GenerateProposal.getCoreResponseEncryptData(), clientRequest :{}",clientRequest);
		
		try {
			
			ObjectNode objectNode = piiEncryption.getGenerateProposalCoreResponseEncrptData(clientRequest);
			return objectNode.toString();
		} catch (Exception ex) {
			logger.error("GenerateProposal.getCoreRequestEncryptData(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return clientRequest;
		}
	}
	
	private boolean isValidDate(String dateStr, String format) {
		
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
        
        try {
            LocalDate.parse(dateStr, formatter);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}
