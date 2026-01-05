package com.shi.purchase.bancs.searchpartyDto;

import java.util.ArrayList;

import lombok.Data;

@Data
public class SearchPartyResponse {

	public int errorCode;
	public String errorDescription;
	public ArrayList<PartyDetail> partyDetails;
}
