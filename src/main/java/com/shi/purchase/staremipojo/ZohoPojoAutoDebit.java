package com.shi.purchase.staremipojo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class ZohoPojoAutoDebit {
	public String Payby_Type;
	public String Policy_Number;
	public String Transaction_Id;
	public String Installment_Number;
	public String Installment_Date;
	public String Mobile;
	public String Email;
	public String Receipt_Number;
	public String Camspay_Refno;
	public String Transaction_Date;
	public String Card_Type;
	public String Transaction_Payment_Type;
	public String Payment_Status;
	public String Status_Description;
	public String Payment_Description;
	public String Card_Number;
	public String Paid_Amount;
	public String Amount;
	public String id;
	public String Core_API_Error_Desc;
}
