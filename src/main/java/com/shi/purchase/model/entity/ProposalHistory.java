package com.shi.purchase.model.entity;

import java.util.Date;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;

import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Table;

import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import com.shi.purchase.model.document.DocumentDetails;
import com.starhealth.encryption.annotation.EncryptField;
import com.starhealth.encryption.annotation.HashField;
import com.starhealth.encryption.listener.EncryptionEntityListener;

import lombok.Data;

@Entity
@Data
@DynamicInsert
@DynamicUpdate
@Table(name = "proposal_history_log")
@EntityListeners(EncryptionEntityListener.class)
public class ProposalHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	private String productcode;

	private String productname;

	private String pre_exst_disease;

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

	private int docStatus;

	@Column(name = "pol_number")
	private String polNumber;

	@Column(name = "requested_date", columnDefinition = "DATETIME")
	private Date requested_date;

	@Column(name = "convert_date", columnDefinition = "DATETIME")
	private Date convert_date;

	@Column(name = "core_post_date", columnDefinition = "DATETIME")
	private Date core_post_date;

	@Column(name = "core_response_date", columnDefinition = "DATETIME")
	private Date core_response_date;

	@Column(name = "paymentRetryDate", columnDefinition = "DATETIME")
	private Date paymentRetryDate;

	private String status;

	private String err_description;

	private String polsysid;

	private String custid;

	private String propNumber;

	private String remarks;

	private String productType;

	private String callBackUrl;

	private String quoteId;

	private String grossPremium;

	private String serviceTax;

	private String totalPremium;

	private String stampDuty;

	private String installmentPremium;

	private String installmentGrossPremium;

	private String installmentPremiunTax;

	private String ckycYN;

	@HashField
	@EncryptField
	@Column(name = "ckyc_number")
	private String ckycNumber;

	@Column(name = "ckyc_number_h", length = 128)
	private String ckycNumberH;
	
	@Column(name = "ckyc_number_e")
	private byte[] ckycNumberE;


	private String sourceSystem;

	@HashField
	@Column(name = "mail_id")
	private String mailId;

	@Column(name = "mail_id_h", length = 256)
	private String mailIdH;

	private String leadId;

	@HashField
	@Column(name = "mobile_no")
	private String mobileNo;

	@Column(name = "mobile_no_h", length = 128)
	private String mobileNoH;

	@HashField
	@Column(name = "insured_dob")
	private String insuredDob;

	@Column(name = "insured_dob_h", length = 128)
	private String insuredDobH;

	private String isPaymentRetry;

	private String paymentRetryStatus;

	private String starEmiYN;

	private String starEmiType;

	@Column(name = "nstpStatus", columnDefinition = "varchar(255)")
	private String nstpStatus;

	@Column(name = "send_core_resp_to_frontend", columnDefinition = "LONGTEXT")
	private String send_core_resp_to_frontend;

	@Column(name = "receive_frontent_res", columnDefinition = "LONGTEXT")
	private String receive_frontent_res;

	private int docCount;

	@OneToMany(cascade = CascadeType.ALL)
	@JoinColumn(name = "prop_req_id", referencedColumnName = "id")
	private List<DocumentDetails> docDetails;

	@OneToOne(cascade = CascadeType.ALL)
	@JoinColumn(name = "ckycId")
	private PropCkycDetails ckycData;

	private String eligibilityRetry;

	private String kafkaRetry;

}
