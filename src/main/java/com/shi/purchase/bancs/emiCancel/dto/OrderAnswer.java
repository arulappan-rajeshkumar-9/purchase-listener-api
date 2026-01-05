package com.shi.purchase.bancs.emiCancel.dto;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderAnswer {

	private String addressLine1;
	private String firstName;
	private String lastName;
	private String divisionCode;
	private String productTenure;
	private String mode;
	private Map<String, Boolean> consent;
	
}
