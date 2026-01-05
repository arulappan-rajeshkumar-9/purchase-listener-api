package com.shi.purchase.bancs.IssueQuote;

import lombok.Data;

@Data
public class IssueQuoteRequest {

	 public String serviceTransactionId;
	    public String businessChannel;
	    public String userCode;
	    public String roleCode;
	    public String proposalNumber;
}
