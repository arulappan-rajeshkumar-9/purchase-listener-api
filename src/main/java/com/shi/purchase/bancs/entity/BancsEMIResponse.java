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
@Table(name = "installment_collection_bancs_response")
public class BancsEMIResponse {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	
	private String mandateID;
	
	private String receipt;
	
	private String status;
	
	@Column(name = "request_payload", columnDefinition = "LONGTEXT")
	private String requestPayload;

	@Column(name = "request_date", columnDefinition = "DATETIME")
	private Date requestDate;
	
	@Column(name = "update_date", columnDefinition = "DATETIME")
	private Date updateDate;
}
