package com.shi.purchase.bancs.ocr.pojo;

import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SliceAndClassified {

	public Object originalFileName;
    public ArrayList<Document> documents;
    public Object originalFileType;
    public int fileSize;
    public Object partNo;
    public Object errorCode;
    public Object errorMessage;
    public String wholeDocValidation;
}
