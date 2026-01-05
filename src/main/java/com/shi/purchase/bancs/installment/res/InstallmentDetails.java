package com.shi.purchase.bancs.installment.res;

import lombok.Data;

@Data
public class InstallmentDetails {
	
	private String instDueDate;
	private String instCollectionDate;
	private String instNumber;
	private String instStatus;
	private String instAmount;
	private String instScrollDate;
	private String taxAmount;
	private String totalInstAmount;
	private String mandateId;
	

}
