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
public class MCSProposalRiskETT {
	
	@XmlElement(name="RiskName")
	private String insuredName;
	@XmlElement(name="DateOfBirth")
	private String dateOfBirth;
	@XmlElement(name="AgeinYears")
	private String ageInYears;
	@XmlElement(name="AgeInMths")
	private String ageInMonths;
	@XmlElement(name="Occupation")
	private String occupation;
	@XmlElement(name="Gender")
	private String insGender;
	@XmlElement(name="RelationWithProposer")
	private String insRelation;
	@XmlElement(name="SumInsured")
	private String sumInsured;
	@XmlElement(name="PreExstDisease")
	private String preExstDisease;
	@XmlElement(name="AddDiscnt")
	private String addDiscnt;
	@XmlElement(name="Height")
	private String height;
	@XmlElement(name="Weight")
	private String weight;
	@XmlElement(name="BMI")
	private String bmi;
	@XmlElement(name="PortabilityYN")
	private String portabilityYN;
	@XmlElement(name="PortabilityDetail")
	private PortabilityDetail portabilityDetail;
	@XmlElementWrapper(name = "DetailsofPrevPolicy") 
	@XmlElement(name="PortPrevPolicyDetail")
	private List<PrevPolicyDetail> detailsOfPrevPolicy;
	@XmlTransient
	List<Map<String,String>> docList;
	@XmlElement(name="HlthCondition")
	private MCSHlthInfo hlthCondition;
}
