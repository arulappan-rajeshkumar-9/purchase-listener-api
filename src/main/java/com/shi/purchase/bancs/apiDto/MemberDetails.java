package com.shi.purchase.bancs.apiDto;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)  
public class MemberDetails {
	 public String partyCode;
	   public String stakeCode;
	    public String typeOfParty;
	    public String gender;
	    public String title;
	    public String firstName;
	    public String lastName;
	    public String dateOfBirth;
	    public String occupation;
	    public PartyProperty partyProperty;
	
}
