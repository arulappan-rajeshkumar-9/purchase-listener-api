package com.shi.purchase.staremipojo;


import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;


import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class InstallmentCollectionDetails {
	@XmlElement(name = "PolSysId")
	public String polSysId;
	@XmlElement(name = "PolNo")
	public String policyNo;
	@XmlElement(name = "InstallmentNo")
	public String installmentNo;
	@XmlElement(name = "PYMT_RCVD_DT")
	public String paymentsDate;
	@XmlElement(name = "TRANID")
	public String transId;
	@XmlElement(name = "CARDNUMBER")
	public String cardNo;
	@XmlElement(name = "APPR_UID")
	public String approvelId;
	@XmlElement(name = "CARDTYPE")
	public String cardType;
	@XmlElement(name = "BANKNAME")
	public String bankName;
	@XmlElement(name = "MERCHANT_ID")
	public String merchantId;
	@XmlElement(name = "CREATED_BY")
	public String createdBy;
	@XmlElement(name = "RECEIPT_AMT")
	public String amount;

}
