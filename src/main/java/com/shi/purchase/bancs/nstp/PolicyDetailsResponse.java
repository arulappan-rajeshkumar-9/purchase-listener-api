package com.shi.purchase.bancs.nstp;

import com.shi.purchase.bancs.policyDetails.PolicyDetails;

import lombok.Data;
@Data
public class PolicyDetailsResponse {
	
	  public int errorCode;
	    public String errorDescription;
	    public PolicyDetails policyDetails;

}
