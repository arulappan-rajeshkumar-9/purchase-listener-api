package com.shi.purchase.bancs.CollectPremium;

import lombok.Data;

@Data
public class CollectPremiumRequest {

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
	    public String transactionNumber;
	    public String creditedOn;
	    public String collectionAmount;
	    public String subCollectionMode;

}


