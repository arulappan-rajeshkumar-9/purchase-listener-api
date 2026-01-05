package com.shi.purchase.bancs.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Entity
@Data
@Table(name = "SHI_BANCS_EMI_BALANCE")
public class GetEmiBalanceAmt {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	private String policyNo;

	@Column(name = "bancs_request", columnDefinition = "LONGTEXT")
	private String bancsRequest;

	@Column(name = "bancs_response", columnDefinition = "LONGTEXT")
	private String bancsResponse;

	@Column(name = "bancs_res_date", columnDefinition = "DATETIME")
	private Date bancsResDate;

	@Column(name = "request", columnDefinition = "LONGTEXT")
	private String request;

	@Column(name = "response", columnDefinition = "LONGTEXT")
	private String response;

	@Column(name = "req_date", columnDefinition = "DATETIME")
	private Date reqDate;

	@Column(name = "res_date", columnDefinition = "DATETIME")
	private Date resDate;

}
