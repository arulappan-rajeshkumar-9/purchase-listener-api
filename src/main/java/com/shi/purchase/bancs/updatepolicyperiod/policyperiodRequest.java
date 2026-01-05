package com.shi.purchase.bancs.updatepolicyperiod;

import lombok.Data;

@Data
public class policyperiodRequest {

	public String serviceTransactionId;
	public String policyExpiryDate;
	public String roleCode;
	public String proposalNumber;
	public String policyInceptionDate;
	public String userCode;
	public String businessChannel;
}
