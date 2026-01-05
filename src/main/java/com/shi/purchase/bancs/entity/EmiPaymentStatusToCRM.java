package com.shi.purchase.bancs.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Entity
@Data
@Table(name = "installment_collection_status_to_crm")
public class EmiPaymentStatusToCRM {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	
	@Column(length = 30)
	private String policyNo;
	
	@Column(length = 10)
	private String instNo;
	
	@Column(length = 50)
	private String orderId;
	
	@Column(length = 50)
	private String transId;
	
	@Column(length = 10)
	private String amount;
	
	private String error_desc;
	
	@Column(length = 10)
	private String status;
	
	@Column(name = "request_payload", columnDefinition = "LONGTEXT")
	private String requestPayload;
	
	@Column(name = "response_payload", columnDefinition = "LONGTEXT")
	private String responsePayload;

	@Column(name = "req_date", columnDefinition = "DATETIME")
	private Date requestDate;
	
	@Column(name = "res_date", columnDefinition = "DATETIME")
	private Date responseDate;
	
	@Column(length = 100)
	private String zohoId;
	
	@Column(length = 20)
	private String sourceSystem;
}
