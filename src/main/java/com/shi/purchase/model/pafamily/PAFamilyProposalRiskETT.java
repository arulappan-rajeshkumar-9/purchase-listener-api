package com.shi.purchase.model.pafamily;

import java.util.List;
import java.util.Map;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlTransient;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class PAFamilyProposalRiskETT {
	
	@XmlElement(name="InsuredName")
	private String insuredName;
	@XmlElement(name="Gender")
	private String insGender;
	@XmlElement(name="Relation")
	private String insRelation;
	@XmlElement(name="DateOfBirthRisk")
	private String dateOfBirth;
	@XmlElement(name="AgeInYears")
	private String ageInYears;
	@XmlElement(name="AgeInMths")
	private String ageInMonths;
	@XmlElement(name="Occupation")
	private String occupation;
	@XmlElement(name="PreExstDisease")
	private String preExstDisease;
	@XmlElement(name="Height")
	private String height;
	@XmlElement(name="Weight")
	private String weight;
	@XmlElement(name="BMI")
	private String bmi;
	@XmlTransient
	List<Map<String,String>> docList;
	
}
