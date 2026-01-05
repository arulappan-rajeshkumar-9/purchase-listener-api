package com.shi.purchase.bancs.policycreation;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.shi.purchase.bancs.CollectMultipleAmount.CollectMultipleRecepitService;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.entity.PaymentEntity;
import com.shi.purchase.bancs.entity.PaymentLogttbEntity;
import com.shi.purchase.bancs.partydetails.SerachOrCreatParty;
import com.shi.purchase.bancs.ploicypaymentdetails.PaymentValidationFliter;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;
import com.shi.purchase.bancs.util.AmountValidationUtil;
import com.shi.purchase.bancs.util.ProccedPurchaseUtil;

@Component
public class RetryPaymetFlow {
	private static final Logger logger = LoggerFactory.getLogger(RetryPaymetFlow.class);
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
	SerachOrCreatParty searchOrCreatParty;

	public Boolean doThePayment(String id, String proposalNumber) {
		logger.info("RetryPaymetFlow********start");
		Boolean isMultipleCollectSuccess = false;
		try {
			Boolean isParyCratedSuccess = false;
		
			PaymentLogttbEntity proccedPuchaseRequest = proccedPuchaseUtil.getProccedPurchaseobj1(id);
			GenerateProposalEntity generateProposalObj = generateProsalrepo
					.getProsalObject(proccedPuchaseRequest.getLeadId());
			Boolean isAmountValid = true;

			if (StringUtils.isNotBlank(proposalNumber)) {
				isAmountValid = amtValidationUtil.doamountValidation(generateProposalObj, proccedPuchaseRequest);
			}
			logger.info("RetryPaymetFlow isAmountValid ********start" + isAmountValid);
			if (isAmountValid) {
				PaymentEntity starPayTranVlidationRes = paymentUtil
						.validateTheStarPayTransDetails(proccedPuchaseRequest);
				logger.info("RetryPaymetFlow starPayTranVlidationRes ********"
						+ starPayTranVlidationRes.getIsValidationSuccess());
				if (starPayTranVlidationRes.getIsValidationSuccess()) {

					/** 2) createParty ***/
					isParyCratedSuccess = searchOrCreatParty.createParty(id, proccedPuchaseRequest);

				}
				if (isParyCratedSuccess) {

					isMultipleCollectSuccess = multiCollectService
							.getCollectPremiumData(starPayTranVlidationRes.getQuoteId(), proccedPuchaseRequest);
				}
				logger.info("RetryPaymetFlow isMultipleCollectSuccess ********" + isMultipleCollectSuccess);

			} else {
				logger.info("RetryPaymetFlow isAmountValid ********failed" + isAmountValid);
				logger.info("RetryPaymetFlow isAmountValid ********insufficent" + isAmountValid);
				// star Pay Validation Failed

			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {

		}
		return isMultipleCollectSuccess;
	}

}
