package com.shi.purchase.model.entity;

import lombok.Data;

@Data
public class OneClickPaymentEncription {
	
	private String flag;
	private String firstName;
	private String lastName;
	private String amount;
	private String merchantid;
	private String subbillerid;
	private String partialallow; 
	private String paymentfor; 
	private String mobile; 
	private String mobile2;
	private String email; 
	private String notifyemail;
	private String notifysms; 
	private String whatsappsms;
	private String invoiceno; 
	private String expiryon; 
	private String paymentnote;
	private String redirecturl;
	private String customername;
	private String loanno; 
	private String language; 
	private String deviceid;
	private String ip; 
	private String quoteId;

}
