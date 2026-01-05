package com.shi.purchase.bancs.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.GenerationType;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Entity
@Data
@Table(name = "installment_collection_bancs")
public class StarEmiBancsEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	private String policyNo;

	private String errorDes;

	private String receiptNo;

	private String orderId;
	
	private String oldOderId;

	private String policySysId;

	private String installmentNo;

	private String amount;

	private String transId;

	private String cardType;

	private String paymentDate;

	private String productCode;

	@Column(name = "request_payload", columnDefinition = "LONGTEXT")
	private String requestPayload;

	@Column(name = "request_date", columnDefinition = "DATETIME")
	private Date requestDate;

	@Column(name = "install_req", columnDefinition = "LONGTEXT")
	private String bancsInstallReq;

	@Column(name = "install_res", columnDefinition = "LONGTEXT")
	private String bancsInstallRes;

	@Column(name = "install_req_date", columnDefinition = "DATETIME")
	private Date installmentReqDate;

	@Column(name = "install_res_date", columnDefinition = "DATETIME")
	private Date installmentResDate;

	@Column(name = "mandate_req", columnDefinition = "LONGTEXT")
	private String bancsMandateReq;

	@Column(name = "mandate_res", columnDefinition = "LONGTEXT")
	private String bancsMandateRes;

	@Column(name = "mandate_req_date", columnDefinition = "DATETIME")
	private Date mandateReqDate;

	@Column(name = "mandate_res_date", columnDefinition = "DATETIME")
	private Date mandateResDate;

	private String installmentErrorCode;

	private String installmentErrorDesc;
	
	private String mandateErrorCode;

	private String mandateErrorDesc;
	
	private String status;
	
	private String mandateId;
	
	private String endorsementStatus;
	
	private String remarks;

	private String retry;
	
	private String coreAmount;
	
	private String sourceSystem;
	
	@Column(name = "response_payload", columnDefinition = "LONGTEXT")
	private String responsePayload;

	@Column(name = "response_date", columnDefinition = "DATETIME")
	private Date responseDate;
	
	@Column(name = "zoho_receipt_request", columnDefinition = "LONGTEXT")
	private String zohoReceiptRequest;

	@Column(name = "zoho_receipt_req_date", columnDefinition = "DATETIME")
	private Date zohoReceiptReqDate;

	@Column(name = "zoho_receipt_response", columnDefinition = "LONGTEXT")
	private String zohoReceiptResponse;

	@Column(name = "zoho_receipt_res_date", columnDefinition = "DATETIME")
	private Date zohoReceiptResDate;
	
	private String zohoReceiptStatus;
	
	private String zohoPayStatus;
	
	@Column(name = "zoho_pay_request", columnDefinition = "LONGTEXT")
	private String zohoPayRequest;

	@Column(name = "zoho_pay_req_date", columnDefinition = "DATETIME")
	private Date zohoPayReqDate;

	@Column(name = "zoho_pay_response", columnDefinition = "LONGTEXT")
	private String zohoPayResponse;

	@Column(name = "zoho_pay_res_date", columnDefinition = "DATETIME")
	private Date zohoPayResDate;
	
	private String policyStatus;

	private String instStatus;
	
	private String dueDate;

}
