package com.shi.purchase.bancs.dmsfileupload;

import lombok.Data;

@Data
public class DMSFileUploadRequest {

	public String category;
	public String subCategory;
	public String fileType;
	public String documentName;
	public String source;
	public String documentImage;
}
