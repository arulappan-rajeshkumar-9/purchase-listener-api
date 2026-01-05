package com.shi.purchase.bancs.installment.req;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Pattern;

import lombok.Data;

@Data
public class GetEmiBalanceReq {
	
	@Pattern(regexp = "^((?![<>{}]).){0,2000}", message = "Invalid policyNo text")
	@NotEmpty(message = "Policy No is required.")
	public String policyNo;

}
