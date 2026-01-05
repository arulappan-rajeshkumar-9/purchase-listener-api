package com.shi.purchase.bancs.smarthealthpro;

import java.util.ArrayList;

import lombok.Data;

@Data
public class SmartHealthResponse {
	 public int errorCode;
	    public String errorDescription;
	    public String policyNumber;
	    public String policyStatus;
	    public String proposalSubStatus;
	    public String proposalMERStatus;
	    public String tvcStatus;
	    public String tvcRemarks;
	    public String approvalWorkflowStatus;
	    public String approvalWorkflowRemarks;
	    public String policyPremium;
	    public String netPremiumBeforeDiscount;
	    public String netPremiumAfterDiscount;
	    public String discountedAmount;
	    public String discountPercentage;
	    public String gst;
	    public String stampDuty;
	    public String totalPremiumBeforeDiscount;
	    public String totalPremiumAfterDiscount;
	    public String collectionMode;
	    public String collectionDate;
	    public String policyConvertedDate;
	    public String totalCollectedAmount;
	    public String totalDueAmount;
	    public ArrayList<Insured> insureds;
}
