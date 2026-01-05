package com.shi.purchase.model.response;

import lombok.Data;

@Data
public class ProposalCoreResDet {
	private String serviceType;
	private String code;
	private String polsysId;
	private String proposalNumber;
	private String grossPremium;
	private String serviceTax;
	private String totalPremium;
	private String stampduty;
	private String custId;
	private String description;
	private String installmentPremium;
	private String installmentGrossPremium;
	private String InstallmentPremiumTax;
	private String quoteId;
	private String apiRemarks;
	private String leadId;
}
