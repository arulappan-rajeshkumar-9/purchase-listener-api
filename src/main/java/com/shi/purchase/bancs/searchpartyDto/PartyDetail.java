package com.shi.purchase.bancs.searchpartyDto;
import java.util.ArrayList;
import lombok.Data;

@Data
public class PartyDetail {

	public String partyCode;
	public String firstName;
	public Object lastName;
	public String mobileNumber;
	public String dateOfBirth;
	public Object passportNo;
	public Object panNo;
	public Object emailId;
	public Object ckycNumber;
	public String stakeName;
	public String partyStatus;
	public String partyType;
	public ArrayList<ScrollInfo> scrollInfo;
}
