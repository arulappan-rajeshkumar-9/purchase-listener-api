package com.shi.purchase.staremi;

import java.util.ArrayList;

import javax.xml.soap.MessageFactory;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.controller.AppConstants;
import com.shi.purchase.model.entity.ResponseDet;
import com.shi.purchase.staremipojo.ZohoEMIFailure;
import com.shi.purchase.staremipojo.ZohoPojoAutoDebitMandate;
import com.shi.purchase.utility.PurchaseUtility;

@Component
public class StaremiService {
	private static final Logger logger = LoggerFactory.getLogger(StaremiService.class);

	MessageFactory messageFactory;

	@Value("${shi.purchase.installment-url}")
	private String installmentUrl;

	@Value("${shi.purchase.core.api-url}")
	private String coreApiUrl;

	@Value("${shi.purchase.payment-url}")
	private String paymentsUrl;

	@Autowired
	StaremiFailureRepo staremiRepo;

	@Autowired
	InstallmentReceiptRepo installmentRepo;

	@Autowired
	ZohoService zohoserv;

	@Autowired
	PurchaseUtility purchaseUtility;

	@Autowired
	ObjectMapper obj;

	public void zohoPaymentHisMandate(String id) {
		StaremiFailure emiEtt = staremiRepo.getReferenceById(Long.parseLong(id));
		JSONObject emiReqts = new JSONObject(emiEtt.getRequestPayload());
		ZohoPojoAutoDebitMandate zohoReq = new ZohoPojoAutoDebitMandate();
		zohoReq.setEmail(emiReqts.get("customerMail").toString());
		zohoReq.setMobile(emiReqts.get("customerMobile").toString());
		zohoReq.setInstallment_Number(emiEtt.getInstallmentNo());
		zohoReq.setPolicy_Number(emiEtt.getPolicyNo());
		zohoReq.setTransaction_Id(emiEtt.getOrderId());
		zohoReq.setPayby_Type("Auto Debit EMI");
		if (emiReqts.get("status").toString().equals("FAILED")) {
			zohoReq.setStatus("FAILED");
		} else {
			zohoReq.setStatus("Success");
		}
		zohoReq.setStage(emiReqts.get("stage").toString());
		zohoReq.setPayment_Status("Payment Failure");
		zohoReq.setAmount(emiEtt.getAmount());
		zohoReq.setPayment_Description(emiReqts.get("failureReason").toString());
		if (emiReqts.get("pgLink").toString().equals("null") || emiReqts.get("pgLink").toString() == null) {
			zohoReq.setPayment_Link("");
		} else {
			zohoReq.setPayment_Link(emiReqts.get("pgLink").toString());
		}
		ArrayList<ZohoPojoAutoDebitMandate> zohoPojoEmi = new ArrayList<>();
		zohoPojoEmi.add(zohoReq);
		ZohoEMIFailure zohoPojoEMIEtt = new ZohoEMIFailure();
		zohoPojoEMIEtt.setData(zohoPojoEmi);
		zohoserv.zohoPaymentMandate(zohoPojoEMIEtt, String.valueOf(emiEtt.getId()));
	}

	public void receiveMandateFailure(String installmentsMessage) {
		try {
			StaremiFailure emi = obj.readValue(installmentsMessage, StaremiFailure.class);
			emi.setRequestPayload(installmentsMessage);
			emi.setRequestDate(new java.sql.Date(new java.util.Date().getTime()));
			emi.setStatus(AppConstants.PENDING);
			Long id = staremiRepo.save(emi).getId();
			zohoPaymentHisMandate(String.valueOf(id));
			logger.info("receiveMandateFailure completed for ID {}", id);
		} catch (Exception e) {
			logger.error("Unexpected error in receiveMandateFailure :: {} :: {}", e.getMessage(), e.getStackTrace());
		}
	}
}
