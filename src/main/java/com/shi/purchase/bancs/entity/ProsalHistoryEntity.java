package com.shi.purchase.bancs.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Data;

@Entity
@Data
@Table(name = "SHI_BANCS_PROSAL_REQUEST_HISTORY")
public class ProsalHistoryEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "proposalNumber")
	String policyNumber;

	/*
	 * @Column(name = "proposerCode", columnDefinition = "LONGTEXT") String
	 * proposerCode;
	 */

	@Column(name = "quoteId")
	String quoteId;

	@Column(name = "productCode")
	String productCode;

	@Column(name = "sourceSystem")
	String sourceSystem;

	@Column(name = "productType")
	String productType;

	@Column(name = "leadId")
	String leadId;
	@Column(name = "ErrorDesc", columnDefinition = "LONGTEXT")
	String ErrorDesc;
	@Column(name = "PorposalNumber")
	String PorposalNumber;
	@Column(name = "proposeCode", columnDefinition = "LONGTEXT")
	String proposeCode;
	@Column(name = "scrollNumber", columnDefinition = "LONGTEXT")
	String scrollNumber;
	@Column(name = "receiptAmount", columnDefinition = "LONGTEXT")
	String receiptAmount;
	@Column(name = "createdDate", columnDefinition = "DATETIME")
	// Date createdDate;
	private LocalDateTime createdDate;

	@Column(name = "updateDate", columnDefinition = "DATETIME")
	Date updateDate;

	@Column(name = "clientRequest", columnDefinition = "LONGTEXT")
	String clientRequest;
	@Column(name = "RetryCount", length = 10)
	String RetryCount;

	@Column(name = "coreRequest", columnDefinition = "LONGTEXT")
	String coreRequest;
	@Column(name = "coreResponse", columnDefinition = "LONGTEXT")
	String coreResponse;

}
