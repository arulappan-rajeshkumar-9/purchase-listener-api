package com.shi.purchase.staremipojo;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class ZohoEMIFailure {
	public List<ZohoPojoAutoDebitMandate> data;

}
