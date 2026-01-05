package com.shi.purchase.bancs.installment.res;

import java.util.ArrayList;

import lombok.Data;

@Data
public class GetInstallmentDetailsRes {
	
	private Integer errorCode;
	private String errorDescription;
	private String gracePeriod;
	private String policynumber;
	private String policySubStatus;
	private String policyStatus;
	private ArrayList<InstallmentDetails> installmentDetails;

}
