//package com.shi.purchase.WhatsApp.Model;
//
//import java.util.Date;
//
//import javax.persistence.Column;
//import javax.persistence.Entity;
//import javax.persistence.GeneratedValue;
//import javax.persistence.GenerationType;
//import javax.persistence.Id;
//import javax.persistence.Table;
//
//import lombok.Data;
//
//@Entity
//@Data
//@Table(name = "whatsapp_payment_history")
//public class ReceiptGenRequest {
//
//	@Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long receipt_reqid;
//	
//	@Column(name="quote_id",columnDefinition="varchar(255)")
//	private String quote_id;
//	
//	@Column(name="lead_id",columnDefinition="varchar(255)")
//	private String lead_id;
//	
//	
//	private String transactionId;
//	
//	private String amount;
//	
//	private String paymentDate;
//	
//	private String pgName;
//	
//	private String orderId;
//	
//	@Column(name = "request_payload", columnDefinition = "LONGTEXT")
//    private String request_payload;
//	
//	@Column(name = "response_payload", columnDefinition = "LONGTEXT")
//    private String response_payload;
//	
//	@Column(name="request_date",columnDefinition ="DATETIME")
//	private Date request_date;
//	
//	@Column(name="response_date",columnDefinition ="DATETIME")
//	private Date response_date;
//	  
//	
//}
