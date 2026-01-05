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
public class DSIProposalObjectEtt {

	@XmlElement(name = "CreatedBy")
	private String createdBy;
	@XmlElement(name = "ProposalFormNo")
	private String propsalFormNo;
	@XmlElement(name = "TeleCallerCode")
	private String teleCallerCode;
	@XmlElement(name = "PreviousPolicyDtls")
	private String previousPolicyDtls;
	@XmlElement(name = "EIANumber")
	private String eiaNumber;
	@XmlElement(name = "CustCatg")
	private String custCatg;
	@XmlElement(name = "CustType")
	private String custType;
	@XmlElement(name="AadharYN_Yes")
	private String adharYN_Yes;
	@XmlElement(name="AadharYN_No")
	private String aadharYN_No;
	@XmlTransient
	private String aadharYN;
	@XmlElement(name="GSTID")
	private String gstId;
	@XmlTransient
	private String gstRegId;
	@XmlElement(name="GSTIDYN_Yes")
	private String gstIdYN_Yes;
	@XmlElement(name="GSTIDYN_No")
	private String gstIdYN_No;
	@XmlElement(name = "AadharEnrollmentNo")
	private String aadharEnrollmentNo;
	@XmlElement(name = "AadharCard")
	private String aadharCard;
	@XmlElement(name="healthExchangeYN")
	private String healthExchangeYN;
	@XmlElement(name="HealthExchangeURL")
	private String healthExchangeURL;
	@XmlElement(name = "PortabilityOtherReason")
	private String portabilityOtherReason;
	@XmlElement(name = "PortabilityReason")
	private String portabilityReason;
	@XmlTransient
	private String panReqYN;
	// @XmlElement(name="CustType")
	@XmlElement(name = "CustId")
	private String custId;
	@XmlElement(name = "FirstName")
	private String firstName;
	@XmlElement(name = "LastName")
	private String lastName;
	@XmlElement(name = "Gender")
	private String gender;
	@XmlElement(name = "Address1")
	private String address1;
	@XmlElement(name = "Address2")
	private String address2;
	@XmlElement(name = "Address3")
	private String address3;
	@XmlElement(name = "State")
	private String state;
	@XmlElement(name = "City")
	private String city;
	@XmlElement(name = "DateOfBirth")
	private String dateOfBirth;
	@XmlElement(name = "ResiAddres1")
	private String resiAddres1;
	@XmlElement(name = "ResiAddres2")
	private String resiAddres2;
	@XmlElement(name = "ResiAddres3")
	private String resiAddres3;
	@XmlElement(name = "ResiState")
	private String resiState;
	@XmlElement(name = "ResiCity")
	private String resiCity;
	@XmlElement(name = "ResiPinCode")
	private String resiPinCode;
	@XmlElement(name = "ResiArea")
	private String resiArea;
	@XmlElement(name = "ResiDistrict")
	private String resiDistrict;
	@XmlElement(name = "ResiSubDistrict")
	private String resiSubDistrict;
	@XmlElement(name = "ResiRuralUrban")
	private String resiRuralUrban;
	@XmlElement(name = "TelephoneNo")
	private String telephoneNo;
	@XmlElement(name = "MobileNo")
	private String mobileNo;
	@XmlElement(name = "MailId")
	private String mailId;
	@XmlElement(name = "PolFmDt")
	private String polFmDt;
	@XmlElement(name = "PolToDt")
	private String polToDt;
	@XmlElement(name = "FaxNo")
	private String faxNo;
	@XmlElement(name = "District")
	private String district;
	@XmlElement(name = "Pincode")
	private String pincode;
	@XmlElement(name = "RuralUrban")
	private String ruralUrban;
	@XmlElement(name = "SocialYN")
	private String socialYN;
	@XmlElement(name = "Questionnaire")
	private String questionnaire;
	@XmlElement(name = "SubDistrict")
	private String subDistrict;
	@XmlElement(name = "Area")
	private String area;
	@XmlElement(name = "PanNo")
	private String panNo;
	@XmlElement(name = "PanReqYN_Yes")
	private String panReqYN_Yes;
	@XmlElement(name = "PanReqYN_No")
	private String panReqYN_No;
	@XmlElement(name = "PortabilityYN")
	private String portabilityYN;
	@XmlElement(name = "SubAgentCode")
	private String subAgentCode;
	@XmlElement(name = "SPCode")
	private String spCode;
	@XmlElement(name = "ProposerOccupation")
	private String proposerOccupation;
	@XmlElement(name = "ProposerAnnualIncome")
	private String proposerAnnualIncome;
	@XmlElement(name = "Period")
	private String period;
	@XmlElement(name = "InstallmentYN")
	private String installmentYN;
	@XmlElement(name = "InstallMethod")
	private String installMethod;
	@XmlElement(name = "PhysicalCopyYN")
	private String physicalCopyYN;
	@XmlElement(name = "CkycYN")
	private String ckycYN;
	@XmlElement(name = "CkycNumber")
	private String ckycNumber;
	@XmlElement(name = "IntMdryCode")
	private String intMdryCode;
	@XmlElement(name = "FFCode")
	private String ffCode;
	@XmlElement(name = "DivnCode")
	private String divnCode;
	@XmlElement(name = "PlanOption")
	private String plan;
	@XmlElement(name = "ProposerBank")
	private ProposerBank proposerBank;
	@XmlElementWrapper(name = "ProposerNominee")
	@XmlElement(name = "ProposerNomineeDetail")
	private List<ProposerNomineeDetail> proposerNominee;
	@XmlTransient
	private CkycDetails ckycDetails;
	@XmlElementWrapper(name = "RiskDtls")
	@XmlElement(name = "DSINewProposalRiskEntryETT")
	private List<DSIProposalINDRiskEtt> riskInfo;
	@XmlElementWrapper(name = "AdditionalDiscount")
	@XmlElement(name = "DSINewAddlDisc")
	private List<AddlDisc> additionalDiscount;
	@XmlElementWrapper(name = "FamilyDtls")
	@XmlElement(name = "RiskFamilyDtls")
	private List<FamilyDetails> familyDtls;
	@XmlElementWrapper(name = "PhysicianDtls")
	@XmlElement(name = "PhysicianDtls")
	private List<PhysicianDetails> physicianDtls;

}
