package com.shi.purchase.model.omp;

import java.util.List;
import java.util.Map;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlTransient;


import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class OMPProposalRiskETT {
	
	@XmlElement(name="FirstName")
	private String insuredName;
	@XmlElement(name="Gender")
	private String insGender;
	@XmlElement(name="Relation")
	private String insRelation;
	@XmlElement(name="InsuredDOB")
	private String dateOfBirth;
	@XmlElement(name="PurposeofTravel")
	private String purposeofTravel;
	@XmlElement(name="DateOfDeparture")
	private String dateOfDeparture;
	@XmlElement(name="NoOfDays")
	private String days;
	@XmlElement(name="DateOfArrival")
	private String dateOfArrival;
	@XmlElement(name="PlanType")
	private String plan;
	@XmlElement(name="TripIncludeUSACanada")
	private String tripIncludeUSACanada;
	@XmlElement(name="PassportNo")
	private String passportNo;
	@XmlElement(name="DateOfExpiry")
	private String passportDateOfExpiry;
//	@XmlElement(name="AssigneeName")
//	private String assigneeName;
//	@XmlElement(name="AssigneeRelation")
//	private String assigneeRelation;
	@XmlElement(name="MedicalReport")
	private String medicalReportYN;
	@XmlElement(name="Place1")
	private String place1;
	@XmlElement(name="Place2")
	private String place2;
	@XmlElement(name="Place3")
	private String place3;
	@XmlElement(name="Place4")
	private String place4;
	@XmlElement(name="Place5")
	private String place5;
//	@XmlElement(name="SpecialConditions")
//	private String specialConditions;
	@XmlElement(name="VisaType")
	private String visaType;
	@XmlElement(name="MobileNo")
	private String mobileNo;
	@XmlElement(name="AbroadMobile")
	private String abroadMobile;
	@XmlElement(name="PEDCodes")
	private String pedCodes;
	@XmlElement(name="Height")
	private String height;
	@XmlElement(name="Weight")
	private String weight;
	@XmlElement(name="BMI")
	private String bmi;
	@XmlTransient
	List<Map<String,String>> docList;
	
	@XmlElement(name="PED_YN")
	private String ped_yn;
	
	@XmlElement(name="AnyOtherPED")
	private String anyOtherPED;
	
	@XmlElement(name="PED")
	private Ped ped;
	
}
