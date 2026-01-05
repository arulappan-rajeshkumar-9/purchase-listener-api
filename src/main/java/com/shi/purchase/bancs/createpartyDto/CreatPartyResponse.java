package com.shi.purchase.bancs.createpartyDto;

import lombok.Data;

@Data
public class CreatPartyResponse {
	int errorCode;
	String errorDescription;
	String partyCode;
	String status;
}
