package com.shi.purchase.WhatsApp.Model;

import lombok.Data;

@Data
public class PartyResponse {
	
	public Integer errorCode;
	public String errorDescription;
	public String partyCode;
	public String status;

}
