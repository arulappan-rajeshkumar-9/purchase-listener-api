package com.shi.purchase.model.sghi;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class COIPremiumDetails {
	@XmlElement(name = "Receipt_Type")
	private String receiptType;
	@XmlElement(name = "COINo")
	private String coiNo;
	@XmlElement(name = "Premium")
	private String premium;
	@XmlElement(name = "IGST")
	private String igst;
	@XmlElement(name = "CGST")
	private String cgst;
	@XmlElement(name = "SGST")
	private String sgst;
	@XmlElement(name = "COIDocLink")
	private String coidocLink;

}
