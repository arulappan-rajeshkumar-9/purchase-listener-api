package com.shi.purchase.bancs.apiDto;

import java.util.ArrayList;

import lombok.Data;
@Data
public class ProposerDetails {
	  public String partyCode;
	    public String stakeCode;
	    public String typeOfParty;
	    public String gender;
	    public String title;
	    public String firstName;
	    public String lastName;
	    public String middleName;
	    public String dateOfBirth;
	    public String occupation;
	    public String nationality;
	    public PartyProperty partyProperty;
	    public ArrayList<PartyAddress> partyAddress;
}
