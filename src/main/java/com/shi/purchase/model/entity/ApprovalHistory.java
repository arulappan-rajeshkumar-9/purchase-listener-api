package com.shi.purchase.model.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.starhealth.encryption.annotation.EncryptField;
import com.starhealth.encryption.annotation.HashField;
import com.starhealth.encryption.listener.EncryptionEntityListener;

import lombok.Data;

@Entity
@Data
@Table(name = "approval_history_log")
@EntityListeners(EncryptionEntityListener.class)
public class ApprovalHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long aproval_reqid;

	private String transid;

	private String err_description;

	private String receipt_no;

	private String merchant_id;

	private String custid;

	private String prop_number;

	private String appr_polsysid;

	@Column(name="polnumber")
	private String polnumber;

	@Column(name = "request_payload", columnDefinition = "LONGTEXT")
	private String request_payload;

	@Column(name = "response_payload", columnDefinition = "LONGTEXT")
	private String response_payload;

	@HashField
	@Column(name = "core_req_payload", columnDefinition = "LONGTEXT")
	private String core_req_payload;
	
	@Column(name = "core_req_payload_h", columnDefinition = "LONGTEXT")
	private String core_req_payload_h;

	@HashField
	@Column(name = "core_resp_payload", columnDefinition = "LONGTEXT")
	private String core_resp_payload;
	
	@Column(name = "core_resp_payload_h", columnDefinition = "LONGTEXT")
	private String core_resp_payload_h;

	private String requested_by;

	@Column(name = "requested_date", columnDefinition = "DATETIME")
	private Date requested_date;

	@Column(name = "convert_date", columnDefinition = "DATETIME")
	private Date convert_date;

	@Column(name = "core_post_date", columnDefinition = "DATETIME")
	private Date core_post_date;

	@Column(name = "core_response_date", columnDefinition = "DATETIME")
	private Date core_response_date;

	private String status;

	private String remarks;

	private String productCode;
	
	private String productType;
	
	private String callBackUrl;
	
	private String quoteId;
	
	@Column(name = "send_core_resp_to_frontend", columnDefinition = "LONGTEXT")
	private String send_core_resp_to_frontend;
	
	@Column(name = "receive_frontent_res", columnDefinition = "LONGTEXT")
	private String receive_frontent_res;
	
	private String leadId;
	
	private String whatsAppStatus;
	
	private String whatsAppStatusId;
	
	private String whatsAppRequest;
	
	private String sourceSystem;
	
	private String isNstp;
	
	private String nstpStatus;
	
	private String discountRate;
	
	private String divisionCode;
	
	private String kafkaRetry;
	
	private String kafkaRetryStatus;
	
	private String retryCount;
	
	private String whatsAppQueue;
	
	@Column(name = "send_zoho_req", columnDefinition = "LONGTEXT")
	private String sendZohoReq;
	
	@Column(name = "send_zoho_res", columnDefinition = "LONGTEXT")
	private String sendZohoRes;

}
