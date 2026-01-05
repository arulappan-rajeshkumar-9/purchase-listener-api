package com.shi.purchase.bancs.apiDto;

import java.util.ArrayList;

import lombok.Data;

@Data
public class PolicyGenerationRoot {

	public String productCode;
	public String paymentMode;
	public String policyInceptionDate;
	public String policyExpiryDate;
	public String policyDurationunit;
	public String policyDuration;
	public String paymentFrequency;
	public String scrollNumber;
	public ProposerDetails proposerDetails;
	public PolicyProperty policyProperty;
	public ArrayList<PolicyRelation> policyRelations;
	public ArrayList<RiskDetail> riskDetails;
	public String serviceTransactionId;
	public String businessChannel;
	public String userCode;
	public String roleCode;
}
