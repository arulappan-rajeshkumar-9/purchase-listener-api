package com.shi.purchase.model;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class oInstantBuyInfo {
	@XmlElement(name="FirstName")
	private String firstName;
	@XmlElement(name="LastName")
	private String lastName;
	@XmlElement(name="DateOfBirth")
	private String dateOfBirth;
	private String telephoneNo;
	@XmlElement(name="MobileNo")
	private String mobileNo;
	@XmlElement(name="Email")
	private String email;
	@XmlElement(name="Address1")
	private String address1;
	@XmlElement(name="Address2")
	private String address2;
	private String address3;
	@XmlElement(name="PinCode")
	private String pincode;
	@XmlElement(name="State")
	private String state;
	@XmlElement(name="City")
	private String city;
	@XmlElement(name="Area")
	private String area;
	@XmlElement(name="District")
	private String district;
	@XmlElement(name="SubDistrict")
	private String subDistrict;
	private String ruralUrban;
	private String eiaNumber;
	private String aadharCard;
	private String panNo;
	@XmlElement(name="IntMdryCode")
	private String intMdryCode;
	@XmlElement(name="FFCode")
	private String ffCode;
	@XmlElement(name="DivnCode")
	private String divnCode;
	@XmlElement(name="CustId")
	private String custId;
	@XmlElement(name="PYMT_RCVD_DT")
	private String pymtRecdDate;
	@XmlElement(name="TRANID")
	private String tranId;
	@XmlElement(name="CARDNUMBER")
	private String cardNo;
	@XmlElement(name="CARDTYPE")
	private String cardType;
	@XmlElement(name="BANKNAME")
	private String bankName;
	@XmlElement(name="MERCHANT_ID")
	private String merchantId;
	@XmlElement(name="CREATED_BY")
	private String createdBy;
	@XmlElement(name="RECEIPT_AMT")
	private String receiptAmt;
	private String multiPolicy_YN;
	@XmlElement(name="ReferenceNo")
	private String referenceNo;
	
	//@XmlElement(name="CustName")
	//private String custName;
}
