package com.shi.purchase.bancs.installment.res;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties
public class GetPolicyInstAmountRes {

	private Integer errorCode;
	private String errorDescription;
	private String pendingInstallmentAmount;
}
