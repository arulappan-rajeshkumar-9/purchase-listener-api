package com.shi.purchase.bancs.partydetails;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProccedPruchaseRquest {

	public int reqid;
	public String firstName;
	public String lasttName;
	public String dateOfBirth;
	public String mobileNo;
	public String email;
	public String address1;
	public String address2;
	public String pincode;
	public String state;
	public String city;
	public String district;
	public String subDistrict;
	public String intMdryCode;
	public String ffCode;
	public String divnCode;
	public String paymentReceivedDate;
	public String transId;
	public String cardNumber;
	public String cardType;
	public String bankName;
	public String merchantId;
	public String createdBy;
	public String receiptAmount;
	public Object receiptDocNo;
	public String request_payload;
	public long requestedDate;
	public String productType;
	public String callBackUrl;
	public String quoteId;
	public String productCode;
	public String proposalNumber;
	public String sourceSystem;
	public String providerSource;
	public String camsPayCallbackUrl;
	public Object expiryOn;
	public String leadId;
	public String statusPushbackUrl;
	public String addOnProductYN;
	public String gender;
	public String physicalchallage;

}
