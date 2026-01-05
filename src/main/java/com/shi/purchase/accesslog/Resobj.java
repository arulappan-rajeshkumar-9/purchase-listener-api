package com.shi.purchase.accesslog;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.Data;

@Data
@JsonPropertyOrder({"Content-Type", "Content-Length"})
public class Resobj {

	@JsonProperty("Content-Type")
	public String contentType;

	@JsonProperty("Content-Length")
	public String contentLength;
}
