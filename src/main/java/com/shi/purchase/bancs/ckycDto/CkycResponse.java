package com.shi.purchase.bancs.ckycDto;

import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CkycResponse {

	public String statusCode;
	public String statusDescription;
	public String requestUID;
	public ArrayList<Result> results;
}
