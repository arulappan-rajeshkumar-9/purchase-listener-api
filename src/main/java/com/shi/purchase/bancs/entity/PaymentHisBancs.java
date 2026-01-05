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
@Table(name = "payment_history_bancs")
public class PaymentHisBancs {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String approvalCode;
	private String collectionMode;
	private String collectionAmount;
	private String subCollectionMode;
	private String transactionNumber;
	private String proposalNumber;
	private String cardType;
	private String userCode;
	private String serviceTransactionId;
	private String creditedOn;
	private String roleCode;
	private String paymentDate;
	private String businessChannel;
	private String errDescription;
	private String receiptNo;

	@Column(name = "request_payload", columnDefinition = "LONGTEXT")
	private String requestPayload;

	@Column(name = "requested_date", columnDefinition = "DATETIME")
	private Date requestedDate;

	@Column(name = "core_req_payload", columnDefinition = "LONGTEXT")
	private String coreReqPayload;

	@Column(name = "core_resp_payload", columnDefinition = "LONGTEXT")
	private String coreResPayload;

	@Column(name = "core_response_date", columnDefinition = "DATETIME")
	private Date coreResDate;
	private String callBackUrl;
	@Column(name = "send_core_resp_to_frontend", columnDefinition = "LONGTEXT")
	private String sendCoreRespToFrontend;

	@Column(name = "receive_frontent_res", columnDefinition = "LONGTEXT")
	private String receiveFrontentRes;
	private String kafkaRetry;
	private String kafkaRetryStatus;

	@Column(name = "policy_req_payload", columnDefinition = "LONGTEXT")
	private String policyReqPayload;

	@Column(name = "policy_req_date", columnDefinition = "DATETIME")
	private Date policyReqDate;

	@Column(name = "policy_resp_payload", columnDefinition = "LONGTEXT")
	private String policyResPayload;

	@Column(name = "policy_res_date", columnDefinition = "DATETIME")
	private Date policyResDate;

}
