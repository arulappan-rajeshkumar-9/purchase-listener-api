package com.shi.purchase.bancs.ocr.pojo;

import java.util.ArrayList;

import lombok.Data;

@Data
public class DocRes {

	private String statusCode;
	private String statusDesc;
	private String dmsId;
	private ArrayList<String> error;
	private AadhaarDetails aadhaarDetails;
}
