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
public class MCIProposalRiskETT {
	
	@XmlElement(name="InsuredName")
	private String insuredName;
	@XmlElement(name="DateOfBirth")
	private String dateOfBirth;
	@XmlElement(name="AgeInYears")
	private String ageInYears;
	@XmlElement(name="AgeInMths")
	private String ageInMonths;
	@XmlElement(name="Occupation")
	private String occupation;
	@XmlElement(name="Gender")
	private String insGender;
	@XmlElement(name="Relation")
	private String insRelation;
	@XmlElement(name="EngageManualLabour")
	private String engageManualLabour;
	@XmlElement(name="SumInsured")
	private String sumInsured;
	@XmlElement(name="EngageWinterSports")
	private String engageWinterSports;
	@XmlElement(name="PreExstDisease")
	private String preExstDisease;
	@XmlElement(name="CumulativeBonus")
	private String cumulativeBonus;
	@XmlElement(name="VolCoPay")
	private String volCoPay;
	@XmlElement(name="HospitalCashYN")
	private String hospitalCashYN;
	@XmlElement(name="PatientCareYN")
	private String patientCareYN;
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
	@XmlElement(name="HlthDetails")
	private MCIHlthInfo hlthInfo;
	@XmlElement(name="Plan")
	private String plan;
	@XmlTransient
	List<Map<String,String>> docList;
	
	
	
}
