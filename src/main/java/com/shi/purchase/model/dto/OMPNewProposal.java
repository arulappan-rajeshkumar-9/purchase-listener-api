package com.shi.purchase.model.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OMPNewProposal {
	
	private String productCode;

	private String productType;

	private String callBackUrl;

	private String quoteId;

	private int parentCount;
	
	private int adultCount;

	private int childCount;

	private OMPProposalObjectETT objPolicyEntryETT;
	
	private String sourceSystem;
	
	private String leadId;
	
	private ProposalAnswers proposalAnswers;
}
