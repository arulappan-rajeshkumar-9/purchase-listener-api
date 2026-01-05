package com.shi.purchase.bancs.prosalreqestDto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)

public class ProposerBank {

	   public String accountNo;
	    public String accountType;
	    public String bankBranchName;
	    public String bankbranchCode;
	    public String bankCode;
	    public String bankName;
	    public String ifscCode;
	    public String nameAsPerBank;
	    public String cancelledChequeLeaf;
	    public String bankPassbookPage;
        public String incomeDoc;

}

