package com.shi.purchase.model;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

import lombok.Data;

@XmlRootElement(name = "UpdatePolicyPeriod")
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class UpdatePolicyPeriod {
	@XmlTransient
	private String productCode;
	@XmlTransient
	private String productType;
	@XmlTransient
	private String quoteId;
	@XmlTransient
	private String leadId;
	@XmlTransient
	private String sourceSystem;
	@XmlElement(name = "PolSysID")
	private String polSysId;
	@XmlElement(name = "Period")
	private String period;
	@XmlElement(name = "PolFmDt")
	private String polFmDt;
	@XmlElement(name = "PolToDt")
	private String polToDt;
}
