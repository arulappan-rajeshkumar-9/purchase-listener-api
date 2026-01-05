package com.shi.purchase.bancs.responseDto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class IssuePolicyResponse {

	private String errorCode;
	private String errorDescription;
	private String policyNumber;
	private String status;
	private String proposalSubStatus;

}
