package com.shi.purchase.model;

import lombok.Data;

@Data
public class PropApprovalResp {
	public Long aproval_reqid;
	public String request_payload;
	public String receipt_doc_no;
}
