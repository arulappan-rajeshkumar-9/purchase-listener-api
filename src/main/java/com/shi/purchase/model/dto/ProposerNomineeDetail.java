package com.shi.purchase.model.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;


@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProposerNomineeDetail {
	
	private String nomineeName;

	private String nomineeRelationship;

	private String nomineeDob;

	private String nomineeAge;

	private String nomineePercentage;

	private String appointeeName;

	private String appointeeDOB;

	private String appointeeAge;

	private String appointeeRelationship;
}
