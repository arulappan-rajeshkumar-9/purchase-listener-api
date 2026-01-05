package com.shi.purchase.model.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Entity
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Table(name = "renewal_history")
public class RenewalHistory {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String sourceSystem;

	private String err_description;

	private String proposalNumber;

	private String currentPolicyNo;

	private String previousSysId;

	private String currentSysId;

	private String previousCustId;

	private String currentCustId;

	@Column(name = "request_payload", columnDefinition = "LONGTEXT")
	private String requestPayload;

	@Column(name = "request_date", columnDefinition = "DATETIME")
	private Date requestDate;

	@Column(name = "core_sys_id_req", columnDefinition = "LONGTEXT")
	private String coreSysIdReq;

	@Column(name = "core_sysid_req_date", columnDefinition = "DATETIME")
	private Date coreSysIdReqDate;

	@Column(name = "core_sys_id_res", columnDefinition = "LONGTEXT")
	private String coreSysIdres;

	@Column(name = "core_sysid_res_date", columnDefinition = "DATETIME")
	private Date coreSysIdResDate;

	@Column(name = "core_cust_id_req", columnDefinition = "LONGTEXT")
	private String coreCustIdReq;

	@Column(name = "core_custid_req_date", columnDefinition = "DATETIME")
	private Date coreCustIdReqDate;

	@Column(name = "core_cust_id_res", columnDefinition = "LONGTEXT")
	private String coreCustIdres;

	@Column(name = "core_custid_res_date", columnDefinition = "DATETIME")
	private Date coreCustIdResDate;
	private String status;
	private String remarks;
	private String productCode;
	private String productType;
	private String callBackUrl;
	private String quoteId;
	@Column(name = "send_core_res_vendor", columnDefinition = "LONGTEXT")
	private String sendCoreResVendor;
	@Column(name = "receive_frontent_res", columnDefinition = "LONGTEXT")
	private String receiveVendorRes;
	private String leadId;
	private String ffCode;
	private String intermediaryCode;
	private String addOnProductYN;
	private String retry;
	private String retryStatus;
	private String upsell;
	private String pmtRecvdDate;
	@Column(name = "core_update_period_req", columnDefinition = "LONGTEXT")
	private String coreUpdatePeriodReq;
	@Column(name = "core_update_period_res", columnDefinition = "LONGTEXT")
	private String coreUpdatePeriodRes;
	private int addOnCount;
}
