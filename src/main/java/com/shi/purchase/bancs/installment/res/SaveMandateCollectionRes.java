package com.shi.purchase.bancs.installment.res;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties
public class SaveMandateCollectionRes {
	
	private Integer errorCode;
	private String errorDescription;

}
