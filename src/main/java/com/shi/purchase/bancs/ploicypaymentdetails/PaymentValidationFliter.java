package com.shi.purchase.bancs.ploicypaymentdetails;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.shi.purchase.bancs.entity.PaymentEntity;
import com.shi.purchase.bancs.entity.PaymentLogttbEntity;
import com.shi.purchase.bancs.repo.PaymentLogttbRepo;
import com.shi.purchase.bancs.repo.BancsPaymentRepo;
import com.shi.purchase.bancs.util.AmountValidationUtil;
import com.shi.purchase.bancs.util.ProccedPurchaseUtil;

@Component
public class PaymentValidationFliter {
	@Autowired
	PaymentLogttbRepo paymetlogttp;
	@Autowired
	AmountValidationUtil util;
	@Autowired
	BancsPaymentRepo paymentRepo;
	@Autowired
	ProccedPurchaseUtil proccedPuchaseUtil;

	private static final Logger logger = LoggerFactory.getLogger(PaymentValidationFliter.class);

	public PaymentEntity validateTheStarPayTransDetails(PaymentLogttbEntity paymentLogTable) {
		PaymentEntity paymenQutoIdResultobj = null;
		try {

			paymenQutoIdResultobj = util.doTheQuoteIdValidation(paymentLogTable);
			logger.info("QuoteValidation is ****" + paymenQutoIdResultobj.getIsValidationSuccess());

			if (paymenQutoIdResultobj.getIsValidationSuccess()) {
				SaveThePaymetSuccessResponse(paymenQutoIdResultobj);
			} else {
				SaveThePaymentFailureResponse(paymentLogTable, paymenQutoIdResultobj.getErrorDesc());
			}

		} catch (Exception e) {	
			e.printStackTrace();
		}
		return paymenQutoIdResultobj;

	}

	public void SaveThePaymetSuccessResponse(PaymentEntity paymenResultobj) {
		try {
			paymentRepo.save(paymenResultobj);

		} catch (Exception e) {
			// TODO: handle exception
		}
	}

	public void SaveThePaymentFailureResponse(PaymentLogttbEntity paymentLogTTBObj, String errorDesc) {
		try {
			paymentLogTTBObj.setErrorDesc(errorDesc);
			paymetlogttp.save(paymentLogTTBObj);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

}