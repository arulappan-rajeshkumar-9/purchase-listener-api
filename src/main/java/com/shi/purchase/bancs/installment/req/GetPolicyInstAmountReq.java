package com.shi.purchase.bancs.installment.req;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties
public class GetPolicyInstAmountReq {
	
	private String roleCode;
	private String policyNumber;
	private String userCode;
	private String businessChannel;

}
