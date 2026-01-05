package com.shi.purchase.model.entity;

import lombok.Data;

@Data
public class ResponseDet {
	
	private int code;
	private String message;
	private String encryptedData;
	private String data;

}
