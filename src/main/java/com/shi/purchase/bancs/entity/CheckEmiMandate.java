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
@Table(name = "SHI_BANCS_EMI_CHECK")
public class CheckEmiMandate {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String policyNo;
	private String instNo;
	private String mandateId;

	@Column(name = "s_pay_request", columnDefinition = "LONGTEXT")
	private String sPayRequest;

	@Column(name = "s_pay_response", columnDefinition = "LONGTEXT")
	private String sPayResponse;

	@Column(name = "s_pay_req_date", columnDefinition = "DATETIME")
	private Date sPayReqDate;

	@Column(name = "s_pay_res_date", columnDefinition = "DATETIME")
	private Date sPayResDate;

	@Column(name = "bancs_request", columnDefinition = "LONGTEXT")
	private String bancsRequest;

	@Column(name = "bancs_response", columnDefinition = "LONGTEXT")
	private String bancsResponse;

	@Column(name = "bancs_res_date", columnDefinition = "DATETIME")
	private Date bancsResDate;
}
