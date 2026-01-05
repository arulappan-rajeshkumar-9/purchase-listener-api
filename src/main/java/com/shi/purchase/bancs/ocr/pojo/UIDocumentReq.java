package com.shi.purchase.bancs.ocr.pojo;

import java.util.List;

import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.shi.purchase.bancs.ocr.validator.ListSize;
import com.shi.purchase.bancs.ocr.validator.NotNullNotEmpty;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UIDocumentReq {

	@NotNullNotEmpty
	private String docId;
	@NotNullNotEmpty
	private String leadId;

	@NotNull
	@ListSize
	private List<String> files;
}
