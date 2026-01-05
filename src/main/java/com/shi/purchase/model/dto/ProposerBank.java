package com.shi.purchase.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProposerBank {

	private String nameAsPerBank;

	private String bankCode;

	private String bankName;

	private String bankBranchName;

	private String accountType;

	private String accountNo;

	private String ifscCode;
}
