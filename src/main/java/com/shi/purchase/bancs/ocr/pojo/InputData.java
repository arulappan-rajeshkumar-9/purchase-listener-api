package com.shi.purchase.bancs.ocr.pojo;

import lombok.Data;

@Data
public class InputData {

	private String uploadId;
	private String flowname;
	private String expectedDocType;
	private String expectedDocSubType;
}
