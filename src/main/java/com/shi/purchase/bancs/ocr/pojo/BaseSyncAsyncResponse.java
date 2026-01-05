package com.shi.purchase.bancs.ocr.pojo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BaseSyncAsyncResponse {

	 @JsonProperty("BaseSyncAsyncResponse")
	private BaseErrorResponse BaseSyncAsyncResponse;
}
