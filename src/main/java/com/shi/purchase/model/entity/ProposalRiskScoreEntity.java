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
@Table(name = "proposalriskscore")
public class ProposalRiskScoreEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(name = "lead_id", columnDefinition = "VARCHAR(255)")
	public String leadId;
	
	@Column(name = "proposal_number", columnDefinition = "VARCHAR(255)")
	public String proposalNumber;
	
	@Column(name = "sum_insured", columnDefinition = "VARCHAR(255)")
	public String sumInsured;
	
	@Column(name = "product_code", columnDefinition = "VARCHAR(255)")
	public String productCode;
	
	@Column(name = "dob", columnDefinition = "VARCHAR(255)")
	public String dob;
	
	@Column(name = "pin_code", columnDefinition = "VARCHAR(255)")
	public String pinCode;
	
	@Column(name = "channel_code", columnDefinition = "VARCHAR(255)")
	public String channelCode;
	
	@Column(name = "ped", columnDefinition = "VARCHAR(5)")
	public String ped;
	
	@Column(name = "address", columnDefinition = "LONGTEXT")
	public String address;
	
	@Column(name = "office_code", columnDefinition = "VARCHAR(255)")
	public String officeCode;
	
	@Column(name = "created_date", columnDefinition = "DATETIME")
	private Date created_date;
	
	@Column(name = "updated_date", columnDefinition = "DATETIME")
	private Date updated_date;
	
	@Column(name = "client_request", columnDefinition = "LONGTEXT")
	private String  clientRequest;

	@Column(name = "endpoint_request", columnDefinition = "LONGTEXT")
	private String endpointRequest;

	@Column(name = "endpoint_response", columnDefinition = "LONGTEXT")
	private String endpointResponse;
	
	@Column(name = "endpoint_status", columnDefinition = "VARCHAR(10)")
	private String status;
}
