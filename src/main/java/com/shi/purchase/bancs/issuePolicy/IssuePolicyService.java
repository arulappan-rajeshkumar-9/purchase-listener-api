package com.shi.purchase.bancs.issuePolicy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.entity.IssuePolicyEntity;
import com.shi.purchase.bancs.policycreation.CreateCallback;
import com.shi.purchase.bancs.policycreation.UIApprovalCallBackThread;
import com.shi.purchase.bancs.repo.BancsPaymentRepo;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;
import com.shi.purchase.bancs.repo.IsuePolicyRepo;
import com.shi.purchase.bancs.util.HttpConnection;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.bancs.util.ResponseObj;
import com.shi.purchase.bancs.util.WhatsappUtil;
import com.shi.purchase.constant.BancsConstant;
import com.shi.purchase.constant.BancsMiddleWareConstant;
import com.shi.purchase.staremi.ZohoService;

@Component
public class IssuePolicyService {

	@Autowired
	IsuePolicyRepo issuePolicyRepo;
	@Autowired
	GenerateProposalRepo generateProsalRepo;
	@Autowired
	HttpConnection httpConnection;
	@Autowired
	BancsMiddleWareConstant props;
	@Autowired
	CreateCallback callback;
	@Autowired
	WhatsappUtil smsUtil;
	@Autowired
	BancsPaymentRepo paymetserv;
	@Autowired
	ProposalUtil proposalUtil;
	@Autowired
	ZohoService zohoService; 

//	@Autowired
//	ExtraEmiCollection extrEmilCollection;
	@Autowired
	UIApprovalCallBackThread createCallback;

	private static final Logger logger = LoggerFactory.getLogger(IssuePolicyService.class);

	public Boolean IssuePolicyGetData(String LeadId) {
		GenerateProposalEntity generateProposalEntity = generateProsalRepo.getProsalObject(LeadId);
		IssuePolicyRequest request = new IssuePolicyRequest();
		request.setServiceTransactionId(proposalUtil.getAlphaNumericRandomNumber());
		request.setBusinessChannel(props.getBussinesscode());
		request.setUserCode(props.getUsercode());
		request.setRoleCode(props.getRolecode());
		request.setProposalNumber(generateProposalEntity.getProposalNumber());

		ObjectMapper objectMapper = new ObjectMapper();
		Boolean issuePolicySuccess = false;
		String jsonData = null;
		ResponseObj resultobj = null;
		IssuePolicyResponse reqMap = new IssuePolicyResponse();
		try {
			String url = props.baseurl.concat(props.getIssuepolicy());
			jsonData = objectMapper.writeValueAsString(request);
			logger.info("[IssuePolicyService]*****" + jsonData);
			resultobj = httpConnection.getResponsefrmApi(url, jsonData, false, "ISSUEPOLICY");

			if (resultobj.getIsSuccess()) {
				reqMap = objectMapper.readValue(resultobj.getCoreResponse(), IssuePolicyResponse.class);
				if (reqMap.getErrorCode() == BancsConstant.ZERO_INT_0
						&& reqMap.getErrorDescription().equals(BancsConstant.ErrDescription)) {
					issuePolicySuccess = true;
					generateProposalEntity.setPolicyNumber(reqMap.getPolicyNumber());
					logger.info("[IssuePolicyService]*****" + resultobj.getCoreResponse());
					// callback.setApprovalData(paymentObject, jsonData, "");
					String clinetRequest = generateProposalEntity.getClientRequest();

//					ObjectMapper obj = new ObjectMapper();
//					ClientRequestRoot clientObject = obj.readValue(clinetRequest, ClientRequestRoot.class);
//
//					if ("700026".equals(clientObject.getObjPolicyEntryETT().getDivnCode())
//							&& "CO0000000262".equals(clientObject.getObjPolicyEntryETT().getIntMdryCode())) {
//						if (BancsConstant.Y.equals(clientObject.getObjPolicyEntryETT().getInstallmentYN())) {
//							extrEmilCollection.doTheExtraEmiColletion(LeadId, generateProposalEntity,
//									reqMap.getPolicyNumber());
//						}
//					}

				} else {
					generateProposalEntity.setPolicyNumber("");
					// callback.setApprovalData(paymentObject, jsonData, resultobj.getResponse());
				}
			} else {
				generateProposalEntity.setPolicyNumber("");
				// callback.setApprovalData(paymentObject, jsonData, resultobj.getResponse());
			}
			
			if(generateProposalEntity.getSourceSystem().equalsIgnoreCase("STAR_RENEWAL")) {
				logger.info("Renewal PA Zoho Call Started for Second Time");
				zohoService.addOnZohoCallBack(generateProposalEntity);
				logger.info("Renewal PA Zoho Call Ended for Second Time");
			}

			if (issuePolicySuccess) {
				try {
					// smsUtil.sendMsg(paymentObject.getLeadId(), reqMap.getPolicyNumber());

					/*
					 * FutureTask<String> callBackwhatsapp = new FutureTask<>( new
					 * WhatsappCallable(paymentObject.getLeadId(), reqMap.getPolicyNumber(),
					 * smsUtil)); WhatsappCallable.setCallBack(callBackwhatsapp);
					 */
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			resultobj.setIsSuccess(false);
			resultobj.setIsoccureEexcptionCathBlock(true);
			resultobj.setErroCodeDesc(e.getMessage());
			resultobj.setCoreResponse(null);
			e.printStackTrace();
		} finally {
			saveData(resultobj, jsonData, generateProposalEntity, reqMap, issuePolicySuccess);
//			FutureTask<String> callBackFuture = new FutureTask<>(new UIApprovalCallBackThread(generateProposalEntity,
//					jsonData, resultobj.getCoreResponse(), callback, null));
//			UIApprovalCallBackThread.setCallBack(callBackFuture);

			createCallback.UICallBackThread(generateProposalEntity, jsonData, resultobj.getCoreResponse(), null);

		}

		return issuePolicySuccess;
	}

	public void saveData(ResponseObj request, String jsonData, GenerateProposalEntity generateProposalEntity,
			IssuePolicyResponse reqMap, Boolean issuePolicySuccess) {
		IssuePolicyEntity issucodData = new IssuePolicyEntity();
		issucodData.setRequestId(request.getRequestId());
		issucodData.setProposalNumber(request.getProposalNumber());
		issucodData.setRequest(jsonData);
		issucodData.setResponse(request.getCoreResponse());
		issucodData.setLeadId(generateProposalEntity.getLeadId());
		String isSucccess = BancsConstant.FAIL;

		if (request.getIsSuccess() && reqMap.getErrorCode() == BancsConstant.ZERO_INT_0) {
			isSucccess = BancsConstant.SUCCESS;
			issucodData.setErrorCode(Integer.toString(reqMap.getErrorCode()));
			issucodData.setErrorDesc(reqMap.getErrorDescription());

		} else {
			if (request.getIsoccureEexcptionCathBlock()) {
				issucodData.setErrorDesc(request.getErroCodeDesc());
				issucodData.setStatus(BancsConstant.FAIL);

			} else {
				issucodData.setErrorCode(Integer.toString(reqMap.getErrorCode()));
				issucodData.setErrorDesc(reqMap.getErrorDescription());
			}
		}

		issucodData.setStatus(isSucccess);
		issucodData.setCreatedDate(new java.sql.Date(new java.util.Date().getTime()));
		issucodData.setUpdateDate(new java.sql.Date(new java.util.Date().getTime()));
		issucodData.setPolicyNumber(reqMap.getPolicyNumber());
		try {
			issuePolicyRepo.save(issucodData);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		logger.info("lead ID ****" + generateProposalEntity.getLeadId());
		GenerateProposalEntity prosalEntity = generateProsalRepo.getProsalObject(generateProposalEntity.getLeadId());
		prosalEntity.setPolicyNumber(reqMap.getPolicyNumber());

		if (request.getIsSuccess() && reqMap.getErrorCode() == BancsConstant.ZERO_INT_0) {
			prosalEntity.setPolicyErroDesc(BancsConstant.POLICY_CREATED_SUCCESS);
			prosalEntity.setPolicyStaus(BancsConstant.SUCCESS);
		} else if (request.getIsoccureEexcptionCathBlock()) {
			prosalEntity.setPolicyErroDesc(request.getErroCodeDesc());
			prosalEntity.setPolicyStaus(BancsConstant.FAIL);
		} else if (request.getIsSuccess() && !issuePolicySuccess) {
			prosalEntity.setPolicyErroDesc(request.getCoreResponse());
			prosalEntity.setPolicyStaus(BancsConstant.FAIL);
		}

		generateProsalRepo.save(prosalEntity);

	}

}
