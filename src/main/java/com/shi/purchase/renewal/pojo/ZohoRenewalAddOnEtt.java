package com.shi.purchase.renewal.pojo;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class ZohoRenewalAddOnEtt {
	public List<ZohoRenewalDataAddOn> data;
}
