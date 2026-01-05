package com.shi.purchase.WhatsApp.Model;

import lombok.Data;

@Data
public class ScrollResponse {
	
	public Integer errorCode;
	public String errorDescription;
	public String scrollNumber;
	public String receiptNumber;

}
