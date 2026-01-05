package com.shi.purchase.bancs.getckyc.apiDto;

import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CkycGetDataResponse {

	public String statusCode;
	public String statusDescription;
	public String requestUID;
	public ArrayList<Result> results;
}
