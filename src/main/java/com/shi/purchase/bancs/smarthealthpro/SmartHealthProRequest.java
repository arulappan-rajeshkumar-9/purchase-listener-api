package com.shi.purchase.bancs.smarthealthpro;

import lombok.Data;

@Data
public class SmartHealthProRequest {

	public String serviceTransactionId;
	public String businessChannel;
	public String userCode;
	public String roleCode;
	public String proposalNumber;

}
