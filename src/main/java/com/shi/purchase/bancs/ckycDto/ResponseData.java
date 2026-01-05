package com.shi.purchase.bancs.ckycDto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ResponseData {

	public String ckycproposalrefid;
	 
	  
}
