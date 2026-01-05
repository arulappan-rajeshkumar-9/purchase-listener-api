package com.shi.purchase.model.sharecoreResponse;

import lombok.Data;

@Data
public class PaymentCoreResDet {
	private String serviceType;
	private String code;
	private String custId;
	private String receiptNo;
	private String acntYear;
	private String description;
	private String quotNo;
	private String paytransId;
	private String quoteId;
}


