package com.shi.purchase.bancs.proposalpdfcreation;

import java.util.ArrayList;

import lombok.Data;

@Data
public class PortabilityFormReq {

	public ArrayList<PortabilityInsureDetails> portabilityInsureDetails;
	public ArrayList<PortabilityFamilyMemberDetails> portabilityFamilyMemberDetails;
}
