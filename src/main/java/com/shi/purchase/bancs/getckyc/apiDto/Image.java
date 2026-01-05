package com.shi.purchase.bancs.getckyc.apiDto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Image {
	public String code;
	public String type;
	public String branchCode;
	public String localOrGlobal;
	public String data;
}
