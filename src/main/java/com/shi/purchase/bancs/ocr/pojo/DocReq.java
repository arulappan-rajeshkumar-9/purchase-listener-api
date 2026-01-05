package com.shi.purchase.bancs.ocr.pojo;

import lombok.Data;

@Data
public class DocReq {

	private String docId;
	private String leadId;
	private String file;
	private String fileName;
	private String modifiedName;
}
