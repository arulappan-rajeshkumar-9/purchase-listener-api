package com.shi.purchase.bancs.CollectMultipleAmount;

import lombok.Data;

@Data
public class CollectMultipaymetRequest {

	public String serviceTransactionId;
	public String businessChannel;
	public String userCode;
	public String roleCode;
	public String proposalNumber;
	public String collectionMode;
	public String paymentDate;
	public String approvalCode;
	public String cardNumber;
	public String cardType;
	public String cardExpiryDate;
	public String cardholderName;
	public String debitOrCreditCard;
	public String transactionNumber;
	public String creditedOn;
	public String collectionAmount;
	public String narration;
	public String subCollectionMode;
	public String policyOffice;
	public String scrollCategory;
	public String scrollDate;
	public String partyCode;
	public String fulfillerCode;
	public String intermediaryCode;
	public String receiptType;
	public String merchantId;


}
