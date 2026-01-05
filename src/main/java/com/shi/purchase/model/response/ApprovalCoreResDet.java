package com.shi.purchase.model.response;

import lombok.Data;

@Data
public class ApprovalCoreResDet {
	private String serviceType;
	private String code;
	private String apprUID;
	private String paymentInitDate;
	private String paymentRecDate;
	private String recAmount;
	private String proposalNumber;
	private String description;
	private String receiptDocNo;
	private String acntYear;
	private String approvePolNumber;
	private String approvePolsysId;
	private String backDate_yn;
	private String transId;
	private String cardNumber;
	private String cardType;
	private String merchantId;
	private String createdBy;
	private String quoteId;
	private String apiRemarks;
	private String leadId;
	private String policydetails;
}
