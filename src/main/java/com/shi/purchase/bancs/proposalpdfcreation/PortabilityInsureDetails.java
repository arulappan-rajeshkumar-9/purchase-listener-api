package com.shi.purchase.bancs.proposalpdfcreation;

import lombok.Data;

@Data
public class PortabilityInsureDetails {

	public String nameOfThePolicyHolder;
	
	public String addressLine1;
	public String addressLine2;
	public String pincode;
	public String state;
	public String city;
	public String area;
	public String telephoneNo;
	public String emailId;
	public String aadhaarNo;
	public String panNo;
	
	public String nameOfTheInsurer;
	public String nameOfTheProduct;
	public String policyNumber;
	public String periodOfInsurance;
	public String typeOfPolicy;
	public String policyInceptionDate;
	
	public String nameOfTheProductProposed;
	public String sumInsuredProposed;
	public String reasonOfPortability;
}
