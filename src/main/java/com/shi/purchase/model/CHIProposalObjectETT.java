package com.shi.purchase.model;

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;
import javax.xml.bind.annotation.XmlTransient;

import com.shi.purchase.ckyc.CkycDetails;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class CHIProposalObjectETT {
	
	@XmlTransient
	private String reqType;
	@XmlTransient
	private String productCode;
	@XmlElement(name="CreatedBy")
	private String createdBy;
	@XmlElement(name="ProposalFormNo")
	private String propsalFormNo;
	@XmlTransient
	private String teleCallerCode;
	@XmlElement(name="PreviousPolicyDtls")
	private String previousPolicyDtls;
	@XmlElement(name="PortabilityOtherReason")
	private String portabilityOtherReason;
	@XmlElement(name="PortabilityReason")
	private String portabilityReason;
	@XmlTransient
	private String aadharYN;
	@XmlTransient
	private String gstIdYN;
	@XmlTransient
	private String panReqYN;
	@XmlElement(name="EIANumber")
	private String eiaNumber;
	@XmlElement(name="CustCatg")
	private String custCatg;
	@XmlElement(name="CustType")
	private String custType;
	@XmlElement(name="AadharEnrollmentNo")
	private String aadharEnrollmentNo;
	@XmlElement(name="AadharCard")
	private String aadharCard;
	@XmlElement(name="GSTID")
	private String gstId;
	//@XmlElement(name="CustType")
	@XmlTransient
	private String gstRegId;
	//@XmlElement(name="CustType")
	@XmlElement(name="CustId")
	private String custId;
	@XmlElement(name="FirstName")
	private String firstName;
	@XmlElement(name="LastName")
	private String lastName;
	@XmlElement(name="Gender")
	private String gender;
	@XmlElement(name="Address1")
	private String address1;
	@XmlElement(name="Address2")
	private String address2;
	//@XmlElement(name="CustType")
	@XmlTransient
	private String address3;
	@XmlElement(name="State")
	private String state;
	@XmlElement(name="City")
	private String city;
	@XmlElement(name="DateOfBirth")
	private String dateOfBirth;
	@XmlElement(name="ResiAddres1")
	private String resiAddres1;
	@XmlElement(name="ResiAddres2")
	private String resiAddres2;
//	@XmlElement(name="CustType")
	@XmlTransient
	private String resiAddres3;
	@XmlElement(name="ResiState")
	private String resiState;
	@XmlElement(name="ResiCity")
	private String resiCity;
	@XmlElement(name="ResiPinCode")
	private String resiPinCode;
	@XmlElement(name="ResiArea")
	private String resiArea;
	@XmlElement(name="ResiDistrict")
	private String resiDistrict;
	@XmlElement(name="ResiSubDistrict")
	private String resiSubDistrict;
	@XmlElement(name="resiRuralUrban")
	private String resiRuralUrban;
	@XmlElement(name="TelephoneNo")
	private String telephoneNo;
	@XmlElement(name="MobileNo")
	private String mobileNo;
	@XmlElement(name="MailId")
	private String mailId;
	@XmlElement(name="PolFmDt")
	private String polFmDt;
	@XmlElement(name="PolToDt")
	private String polToDt;
	@XmlElement(name="IntMdryCode")
	private String intMdryCode;
	@XmlElement(name="FFCode")
	private String ffCode;
	@XmlElement(name="DivnCode")
	private String divnCode;
	@XmlElement(name="District")
	private String district;
	@XmlElement(name="Pincode")
	private String pincode;
	@XmlElement(name="RuralUrban")
	private String ruralUrban;
	@XmlElement(name="SocialYN")
	private String socialYN;
	@XmlElement(name="Questionnaire")
	private String questionnaire;
	@XmlElement(name="SubDistrict")
	private String subDistrict;
	@XmlElement(name="Area")
	private String area;
	@XmlElement(name="PanNo")
	private String panNo;
	@XmlElement(name="PanReqYN_Yes")
	private String panReqYN_Yes;
	@XmlElement(name="PanReqYN_No")
	private String panReqYN_No;
	//@XmlElement(name="CustType")
	@XmlElement(name="SubAgentCode")
	private String subAgentCode;
	@XmlElement(name="SPCode")
	private String spCode;
	@XmlElement(name="ProposerOccupation")
	private String proposerOccupation;
	@XmlElement(name="ProposerAnnualIncome")
	private String proposerAnnualIncome;
	@XmlElement(name="ProposerBank")
	private ProposerBank proposerBank;
	@XmlElementWrapper(name = "ProposerNominee") 
	@XmlElement(name="ProposerNomineeDetail")
	private List<ProposerNomineeDetail> proposerNominee;
	private String faxNo;
	@XmlElement(name="Scheme")
	private String scheme;
	@XmlElement(name="SumInsured")
	private String sumInsured;
	@XmlElement(name="AddOnCvrSec1YN")
	private String addOnCvrSec1YN;
	@XmlElement(name="Deduction")
	private String deduction;
	@XmlElement(name="Period")
	private String period;
	@XmlElement(name="InstallmentYN")
	private String installmentYN;
	@XmlElement(name="InstallMethod")
	private String installMethod;
	@XmlElement(name="PhysicalCopyYN")
	private String physicalCopyYN;
	@XmlElement(name="CkycYN")
	private String ckycYN;
	@XmlElement(name="CkycNumber")
	private String ckycNumber;
	@XmlTransient
	private CkycDetails ckycDetails;
	@XmlElementWrapper(name = "RiskInfo") 
	@XmlElement(name="ComprehensiveIndProposalRiskETT")
	private List<ComprehensiveProposalIndividualRiskETT> riskInfo;
	@XmlElementWrapper(name = "AdditionalDiscount") 
	@XmlElement(name="AddlDisc")
	private List<AddlDisc> additionalDiscount;

		


}
