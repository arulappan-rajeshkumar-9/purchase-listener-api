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
@Table(name = "shi_crm_renewal_additional_info")
public class AdditionalRenewalReq {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;
	
	@Column(name = "proposal_number", length = 100)
	private String proposalNumber;
	
	@Column(name = "previous_policy_number", length = 100)
	private String previousPolicyNumber;
	
	@Column(name = "policy_inception_date", length = 50)
	private String policyInceptionDate;
	
	@Column(name = "policy_expiry_date", length = 50)
	private String policyExpiryDate;
	
	@Column(name = "policy_year", length = 50)
	private String policyYear;
	
	@Column(name = "get_current_policy_req", columnDefinition = "LONGTEXT")
	private String getFullPolicyDetailsReq;
	
	@Column(name = "get_current_policy_res", columnDefinition = "LONGTEXT")
	private String getFullPolicyDetailsRes;
	
	@Column(name = "get_previous_policy_req", columnDefinition = "LONGTEXT")
	private String getPreviousFullPolicyDetailsReq;
	
	@Column(name = "get_previous_policy_res", columnDefinition = "LONGTEXT")
	private String getPreviousFullPolicyDetailsRes;
	
	@Column(name = "update_policy_period_req", columnDefinition = "LONGTEXT")
	private String updatePolicPeriodReq;
	
	@Column(name = "update_policy_period_res", columnDefinition = "LONGTEXT")
	private String updatePolicPeriodRes;
	
	@Column(name = "update_renewal_quotedetail_req", columnDefinition = "LONGTEXT")
	private String updateRenewalQuoteDetailReq;
	
	@Column(name = "update_renewal_quotedetail_res", columnDefinition = "LONGTEXT")
	private String updateRenewalQuoteDetailRes;

	@Column(name = "callback_req", columnDefinition = "LONGTEXT")
	private String callbackReq;
	
	@Column(name = "callback_res", columnDefinition = "LONGTEXT")
	private String callbackRes;
	
	@Column(name = "created_time", columnDefinition = "TIMESTAMP")
	@CreationTimestamp
	private Timestamp createdTime;
	
	@Column(name = "modified_time", columnDefinition = "TIMESTAMP")
	@UpdateTimestamp
	private Timestamp modifiedTime;
}
