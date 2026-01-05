package com.shi.purchase.bancs.updatepolicyperiod;

import lombok.Data;

@Data
public class policyperiodResponse {
	public int errorCode;
	public String errorDescription;
	public String proposerCode;
	public String proposalNumber;
	public String status;
	public String proposalSubStatus;
	public String proposalMERStatus;
	public String policyPremium;
	public String netPremiumBeforeDiscount;
	public String netPremiumAfterDiscount;
	public String discountedAmount;
	public String discountPercentage;
	public String gST;
	public String stampDuty;
	public String totalPremiumBeforeDiscount;
	public String totalPremiumAfterDiscount;
	public String netPremiumSingle;
	public String taxAmountSingle;
	public String totalPremiumSingle;
	public String firstInstallmentPremium;
}
