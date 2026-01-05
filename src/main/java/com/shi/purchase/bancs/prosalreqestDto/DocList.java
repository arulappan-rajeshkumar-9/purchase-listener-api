package com.shi.purchase.bancs.prosalreqestDto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class DocList {

	@JsonIgnoreProperties
	 @JsonProperty("Proposal_Form") 
	public String proposal_Form;
	@JsonIgnoreProperties
	 @JsonProperty("Age_Proof") 
	public String Age_Proof;
}
