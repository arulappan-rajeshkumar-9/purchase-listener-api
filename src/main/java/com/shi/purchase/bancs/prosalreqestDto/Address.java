package com.shi.purchase.bancs.prosalreqestDto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Address {

	public String address1;
	public String address2;
	public String zipcode;
	public String city;
	public String district;
	public String state;
	public String stateCode;
}
