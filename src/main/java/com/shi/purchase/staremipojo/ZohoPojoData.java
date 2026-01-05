package com.shi.purchase.staremipojo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class ZohoPojoData {
	public String Endrosement_Status;
	public String Installment_Number;
	public String Policy_Number;
	public String Remarks;
	public String Receipt_Number;
	public String Mandate_Id;
	public String Order_Id;
	public String Insufficent_Balance;
	public String Transaction_Id;
	public String id;
	public String Created_From;
	public String Payment_History_Id;
}
