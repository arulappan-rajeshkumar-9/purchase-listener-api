package com.shi.purchase.staremi;

import javax.persistence.Column;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Positive;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Data
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MandateRequest {
	@Pattern(regexp = "^[P0-9/]*$", message = "Pattern is not accepted")
	@NotEmpty(message = "Policy No is required.")
	public String policyNo;
	@Pattern(regexp = "^((?![<>{}]).){0,100}", message = "Invalid rurl text")
	@NotEmpty(message = "OrderId is required.")
	public String orderId;
	@Column(length = 10)
	@Pattern(regexp = "^[0-9]*$", message = "Pattern is not accepted")
	@NotEmpty(message = "Policy sys Id is required.")
	public String policySysId;
	@NotNull(message = "Installment No is required.")
	@Positive(message = "Installment No must be greater than 0")
	public int installmentNo;
	@NotNull(message = "Amount is required.")
	@Positive(message = "Amount must be greater than 0")
	public int amount;
	@Column(precision = 10)
	@Pattern(regexp = "^[0-9]*$", message = "Pattern is not accepted")
	@NotEmpty(message = "Mobile No is required.")
	public String customerMobile;
	@NotEmpty(message = "Cutomer Email is required.")
	@Pattern(regexp = "^(?=.{1,100}$)(?:[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}|)$", message = "Invalid email format")
	public String customerMail;
	@NotEmpty(message = "Source System is required.")
	@Pattern(regexp = "^((?![<>{}]).){0,30}", message = "Source system rurl text")
	public String sourceSystem;
	@NotEmpty(message = "Stage is required.")
	@Pattern(regexp = "^((?![<>{}]).){0,30}", message = "Stage rurl text")
	public String stage;
	@NotEmpty(message = "Status is required.")
	@Pattern(regexp = "^((?![<>{}]).){0,30}", message = "Status rurl text")
	public String status;
	@Pattern(regexp = ".{0,250}", message = "Invalid pgLink format")
	public String pgLink;
	@Pattern(regexp = "^((?![<>{}]).){0,60}", message = "Failure Reason rurl text")
	public String failureReason;
}
