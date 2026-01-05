package com.shi.purchase.staremipojo;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class InstantBuyInfo {
	@XmlElement(name = "IntMdryCode")
	private String intMdryCode;
	@XmlElement(name = "FFCode")
	private String ffCode;
	@XmlElement(name = "DivnCode")
	private String divnCode;
	@XmlElement(name = "CustId")
	private String custId;
	@XmlElement(name = "PYMT_RCVD_DT")
	private String pymtRecdDate;
	@XmlElement(name = "TRANID")
	private String tranId;
	@XmlElement(name = "CARDNUMBER")
	private String cardNo;
	@XmlElement(name = "CARDTYPE")
	private String cardType;
	@XmlElement(name = "BANKNAME")
	private String bankName;
	@XmlElement(name = "MERCHANT_ID")
	private String merchantId;
	@XmlElement(name = "RECEIPT_AMT")
	private String receiptAmt;

}
