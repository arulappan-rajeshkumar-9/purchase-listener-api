package com.shi.purchase.bancs.ploicypaymentdetails;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class StarPayResponse {

	public String statusCode;
	public String statusDesc;
	public Object errors;
	public Date timestamp;
	public String orderId;
	public String paymentStatus;
	public int paymentAmt;
	public String paymentDt;
	public String paymentId;
	public String pgType;
	public String paymentMode;
}
