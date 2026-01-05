package com.shi.purchase.bancs.nstp;

import lombok.Data;

@Data
public class GetPolicyRequest {
	public String serviceTransactionId;
	public String businessChannel;
	public String userCode;
	public String roleCode;
	public String policyNumber;
	
}
