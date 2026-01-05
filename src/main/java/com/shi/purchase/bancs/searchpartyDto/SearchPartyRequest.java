package com.shi.purchase.bancs.searchpartyDto;

import lombok.Data;

@Data
public class SearchPartyRequest {
	public String serviceTransactionId;
	public String businessChannel;
	public String userCode;
	public String roleCode;
	public String partyCode;
	public String mobileNumber;
	public String dateOfBirth;
	public String panNo;
	public String emailId;
	public String stakeName;
}
