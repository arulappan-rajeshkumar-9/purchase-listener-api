package com.shi.purchase.model.common;

import lombok.Data;

@Data
public class PreviousPolicyDetails {
	private String year;
	private String insurerName;
	private String productName;
	private String policyType;
	private String policyNo;
	private String customerID;
	private String policyFmdt;
	private String policyToDt;
	private String uwYear;
	private String sumInsured;
	private String cumBonus;
	private String noOfClaims;
	private String claimedAmount;
	private String natureOfIllness;
	private String waiver_30Days;
	private String exclusion_1stYear;
	private String exclusion_2ndYear;
	private String waiver_PED;
}
