package com.shi.purchase.model.paind;

import java.util.List;
import java.util.Map;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlTransient;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class PAINDProposalRiskETT {
	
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
	@XmlElement(name="RiskGroup")
	private String riskGroup;
	@XmlElement(name="MonthlyIncome")
	private String monthlyIncome;
	@XmlElement(name="MajorDisability")
	private String majorDisability;
	@XmlElement(name="ProofOfIncome")
	private String proofOfIncome;
	@XmlElement(name="IncomeDocument")
	private String incomeDocument;
	@XmlElement(name="FamilyYN")
	private String familyYN;
	@XmlElement(name="MedicalExtension")
	private String medicalExtension;
	@XmlElement(name="Table1CoverSI")
	private String table1CoverSI;
	@XmlElement(name="Table2CoverSI")
	private String table2CoverSI;
	@XmlElement(name="Table3CoverSI")
	private String table3CoverSI;
	@XmlElement(name="CumBonus")
	private String cumBonus;
	@XmlElement(name="HospitalCashYN")
	private String hospitalCashYN;
	@XmlElement(name="ConvalescenceYN")
	private String convalescenceYN;
	@XmlElement(name="WinterSportsYN")
	private String winterSportsYN;
	@XmlElement(name="Height")
	private String height;
	@XmlElement(name="Weight")
	private String weight;
	@XmlElement(name="BMI")
	private String bmi;
	@XmlElement(name="NomineeDtlList")
	private String nomineeDtlList;
	@XmlTransient
	List<Map<String,String>> docList;
	
}
