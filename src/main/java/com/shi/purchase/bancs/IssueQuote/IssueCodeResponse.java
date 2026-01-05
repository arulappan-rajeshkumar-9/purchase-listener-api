package com.shi.purchase.bancs.IssueQuote;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class IssueCodeResponse {
	 public int errorCode;
	    public String errorDescription;
	    public String proposalNumber;
	    public String status;
	    public String proposalSubStatus;
	    public String proposalMERStatus;
	    public String policyPremium;
	    public String netPremiumBeforeDiscount;
	    public String netPremiumAfterDiscount;
	    public String discountedAmount;
	    public String discountPercentage;
	    public String gst;
	    public String stampDuty;
	    public String totalPremiumBeforeDiscount;
	    public String totalPremiumAfterDiscount;
	    @JsonProperty("NSTP") 
	    public String nSTP;
}
