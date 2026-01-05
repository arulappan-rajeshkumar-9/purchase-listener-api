
package com.shi.purchase.model;

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

import lombok.Data;
@XmlRootElement(name = "CaptureMultiInstrumentMER")
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class CaptureMultiInstrumentMER {
	
	@XmlTransient
	private String paymentType;
	@XmlTransient
	private String productCode;
	@XmlTransient
	private String productType;
	@XmlTransient
	private String callbackUrl;
	@XmlTransient
	private String quoteId;
	@XmlTransient
	private String leadId;
	
	@XmlElement(name = "PROPOSAL_NO")
	private String proposalNo;
	@XmlElement(name = "POL_SYS_ID")
	private String polSysId;
	@XmlElement(name = "CREATED_BY")
	private String createdBy;
	@XmlElement(name = "RECEIPT_AMT")
	private String receiptAmt;
	@XmlElement(name = "RECEIPT_DOC_NO")
	private String receiptDocNo;
	@XmlElement(name = "ACNT_YEAR")
	private String acntYear;
	@XmlElementWrapper(name = "PaymentInstuments") 
	@XmlElement(name="PaymentInstrument")
	private List<PaymentInstrument> instantBuyInfo;
	@XmlElement(name = "PYMT_RCVD_DT")
	private String pymtRecdDate;
	@XmlElement(name = "MULTIPOLICY_YN")
	private String multiPolicyYN;

}
