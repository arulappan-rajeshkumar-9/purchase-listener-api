package com.shi.purchase.bancs.Test;

import lombok.Data;

@Data
public class ResponseData {
	String leadId;
	String proposalNumber;
	String isCollectPreiumSuccess;
	String issueQuoeteSuccess;
	String issuePolicySuccess;
    String collepreiumRequest; 
    String policyNumber;
}
