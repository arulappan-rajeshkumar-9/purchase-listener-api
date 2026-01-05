package com.shi.purchase.bancs.ckycDto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown=true)
public class PEPDetails {

	  @JsonProperty("PEPRemarks") 
	    public String pEPRemarks;
	    @JsonProperty("PEP") 
	    public String pEP;
	    @JsonProperty("PEPName") 
	    public String pEPName;
	    @JsonProperty("PEPRel") 
	    public String pEPRel;
}
