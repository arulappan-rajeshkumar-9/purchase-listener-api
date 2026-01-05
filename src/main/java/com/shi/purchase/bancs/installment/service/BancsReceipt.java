package com.shi.purchase.bancs.installment.service;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.emiCancel.CancelEmiService;
import com.shi.purchase.bancs.entity.EmiPaymentStatusToCRM;
import com.shi.purchase.bancs.entity.StarEmiBancsEntity;
import com.shi.purchase.bancs.entity.StarEmiBancsStatus;
import com.shi.purchase.bancs.installment.req.PostMandateCollectionReq;
import com.shi.purchase.bancs.installment.res.SaveMandateCollectionRes;
import com.shi.purchase.bancs.repo.BancsEMIResponseRepo;
import com.shi.purchase.bancs.repo.EmiPaymentStatusToCRMRepo;
import com.shi.purchase.bancs.repo.StarEmiBancsStatusRepo;
import com.shi.purchase.bancs.repo.StarInstallmentBancsRepo;
import com.shi.purchase.bancs.util.PIIDecryption;
import com.shi.purchase.controller.AppConstants;
import com.shi.purchase.staremi.ZohoService;
import com.shi.purchase.staremipojo.ZohoPojo;
import com.shi.purchase.staremipojo.ZohoPojoData;

@Service
public class BancsReceipt {

	final int MOBILE_LENGTH_THRESHOLD = 20;

	@Autowired
	StarInstallmentBancsRepo bancsEmiRepo;

	@Autowired
	EmiPaymentStatusToCRMRepo emiPayRepo;

	@Autowired
	BancsEMIResponseRepo bancsEmiResRepo;

	@Autowired
	StarEmiBancsStatusRepo bancsStatusRepo;

	@Autowired
	ZohoService zohoserv;

	@Autowired
	BancsEmiUtils emiUtils;

	@Autowired
	CancelEmiService cancelEmiServ;

	@Autowired
	PIIDecryption piiDecryption;

	@Value("${bancsprops.baseurl.emi}")
	private String bancsBaseURL;

	@Value("${bancsprops.getPolicyDetails.URL}")
	private String bancsGetPolicyDetailsEndPoint;

	private static final Logger logger = LoggerFactory.getLogger(BancsReceipt.class);

	public SaveMandateCollectionRes captureReceiptDetails(PostMandateCollectionReq receiptReq)
			throws JsonProcessingException {
		logger.info("Receipt Response form Bancs : {}", receiptReq);
		ObjectMapper obj = new ObjectMapper();
		SaveMandateCollectionRes resEnt = new SaveMandateCollectionRes();
		String mandateId = Objects.toString(receiptReq.getMandateCollectionId(), "");
		Optional<StarEmiBancsStatus> optionalBancsEmi = bancsStatusRepo.findByMandateId(mandateId);
		if (!optionalBancsEmi.isPresent()) {
			logger.info("Mandate ID {} is not present in DB", mandateId);
			resEnt.setErrorCode(-1);
			resEnt.setErrorDescription("Fail");
			return resEnt;
		}
		StarEmiBancsStatus statusEtt = optionalBancsEmi.get();
		statusEtt.setReceipt(receiptReq.getReceiptNumber() != null ? receiptReq.getReceiptNumber() : "");
		statusEtt.setErrorDesc(AppConstants.STATUS_RECEIPT_CAPTURE_SUCCESS);
		bancsStatusRepo.save(statusEtt);
		StarEmiBancsEntity emiEtt = bancsEmiRepo.getReferenceById(statusEtt.getReq_id());
		String source = emiEtt.getSourceSystem();
		try {
			emiEtt.setResponsePayload(obj.writeValueAsString(receiptReq));
			emiEtt.setResponseDate(emiUtils.getDateTime());
			emiEtt.setReceiptNo(receiptReq.getReceiptNumber() != null ? receiptReq.getReceiptNumber() : "");
			emiEtt.setEndorsementStatus(
					receiptReq.getInstallmentEndorsementStatus() != null ? receiptReq.getInstallmentEndorsementStatus()
							: "");
			emiEtt.setRemarks(receiptReq.getRemarks());
			emiEtt.setStatus(AppConstants.STATUS_RECEIPT_CAPTURE_SUCCESS);
			bancsEmiRepo.save(emiEtt).getId();
			logger.info("Receipt received Successfully!!!");
			resEnt.setErrorCode(0);
			resEnt.setErrorDescription("Success");
		} catch (Exception e) {
			logger.error("Error while processing mandate details for ID {} : {} : {}", mandateId, e.getMessage(),
					e.getStackTrace());
			resEnt.setErrorCode(-1);
			resEnt.setErrorDescription("Fail");
		} finally {
			initiateZohoCallback(emiEtt.getId(), source);
		}
		return resEnt;
	}

	/* Method to send the receipt details to Zoho CRM */
	private void initiateZohoCallback(Long id, String source) {
		StarEmiBancsEntity emiEtt = bancsEmiRepo.getReferenceById(id);
		logger.info("Zoho Callback Initiated...");
		zohoReqReceiptCallbackToCRM(emiEtt, source);
	}

	public void zohoReqReceiptCallbackToCRM(StarEmiBancsEntity emiEtt, String source) {
		String method = "POST";
		EmiPaymentStatusToCRM payEtt = emiPayRepo.getRequest(emiEtt.getPolicyNo(), emiEtt.getTransId(),
				emiEtt.getInstallmentNo());
		ZohoPojo zohoPojo = new ZohoPojo();
		ZohoPojoData request = new ZohoPojoData();
		if (payEtt != null && payEtt.getZohoId() != null && payEtt.getZohoId() != "" && payEtt.getSourceSystem() != null
				&& !payEtt.getSourceSystem().isEmpty()) {
			logger.info("status to crm entity id ==> {}", payEtt.getId());
			logger.info("Status already sent So update initiated...");
			request.setId(payEtt.getZohoId());
			method = "PUT";
		}
		if (source.equalsIgnoreCase("EMI-CANCEL")) {
			request.setCreated_From(AppConstants.DIRECT_EMI);
			request.setPayment_History_Id(cancelEmiServ.getDecrptedToken(emiEtt));
		}
		request.setEndrosement_Status("Completed");
		request.setInstallment_Number(emiEtt.getInstallmentNo());
		request.setRemarks(emiEtt.getRemarks() != null ? emiEtt.getRemarks() : "");
		request.setPolicy_Number(emiEtt.getPolicyNo());
		request.setReceipt_Number(emiEtt.getReceiptNo());
		request.setMandate_Id(emiEtt.getMandateId());
		request.setTransaction_Id(emiEtt.getTransId());
		request.setOrder_Id(emiEtt.getOrderId());
		List<String> triggers = Collections.singletonList("workflow");
		zohoPojo.setTrigger(triggers);
		zohoPojo.setData(Collections.singletonList(request));
		zohoserv.zohoApiBancs(zohoPojo, emiEtt, method);
	}

}
