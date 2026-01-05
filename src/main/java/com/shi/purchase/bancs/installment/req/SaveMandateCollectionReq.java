package com.shi.purchase.bancs.installment.req;

import lombok.Data;

@Data
public class SaveMandateCollectionReq {
	
	private String approvalCode;
	private String collectionMode;
	private String collectionAmount;
	private String cardType;
	private String policyNumber;
	private String transactionIdRefNo;
	private String mandateCollectionStatus;
	private String urnNumber;
	private String userCode;
	private String originalCollectionMode;
	private String mandateCollectionId;
	private String serviceTransactionId;
	private String activityCode;
	private String creditedOn;
	private String roleCode;
	private String paymentDate;
	private String remarks;
	private String businessChannel;
	private String paymentGateway;

}
