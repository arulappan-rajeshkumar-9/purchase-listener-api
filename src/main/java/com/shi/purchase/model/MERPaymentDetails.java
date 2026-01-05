
package com.shi.purchase.model;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import lombok.Data;
@XmlRootElement(name = "CaptureMERPaymentDetails")
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class MERPaymentDetails {

	@XmlElement(name = "PROPOSAL_NO")
	private String proposalNo;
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
	@XmlElement(name = "CREATED_BY")
	private String createdBy;
	@XmlElement(name = "RECEIPT_AMT")
	private String receiptAmt;
	@XmlElement(name = "RECEIPT_DOC_NO")
	private String receiptDocNo;
	@XmlElement(name = "ACNT_YEAR")
	private String acntYear;
	@XmlElement(name = "PYMT_RCVD_DT")
	private String pymtRecdDate;

}
