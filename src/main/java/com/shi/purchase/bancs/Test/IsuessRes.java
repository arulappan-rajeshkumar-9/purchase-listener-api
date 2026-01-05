package com.shi.purchase.bancs.Test;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;
@Data
public class IsuessRes {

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
