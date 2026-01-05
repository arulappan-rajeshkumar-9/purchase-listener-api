package com.shi.purchase.bancs.policycreation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.shi.purchase.bancs.CollectMultipleAmount.CollectMultipleRecepitService;
import com.shi.purchase.bancs.entity.PaymentEntity;
import com.shi.purchase.bancs.entity.PaymentLogttbEntity;
import com.shi.purchase.bancs.partydetails.SerachOrCreatParty;
import com.shi.purchase.bancs.ploicypaymentdetails.PaymentValidationFliter;
import com.shi.purchase.bancs.util.ProccedPurchaseUtil;

@Component
public class PaymentFirstFlow {
	private static final Logger logger = LoggerFactory.getLogger(PaymentFirstFlow.class);
	@Autowired
	PaymentValidationFliter paymentUtil;
	@Autowired
	SerachOrCreatParty searchOrCreatParty;
	@Autowired
	CollectMultipleRecepitService multiCollectService;
	@Autowired
	ProccedPurchaseUtil proccedPuchaseUtil;

	public void dopaymentFirstFlow(String id) {
		logger.info("*** Enterint the OnlyPaymentReceiptCreationFlow ****");
		Boolean isParyCratedSuccess = false;
		Boolean isMultipleCollectSuccess = false;
		try {
			/** initiate The Proceed PurchaseDetails **/

			/** 1) StarPayValidationCheck ***/

			PaymentLogttbEntity paymentLogTable = proccedPuchaseUtil.getProccedPurchaseobj1(id);
			PaymentEntity starPayTranVlidationRes = paymentUtil.validateTheStarPayTransDetails(paymentLogTable);
			logger.info("*** Enterint the OnlyPaymentReceiptCreationFlow Lead Id ****"+ paymentLogTable.getLeadId());
			logger.info(
					"*** is the StarypayValidation Success ****" + starPayTranVlidationRes.getIsValidationSuccess());
			if (starPayTranVlidationRes.getIsValidationSuccess()) {
				/** 2) createParty ***/
				isParyCratedSuccess = searchOrCreatParty.createParty(id, paymentLogTable);
			}
			logger.info("*** is the isParyCratedSuccess Success ****" + isParyCratedSuccess);
			if (isParyCratedSuccess) {
				/** 3 Scroll-GenerateTheRecipt ***/
				isMultipleCollectSuccess = multiCollectService
						.getCollectPremiumData(starPayTranVlidationRes.getQuoteId(), paymentLogTable);
			}
			logger.info("*** is the isMultipleCollectSuccess Success ****" + isMultipleCollectSuccess);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {

		}
	}

}
