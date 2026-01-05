package com.shi.purchase.staremipojo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class ZohoPojoAutoDebitMandate {
	public String Payby_Type;
	public String Policy_Number;
	public String Transaction_Id;
	public String Installment_Number;
	public String Installment_Date;
	public String Mobile;
	public String Email;
	public String Camspay_Refno;
	public String Payment_Status;
	public String Status_Description;
	public String Payment_Description;
	public String Payment_Link;
	public String Amount;
	public String Stage;
	public String Status;

}
