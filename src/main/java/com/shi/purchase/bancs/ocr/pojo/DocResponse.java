package com.shi.purchase.bancs.ocr.pojo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DocResponse {

	private String clientId;
	private String useCaseId;	
	private String requestId;
	private String responseCode;
	private String responseMessage;
	private String uploadId;
	private String errorCode;
	private String errorMessage;
	private String displayMessage;
}
