package com.shi.purchase.bancs.entity;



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
@Table(name = "SHI_BANCS_COLLECT_PREMIUM")
public class CollectPremiumEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(name = "RequestId")
	String RequestId;
	
	@Column(name = "lead_id")
	private String leadId;
	
	@Column(name = "quoteId")
	String quoteId;
	@Column(name = "proposalNumber")
	String policyNumber;
	@Column(name = "partyId")
	String partyId;
	@Column(name = "ReceiptAmount")
	String receiptAmount;
	@Column(name = "Request", columnDefinition = "LONGTEXT")
	String request;
	@Column(name = "Response", columnDefinition = "LONGTEXT")
	String response;
	@Column(name = "RecepitNumber")
	String RecepitNumber;
	@Column(name = "TranscationNumber")
	String TranscationNumber;
	@Column(name = "scrollNumber")
	String scrollNumber;
	@Column(name = "ApprovalNumber")
	String ApprovalNumber;
	@Column(name = "isMultiCollect", length = 2)
	String isMultiCollect;
	@Column(name = "ErrorCode")
	String errorCode;
	@Column(name = "ErrorDesc", columnDefinition = "LONGTEXT")
	String errorDesc;
	@Column(name = "Status", length = 10)
	String status;
	@Column(name = "proccedPurchaseRequest",columnDefinition = "LONGTEXT")
	String proccedPurchaseRequest;
	@Column(name = "createdDate", columnDefinition = "DATETIME")
	Date createdDate;
	@Column(name = "updateDate", columnDefinition = "DATETIME")
	Date updateDate;

}
