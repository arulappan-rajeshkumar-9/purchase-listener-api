package com.shi.purchase.bancs.res.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.shi.purchase.bancs.policyDetails.PolicyDetails;

import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class GetPolicyDetailResponse {

	private int errorCode;
	private String errorDescription;
	private PolicyDetails policyDetails;

}
