package com.shi.purchase.renewal.pojo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class ZohoRenewalData {
	public String Transaction_Id;
	public String Receipt_Number;
	public String Camspay_Refno;
	public String Transaction_Date;
	public String Card_Type;
	public String Approved_Policy_System_Id;
	public String Transaction_Payment_Type;
	public String Payment_Status;
	public String Status_Description;
	public String id;
	public String Payment_Description;
	public String Approved_Policy_Number;
	public String Card_Number;
	public String Paid_Amount;
	public String Amount;
	public String Upsell_Total_Premium;
	public String Is_Upsell;
	public String Upsell_Sum_Insured;
	public String Source_Type;

}
