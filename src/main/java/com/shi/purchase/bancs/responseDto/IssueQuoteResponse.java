package com.shi.purchase.bancs.responseDto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class IssueQuoteResponse {

	private String errorCode;
	private String errorDescription;
	private String proposalNumber;
	private String status;
	private String proposalSubStatus;
	private String proposalMERStatus;
	private String policyPremium;
	private String netPremiumBeforeDiscount;
	private String netPremiumAfterDiscount;
	private String discountedAmount;
	private String discountPercentage;
	private String gst;
	private String stampDuty;
	private String totalPremiumBeforeDiscount;
	private String totalPremiumAfterDiscount;
    @JsonProperty("NSTP") 
	private String NSTP;

}
