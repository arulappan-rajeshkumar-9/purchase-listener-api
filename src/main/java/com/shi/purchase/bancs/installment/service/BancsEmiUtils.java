package com.shi.purchase.bancs.installment.service;

import java.sql.Date;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.shi.purchase.bancs.entity.StarEmiBancsEntity;
import com.shi.purchase.bancs.installment.req.GetInstallmentDetailsReq;
import com.shi.purchase.bancs.installment.req.SaveMandateCollectionReq;
import com.shi.purchase.bancs.installment.res.GetInstallmentDetailsRes;
import com.shi.purchase.bancs.repo.BancsEMIResponseRepo;
import com.shi.purchase.bancs.repo.StarInstallmentBancsRepo;
import com.shi.purchase.controller.AppConstants;
import com.shi.purchase.repo.RetryCountRepo;

@Component
public class BancsEmiUtils {

	private static final Logger logger = LoggerFactory.getLogger(BancsEmiUtils.class);

	@Autowired
	BancsReceipt bancsReceiptService;

	@Autowired
	RetryCountRepo retryrepo;

	@Autowired
	StarInstallmentBancsRepo bancsEmiRepo;

	@Autowired
	BancsEMIResponseRepo bancsEmiResRepo;

	GetInstallmentDetailsReq prepareInstallmentDetailsRequest(StarEmiBancsEntity bancsEmi) {
		GetInstallmentDetailsReq request = new GetInstallmentDetailsReq();
		request.setServiceTransactionId(Objects.toString(bancsEmi.getTransId().substring(0, 5), ""));
		request.setRoleCode(AppConstants.ROLE_CODE);
		request.setPolicyNumber(Objects.toString(bancsEmi.getPolicyNo(), ""));
		request.setUserCode(AppConstants.USER_CODE);
		request.setBusinessChannel(AppConstants.BUSINESS_CHANNEL_D2C);
		return request;
	}

	boolean isValidResponse(GetInstallmentDetailsRes res) {
		return res != null && res.getErrorCode() == 0 && "Success".equals(res.getErrorDescription())
				&& res.getInstallmentDetails() != null && !res.getInstallmentDetails().isEmpty();
	}

	SaveMandateCollectionReq prepareMandateCollectionRequest(StarEmiBancsEntity bancsEmi, String mandateId) {
		SaveMandateCollectionReq req = new SaveMandateCollectionReq();
		req.setApprovalCode(bancsEmi.getOrderId());
		req.setCollectionMode(AppConstants.COLLECTION_MODE);
		req.setCollectionAmount(bancsEmi.getAmount());
		req.setCardType(bancsEmi.getCardType());
		req.setPolicyNumber(bancsEmi.getPolicyNo());
		req.setTransactionIdRefNo(bancsEmi.getTransId());
		req.setMandateCollectionStatus(AppConstants.MANDATE_COLLECTION_STATUS);
		req.setUrnNumber(bancsEmi.getTransId());
		req.setUserCode(AppConstants.USER_CODE);
		req.setOriginalCollectionMode(bancsEmi.getCardType());
		req.setMandateCollectionId(mandateId);
		req.setServiceTransactionId(bancsEmi.getTransId());
		req.setActivityCode("");
		req.setCreditedOn(bancsEmi.getPaymentDate().replaceAll("-", "/"));
		req.setRoleCode(AppConstants.ROLE_CODE);
		req.setPaymentDate(bancsEmi.getPaymentDate().replaceAll("-", "/"));
		req.setRemarks("");
		req.setBusinessChannel(AppConstants.BUSINESS_CHANNEL_D2C);
		req.setPaymentGateway(bancsEmi.getCardType());

		return req;
	}

	public Date getDateTime() {
		return new java.sql.Date(new java.util.Date().getTime());
	}

}
