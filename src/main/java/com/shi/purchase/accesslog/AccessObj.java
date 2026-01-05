package com.shi.purchase.accesslog;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.Data;

@Data
@JsonPropertyOrder({ "timestamp", "type", "Host", "clientIP", "user", "request", "request-uri", "responseCode",
		"contentLength", "processingTime", "HOSTNAME", "APPLICATION_NAME", "User-Agent", "Referer","x-forwarded-for","Response" })
public class AccessObj {
	
	@JsonProperty("@timestamp")
	public String timestamp;
	
	@JsonProperty("type")
	public String type;
	
	@JsonProperty("Host")
	public String host;
	
	@JsonProperty("clientIP")
	public String clientIP;
	
	@JsonProperty("user")
	public String user;
	
	@JsonProperty("request")
	public String request;
	
	@JsonProperty("request-uri")
	public String requestUri;
	
	@JsonProperty("responseCode")
	public String responseCode;
	
	@JsonProperty("contentLength")
	public String contentLength;
	
	@JsonProperty("processingTime")
	public String processingTime;
	
	@JsonProperty("HOSTNAME")
	public String hostName;
	
	@JsonProperty("APPLICATION_NAME")
	public String applicationName;
	
	@JsonProperty("User-Agent")
	public String userAgent;
	
	@JsonProperty("Referer")
	public String referer;
	
	@JsonProperty("x-forwarded-for")
	public String xForwardedFor;
	
	@JsonProperty("Response")
	public Resobj response;
}
