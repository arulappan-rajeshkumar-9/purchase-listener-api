package com.shi.purchase.model.sghi;

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;
import javax.xml.bind.annotation.XmlTransient;

import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@Data

public class SGHIProposalObjectETT {

	@XmlTransient
	private String aadharYN;
	@XmlTransient
	private String gstIdYN;
	@XmlTransient
	private String panReqYN;
	@XmlElement(name = "PolOpenPolNo")
	private String propsalFormNo;
	@XmlElement(name = "COI_Num_Gen")
	private String coiNumberYN;
	@XmlElement(name = "ProductCode")
	private String productCode;
	@XmlTransient
	private String custCatg;
	@XmlTransient
	private String custType;
	@XmlTransient
	private Integer adharYN_Yes;
	@XmlTransient
	private Integer aadharYN_No;
	@XmlTransient
	private String aadharEnrollmentNo;
	@XmlTransient
	private String aadharCard;
	@XmlTransient
	private String gstId;
	@XmlTransient
	private Integer gstIdYN_Yes;
	@XmlTransient
	private Integer gstIdYN_No;
	@XmlTransient
	private String custId;
	@XmlElement(name = "Name")
	private String firstName;
	@XmlTransient
	private String lastName;
	@XmlElement(name = "Gender")
	private String gender;
	@XmlElement(name = "Address")
	private String address1;
	@XmlTransient
	private String address2;
	@XmlTransient
	private String address3;
	@XmlElement(name = "State")
	private Integer state;
	@XmlElement(name = "City")
	private String city;
	@XmlElement(name = "DateOfBirth")
	private String dateOfBirth;
	@XmlElement(name = "AgeinYrs")
	private String ageInYrs;
	@XmlElement(name = "AgeinMths")
	private String ageInMths;
	@XmlElement(name = "Relation")
	private String relation;
	@XmlElement(name = "PlanA_SI")
	private String planASI;
	@XmlElement(name = "PlanB_SI")
	private String planBSI;
	@XmlElement(name = "PlanC_SI")
	private String planCSI;
	@XmlElement(name = "PlanD_SI")
	private String planDSI;
	@XmlElement(name = "PlanE_SI")
	private String planESI;
	@XmlElement(name = "PlanF_SI")
	private String planFSI;
	@XmlElement(name = "PlanF_DefinedLimit")
	private String planFDefinedLimit;
	@XmlElement(name = "PreExstDisease")
	private String preExstDisease;
	@XmlElement(name = "SPCode")
	private String spCode;
	@XmlTransient
	private String resiAddres1;
	@XmlTransient
	private String resiAddres2;
	@XmlTransient
	private String resiAddres3;
	@XmlTransient
	private Integer resiState;
	@XmlTransient
	private String resiCity;
	@XmlTransient
	private String resiPinCode;
	@XmlTransient
	private String resiArea;
	@XmlTransient
	private String resiDistrict;
	@XmlTransient
	private String resiSubDistrict;
	@XmlTransient
	private Integer resiRuralUrban;
	@XmlElement(name = "MobileNo")
	private String mobileNo;
	@XmlElement(name = "MailId")
	private String mailId;
	@XmlElement(name = "PolFmDt")
	private String polFmDt;
	@XmlElement(name = "PolToDt")
	private String polToDt;
	@XmlTransient
	private String intMdryCode;
	@XmlElement(name = "FFCode")
	private String ffCode;
	@XmlElement(name = "DivnCode")
	private String divnCode;
	@XmlTransient
	private String district;
	@XmlElement(name = "Pincode")
	private String pincode;
	@XmlTransient
	private Integer ruralUrban;
	@XmlTransient
	private String socialYN;
	@XmlTransient
	private String questionnaire;
	@XmlTransient
	private String subDistrict;
	@XmlTransient
	private String area;
	@XmlTransient
	private String panNo;
	@XmlTransient
	private Integer panReqYN_Yes;
	@XmlTransient
	private Integer panReqYN_No;
	@XmlElement(name = "Occupation")
	private String proposerOccupation;
	@XmlTransient
	private String proposerAnnualIncome;
	@XmlElementWrapper(name = "ProposerNominee")
	@XmlElement(name = "ProposerNomineeDetail")
	private List<ProposerNomineeDetail> proposerNominee;
	@XmlElement(name = "Scheme")
	private String scheme;
	@XmlTransient
	private String zone;
	@XmlElement(name = "Period")
	private String period;
	@XmlElement(name = "LegalHeir")
	private String legalHeir;
	@XmlTransient
	private String sumInsured;
	@XmlTransient
	private String addOnCvrSec1YN;
	@XmlTransient
	private String deduction;
	@XmlTransient
	private String installmentYN;
	@XmlTransient
	private String installMethod;
	@XmlTransient
	private String physicalCopyYN;
	@XmlTransient
	private String ckycYN;
	@XmlElement(name="BankAccNo")
	private String accountNo;
	@XmlElement(name="BankBranchCode")
	private String bankbranchCode;
	@XmlElement(name="BankRelation")
	private String bankRelation;
	@XmlElement(name="BankCode")
	private String bankcode;
	@XmlTransient
	private String ckycNumber;
	private PlanDetails planDetails;
	@XmlElement(name="COIPremiumDetails")
	private COIPremiumDetails coiPremiumDetails;
	@XmlTransient
	private ProposerBank proposerBank;
//	@XmlElementWrapper(name = "SGHIBenefitDependents")
	@XmlElement(name = "SGHIBenefitDependents")
	private List<SGHIProposalBenefitDependents> riskInfo;
	

}
