package com.shi.purchase.bancs.ocr.pojo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DocumentUpload{
    public String fileName;
    public String tempStorageUrl;
    public String fileId;
    public String contentType;
    public String dmsUploadID;
}