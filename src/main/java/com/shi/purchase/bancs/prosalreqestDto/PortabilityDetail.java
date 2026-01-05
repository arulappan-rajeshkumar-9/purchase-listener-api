package com.shi.purchase.bancs.prosalreqestDto;

import lombok.Data;

@Data
public class PortabilityDetail {

	   private String memberIdentifier;
	    private String memberRefKey;
	    private String panNo;
	    private String preInsurerCode;
	    private String preInsurerName;
	    private String inceptionDate;
	    private String prePolicyNo;
	    private String firstRiskInceptionDate;
}
