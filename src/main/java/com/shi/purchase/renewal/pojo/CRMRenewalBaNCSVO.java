/**
 * 
 */
package com.shi.purchase.renewal.pojo;

import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.UpdateTimestamp;

import lombok.Data;

@Entity
@Data
@DynamicInsert
@DynamicUpdate
@Table(name = "shi_crm_renewal_bancs")
public class CRMRenewalBaNCSVO {
	
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;
	
	@Column(name = "proposal_number", length = 100)
	private String proposalNumber;
	
	@Column(name = "previous_policy_number", length = 100)
	private String previousPolicyNumber;
	
	@Column(name = "current_policy_number", length = 100)
	private String currentPolicyNumber;
	
	@Column(name = "policy_sysid", length =100)
	private String policySysid;
	
	@Column(name = "trans_id", length = 100)
	private String transId;
	
	@Column(name = "merchant_id", length = 100)
	private String merchantId;
	
	@Column(name = "service_transaction_id", length = 100)
	private String serviceTransactionId;
	
	@Column(name = "api", length = 100)
	private String api;

	@Column(name = "api_status", length = 100)
	private String apiStatus;
	
	@Column(name = "api_message", columnDefinition = "LONGTEXT")
	private String apiMessage;
	
	@Column(name = "policy_renewal_req", columnDefinition = "LONGTEXT")
	private String policyRenewalReq;
	
	@Column(name = "policy_renewal_ackres", columnDefinition = "LONGTEXT")
	private String policyRenewalAckres;
	
	@Column(name = "collectpremium_req", columnDefinition = "LONGTEXT")
	private String collectpremiumReq;
	
	@Column(name = "collectpremium_res", columnDefinition = "LONGTEXT")
	private String collectpremiumRes;
	
	@Column(name = "receipt_number", length = 100)
	private String receiptNumber;
	
	@Column(name = "issuequote_req", columnDefinition = "LONGTEXT")
	private String issuequoteReq;
	
	@Column(name = "issuequote_res", columnDefinition = "LONGTEXT")
	private String issuequoteRes;

	@Column(name = "issuepolicy_req", columnDefinition = "LONGTEXT")
	private String issuepolicyReq;
	
	@Column(name = "issuepolicy_res", columnDefinition = "LONGTEXT")
	private String issuepolicyRes;
	
	@Column(name = "getpolicydetails_req", columnDefinition = "LONGTEXT")
	private String getpolicydetailsReq;
	
	@Column(name = "getpolicydetails_res", columnDefinition = "LONGTEXT")
	private String getpolicydetailsRes;
	
	@Column(name = "callback_url", length = 255)
	private String callbackURL;
	
	@Column(name = "callback_req", columnDefinition = "LONGTEXT")
	private String callbackReq;
	
	@Column(name = "callback_res", columnDefinition = "LONGTEXT")
	private String callbackRes;
	
	@Column(name = "renewal_status", length = 100)
	private String renewalStatus;
	
	@Column(name = "message", columnDefinition = "LONGTEXT")
	private String message;
	
	@Column(name = "isrecall", length = 10)
	private String isrecall;
	
	@Column(name = "created_time", columnDefinition = "TIMESTAMP")
	@CreationTimestamp
	private Timestamp createdTime;
	
	@Column(name = "modified_time", columnDefinition = "TIMESTAMP")
	@UpdateTimestamp
	private Timestamp modifiedTime;
	
	@Column(name = "flag", length = 10)
	private String flag;
	
	@Column(name = "isactive", length = 50)
	private String isactive;
	
	@Column(name = "source_system" , length = 100)
	private String sourceSystem;

	@Column(name = "quote_id" , length = 100)
	private String quoteId;
	
	@Column(name = "add_on_productyn" , length = 10)
	private String addOnProductYN;
	
	@Column(name = "add_on_count" , length = 10)
	private String addOnCount;
	
	@Column(name = "add_on_proposal_1", length = 50)
	private String addonProposal1;
	
	@Column(name = "add_on_proposal_2", length = 50)
	private String addonProposal2;
	
	@Column(name = "rejected_proposal_number", length = 50)
	private String rejectedProposalNumber;
	
	@Column(name = "upsell", length = 50)
	private String upsell;
	
	@Column(name = "product_name" , length = 100)
	private String productName;
	
	@Column(name = "product_code" , length = 100)
	private String productCode;
	
	@Column(name = "scroll_number" , length = 50)
	private String scrollNumber;
	
	@Column(name = "complete_retry" , length = 10)
	private String completeRetry;
	
	
	@Column(name = "partial_retry" , length = 10)
	private String partialRetry;
}

