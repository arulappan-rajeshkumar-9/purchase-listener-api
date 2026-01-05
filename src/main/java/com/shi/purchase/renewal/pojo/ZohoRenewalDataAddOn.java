package com.shi.purchase.renewal.pojo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class ZohoRenewalDataAddOn {
	public String id;
	public String Is_Add_On;
	public String Add_on_Policy_Number;
	public String Add_on_Product_Code;
	public String Add_on_Total_Premium;
	public String Add_on_Sum_Insured;
	public String Number_of_Add_On;
	public String Add_on_Proposal_Number;

}
