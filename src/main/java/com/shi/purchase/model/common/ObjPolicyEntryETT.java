package com.shi.purchase.model.common;

import java.util.List;

import javax.xml.bind.annotation.XmlElement;

import com.shi.purchase.model.FamilyDetails;
import com.shi.purchase.model.PhysicianDetails;
import com.shi.purchase.model.common.Ped;

import lombok.Data;

@Data
public class ObjPolicyEntryETT {
	private CkycCommonDetails ckycDetails;
	private String aadharYN_Yes;
	private String healthExchangeYN;
	private String healthExchangeURL;
	private String portabilityOtherReason;
	private String portabilityReason;
	private String addOnCvrSec1YN;
	private String deduction;
	private String zone;
	private String createdBy;
	private String propsalFormNo;
	private String teleCallerCode;
	private String previousPolicyDtls;
	private String aadharYN;
	private String gstIdYN;
	private String panReqYN;
	private String eiaNumber;
	private String custCatg;
	private String custType;
	private String aadharEnrollmentNo;
	private String aadharCard;
	private String gstId;
	private String gstRegId;
	private String custId;
	private String firstName;
	private String lastName;
	private String gender;
	private String address1;
	private String address2;
	private String address3;
	private String state;
	private String city;
	private String dateOfBirth;
	private String resiAddres1;
	private String resiAddres2;
	private String resiAddres3;
	private String resiState;
	private String resiCity;
	private String resiPinCode;
	private String resiArea;
	private String resiDistrict;
	private String resiSubDistrict;
	private String resiRuralUrban;
	private String telephoneNo;
	private String mobileNo;
	private String mailId;
	private String polFmDt;
	private String polToDt;
	private String planOption;
	private String intMdryCode;
	private String ffCode;
	private String divnCode;
	private String district;
	private String pincode;
	private String ruralUrban;
	private String socialYN;
	private String questionnaire;
	private String subDistrict;
	private String area;
	private String panNo;
	private String panReqYN_Yes;
	private String panReqYN_No;
	private String portabilityYN;
	private String subAgentCode;
	private String corpEmpId;
	private String spCode;
	private String bankCode;
	private String bankBranchCode;
	private String proposerOccupation;
	private String proposerAnnualIncome;
	private String parentPolicyYN;
	private String parentPolicyDetl;
	private String period;
	private ProposerBank proposerBank;
	private List<ProposerNomineeDetail> proposerNominee;
	private String faxNo;
	private String scheme;
	private String sumInsured;
	private String plan;
	private String installmentYN;
	private String installMethod;
	private String physicalCopyYN;
	private String ckycYN;
	private String ckycNumber;
	private List<FamilyDetails> familyDtls;
	private List<PhysicianDetails> physicianDtls;
	private List<RiskETT> riskInfo;
	private List<AdditionalDiscount> additionalDiscount;


}
