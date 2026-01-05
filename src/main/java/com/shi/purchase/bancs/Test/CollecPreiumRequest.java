package com.shi.purchase.bancs.Test;

import lombok.Data;

@Data
public class CollecPreiumRequest {
	String serviceTransactionId;
	String businessChannel;
	String userCode;
	String roleCode;
	String proposalNumber;
	String collectionMode;
	String paymentDate;
	String approvalCode;
	String cardNumber;
	String cardType;
	String transactionNumber;
	String creditedOn;
	String collectionAmount;
	String subCollectionMode;

}
