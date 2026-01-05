package com.shi.purchase.bancs.apiDto;

import java.util.ArrayList;

import lombok.Data;
@Data

public class RiskDetail {

	
	  public String riskSerialNumber;
	    public String riskCode;
	    
	    public MemberDetails memberDetails;
	    public RiskProperty riskProperty;
	    public ArrayList<RiskCoverDetail> riskCoverDetails;
}
