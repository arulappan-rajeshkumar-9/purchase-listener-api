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
@Table(name = "installment_collection_bancs_status")
public class StarEmiBancsStatus {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	private long req_id;

	private String policyNo;

	private String orderId;

	private String mandateId;

	private String receipt;

	private String instNo;

	private String amount;

	private String policyStatus;

	private String dueDate;

	@Column(unique = true)
	private String transId;

	private String status;

	private String errorDesc;
	
	@Column(length = 20)
	private String sourceSystem;

	private String nextInstallmentFlag;

	@Column(name = "update_date", columnDefinition = "DATETIME")
	private Date updatedDate;

}
