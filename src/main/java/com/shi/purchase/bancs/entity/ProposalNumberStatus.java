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
@Table(name = "SHI_BANCS_PROPOSAL_NUMBER_STATUS")
public class ProposalNumberStatus {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(name = "proposal_number", columnDefinition = "VARCHAR(255)")
	public String proposalNumber;
	
	@Column(name = "api_request", columnDefinition = "LONGTEXT")
	private String apiRequest;

	@Column(name = "api_response", columnDefinition = "LONGTEXT")
	private String apiResponse;
	
	@Column(name = "api_status", columnDefinition = "VARCHAR(10)")
	private String status;
	
	@Column(name = "created_date", columnDefinition = "DATETIME")
	private Date createdDate;
	
	@Column(name = "updated_date", columnDefinition = "DATETIME")
	private Date updatedDate;
	
	@Column(name = "generate_proposal_client_request", columnDefinition = "LONGTEXT")
	private String generateProposalClientRequest;
	
	@Column(name = "premium_collected", columnDefinition = "VARCHAR(255)")
	private String premiumCollected;
	
	@Column(name = "policy_number", columnDefinition = "VARCHAR(255)")
	private String policyNumber;
	
	@Column(name = "division_code", columnDefinition = "VARCHAR(255)")
	private String divisionCode;
	
	@Column(name = "isNSTP", columnDefinition = "VARCHAR(10)")
	private String isNSTP;
	
	@Column(name = "lead_id", columnDefinition = "VARCHAR(255)")
	private String leadId;
	
	@Column(name = "collect_premium_date", columnDefinition = "DATETIME")
	private Date collectPremiumDate;
}
