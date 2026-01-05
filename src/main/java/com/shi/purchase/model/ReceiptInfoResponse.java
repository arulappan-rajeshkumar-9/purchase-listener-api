package com.shi.purchase.model;

import lombok.Data;

@Data
public class ReceiptInfoResponse {
	public String core_resp_payload;
	public String quote_id;
	public String custid;
	public String prop_number;
	public String polsysid;
}
