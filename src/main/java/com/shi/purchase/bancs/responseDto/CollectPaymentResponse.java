package com.shi.purchase.bancs.responseDto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@JsonIgnoreProperties(allowSetters = true)
@Data
public class CollectPaymentResponse {

	private Long errorCode;
	private String errorDescription;
	private String receiptNumber;

}
