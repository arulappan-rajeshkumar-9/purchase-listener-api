package com.shi.purchase.ckyc;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class PincodeResDto {
	private List<PincodeLocation> pincodeLocation;
}
