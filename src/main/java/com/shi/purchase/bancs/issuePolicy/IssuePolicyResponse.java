package com.shi.purchase.bancs.issuePolicy;

import lombok.Data;

@Data
public class IssuePolicyResponse {

    public int errorCode;
    public String errorDescription;
    public String policyNumber;
    public String status;
    public String proposalSubStatus;
	
}
