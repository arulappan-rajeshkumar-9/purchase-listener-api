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
//@Table(name = "whatsapp_receipt_details")
//public class WhatsAppReceiptGeneration {
//	
//	@Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long reqid;
//	
//	@Column(name="quote_id",columnDefinition="varchar(255)")
//	private String quote_id;
//	
//	@Column(name="lead_id",columnDefinition="varchar(255)")
//	private String lead_id;
//	
//	private String transactionId;
//	
//	private String amount;
//	
//	private String party_id;
//	
//	@Column(name = "party_request_payload", columnDefinition = "LONGTEXT")
//    private String party_request_payload;
//	
//	@Column(name = "party_response_payload", columnDefinition = "LONGTEXT")
//    private String party_response_payload;
//	
//	@Column(name="party_request_date",columnDefinition ="DATETIME")
//	private Date party_request_date;
//	
//	@Column(name="party_response_date",columnDefinition ="DATETIME")
//	private Date party_response_date;
//	
//	private String scroll_number;
//	private String receipt_number;
//	
//	@Column(name = "scroll_request_payload", columnDefinition = "LONGTEXT")
//    private String scroll_request_payload;
//	
//	@Column(name = "scroll_response_payload", columnDefinition = "LONGTEXT")
//    private String scroll_response_payload;
//	
//	@Column(name="scroll_request_date",columnDefinition ="DATETIME")
//	private Date scroll_request_date;
//	
//	@Column(name="scroll_response_date",columnDefinition ="DATETIME")
//	private Date scroll_response_date;
//	
//	@Column(name = "lead_request_payload", columnDefinition = "LONGTEXT")
//    private String lead_request_payload;
//	
//	@Column(name = "lead_response_payload", columnDefinition = "LONGTEXT")
//    private String lead_response_payload;
//	
//	@Column(name="lead_request_date",columnDefinition ="DATETIME")
//	private Date lead_request_date;
//	
//	@Column(name="lead_response_date",columnDefinition ="DATETIME")
//	private Date lead_response_date;
//	
//	
//	@Column(name = "whatsapp_request_payload", columnDefinition = "LONGTEXT")
//    private String whatsapp_request_payload;
//	
//	@Column(name = "whatsapp_response_payload", columnDefinition = "LONGTEXT")
//    private String whatsapp_response_payload;
//	
//	@Column(name="whatsapp_request_date",columnDefinition ="DATETIME")
//	private Date whatsapp_request_date;
//	
//	@Column(name="whatsapp_response_date",columnDefinition ="DATETIME")
//	private Date whatsapp_response_date;
//	
//	
//	
//
//}
