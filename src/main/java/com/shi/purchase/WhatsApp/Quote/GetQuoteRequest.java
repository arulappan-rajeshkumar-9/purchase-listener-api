package com.shi.purchase.WhatsApp.Quote;

import java.util.ArrayList;
import java.util.List;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import org.springframework.stereotype.Component;

import lombok.Data;


/**
 * @author prabhu.subramaniyan
 *
 */
@Component
@Data
public class GetQuoteRequest {
	
	@Size(min = 0, max = 55)
	@Pattern(regexp = "^[a-zA-Z0-9-]+$", message = "Field must contain only alphanumeric characters and hyphens")
	private String quoteRefId;
	
	@Size(min = 0, max = 25)
	@Pattern(regexp = "^[a-zA-Z0-9]+$", message = "Field must contain only alphanumeric characters")
	private String productId;

	private String productName;
	
	private String productSubType;
	
	private String userFlow;
	
	@Pattern(regexp = "^[0-9.]+$", message = "Field must contain only numbers and dot")
	private String insuranceCover;
	
	private String deduction;
	
	private String adults;
	
	private String child;
	
	private String schemeCode;
	
	private String ageBandInYears;
	
	private String adultDOB1;
	
	private String adultDOB2;
	
	private String zone;
	
	@Pattern(regexp = "^[0-9]+$", message = "Field must contain only numbers")
	private String pinCode;
	
	@Pattern(regexp = "^[a-zA-Z0-9 ]+$", message = "Field must contain only alphanumeric characters and Space")
	private String period;
	
	private String option1;
	
	private String plan;
	
	private String polFmDt;
	
	private String parents;
	
	private String parentDOB1;
	
	private String parentDOB2;
	
	private String parentDOB3;
	
	private String parentDOB4;
	
	private String insuranceCover2;
	private String onlineDiscountPerc;
	private String onlineDiscountYN;
	
	@Pattern(regexp = "^[0-9.]+$", message = "Field must contain only numbers and dot")
	private String policyTotalAmount;
	
	@Pattern(regexp = "^[a-zA-Z ']*$", message = "Field must contain only alphabetic characters and space")
	private String custName;
	
	@Pattern(regexp = "^[0-9]+$", message = "Field must contain only numbers")
	private String custMobile;
	
	@Email(message = "Invalid email format")
	private String custEmail;
	
	@Pattern(regexp = "^[a-zA-Z ']*$", message = "Field must contain only alphabetic characters and space")
	private String custGender;
	
	@Pattern(regexp = "^[a-zA-Z ']*$", message = "Field must contain only alphabetic characters and space")
	private String policyType;
	
	private LeadInfo leadinfo;
	
	@NotEmpty(message = "Portability is Empty")
	private String portabilityYN;
	
	private String areaCode;
	private String addDiscntYN;
	private String divnCode;
	private String category;
	private String buyBackPedYN;
	private String hospitalCashYN;
	private String patientCareYN;
	private String addOnCvrSec1YN;
	private String addOnCvrSec2YN;
	private String adultLumpSumSI;
	private String childLumpSumSI1;
	private String childLumpSumSI2;
	private String childLumpSumSI3;
	private String childDOB1;
	private String childDOB2;
	private String childDOB3;
	private String childDOB4;
	private String others;
	private String otherDOB1;
	
	@NotEmpty(message = "Source system is Empty")
	private String sourceSystem;
	
	private String divisonCode;
	private String upfrontDiscountYN;
	private String upfrontDiscountPerc;
	private String quoteType;
	private String monthlyIncome;
	private String insuranceCoverTableA;
	private String insuranceCoverTableB;
	private String insuranceCoverTableC;
	private String riskGroup;
	private String medicalExpensesExtensionCoverYN;
	private String hospitalCashCoverYN;
	private String homeConvalescenceCoverYN;
	private String includingUSACanadaYN;
	private String travelFromDate;
	private String travelToDate;
	private List<String> addOnReqs;
	private SHPAddOn addOnSHP;
	private SHPPED adult1SHPPED;
	private SHPPED adult2SHPPED;
	private SHPPED child1SHPPED;
	private SHPPED child2SHPPED;
	private SHPPED child3SHPPED;
	private String shpAddOnsKey;
	private ArrayList<SSBReq> sSBReq;
	private ArrayList<CriticalIllnessReq> criticalIllnessReq;

	private String modeOfTravel;
	private String trip;
	private String duration;
	private String lumpSumYN;
	
	private SuperStarReq superStarReq;
	private SuperStarInsuredInfo adult1SSP;
	private SuperStarInsuredInfo adult2SSP;
	private SuperStarInsuredInfo child1SSP;
	private SuperStarInsuredInfo child2SSP;
	private SuperStarInsuredInfo child3SSP;
	private SuperStarInsuredInfo child4SSP;

}
