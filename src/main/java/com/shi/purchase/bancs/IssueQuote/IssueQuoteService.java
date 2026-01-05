package com.shi.purchase.bancs.IssueQuote;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.entity.IssueQuutoEntity;
import com.shi.purchase.bancs.entity.NSTPEntityData;
import com.shi.purchase.bancs.issuePolicy.IssuePolicyService;
import com.shi.purchase.bancs.policycreation.CreateCallback;
import com.shi.purchase.bancs.policycreation.UIApprovalCallBackThread;
import com.shi.purchase.bancs.repo.BancsPaymentRepo;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;
import com.shi.purchase.bancs.repo.IssueQoteRepo;
import com.shi.purchase.bancs.repo.NSTPRepo;
import com.shi.purchase.bancs.repo.PaymetQuoteDetailsRepo;
import com.shi.purchase.bancs.responseDto.IssueQuoteResponse;
import com.shi.purchase.bancs.retry.BancsRetryUtil;
import com.shi.purchase.bancs.updatepolicyperiod.updatePolicyPeriodService;
import com.shi.purchase.bancs.util.HttpConnection;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.bancs.util.ResponseObj;
import com.shi.purchase.constant.BancsConstant;
import com.shi.purchase.constant.BancsMiddleWareConstant;

@Component
public class IssueQuoteService {

	@Autowired
	IssueQoteRepo issueQutorepo;
	@Autowired
	GenerateProposalRepo generateProsalRepo;
	@Autowired
	NSTPRepo nstpRepo;
	@Autowired
	BancsMiddleWareConstant props;

	private static final Logger logger = LoggerFactory.getLogger(IssueQuoteService.class);
	@Autowired
	HttpConnection httpConnection;

	@Autowired
	CreateCallback callback;

	@Autowired
	PaymetQuoteDetailsRepo quoteValidationRepo;

	@Autowired
	BancsPaymentRepo paymenthisRepo;

	BancsPaymentRepo paymetserv;

	@Autowired
	IssuePolicyService issuePolicyService;

	@Autowired
	ProposalUtil proposalUtil;

	@Autowired
	PolicyDateUpdate policyDateUpdateUtil;
	@Autowired
	updatePolicyPeriodService updatePolicyService;

	@Autowired
	ObjectMapper objectMapper;

	@Autowired
	BancsRetryUtil retryutil;
	@Autowired
	PolicyDateUpdate updatepolicy;
	@Autowired
	UIApprovalCallBackThread createCallback;

	public Boolean getPloicyIssueQuoteData(String LeadId) {
		Boolean issquoteSuccess = false;
		try {

			GenerateProposalEntity generateProposalEntity = generateProsalRepo.getProsalObject(LeadId);
			logger.info("IssueQuoteService start****");

			try {
				String isPolicyDateUpdateReq = updatepolicy.ispolicyDateUpdateRequired(generateProposalEntity);
				
				logger.info("IssueQuoteService.getPloicyIssueQuoteData(), isPolicyDateUpdateReq :{}",isPolicyDateUpdateReq);
				
				if (isPolicyDateUpdateReq!=null) {
					
					logger.info("IssueQuoteService ***** from inside update proposl");
					
					issquoteSuccess = updatepolicy.doPolicyUpdateDate(generateProposalEntity,isPolicyDateUpdateReq);

					logger.info("IssueQuoteService.getPloicyIssueQuoteData(), issquoteSuccess :{}",issquoteSuccess);
					if(issquoteSuccess) {
						
						logger.info("IssueQuoteService.getPloicyIssueQuoteData(), policyDateUpdate API called after issue quote API going to call!...");
						issquoteSuccess=  DotheIssueQuote(generateProposalEntity.getLeadId(), generateProposalEntity);  
					}
					
					logger.info("IssueQuoteService.getPloicyIssueQuoteData(), issquoteSuccess :{}",issquoteSuccess);
				} else {
					issquoteSuccess = DotheIssueQuote(LeadId, generateProposalEntity);
				}
			} catch (Exception e) {
				e.printStackTrace();
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return issquoteSuccess;
	}

	public Boolean DotheIssueQuote(String LeadId, GenerateProposalEntity generateProposalEntity) {

		IssueQuoteRequest request = new IssueQuoteRequest();
		request.setServiceTransactionId(proposalUtil.getAlphaNumericRandomNumber());
		request.setBusinessChannel(props.getBussinesscode());
		request.setUserCode(props.getUsercode());
		request.setRoleCode(props.getRolecode());
		request.setProposalNumber(generateProposalEntity.getProposalNumber());
		Boolean isIssueCodeSuccess = false;
		String jsonData = null;
		ResponseObj resultobj = null;
		IssueQuoteResponse reqMap = new IssueQuoteResponse();

		try {

			String url = props.getBaseurl().concat(props.getIssuequote());
			jsonData = objectMapper.writeValueAsString(request);
			resultobj = httpConnection.getResponsefrmApi(url, jsonData, false, "ISSUEQUOTETIMEOUT");

			if (resultobj.getIsSuccess()) {
				reqMap = objectMapper.readValue(resultobj.getCoreResponse(), IssueQuoteResponse.class);
				if (reqMap.getErrorCode().equals(BancsConstant.ZERO_STRING_0)
						&& reqMap.getErrorDescription().equals(BancsConstant.ErrDescription)) {
					isIssueCodeSuccess = true;
					resultobj.setErroCodeDesc(reqMap.getErrorDescription());
				} else {
					resultobj.setErroCodeDesc(reqMap.getErrorDescription());
					isIssueCodeSuccess = false;
					// callback.setApprovalData(paymentObject, jsonData, resultobj.getResponse());
				}
			} else {
				// callback.setApprovalData(paymentObject, jsonData, resultobj.getResponse());
				isIssueCodeSuccess = false;
			}

		} catch (Exception e) {
			// TODO Auto-generated catch block
			resultobj.setIsSuccess(false);
			resultobj.setIsoccureEexcptionCathBlock(true);
			resultobj.setErroCodeDesc(e.getMessage());
			resultobj.setCoreResponse(null);

			e.printStackTrace();
		} finally {

			saveData(generateProposalEntity, jsonData, resultobj, reqMap, isIssueCodeSuccess);
			if (reqMap != null) {
				String nstp = reqMap.getNSTP();
				// putting the failure retry message
				if (!BancsConstant.Y.equals(nstp) && !isIssueCodeSuccess) {
					retryutil.insertRetry(BancsConstant.ISSUEQuote, reqMap.getErrorDescription(),
							generateProposalEntity.getLeadId(), generateProposalEntity.getRequestId());
				}
			}
			String nstp = reqMap.getNSTP();
			if (!isIssueCodeSuccess) {

				createCallback.UICallBackThread(generateProposalEntity, jsonData, resultobj.getCoreResponse(), nstp);

			}

		}

		return isIssueCodeSuccess;

	}

	public void saveData(GenerateProposalEntity generateProposalEntity, String jsonData, ResponseObj resultobj,
			IssueQuoteResponse issueQuteResponse, Boolean isIssueCodeSuccess) {

		IssueQuutoEntity issucodData = new IssueQuutoEntity();
		issucodData.setRequestId(generateProposalEntity.getRequestId());
		issucodData.setPolicyNumber(generateProposalEntity.getProposalNumber());
		issucodData.setRequest(jsonData);
		issucodData.setLeadId(generateProposalEntity.getLeadId());
		issucodData.setResponse(resultobj.getCoreResponse());
		issucodData.setErrorCode(Integer.toString(resultobj.getErrorCode()));
		issucodData.setErrorDesc(resultobj.getErroCodeDesc());

		String isSucccess = BancsConstant.FAIL;
		if (resultobj.getIsSuccess() && issueQuteResponse.getErrorCode().equals(BancsConstant.ZERO_STRING_0)) {
			isSucccess = BancsConstant.SUCCESS;
		}
		issucodData.setStatus(isSucccess);
		issucodData.setCreatedDate(new java.sql.Date(new java.util.Date().getTime()));
		issucodData.setUpdateDate(new java.sql.Date(new java.util.Date().getTime()));
		GenerateProposalEntity prosalEntity = generateProsalRepo.getProsalObject(generateProposalEntity.getLeadId());
		if (resultobj.getIsoccureEexcptionCathBlock()) {
			prosalEntity.setPolicyErroDesc(resultobj.getErroCodeDesc());
		} else if (resultobj.getIsSuccess() && !isIssueCodeSuccess) {
			prosalEntity.setPolicyErroDesc(resultobj.getCoreResponse());
		}
		String Nstp = issueQuteResponse.getNSTP();

		logger.info("is Nstpdata****" + Nstp);

		if (!StringUtils.isEmpty(Nstp) && BancsConstant.Y.equals(Nstp)) {
			issucodData.setIsNSTP(issueQuteResponse.getNSTP());
			logger.info("is Nstpdata****" + Nstp);
			prosalEntity.setPolicyErroDesc(resultobj.getCoreResponse());
			prosalEntity.setIsNSTP(Nstp);

			saveNSTPData(generateProposalEntity.getProposalNumber(), prosalEntity);
		}
		prosalEntity.setIssueQutotedStatus(isSucccess);
		generateProsalRepo.save(prosalEntity);
		try {
			issueQutorepo.save(issucodData);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	public void saveNSTPData(String propsoalNumber, GenerateProposalEntity prosalEntity) {
		NSTPEntityData data = new NSTPEntityData();
		data.setIS_PatchCompleted(BancsConstant.N);
		data.setProposalNumber(propsoalNumber);
		data.setErrorDesc("");
		data.setStatus(BancsConstant.I);
		data.setLeadId(prosalEntity.getLeadId());
		data.setProductId(prosalEntity.getProductCode());
		data.setCreatedDate(new java.sql.Date(new java.util.Date().getTime()));
		data.setUpdateDate(new java.sql.Date(new java.util.Date().getTime()));
		try {
			nstpRepo.save(data);
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

}
