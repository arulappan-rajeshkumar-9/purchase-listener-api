package com.shi.purchase.bancs.getckyc.apiDto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ContactDetails {
	public String residentStdCode;
	public String residentTelNumber;
	public String officeStdCode;
	public String officeTelNumber;
	public String mobile;
	public String email;
}
