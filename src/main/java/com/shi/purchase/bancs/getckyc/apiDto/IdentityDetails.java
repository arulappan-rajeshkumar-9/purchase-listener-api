package com.shi.purchase.bancs.getckyc.apiDto;

import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class IdentityDetails {

	public String type;
	public String number;
	public String verificationStatus;
	public String count;
	public ArrayList<IdentityDetails> identityDetails;
}
