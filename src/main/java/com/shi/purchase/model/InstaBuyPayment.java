package com.shi.purchase.model;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

import lombok.Data;
@XmlRootElement(name="CaptureInstantBuyPayment")
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class InstaBuyPayment {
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
	
	@XmlElement(name="oInstantBuyInfo")
	private InstantBuyInfo instantBuyInfo;
	

}
