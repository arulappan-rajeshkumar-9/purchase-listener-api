package com.shi.purchase.sql;

import java.util.List;

import com.shi.purchase.model.WhatsAppRequest;

public interface DashBoardRepo {

	public int getprposaldet(String qry);

	public String getReceiptNumber(String leadid);

	public String getDuplicateReceiptToPolicyConvert(String leadid);

	public String numericErrFix(String leadid);

	public String dataEncryption(String requestData);

	public String dataDecryption(String requestData);

	public String getPolSysId(String polNumber);

	public List<WhatsAppRequest> getApprovedList();
}
