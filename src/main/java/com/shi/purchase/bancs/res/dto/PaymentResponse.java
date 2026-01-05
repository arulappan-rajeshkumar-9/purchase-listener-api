package com.shi.purchase.bancs.res.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class PaymentResponse {
	
	private String errorCode;
	private String errorDescription;
	private String receiptNumber;

}
