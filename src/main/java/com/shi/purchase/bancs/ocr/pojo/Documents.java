package com.shi.purchase.bancs.ocr.pojo;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Documents {
	
	public String partNo;
	public String aadhaarNumber;
	public String addressLine1;
	public String addressLine2;
	public String city;
	public String dob;
	public String gender;	
	public String name;
	public String pinCode;
	public String state;
	public String refId;
	public String completedTime;
	public String receivedTime;
	public String responseStatus;
	public String statusCode;

}
