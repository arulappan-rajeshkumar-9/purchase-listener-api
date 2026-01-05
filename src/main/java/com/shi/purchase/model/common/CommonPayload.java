package com.shi.purchase.model.common;

import lombok.Data;

@Data
public class CommonPayload {
	
	 public String productCode;
	    public String productType;
	    public String callBackUrl;
	    public String quoteId;
	    public ObjPolicyEntryETT objPolicyEntryETT;

}
