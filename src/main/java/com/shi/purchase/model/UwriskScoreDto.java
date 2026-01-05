package com.shi.purchase.model;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UwriskScoreDto {



	@Pattern(regexp = "^[a-zA-Z0-9/]*$", message = "Proposal Number only Accept AlphaNumeric With Slash")
	@NotEmpty(message = "Proposal Number is required.")
	@NotNull(message = "Proposal Number is required.")
	public String proposalNumber;

	@NotNull(message = "Sum Insured is required.")
	@Min(value = 1, message = "Sum Insured must be greater than or equal to 1")
	public Integer sumInsured;
	
	
	@Pattern(regexp = "^[a-zA-Z0-9]*$", message = "Product Code only Accept AlphaNumeric")
	@NotEmpty(message = "Product Code is required.")
	@NotNull(message = "Product Code is required.")
	public String productCode;

	@Pattern(regexp = "^(0[1-9]|[12][0-9]|3[01])-(0[1-9]|1[0-2])-\\d{4}$", message = "DOB is dd-mm-yyyy date format only accepted")
	@NotNull(message = "DOB is required.")
	public String dob;

	@NotNull(message = "Pincode is required.")
	@Min(value = 1, message = "Pincode must be greater than or equal to 1")
	public Integer pinCode;

	@Pattern(regexp = "^[a-zA-Z0-9/]*$", message = "Channel Code only Accept AlphaNumeric With Slash")
	@NotNull(message = "Channel Code is required.")
	public String channelCode;

	@Pattern(regexp = "^[a-zA-Z]*$", message = "PED only Accept alphabets")
	@NotNull(message = "PED is required.")
	public String ped;

	@NotNull(message = "Address is required.")
	public String address;

	@NotNull(message = "office Code is required.")
	@Min(value = 1, message = "office Code must be greater than or equal to 1")
	public Integer officeCode;
	

}
