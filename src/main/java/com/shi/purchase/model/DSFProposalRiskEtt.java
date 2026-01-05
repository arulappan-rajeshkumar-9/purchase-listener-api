package com.shi.purchase.model;

import java.util.List;
import java.util.Map;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlTransient;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class DSFProposalRiskEtt {
	@XmlElement(name="InsuredName")
	private String insuredName;
	@XmlElement(name="InsGender")
	private String insGender;
	@XmlElement(name="InsRelation")
	private String insRelation;
	@XmlElement(name="DateofBirth")
	private String dateOfBirth;
	@XmlElement(name="AgeinYears")
	private String ageInYears;
	@XmlElement(name="AgeinMonths")
	private String ageInMonths;
	@XmlElement(name="PreExstDisease")
	private String preExstDisease;
	@XmlElement(name="Height")
	private String height;
	@XmlElement(name="Weight")
	private String weight;
	@XmlElement(name="BMI")
	private String bmi;
	@XmlElement(name = "PA_REQ_YN")
	private String paReqYN;
	@XmlElement(name = "Diabetes")
	private String diabetes;
	@XmlElement(name="HlthInfo")
	private MCIHlthInfo hlthInfo;
	@XmlTransient
	List<Map<String,String>> docList;

}
