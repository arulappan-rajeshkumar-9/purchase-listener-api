package com.shi.purchase.model.entity;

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
@Table(name = "update_proposal")
public class UpdateProposals {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;

	private String productCode;

	@Column(name = "request_payload", columnDefinition = "LONGTEXT")
	private String requestPayload;

	@Column(name = "requested_date", columnDefinition = "DATETIME")
	private Date requestedDate;

	@Column(name = "core_req_payload", columnDefinition = "LONGTEXT")
	private String coreReqPayload;

	@Column(name = "core_post_date", columnDefinition = "DATETIME")
	private Date corePostDate;

	@Column(name = "core_resp_payload", columnDefinition = "LONGTEXT")
	private String coreRespPayload;

	@Column(name = "core_response_date", columnDefinition = "DATETIME")
	private Date coreResponseDate;

	private String status;

	private String errDescription;

	private String polsysid;

	private String custId;

	private String propNumber;

	private String remarks;

	private String productType;

	private String leadId;

	private String quoteId;

	private String sourceSystem;

}
