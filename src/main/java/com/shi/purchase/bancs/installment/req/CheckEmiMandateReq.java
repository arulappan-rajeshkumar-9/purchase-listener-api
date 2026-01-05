package com.shi.purchase.bancs.installment.req;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Positive;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties
public class CheckEmiMandateReq {

	@Pattern(regexp = "^((?![<>{}]).){0,2000}", message = "Invalid policyNo text")
	@NotEmpty(message = "Policy No is required.")
	public String policyNo;
	
	@NotNull(message = "Installment No is required.")
	@Positive(message = "Installment No must be greater than 0")
	public int instNo;
}
