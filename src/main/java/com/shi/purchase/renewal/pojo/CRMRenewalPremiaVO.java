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

/**
 * @author suman.raju
 *
 */

@Entity
@Data
@DynamicInsert
@DynamicUpdate
@Table(name = "shi_crm_renewal_premia")
public class CRMRenewalPremiaVO {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;
	
	@Column(name = "proposal_number", length = 100)
	private String proposalNumber;	
	
	@Column(name = "previous_policy_number", length = 100)
	private String previousPolicyNumber;
	
	@Column(name = "product_code", length = 100)
	private String productCode;

	@Column(name = "current_policy_number", length = 100)
	private String currentPolicyNumber;
	
	@Column(name = "previous_sysid", length = 100)
	private String previousSysid;
	
	@Column(name = "trans_id", length = 100)
	private String transId;
	
	@Column(name = "merchant_id", length = 100)
	private String merchantId;
	
	@Column(name = "ff_code", length = 100)
	private String ffCode;
	
	@Column(name = "intermediary_code", length = 100)
	private String intermediaryCode;
	
	@Column(name = "current_sysid", length = 100)
	private String currentSysid;
	
	@Column(name = "previous_custid", length = 100)
	private String previousCustid;
	
	@Column(name = "current_custid", length = 100)
	private String currentCustid;
	
	@Column(name = "receipt_no", length = 100)
	private String receiptNo;
	
	@Column(name = "receipt_docno", length = 100)
	private String receiptDocno;
	
	@Column(name = "api", length = 100)
	private String api;
	
	@Column(name = "payment_status", length = 100)
	private String paymentStatus;
	
	@Column(name = "payment_message", columnDefinition = "LONGTEXT")
	private String paymentMessage;
	
	@Column(name = "policy_renewal_req", columnDefinition = "LONGTEXT")
	private String policyRenewalReq;
	
	@Column(name = "policy_renewal_ackres", columnDefinition = "LONGTEXT")
	private String policyRenewalAckres;
	
	@Column(name = "getrenewaldetails_req", columnDefinition = "LONGTEXT")
	private String getrenewaldetailsReq; //coreSysIdReq;
	
	@Column(name = "getrenewaldetails_res", columnDefinition = "LONGTEXT")
	private String getrenewaldetailsRes; //coreSysIdRes;
	
	@Column(name = "getprerenewaldtls_req", columnDefinition = "LONGTEXT")
	private String getprerenewaldtlsReq; //coreCustIdReq;
	
	@Column(name = "getprerenewaldtls_res", columnDefinition = "LONGTEXT")
	private String getprerenewaldtlsRes; //coreCustIdRes;
	
	@Column(name = "captureinstantbuypayment_req", columnDefinition = "LONGTEXT")
	private String captureinstantbuypaymentReq; //corePaymentReq;
	
	@Column(name = "captureinstantbuypayment_res", columnDefinition = "LONGTEXT")
	private String captureinstantbuypaymentRes; //corePaymentRes;
	
	@Column(name = "policyapproval_req", columnDefinition = "LONGTEXT")
	private String policyapprovalReq;
	
	@Column(name = "policyapproval_res", columnDefinition = "LONGTEXT")
	private String policyapprovalRes;
	
	@Column(name = "renewal_status", length = 100)
	private String renewalStatus;
	
	@Column(name = "multiPolicy_yn", length = 100)
	private String multiPolicyYN;
	
	@Column(name = "callback_url", length = 255)
	private String callbackURL;
	
	@Column(name = "callback_req", columnDefinition = "LONGTEXT")
	private String callbackReq;
	
	@Column(name = "callback_res", columnDefinition = "LONGTEXT")
	private String callbackRes;
	
	@Column(name = "message", columnDefinition = "LONGTEXT")
	private String message;
	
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
	
	@Column(name = "card_no", length = 100)
	private String cardNo;
	
	@Column(name = "card_type", length = 100)
	private String cardType;
	
	@Column(name = "bank_name", length = 100)
	private String bankName;
	
	@Column(name = "receipt_amt" , length = 100)
	private String receiptAmt;
	
	@Column(name = "quote_id" , length = 100)
	private String quoteId;
	
	@Column(name = "source_system" , length = 100)
	private String sourceSystem;
	
	@Column(name = "upsell", length = 50)
	private String upsell;
	
}
