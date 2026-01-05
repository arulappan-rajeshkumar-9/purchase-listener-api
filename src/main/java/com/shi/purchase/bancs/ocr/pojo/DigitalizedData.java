package com.shi.purchase.bancs.ocr.pojo;

import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DigitalizedData {
	
	public Object originalFileName;
	public ArrayList<Documents> documents;

}
