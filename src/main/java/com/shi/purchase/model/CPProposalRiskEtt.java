package com.shi.purchase.model;

import java.util.List;
import java.util.Map;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlTransient;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;
@JsonIgnoreProperties(ignoreUnknown = true)
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class CPProposalRiskEtt {
	@XmlElement(name = "Name")
	private String insuredName;
	@XmlElement(name = "SumInsured")
	private String sumInsured;
	@XmlElement(name = "Gender")
	private String insGender;
	@XmlElement(name = "RelationShip")
	private String insRelation;
	@XmlElement(name = "DOB")
	private String dateOfBirth;
	@XmlElement(name = "AgeYrs")
	private String ageInYears;
	@XmlElement(name = "AgeMths")
	private String ageInMonths;
	@XmlElement(name = "Occupation")
	private String occupation;
	@XmlElement(name = "PED")
	private String preExstDisease;
	@XmlElement(name = "Height")
	private String height;
	@XmlElement(name = "Weight")
	private String weight;
	@XmlElement(name = "BMI")
	private String bmi;
	@XmlTransient
	List<Map<String, String>> docList;

}
