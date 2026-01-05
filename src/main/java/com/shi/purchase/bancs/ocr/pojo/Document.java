package com.shi.purchase.bancs.ocr.pojo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Document {
    public String classifiedType;
    public String classifiedSubType;
    public String documentName;
    public String documentUrl;
    public int documentPageNo;
    public boolean isValidDocType;
    public String partNo;
    public Object confidenceDescriptionMap;
    public String validation;
    public String fileId;
    public String maskedUrl;
}
