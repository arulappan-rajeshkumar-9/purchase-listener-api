package com.shi.purchase.bancs.req.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class GetPolicyDetails {

	private String serviceTransactionId;
	private String businessChannel;
	private String userCode;
	private String roleCode;
	private String policyNumber;

}
