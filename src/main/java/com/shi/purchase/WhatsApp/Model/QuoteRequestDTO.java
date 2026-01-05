package com.shi.purchase.WhatsApp.Model;

import lombok.Data;

@Data
public class QuoteRequestDTO {

	private String productCode;
	private String pinCode;
	private String adultDOB1;
	private String adultDOB2;
	private String childDOB1;
	private String childDOB2;
	private String childDOB3;
	private String childDOB4;
	
	private String insuranceCover;
	private String sourceSystem;
	
	
	
}
