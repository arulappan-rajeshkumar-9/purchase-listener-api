package com.shi.purchase.bancs.prosalreqestDto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DifferentlyAble {

	public int hasDisability;
	public String category;
	public String percentage;
	public String udidno;
}
