package com.shi.purchase.model.common;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class CkycAddressDetails {

	@XmlElement(name="Line1")
	private String line1;
	@XmlElement(name="Line2")
	private String line2;
	@XmlElement(name="Line3")
	private String line3;
	@XmlElement(name="VTC")
	private String vtc;
	@XmlElement(name="District")
	private String district;
	@XmlElement(name="State")
	private String state;
	@XmlElement(name="Country")
	private String country;
	@XmlElement(name="PinCode")
	private String pincode;
	
}
