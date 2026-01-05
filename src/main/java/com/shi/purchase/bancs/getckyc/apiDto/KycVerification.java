package com.shi.purchase.bancs.getckyc.apiDto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class KycVerification {
	public String date;
	public String typeOfDocSubmitted;
	public String name;
	public String designation;
	public String branchName;
	public String empCode;
	public String orgName;
	public String orgCode;
}
