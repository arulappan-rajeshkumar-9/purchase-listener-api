package com.shi.purchase.bancs.prosalreqestDto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AddOnProduct {

	 public String days;
	    public String homeConvalescenceCover;
	    public String hospitalCashCover;
	    public String insuranceCover;
	    public String insuranceCoverTableA;
	    public String insuranceCoverTableB;
	    public String insuranceCoverTableC;
	    public int leadId;
	    public String medicalExpensesExtensionCover;
	    public String period;
	    public String plan;
	    public String productId;
	    public String productType;
	    public String riskGroup;
	    public String incomeDoc;
	    public String totalPremium;
	    public String totalGst;
	    public String totalAmount;
}
