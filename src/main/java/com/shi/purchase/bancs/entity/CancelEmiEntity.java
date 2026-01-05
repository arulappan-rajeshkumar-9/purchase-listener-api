package com.shi.purchase.bancs.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.starhealth.encryption.listener.EncryptionEntityListener;

import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Entity
@Data
@Table(name = "cancel_emi_restore")
public class CancelEmiEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	@Column(length = 30)
	private String policyNo;

	@Column(length = 50)
	private String orderId;

	@Column(length = 30)
	private String policySysId;

	@Column(length = 3)
	private int installmentNo;

	@Column(length = 10)
	private int amount;

	@Column(length = 30)
	private String transId;

	@Column(length = 20)
	private String cardType;

	@Column(length = 10)
	private String paymentDate;

	@Column(length = 20)
	private String productCode;

	@Column(length = 20)
	private String sourceSystem;

	private String urlQuery;

	@Column(name = "request_payload", columnDefinition = "LONGTEXT")
	private String requestPayload;

	@Column(name = "request_date", columnDefinition = "DATETIME")
	private Date requestDate;

	@Column(name = "updated_request", columnDefinition = "LONGTEXT")
	private String updatedReq;

	@Column(name = "starpay_res", columnDefinition = "LONGTEXT")
	private String starpayRes;

	@Column(name = "starpay_req_date", columnDefinition = "DATETIME")
	private Date starpayReqDate;

	@Column(name = "starpay_res_date", columnDefinition = "DATETIME")
	private Date starpayResDate;
	
	@Column(name = "bancs_req", columnDefinition = "LONGTEXT")
	private String bancsReq;

	@Column(name = "bancs_res", columnDefinition = "LONGTEXT")
	private String bancsRes;

	@Column(name = "bancs_req_date", columnDefinition = "DATETIME")
	private Date bancsReqDate;

	@Column(name = "bancs_res_date", columnDefinition = "DATETIME")
	private Date bancsResDate;
	
	private String errorDesc;
	
	@Column(length = 10)
	private String status;
	
	@Column(length = 5)
	private String emiRestoreFlag;
	
	@Column(length = 30)
	private String originalTransId;
}
