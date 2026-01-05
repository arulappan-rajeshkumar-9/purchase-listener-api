package com.shi.purchase.bancs.apiDto;

import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MultiSetProperty {
	 public String multiSetName;
	
	    public ArrayList<MultiSetDetail> multiSetDetail;
}
