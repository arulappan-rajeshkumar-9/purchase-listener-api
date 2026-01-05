package com.shi.purchase.bancs.emiCancel.dto;

import lombok.Data;

@Data
public class StarPayRes {
	private String statusCode;
	private String statusDesc;
	private String errors;
	private String timestamp;
	private String orderId;
	private String paymentStatus;
	private int paymentAmt;
	private String paymentDt;
	private String paymentId;
	private String pgType;
	private String paymentMode;
}
