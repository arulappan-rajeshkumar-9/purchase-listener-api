package com.shi.purchase.model;

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class PolicyApprovalETT {

	@XmlElement(name = "APPR_UID")
	private String apprUid;
	@XmlElement(name = "PYMT_INITIATED_DT")
	private String pmtInitDate;
	@XmlElement(name = "PYMT_RCVD_DT")
	private String pmtRecvdDate;
	@XmlElement(name = "PROPOSAL_NO")
	private String proposalNo;
	@XmlElement(name = "RECEIPT_AMT")
	private String receiptAmt;
	@XmlElement(name = "RECEIPT_DOC_NO")
	private String receiptDocNo;
	@XmlElement(name = "ACNT_YEAR")
	private String acntYear;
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
	@XmlElement(name = "APPRV_POL_NO")
	private String approvPolicyNo;
	@XmlElement(name = "APPRV_POL_SYS_ID")
	private String approvPolicySysId;
	@XmlElement(name = "POL_SYS_ID")
	private String policySysId;
	@XmlElement(name = "CARD_VALID_UPTO")
	private String cardValid;
	@XmlElement(name = "ERR_DESC")
	private String errorDesc;
	@XmlElement(name = "BACKDATE_YN")
	private String backDate;
	@XmlElementWrapper(name = "AdditionalDiscount") 
	@XmlElement(name="AddlDisc")
	private List<AddlDisc> additionalDiscount;
	private String callingAppl;
}
