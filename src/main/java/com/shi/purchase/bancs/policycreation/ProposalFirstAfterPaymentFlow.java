package com.shi.purchase.bancs.policycreation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.shi.purchase.bancs.CollectMultipleAmount.CollectMultipleRecepitService;
import com.shi.purchase.bancs.IssueQuote.IssueQuoteService;
import com.shi.purchase.bancs.IssueQuote.PolicyDateUpdate;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.entity.PaymentEntity;
import com.shi.purchase.bancs.entity.PaymentLogttbEntity;
import com.shi.purchase.bancs.ploicypaymentdetails.PaymentValidationFliter;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;
import com.shi.purchase.bancs.util.AmountValidationUtil;
import com.shi.purchase.bancs.util.ProccedPurchaseUtil;

@Component
public class ProposalFirstAfterPaymentFlow {
	private static final Logger logger = LoggerFactory.getLogger(ProposalFirstAfterPaymentFlow.class);
	@Autowired
	AmountValidationUtil amtValidationUtil;
	@Autowired
	GenerateProposalRepo generateProsalrepo;
	@Autowired
	ProccedPurchaseUtil proccedPuchaseUtil;
	@Autowired
	PaymentValidationFliter paymentUtil;
	@Autowired
	CollectMultipleRecepitService multiCollectService;
	@Autowired
	PolicyIssueQuote policyissueQuote;

	@Autowired
	PolicyDateUpdate updatepolicy;
	
	@Autowired
	private IssueQuoteService issueQuoteService;
	
	public void doProposalFirst(String id) {
		logger.info("ProposalFirstFlow********start");
		try {

			Boolean isMultipleCollectSuccess = false;
			PaymentLogttbEntity proccedPuchaseRequest = proccedPuchaseUtil.getProccedPurchaseobj1(id);

			GenerateProposalEntity generateProposalObj = generateProsalrepo
					.getProsalObject(proccedPuchaseRequest.getLeadId());

			PaymentEntity starPayTranVlidationRes = paymentUtil.validateTheStarPayTransDetails(proccedPuchaseRequest);
			logger.info("starPayTranVlidationRes ********" + starPayTranVlidationRes.getIsValidationSuccess());
			if (starPayTranVlidationRes.getIsValidationSuccess()) {
				isMultipleCollectSuccess = multiCollectService
						.getCollectPremiumData(starPayTranVlidationRes.getQuoteId(), proccedPuchaseRequest);
			}
			logger.info("isMultipleCollectSuccess ********" + isMultipleCollectSuccess);
			if (isMultipleCollectSuccess) {
				Thread.sleep(6000);
				Boolean isAmountValid = amtValidationUtil.doamountValidation(generateProposalObj,
						proccedPuchaseRequest);
				logger.info("isAmountValid ********start" + isAmountValid);
				if (isAmountValid) {

					String isPolicyDateUpdateReq = updatepolicy.ispolicyDateUpdateRequired(generateProposalObj);
					
					logger.info("isAmountValid ********start" + isAmountValid);
					
					if (isPolicyDateUpdateReq != null) {
						
						logger.info("ProposalFirstAfterPaymentFlow.doProposalFirst(), doProposalFirst :{}",isPolicyDateUpdateReq);
						
						Boolean issquoteSuccess = updatepolicy.doPolicyUpdateDate(generateProposalObj, isPolicyDateUpdateReq);
						
						logger.info("ProposalFirstAfterPaymentFlow.doProposalFirst(), issquoteSuccess :{}",issquoteSuccess);
						if(issquoteSuccess) {
							
							logger.info("ProposalFirstAfterPaymentFlow.doProposalFirst(), policyDateUpdate API called after issue quote API going to call!...");
							issquoteSuccess = issueQuoteService.DotheIssueQuote(generateProposalObj.getLeadId(), generateProposalObj);
						}
					}

					policyissueQuote.doIssuePolicy(generateProposalObj);
					// kafkaProducer.doPolicyIssue(leadId);
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {

		}
	}

}
