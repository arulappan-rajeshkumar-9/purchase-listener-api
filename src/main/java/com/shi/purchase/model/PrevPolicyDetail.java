package com.shi.purchase.model;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class PrevPolicyDetail {

	@XmlElement(name = "Year")
	private String noOfYears;
	@XmlElement(name = "InsurerName")
	private String insurerName;
	@XmlElement(name = "ProductName")
	private String productName;
	@XmlElement(name = "PolicyType")
	private String policyType;
	@XmlElement(name = "PolicyNo")
	private String policyNo;
	@XmlElement(name = "UWYear")
	private String UWritingYear;
	@XmlElement(name = "PolicyFMDt")
	private String policyFormDate;
	@XmlElement(name = "PolicyToDt")
	private String policyToDate;
	@XmlElement(name = "SumInsured")
	private String sumInsured;
	@XmlElement(name = "CumBonus")
	private String cumBonus;
	@XmlElement(name = "NoOfClaims")
	private String noOfClaims;
	@XmlElement(name = "ClaimedAmount")
	private String claimAmount;
	@XmlElement(name = "NatureofIllness")
	private String natureOfIllness;
	@XmlElement(name = "Waiver_30Days")
	private String waiver30Days;
	@XmlElement(name = "Exclusion_1stYear")
	private String exclusion1stYear;
	@XmlElement(name = "Exclusion_2ndYear")
	private String exclusion2stYear;
	@XmlElement(name = "Waiver_PED")
	private String waiverPED;

}
