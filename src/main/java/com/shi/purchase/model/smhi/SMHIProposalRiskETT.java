package com.shi.purchase.model.smhi;

import java.util.List;
import java.util.Map;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;
import javax.xml.bind.annotation.XmlTransient;

import com.shi.purchase.model.PortabilityDetail;
import com.shi.purchase.model.PrevPolicyDetail;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class SMHIProposalRiskETT {
	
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
	@XmlElement(name="PreExstDisease")
	private String preExstDisease;
	@XmlElement(name="Height")
	private String height;
	@XmlElement(name="Weight")
	private String weight;
	@XmlElement(name="BMI")
	private String bmi;
	@XmlElement(name = "RoomRentCatg")
	private String roomRentCatg;
	@XmlElement(name = "ReduPEDWaitingPeriod" )
	private String reducePEDWPeriod;
	@XmlElement(name = "CoverageNonMedicalItems")
	private String coverNonMobileItems;
	@XmlElement(name = "CumBonusBooster")
	private String cumBonus;
	@XmlElement(name = "UnlimitedRestoration")
	private String unLimitRestoration;
	@XmlElement(name = "SDP")
	private String sdp;
	@XmlElement(name = "FamilyPhysiciansName")
	private String familyPhyName;
	@XmlElement(name = "PhoneNo")
	private String phyPhoneNo;
	@XmlElement(name = "RegnNo")
	private String regnNo;
	@XmlElement(name="PortabilityYN")
	private String portabilityYN;
	@XmlElement(name="PortabilityDetail")
	private PortabilityDetail portabilityDetail;
	@XmlElementWrapper(name = "DetailsofPrevPolicy")
	@XmlElement(name = "PortPrevPolicyDetail")
	private List<PrevPolicyDetail> detailsOfPrevPolicy;
	@XmlElementWrapper(name = "HlthInfo")
	@XmlElement(name = "SHPHealthDetails")
	private List<SMHIhealthInfo> hlthInfo;
	@XmlTransient
	List<Map<String,String>> docList;
	
}
