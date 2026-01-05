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
public class ComprehensiveProposalIndividualRiskETT {
	
	@XmlElement(name="InsuredName")
	private String insuredName;
	@XmlElement(name="Gender")
	private String insGender;
	@XmlElement(name="Relation")
	private String insRelation;
	@XmlElement(name="DateofBirth")
	private String dateOfBirth;
	@XmlElement(name="AgeinYears")
	private String ageInYears;
	@XmlElement(name="AgeinMonths")
	private String ageInMonths;
	@XmlElement(name="Occupation")
	private String occupation;
	@XmlElement(name="Gender")
	private String gender;
	@XmlElement(name="EngageManualLabour")
	private String engageManualLabour;
	@XmlElement(name="EngageWinterSports")
	private String engageWinterSports;
	@XmlElement(name="SumInsured")
	private String sumInsured;
	@XmlElement(name="PreExstDisease")
	private String preExstDisease;
	@XmlElement(name="Height")
	private String height;
	@XmlElement(name="Weight")
	private String weight;
	@XmlElement(name="BMI")
	private String bmi;
	@XmlElement(name="PA_REQ_YN")
	private String paReqYN;
	@XmlElement(name="PortabilityYN")
	private String portabilityYN;
	@XmlElement(name="AddOnCvrSec1YN")
	private String addOnCvrSec1YN;
	@XmlElement(name="Deduction")
	private String deduction;
	@XmlElement(name="PortabilityDetail")
	private PortabilityDetail portabilityDetail;
	@XmlElementWrapper(name = "DetailsofPrevPolicy") 
	@XmlElement(name="PortPrevPolicyDetail")
	private List<PrevPolicyDetail> detailsOfPrevPolicy;
	@XmlElement(name="HlthInfo")
	private HlthInfo hlthInfo;
	@XmlElement(name="BuyBackPEDYN")
	private String buyBackPedyn;
	@XmlTransient
	List<Map<String,String>> docList;
	
}
