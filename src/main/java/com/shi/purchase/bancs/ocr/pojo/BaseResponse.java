package com.shi.purchase.bancs.ocr.pojo;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class BaseResponse {
	private String statusCode;
	private String statusDesc;
	private List<String> dmsId;
	private ArrayList<String> error;
	private AadhaarDetails aadhaarDetails;
	private String timeStamp;
}