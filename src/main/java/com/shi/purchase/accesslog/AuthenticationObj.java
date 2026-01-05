package com.shi.purchase.accesslog;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Data;

@Data
@JsonPropertyOrder({ "timestamp", "Action", "User", "Application", "Source-IP-Address", "Access-Location",
		"Second-Factor", "Status", "Request-Method", "Request-URL", "Host", "Client-ID" })
public class AuthenticationObj {

	@JsonProperty("@timestamp")
	public String timestamp;

	@JsonProperty("Action")
	public String action;

	@JsonProperty("User")
	public String user;

	@JsonProperty("Application")
	public String application;

	@JsonProperty("Source-IP-Address")
	public String srcIp;

	@JsonProperty("Access-Location")
	public String location;

	@JsonProperty("Second-Factor")
	public String secondfactor;

	@JsonProperty("Status")
	public String status;

	@JsonProperty("Request-Method")
	public String reqMethod;

	@JsonProperty("Request-URL")
	public String reqURL;

	@JsonProperty("Host")
	public String host;

	@JsonProperty("Client-ID")
	public String clientId;

}