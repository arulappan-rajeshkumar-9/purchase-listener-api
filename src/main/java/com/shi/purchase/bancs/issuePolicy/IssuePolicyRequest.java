package com.shi.purchase.bancs.issuePolicy;

import lombok.Data;

@Data
public class IssuePolicyRequest {

    public String serviceTransactionId;
    public String businessChannel;
    public String userCode;
    public String roleCode;
    public String proposalNumber;
	
}
	