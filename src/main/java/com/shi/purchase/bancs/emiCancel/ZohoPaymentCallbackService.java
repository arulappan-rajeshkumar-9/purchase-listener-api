package com.shi.purchase.bancs.emiCancel;

import java.util.ArrayList;
import java.util.Base64;
import java.util.Objects;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.shi.purchase.bancs.entity.CancelEmiEntity;
import com.shi.purchase.bancs.entity.EmiPaymentStatusToCRM;
import com.shi.purchase.bancs.repo.EmiPaymentStatusToCRMRepo;
import com.shi.purchase.bancs.util.PIIDecryption;
import com.shi.purchase.controller.AppConstants;
import com.shi.purchase.staremi.ZohoService;
import com.shi.purchase.staremipojo.ZohoEMIDataEtt;
import com.shi.purchase.staremipojo.ZohoPojoAutoDebit;

@Service
public class ZohoPaymentCallbackService {

	private static final Logger log = LoggerFactory.getLogger(ZohoPaymentCallbackService.class);
	
	final int MOBILE_LENGTH_THRESHOLD = 20;

	@Autowired
	EmiPaymentStatusToCRMRepo emiPayRepo;

	@Autowired
	ZohoService zohoserv;
	
	@Autowired
	PIIDecryption piiDecryption;

	public CancelEmiEntity paymentSuccessCallbackZoho(CancelEmiEntity ett) {
		log.info("Zoho Payment success callback starts...");

		try {
			String tokenId = getDecrptedToken(ett);
			EmiPaymentStatusToCRM paymentReq = prepareStatusToCrmEntity(ett);
			if (tokenId != null && tokenId != "") {
				Long payid = emiPayRepo.save(paymentReq).getId();
				ZohoEMIDataEtt zohoPojoEMIEtt = preparePaymentCallbackToCrm(ett, tokenId);
				zohoserv.autoDebitInfoCallback(zohoPojoEMIEtt, payid, "PUT");
				ett.setErrorDesc(AppConstants.ZOHO_CALLBACK_SUCCESS);
			} else {
				log.info("Token id is Empty... Zoho callback Failed...");
				ett.setErrorDesc(AppConstants.ZOHO_CALLBACK_FAILURE);
				paymentReq.setStatus(AppConstants.STATUS_FAILURE);
				paymentReq.setError_desc("Token not available");
				emiPayRepo.saveAndFlush(paymentReq);
			}
		} catch (Exception e) {
			log.info("Error occured during Zoho callback send {}", e.getMessage());
			ett.setErrorDesc(AppConstants.ZOHO_CALLBACK_FAILURE);
		}
		return ett;
	}

	public String getDecrptedToken(CancelEmiEntity cancelEmiEtt) {
		String token = "";
		if (cancelEmiEtt != null) {
			String urlQuery = cancelEmiEtt.getUrlQuery();
			JSONObject jsonObj = new JSONObject(urlQuery);
			String encryptToken = jsonObj.optString("ptoken") != null ? jsonObj.optString("ptoken").toString() : "";
			byte[] decodedBytes = Base64.getDecoder().decode(encryptToken);
			token = new String(decodedBytes);
		} else {
			log.info("Decrypt Token not found");
		}
		log.info("ptoken=={}", token);
		return token;
	}

	private EmiPaymentStatusToCRM prepareStatusToCrmEntity(CancelEmiEntity ett) {
		EmiPaymentStatusToCRM paymentReq = new EmiPaymentStatusToCRM();
		paymentReq.setAmount(Integer.toString(ett.getAmount()));
		paymentReq.setInstNo(Integer.toString(ett.getInstallmentNo()));
		paymentReq.setOrderId(ett.getOrderId());
		paymentReq.setPolicyNo(ett.getPolicyNo());
		paymentReq.setTransId(ett.getTransId());
		paymentReq.setSourceSystem(ett.getSourceSystem());
		return paymentReq;
	}

	private ZohoEMIDataEtt preparePaymentCallbackToCrm(CancelEmiEntity ett, String tokenId) {
		ZohoPojoAutoDebit zohoReq = new ZohoPojoAutoDebit();
		JSONObject emiReqts = new JSONObject(ett.getRequestPayload());
		log.info("emiReqts :: {}", emiReqts);
		zohoReq.setId(tokenId);
		zohoReq.setCamspay_Refno(ett.getOriginalTransId());
		zohoReq.setCard_Type(ett.getCardType());
		zohoReq.setEmail(emiReqts.optString("customerMail"));
		zohoReq.setMobile(emiReqts.optString("customerMobile"));
		zohoReq.setInstallment_Number(Integer.toString(ett.getInstallmentNo()));
		zohoReq.setPolicy_Number(ett.getPolicyNo());
		zohoReq.setReceipt_Number("");
		zohoReq.setTransaction_Date(ett.getPaymentDate());
		zohoReq.setTransaction_Payment_Type(ett.getCardType());
		zohoReq.setTransaction_Id(ett.getOrderId());
		zohoReq.setPayby_Type(AppConstants.DIRECT_EMI_LINK);
		zohoReq.setPayment_Status("Payment Success");
		zohoReq.setAmount(Integer.toString(ett.getAmount()));
		zohoReq.setPaid_Amount(Integer.toString(ett.getAmount()));
		zohoReq.setPayment_Description("Success");
		zohoReq.setCore_API_Error_Desc("");
		ArrayList<ZohoPojoAutoDebit> zohoPojoEmi = new ArrayList<>();
		zohoPojoEmi.add(zohoReq);
		ZohoEMIDataEtt zohoPojoEMIEtt = new ZohoEMIDataEtt();
		zohoPojoEMIEtt.setData(zohoPojoEmi);
		return zohoPojoEMIEtt;
	}

}
