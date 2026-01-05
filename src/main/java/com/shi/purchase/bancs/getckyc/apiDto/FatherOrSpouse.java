package com.shi.purchase.bancs.getckyc.apiDto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FatherOrSpouse {
	public String fatherOrSpouseFlag;
	public String prefix;
	public String fName;
	public String mName;
	public String lName;
}
