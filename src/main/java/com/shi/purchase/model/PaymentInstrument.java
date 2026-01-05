package com.shi.purchase.model;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class PaymentInstrument {
	@XmlElement(name = "MODE_OF_PAY")
	private String modeOfPay;
	@XmlElement(name = "TRANID")
	private String tranId;
	@XmlElement(name = "INST_AMT")
	private String instAmount;
	@XmlElement(name = "CARDNUMBER")
	private String cardNo;
	@XmlElement(name = "CARDTYPE")
	private String cardType;
	@XmlElement(name = "BANKNAME")
	private String bankName;
	@XmlElement(name = "MERCHANT_ID")
	private String merchantId;
	@XmlElement(name = "BD_PREMIA_TRANID")
	private String premiaTranId;

}
