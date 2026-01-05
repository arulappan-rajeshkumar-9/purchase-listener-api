package com.shi.purchase.bancs.prosalreqestDto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.shi.purchase.bancs.util.NameDeserializer;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ClientRequestRoot {

	public String sourceSystem;
	public String callBackUrl;
	public ObjPolicyEntryETT objPolicyEntryETT;
	public String productCode;
	public String productType;
	public String quoteId;
	public int leadId;
	public int adultCount;
	public int parentCount;
	public int childCount;
	public String policyPdf;
	public String isRetry;
	@JsonDeserialize(using = NameDeserializer.class)
	@JsonProperty("proposalAnswers")
	public String proposalAnswers;
	public String isRenewalAddOn;
	public String zohoUrlQuery;	
	@JsonDeserialize(using = NameDeserializer.class)
	@JsonProperty("flexiAddons")
	public String flexiAddons;
	
	public String productSubType;
}
