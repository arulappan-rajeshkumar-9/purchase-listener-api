package com.shi.purchase.bancs.emiCancel.dto;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Pattern.Flag;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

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
@JsonIgnoreProperties(ignoreUnknown = true)
public class CancelEmiRequest {
	@Pattern(regexp = "^(?!.*(http://|https://|www\\.)).{0,2000}$", message = "Invalid policyNo text")
	@NotEmpty(message = "Policy No is required.")
	public String policyNo;
	@Pattern(regexp = "^(?!.*(http://|https://|www\\.)).{0,2000}$", message = "Invalid orderId text")
	@NotEmpty(message = "OrderId is required.")
	public String orderId;
	@Pattern(regexp = "^(?!.*(http://|https://|www\\.)).{0,2000}$", message = "Invalid policySysId text")
	@NotEmpty(message = "Policy sys Id is required.")
	public String policySysId;
	@NotNull(message = "Installment No is required.")
	@Positive(message = "Installment No must be greater than 0")
	public int installmentNo;
	@NotNull(message = "Amount is required.")
	@Positive(message = "Amount must be greater than 0")
	public int amount;
	@Pattern(regexp = "^(?!.*(http://|https://|www\\.)).{0,2000}$", message = "Invalid transId text")
	@NotEmpty(message = "Transition Id is required.")
	public String transId;
	@Pattern(regexp = "^(?!.*(http://|https://|www\\.)).{0,2000}$", message = "Invalid cardType text")
	@NotEmpty(message = "Card type is required.")
	public String cardType;
	@Pattern(regexp = "^(?!.*(http://|https://|www\\.)).{0,2000}$", message = "Invalid paymentDate text")
	public String paymentDate;
	@Pattern(regexp = "^(?!.*(http://|https://|www\\.)).{0,2000}$", message = "Invalid productCode text")
	@NotEmpty(message = "Product code is required.")
	public String productCode;
	@Pattern(regexp = "^(?!.*(http://|https://|www\\.)).{0,2000}$", message = "Invalid oldOderId text")
	@NotEmpty(message = "Old OrderId is required.")
	public String oldOderId;
	@Pattern(regexp = "^(?!.*(http://|https://|www\\.)).{0,2000}$", message = "Invalid productName text")
	@NotEmpty(message = "Product name is required.")
	public String productName;
	@Pattern(regexp = "^(?!.*(http://|https://|www\\.)).{0,2000}$", message = "Invalid customerDOB text")
	@NotEmpty(message = "Customer DOB is required.")
	public String customerDOB;
	@Pattern(regexp = "^(?!.*(http://|https://|www\\.)).{0,2000}$", message = "Invalid customerMobile text")
	@NotEmpty(message = "Mobile No is required.")
	public String customerMobile;
	@Pattern(regexp = "^(?!.*(http://|https://|www\\.)).{0,2000}$", message = "Invalid customerMail text")
	@NotEmpty(message = "Cutomer Email is required.")
	@Email(message = "Cutomer Email is invalid.", flags = { Flag.CASE_INSENSITIVE })
	public String customerMail;
	@Pattern(regexp = "^(?!.*(http://|https://|www\\.)).{0,2000}$", message = "Invalid sourceSystem text")
	public String sourceSystem;
	@NotEmpty(message = "URL Query is required")
	@Pattern(regexp = "^(?!.*(http://|https://|www\\.)).{0,2000}$", message = "Invalid urlQuery text")
	public String urlQuery;
	public OrderAnswer orderAnswer;
}