package com.shi.purchase.bancs.ploicypaymentdetails;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProccedPurchaseRequest {

	  public String addOnProductYN;
	    public String address1;
	    public String address2;
	    public String bankName;
	    public String callBackUrl;
	    public String camsPayCallbackUrl;
	    public String cardNumber;
	    public String cardType;
	    public String city;
	    public String createdBy;
	    public String dateOfBirth;
	    public String district;
	    public String divnCode;
	    public String email;
	    public String ffCode;
	    public String firstName;
	    public String intMdryCode;
	    public String lasttName;
	    public String merchantId;
	    public String mobileNo;
	    public String paymentReceivedDate;
	    public String pincode;
	    public String productCode;
	    public String productType;
	    public String quoteId;
	    public String quoteId1;
	    public String receiptAmount;
	    public String sourceSystem;
	    public String state;
	    public String statusPushbackUrl;
	    public String subDistrict;
	    public String transId;
	    public int leadId;
	    public String proposalNumber;
	    public String payMigr;
	    public String gender;
	
	

}
