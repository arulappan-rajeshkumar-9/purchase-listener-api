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
public class DMTProposalRiskEtt {
	@XmlElement(name="InsuredName")
	private String insuredName;
	@XmlElement(name="Gender")
	private String insGender;
	@XmlElement(name="Relation")
	private String insRelation;
	@XmlElement(name="DateofBirth")
	private String dateOfBirth;
	@XmlElement(name="AgeinYrs")
	private String ageInYears;
	@XmlElement(name="AgeinMonths")
	private String ageInMonths;
	@XmlElement(name="SumInsured")
	private String sumInsured;
	@XmlElement(name="Occupation")
	private String occupation;
	@XmlElement(name="DestinationPlace")
	private String arrivalPlace;
	@XmlElement(name="OriginPlace")
	private String departurePlace;
	@XmlElement(name="Air_YN")
	private String airTravelYN;
	@XmlElement(name="Rail_YN")
	private String railTravelYN;
	@XmlElement(name="Road_YN")
	private String roadTravelYN;
	@XmlElement(name="PreExstDisease")
	private String preExstDisease;
	@XmlElement(name="Height")
	private String height;
	@XmlElement(name="Weight")
	private String weight;
	@XmlElement(name="BMI")
	private String bmi;
	@XmlElement(name="AckNo")
	private String ackNo;
	@XmlElement(name="IdCardYN")
	private String idcardYN;
	@XmlElement(name="IdCardNo")
	private String idCardNo;
	@XmlElement(name="DateofDeath")
	private String dateOfDeath;
	@XmlElement(name="IKnowCustomer")
	private String iknowCustomer;
	@XmlTransient
	List<Map<String,String>> docList;
}
