package com.shi.purchase.bancs.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.entity.PaymentLogttbEntity;
import com.shi.purchase.bancs.partydetails.CreatPartyUtil;
import com.shi.purchase.bancs.repo.PaymentLogttbRepo;

@Component
public class ProccedPurchaseUtil {
	private static final Logger logger = LoggerFactory.getLogger(ProccedPurchaseUtil.class);
	@Autowired
	PaymentLogttbRepo paymetlogttp;
	@Autowired
	ObjectMapper obj;
	@Autowired
	CreatPartyUtil creatpartyUtil;
	PaymentLogttbEntity proccedPurchase;

	public PaymentLogttbEntity getProccedPurchaseobj1(String id) {
		logger.info("Enter the proccced Purchase Request table***" + id);
		PaymentLogttbEntity paymentLogTTBObj = null;
		try {
			paymentLogTTBObj = paymetlogttp.findById(Long.parseLong(id)).get();
			logger.info("first Lead id procced purchase data ***" + paymentLogTTBObj.getLeadId());
			logger.info("first Lead id procced purchase data ***" + paymentLogTTBObj.getId());

		} catch (Exception e) {
			e.printStackTrace();
		}

		return paymentLogTTBObj;

	}

}
