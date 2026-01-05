package com.shi.purchase.bancs.ocr.pojo;

import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ResponseMessage {
	
    public Id _id;
    public String flowname;
    public String createdOn;
    public ArrayList<DocumentUpload> documentUpload;
    public String createdDate;
    public String createdBy;
    public String fileTtl;
    public String status;
    public Object updatedDate;
    public Object updatedBy;
    public ArrayList<SliceAndClassified> sliceAndClassified;
    public ArrayList<MaskedDetail> maskedDetails;
    public ArrayList<DigitalizedData> digitalizedData;
    public Object dmsPushDocs;
    public Object overallStatus;
}
