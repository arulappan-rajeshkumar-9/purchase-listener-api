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
public class HGFProposalRiskEtt {
	@XmlElement(name = "InsuredName")
	private String insuredName;
	@XmlElement(name = "InsGender")
	private String insGender;
	@XmlElement(name = "InsRelation")
	private String insRelation;
	@XmlElement(name = "InsDOB")
	private String dateOfBirth;
	@XmlElement(name = "InsAgeinYrs")
	private String ageInYears;
	@XmlElement(name = "InsAgeinMonths")
	private String ageInMonths;
	@XmlElement(name = "Occupation")
	private String occupation;
	@XmlElement(name = "InsPreExstDiesease")
	private String preExstDisease;
	@XmlElement(name = "Height")
	private String height;
	@XmlElement(name = "Weight")
	private String weight;
	@XmlElement(name = "BMI")
	private String bmi;
	@XmlElement(name = "PortabilityYN")
	private String portabilityYN;
	@XmlElement(name = "HlthInfo")
	private MCIHlthInfo hlthInfo;
	@XmlElement(name = "PortabilityDetail")
	private PortabilityDetail portabilityDetail;
	@XmlElementWrapper(name = "DetailsofPrevPolicy")
	@XmlElement(name = "PortPrevPolicyDetail")
	private List<PrevPolicyDetail> detailsOfPrevPolicy;
	@XmlTransient
	List<Map<String, String>> docList;

}
