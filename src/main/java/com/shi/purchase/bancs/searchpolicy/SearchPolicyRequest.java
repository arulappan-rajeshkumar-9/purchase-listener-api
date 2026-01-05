package com.shi.purchase.bancs.searchpolicy;

import java.util.ArrayList;

import lombok.Data;

@Data
public class SearchPolicyRequest {
	public int errorCode;
	public String errorDescription;
	public ArrayList<PolicyDetail> policyDetails;

}
