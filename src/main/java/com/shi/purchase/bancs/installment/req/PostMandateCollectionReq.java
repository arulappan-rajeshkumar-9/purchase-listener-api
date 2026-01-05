package com.shi.purchase.bancs.installment.req;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Pattern;

import lombok.Data;

@Data
public class PostMandateCollectionReq {
	
	@Pattern(regexp = "^[0-9 ]*$", message = "Invalid mandateCollectionId format")
	@NotEmpty(message = "mandateCollectionId is required.")
	private String mandateCollectionId;
	
	@Pattern(regexp = "^[a-zA-Z0-9,.-/() ]*$", message = "Invalid receiptNumber format")
	@NotEmpty(message = "receiptNumber is required.")
	private String receiptNumber;
	
	@Pattern(regexp = "^[a-zA-Z0-9,.-/() ]*$", message = "Invalid installmentEndorsementStatus format")
	private String installmentEndorsementStatus;
	
	@Pattern(regexp = "^[a-zA-Z0-9,.-/() ]*$", message = "Invalid remarks format")
	private String remarks;
	

}
