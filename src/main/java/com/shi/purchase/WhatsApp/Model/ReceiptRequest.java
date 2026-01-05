package com.shi.purchase.WhatsApp.Model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import javax.validation.constraints.Digits;
import javax.validation.constraints.Pattern;

//@Data
public class ReceiptRequest {

	@Pattern(regexp = "^[a-zA-Z0-9-_]+$", message = "Field must contain only alphanumeric characters and hyphens")
	private String quote_id;

	@Pattern(regexp = "^[a-zA-Z0-9-]+$", message = "Field must contain only alphanumeric characters and hyphens")
	private String lead_id;

	@Pattern(regexp = "^[a-zA-Z0-9-_]+$", message = "Field must contain only alphanumeric characters and hyphens")
	private String transactionId;

	@Pattern(regexp = "^[0-9.]+$", message = "Field must contain only numbers and dot")
	@Digits(integer = 8, fraction = 2)
	private String amount;

	@Pattern(regexp = "^\\d{2}-\\d{2}-\\d{4}$", message = "Date must be in the format dd-MM-yyyy")  
    private String paymentDate; 

	@Pattern(regexp = "^[a-zA-Z0-9- ]+$", message = "Field must contain only alphanumeric characters and hyphens")
	private String pgName;

	@Pattern(regexp = "^[a-zA-Z0-9-_ ]+$", message = "Field must contain only alphanumeric characters and hyphens")
	private String orderId;

    public String getQuote_id() {
		return quote_id;
	}

	public void setQuote_id(String quote_id) {
		this.quote_id = quote_id;
	}

	public String getLead_id() {
		return lead_id;
	}

	public void setLead_id(String lead_id) {
		this.lead_id = lead_id;
	}

	public String getTransactionId() {
		return transactionId;
	}

	public void setTransactionId(String transactionId) {
		this.transactionId = transactionId;
	}

	public String getAmount() {
		return amount;
	}

	public void setAmount(String amount) {
		this.amount = amount;
	}

	public String getPgName() {
		return pgName;
	}

	public void setPgName(String pgName) {
		this.pgName = pgName;
	}

	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	
	public String getPaymentDate() {
		return paymentDate;
	}

	public void setPaymentDate(String paymentDate) {

		if (isDateValid(paymentDate)) {
			this.paymentDate = paymentDate;
		} else {
			throw new IllegalArgumentException("Date is invalid or in the future");
		}

	}

	private boolean isDateValid(String date) {  
        try {  
            LocalDate parsedDate = LocalDate.parse(date, DateTimeFormatter.ofPattern("dd-MM-yyyy"));  
            return !parsedDate.isAfter(LocalDate.now());  
        } catch (DateTimeParseException e) {  
            return false;  
        }  
    }
	
	@Override
	public String toString() {
		return "ReceiptRequest [quote_id=" + quote_id + ", lead_id=" + lead_id + ", transactionId=" + transactionId
				+ ", amount=" + amount + ", paymentDate=" + paymentDate + ", pgName=" + pgName + ", orderId=" + orderId
				+ "]";
	}

	
	
    
    
}
