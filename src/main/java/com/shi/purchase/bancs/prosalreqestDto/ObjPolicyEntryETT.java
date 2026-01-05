package com.shi.purchase.bancs.prosalreqestDto;

import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ObjPolicyEntryETT {

	public String aadharCard;
	public String aadharEnrollmentNo;
	public String aadharYN;
	public String coiNumberYN;
	public CoiPremiumDetails coiPremiumDetails;
	public Object policyPdf;
	public String aadharYNYes;
	public String addOnCvrSec1YN;
	public ArrayList<AdditionalDiscount> additionalDiscount;
	public String address1;
	public String address2;
	public String address3;
	public String area;
	public String bankBranchCode;
	public String bankCode;
	public String city;
	public CkycDetails ckycDetails;
	public String ckycNumber;
	public String ckycYN;
	public String corpEmpId;
	public String createdBy;
	public String custCatg;
	public String custId;
	public String custType;
	public String dateOfBirth;
	public String deduction;
	public String district;
	public String divnCode;
	public String eiaNumber;
	public ArrayList<FamilyDtl> familyDtls;
	public String faxNo;
	public String ffCode;
	public Object masterPolicyNo;
	public String firstName;
	public String gender;
	public String gstId;
	public String gstIdYN;
	public String gstRegId;
	public String healthExchangeURL;
	public String healthExchangeYN;
	public String installMethod;
	public String installmentYN;
	public String intMdryCode;
	public String lastName;
	public String mailId;
	public String mobileNo;
	public String panNo;
	public String panReqYN;
	public String panReqYNNo;
	public String panReqYNYes;
	public String parentPolicyDetl;
	public String parentPolicyYN;
	public String period;
	public String physicalCopyYN;
	public ArrayList<PhysicianDtl> physicianDtls;
	public String pincode;
	public String plan;
	public String planOption;
	public String polFmDt;
	public String polToDt;
	public String portabilityOtherReason;
	public String portabilityReason;
	public String portabilityYN;
	public String previousPolicyDtls;
	public String proposerAnnualIncome;
	public ProposerBank proposerBank;
	public ArrayList<ProposerNominee> proposerNominee;
	public String proposerOccupation;
	public String propsalFormNo;
	public String questionnaire;
	public String resiAddres1;
	public String resiAddres2;
	public String resiAddres3;
	public String resiArea;
	public String resiCity;
	public String resiDistrict;
	public String resiPinCode;
	public String resiRuralUrban;
	public String resiState;
	public String resiSubDistrict;
	public ArrayList<RiskInfo> riskInfo;
	public String ruralUrban;
	public String scheme;
	public String schemeCode;
	public String socialYN;
	public String spCode;
	public String state;
	public String subAgentCode;
	public String subDistrict;
	public String sumInsured;
	public String teleCallerCode;
	public String telephoneNo;
	public String zone;
	public String baseProductYN;
	public String addOnProductYN;
	public ArrayList<AddOnProduct> addOnProduct;
	@JsonProperty("SocialSector")
	public ArrayList<String> socialSector;
	public String roomRentCatg;
	public String coverNonMobileItems;
	public String cumBonus;
	public String unLimitRestoration;
	public String familyPhyName;
	public String phyPhoneNo;
	public String aadharYN_Yes;
	public String panReqYN_No;
	public String panReqYN_Yes;
	public String tripMode;
	public String travelMode;
	public String baseProductcode;
	public String isAddonProduct2;

	// super start product start
	public String superStarBonus;
	public String consumablesCover;
	public String futureshield;
	public String maternityBenefitOpted;
	public String womenCareOpted;
	public String highEndDiagnostics;
	public String annualHealthCheck;
	public String limitlessCare;
	public String reductionSpecificDisease;
	public String durableMedicalEquipment;
	public String internationalSecondOpinion;
	public String compassionateVisit;
	public String hospitalcashOpted;
	public String hospitalCashDays;
	public String hospitalCashBenefitPerDay;
	public String nRIDiscountOpted;
	public String subLimitForMaternity;

	// pa Addons
	public String paMedicalExtension;
	public String paconvalescenceYN;
	public String paHospitalCashCoverYN;
//   public String hospitalCashBenefitPerDay;
   
   
	
	public String smartNetworkdiscount;
	public String voluntaryCoPayment;
	public String voluntaryDeductible;
	public String roomRentModification;
	public String modernTreatmentOpted;
	
	public String iknowTheMember;
	public String grossPremium;
	public String gst;
	public String gstDiscount;
	public String totalPremium;
	public String nationality;
	public String isAssistedBy;
	
}
