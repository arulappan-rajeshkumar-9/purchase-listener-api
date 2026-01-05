package com.shi.purchase.bancs.req.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class PaymentRequest {
	
	private String approvalCode;
	private String collectionMode;
	private String collectionAmount;
	private String subCollectionMode;
	private String transactionNumber;
	private String proposalNumber;
	private String cardType;
	private String userCode;
	private String chequeDate;
	private String serviceTransactionId;
	private String creditedOn;
	private String subCode;
	private String debitOrCreditCard;
	private String roleCode;
	private String cardholderName;
	private String paymentDate;
	private String cardNumber;
	private String businessChannel;
	
}

