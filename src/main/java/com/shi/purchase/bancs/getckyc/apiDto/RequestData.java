package com.shi.purchase.bancs.getckyc.apiDto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class RequestData {
	public String ckycNumber;
	public String dob;
	public String pincode;
	public String birthYear;
	public String mobileNumber;
}
