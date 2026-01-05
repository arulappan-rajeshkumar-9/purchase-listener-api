package com.shi.purchase.bancs.retry;

import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shi.purchase.bancs.CollectMultipleAmount.CollectMultipleRecepitService;
import com.shi.purchase.bancs.ckycDto.BancsCKYC;
import com.shi.purchase.bancs.entity.BancsRetryEntity;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.entity.PaymentEntity;
import com.shi.purchase.bancs.entity.PaymentLogttbEntity;
import com.shi.purchase.bancs.entity.ProsalHistoryEntity;
import com.shi.purchase.bancs.generateProsal.GenerateProposal;
import com.shi.purchase.bancs.ploicypaymentdetails.PaymentValidationFliter;
import com.shi.purchase.bancs.policycreation.PolicyIssueQuote;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.repo.BancsPaymentRepo;
import com.shi.purchase.bancs.repo.BancsRetryRepo;
import com.shi.purchase.bancs.repo.CollectPremiunRepo;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;
import com.shi.purchase.bancs.repo.PaymentLogttbRepo;
import com.shi.purchase.bancs.repo.ProsalHistoryRepo;
import com.shi.purchase.bancs.uploaddocumentDetails.DocumentDetailService;
import com.shi.purchase.bancs.util.PIIDecryption;
import com.shi.purchase.bancs.util.ProccedPurchaseUtil;
import com.shi.purchase.constant.BancsConstant;
import com.shi.purchase.controller.KafkaProducer;

@Component
public class BancsRetry {

	@Autowired
	BancsRetryRepo bancsRetryRepo;
	@Autowired
	GenerateProposal generateProposal;
	@Autowired
	BancsCKYC ckycUtil;
	@Autowired
	DocumentDetailService documentService;
	@Autowired
	GenerateProposalRepo generateProsalRepo;
	@Autowired
	ProccedPurchaseUtil proccedPuchaseUtil;
	@Autowired
	PaymentValidationFliter paymentUtil;
	@Autowired
	BancsPaymentRepo paymentRepo;
	@Autowired
	CollectMultipleRecepitService collectpremium;
	@Autowired
	PolicyIssueQuote policyissueQuote;
	@Autowired
	KafkaProducer kafkaRetry;

	@Autowired
	ProsalHistoryRepo prosalHistoryRepo;
	@Autowired
	PaymentLogttbRepo paymetlogttp;
	@Autowired
	CollectPremiunRepo collectPremiunRepo;
	
	private static final Logger logger = LoggerFactory.getLogger(BancsRetry.class);
	
	private ObjectMapper om = new ObjectMapper();
	
	@Autowired	
	private PIIDecryption piiDecryption;

	public void doRetry(List<BancsRetryEntity> bancsRetryList) {
		
		if(bancsRetryList==null) {
			
			bancsRetryList = bancsRetryRepo.getRetryList();
		}

		logger.info("BancsRetry.doRetry(), bancs retry list :{}",bancsRetryList.size());
		
		for (BancsRetryEntity bancsRetryEntity : bancsRetryList) {
			
			try {

				GenerateProposalEntity generateProposalEntiy = null;
				ClientRequestRoot clientobject = null;
				String isGenerateProposalRetry = bancsRetryEntity.getIsGenprierateProposalSuccess();
				String proposalRequestId = bancsRetryEntity.getClientRequestid();
				
				if (StringUtils.isNotBlank(proposalRequestId) && StringUtils.isEmpty(isGenerateProposalRetry)) {
					
					ProsalHistoryEntity propsoalReq = prosalHistoryRepo.findById(Long.parseLong(proposalRequestId)).get();

					if (propsoalReq != null && !bancsRetryEntity.getLeadId().equals(propsoalReq.getLeadId())) {
						logger.info("BancsRetry.doRetry(), generate Proposal stopped request id is wrong " + bancsRetryEntity.getClientRequestid()+ " for this Lead id " + bancsRetryEntity.getLeadId());
						break;
					}
				}

				logger.info("BancsRetry.doRetry(), isGenerateProposalRetry status :{}",isGenerateProposalRetry);
				
				if (StringUtils.isNotBlank(isGenerateProposalRetry)&& BancsConstant.FAIL.equals(isGenerateProposalRetry)) {
					
					generateProposalEntiy = generateProposal.creatPolicy(bancsRetryEntity.getClientRequestid());
				}
				// suppling the generate proposal
				if (generateProposalEntiy == null) {
					
					generateProposalEntiy = generateProsalRepo.getProsalObject(bancsRetryEntity.getLeadId());

					clientobject = om.readValue(getDecryptData(generateProposalEntiy.getClientRequest()), ClientRequestRoot.class);
				}

				String isCkycSuccess = bancsRetryEntity.getIsCkycSuccess();
				logger.info("BancsRetry.doRetry(), isCkycSuccess :{}",isCkycSuccess);
				
				if (StringUtils.isNotBlank(isCkycSuccess) && BancsConstant.FAIL.equals(isCkycSuccess)) {
					
					if (generateProposalEntiy != null) {
						
						Boolean isckycSuccess = ckycUtil.submitNewckycFrom(generateProposalEntiy, clientobject);
						logger.info("BancsRetry.doRetry(), isckycSuccess :{}",isckycSuccess);
					}

					logger.info("BancsRetry.doRetry(), generate proposal Null failed");
				}

				String isdocUploadSuccess = bancsRetryEntity.getIsdocUploadSuccess();
				logger.info("BancsRetry.doRetry(), isdocUploadSuccess :{}",isdocUploadSuccess);
				
				if (StringUtils.isNotBlank(isdocUploadSuccess) && BancsConstant.FAIL.equals(isdocUploadSuccess)) {
					
					documentService.uploadDocument(generateProposalEntiy, clientobject);
				} else {

					logger.info("BancsRetry.doRetry(), documentUpload failed due to generate proposal is null");
				}

				// collectpreium -retry
				String collectPreiumProposalRetry = bancsRetryEntity.getIsCollectPreiumSuccess();

				logger.info("BancsRetry.doRetry(), collectPreiumProposalRetry :{}", collectPreiumProposalRetry);
				
				if (StringUtils.isNotBlank(collectPreiumProposalRetry)&& BancsConstant.FAIL.equals(collectPreiumProposalRetry)) {

					PaymentLogttbEntity paymentLogTable = proccedPuchaseUtil.getProccedPurchaseobj1(bancsRetryEntity.getPaymentrequestId());
					
					if (!generateProposalEntiy.getLeadId().equals(paymentLogTable.getLeadId())) {
						
						logger.info("BancsRetry.doRetry(), generate Proposal stoped request id is wrong " + bancsRetryEntity.getPaymentrequestId()+ " for paymentLogTable this Lead id " + paymentLogTable.getLeadId());
						break;
					}

					PaymentEntity quoteIdDetails = paymentRepo.getQuoteId(paymentLogTable.getQuoteId());
					
					if (quoteIdDetails != null && quoteIdDetails.getIsValidationSuccess()) {
						
						collectpremium.getCollectPremiumData(paymentLogTable.getQuoteId(), paymentLogTable);
					} else {
						
						PaymentEntity starPayTranVlidationRes = paymentUtil.validateTheStarPayTransDetails(paymentLogTable);

						logger.info("BancsRetry.doRetry(), starPayTranVlidationRes :{}",starPayTranVlidationRes.getIsValidationSuccess());
						
						if (starPayTranVlidationRes.getIsValidationSuccess()) {
							
							collectpremium.getCollectPremiumData(paymentLogTable.getQuoteId(), paymentLogTable);
						}
					}
				}
				String issueQuote = bancsRetryEntity.getIsIssueQuoteSuccess();
				logger.info("BancsRetry.doRetry(), issueQuote :{}",issueQuote);
				
				if (StringUtils.isNotBlank(issueQuote) && BancsConstant.FAIL.equals(issueQuote)) {

					try {
						kafkaRetry.doTheissueQuote(generateProposalEntiy.getLeadId());
					} catch (Exception e) {
						e.printStackTrace();
						continue;
					}
				}
				
				String issuePolicy = bancsRetryEntity.getIsIssuePolicySuccess();
				
				if (StringUtils.isNotBlank(issuePolicy) && BancsConstant.FAIL.equals(issuePolicy)) {
					try {
						kafkaRetry.doPolicyIssue(generateProposalEntiy.getLeadId());
					} catch (Exception e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
						continue;
					}
				}
			} catch (Exception e) {
				
				logger.error("BancsRetry.getDecryptData(), message :{} - strackTrace :{}",e.getMessage(),e.getStackTrace());
				e.printStackTrace();
				continue;
			}
		}
	}
	
	private String getDecryptData(String clientRequest) {
		
    	logger.info("BancsRetry.getDecryptData(), clientRequest :{}",clientRequest);
    		
    	try {
    			
    		ObjectNode objectNode = piiDecryption.getGenerateProposalClientRequestDecrptData(clientRequest);
    		return objectNode.toString();
    	} catch (Exception ex) {
    		logger.error("BancsRetry.getDecryptData(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
    		return clientRequest;
    	}
    }
}