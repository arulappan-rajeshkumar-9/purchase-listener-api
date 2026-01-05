package com.shi.purchase.bancs.ckycDto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class AmlDetails {
	   @JsonProperty("PEPDetails") 
	    public PEPDetails pEPDetails;
	    public String occupation;
	    public String incomeSource;
}
