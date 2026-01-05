package com.shi.purchase.bancs.entity;


import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import lombok.Data;

@Entity
@Data
@Table(name = "SHI_BANCS_PAYMENT_RECEIPT_MTB")
public class PaymentEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(name = "RequestId")
	String RequestId;
	@Column(name = "LeadId")
	String LeadId;
	@Column(name = "QuoteId")
	String QuoteId;
	@Column(name = "proposalNumber")
	String policyNumber;
	@Column(name = "starPayTransId")
	String transcationId;
	@Column(name = "partyId")
	String partyId;
	@Column(name = "clinetRequest", columnDefinition = "LONGTEXT")
	String clientRequest;
	@Column(name = "starPayApiRequest", columnDefinition = "LONGTEXT")
	String starPayApiRequest;
	@Column(name = "starPayApiResponse", columnDefinition = "LONGTEXT")
	String starPayApiResponse;
	@Column(name = "ErrorDesc", columnDefinition = "LONGTEXT")
	String errorDesc;
	@Column(name = "createdDate", columnDefinition = "DATETIME")
	Date createdDate;
	@Column(name = "updateDate", columnDefinition = "DATETIME")
	Date updateDate;
	// extrafiled
	@Column(name = "isValidationSuccess")
	Boolean isValidationSuccess;

}
