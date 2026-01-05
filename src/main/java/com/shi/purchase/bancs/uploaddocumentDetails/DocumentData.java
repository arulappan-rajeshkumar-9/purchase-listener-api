package com.shi.purchase.bancs.uploaddocumentDetails;

import java.util.ArrayList;


import lombok.Data;
@Data
public class DocumentData {

	 public String serviceTransactionId;
	    public String businessChannel;
	    public String userCode;
	    public String roleCode;
	    public String level;
	    public String proposalNumber;
	    public String riskSerialNumber;
	    public String memberCode;
	    public String coverCode;
	    public String partyCode;
	    public ArrayList<DocumentDetail> documentDetails;

}
