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
@Table(name = "proposer_ckyc_doc_details")
public class PropCkycDocDetails {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long ckycReqId;
	
	private Long ckycRefId;
	
	private String quoteId;
	
	private String propReqId;
	
	private String docCode;
	
	private String s3FileName;
	
	private String alfrescoFileName;
	
	private String alfrescoResponse;
	
	private int status;
	
	@Column(name = "createdDate", columnDefinition = "DATETIME NOT NULL DEFAULT now()")
	private Date createdDate;
	
	@Column(name = "modifiedDate", columnDefinition = "DATETIME DEFAULT now()")
	private Date modifiedDate;
	
	private String remarks;

}
