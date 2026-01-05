package com.shi.purchase.bancs.createpartyDto;
import java.util.ArrayList;

import lombok.Data;

@Data
public class
CreatPartyRequest {
	public String serviceTransactionId;
	public String businessChannel;
	public String userCode;
	public String roleCode;
	public String stakeCode;
	public String typeOfParty;
	public String title;
	public String firstName;
	public String middleName;
	public String lastName;
	public String gender;
	public String dateOfBirth;
	public PartyProperty partyProperty;
	public ArrayList<PartyAddress> partyAddress;

}
