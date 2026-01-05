package com.shi.purchase.bancs.ocr.pojo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Id {
	public String uploadId;
    public String useCaseId;
    public String clientId;
    public String requestId;
    public Object parentUploadId;
}
