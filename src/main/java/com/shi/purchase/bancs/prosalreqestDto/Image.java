package com.shi.purchase.bancs.prosalreqestDto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Image {
	  public String docCode;
	    public String docId;
	      public String dmsUploadId;
}
