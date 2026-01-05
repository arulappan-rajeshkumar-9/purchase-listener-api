package com.shi.purchase.model;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class PortabilityDetail {
	@XmlElement(name="PreInsurerCode")
	private String preInsurerCode;
	@XmlElement(name="PrePolicyNo")
	private String prePolicyNo;
	@XmlElement(name="PreInsurerName")
	private String preInsurerName;
	@XmlElement(name="MemberIdentifier")
	private String memberIdentifier;
	@XmlElement(name="MemberRefKey")
	private String memberRefKey;
	@XmlElement(name="PanNo")
	private String panNo;
	@XmlElement(name="InceptionDt")
	private String inceptionDate;

}
