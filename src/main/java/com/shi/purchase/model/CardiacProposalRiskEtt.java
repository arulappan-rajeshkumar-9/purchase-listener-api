package com.shi.purchase.model;

import java.util.List;
import java.util.Map;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;
import javax.xml.bind.annotation.XmlTransient;


import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class CardiacProposalRiskEtt {
	@XmlElement(name="Plan")
	private String plan;
	@XmlElement(name="Name")
	private String insuredName;
	@XmlElement(name="SumInsured")
	private String sumInsured;
	@XmlElement(name="Gender")
	private String insGender;
	@XmlElement(name="RelationShip")
	private String insRelation;
	@XmlElement(name="DOB")
	private String dateOfBirth;
	@XmlElement(name="AgeYrs")
	private String ageInYears;
	@XmlElement(name="AgeMths")
	private String ageInMonths;
	@XmlElement(name="Occupation")
	private String occupation;
	@XmlElement(name="PED")
	private String preExstDisease;
	@XmlElement(name="Height")
	private String height;
	@XmlElement(name="Weight")
	private String weight;
	@XmlElement(name="BMI")
	private String bmi;
	@XmlElement(name="PtcaYN")
	private String ptcaYN;
	@XmlElement(name="PtcaDate")
	private String ptcaDate;
	@XmlElement(name="PtcaRemarks")
	private String ptcaRemark;
	@XmlElement(name="CabgYN")
	private String cabgYN;
	@XmlElement(name="CabgDate")
	private String cabgDate;
	@XmlElement(name="CabgRemarks")
	private String cabgRemark;
	@XmlElement(name="AsdYN")
	private String asdYN;
	@XmlElement(name="VsdYN")
	private String vsdYN;
	@XmlElement(name="PdaYN")
	private String pdaYN;
	@XmlElement(name="RfaYN")
	private String rfaYN;
	@XmlElement(name="CaYN")
	private String caYN;
	@XmlElement(name="KnowCustomerYN")
	private String iknowCustomerYN;
	@XmlElementWrapper(name = "Nominee") 
	@XmlElement(name="NomineeDetail")
	private List<ProposerNomineeDetail> proposerNominee;
	@XmlTransient
	List<Map<String,String>> docList;

}
