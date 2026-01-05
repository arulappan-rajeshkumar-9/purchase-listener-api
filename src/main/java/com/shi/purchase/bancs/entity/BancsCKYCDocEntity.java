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
@Table(name = "SHI_BANCS_CKYC_DOC")
public class BancsCKYCDocEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String Request;
	@Column(name = "Resoponse", columnDefinition = "LONGTEXT")
	private String Resoponse;
	@Column(name = "docId", columnDefinition = "LONGTEXT")
	private String docId;
	@Column(name = "errorReponse", columnDefinition = "LONGTEXT")
	private String errorReponse;
	private String status;
	private String leadId;
	@Column(name = "createdDate", columnDefinition = "DATETIME NOT NULL DEFAULT now()")
	private Date createdDate;
	@Column(name = "modifiedDate", columnDefinition = "DATETIME DEFAULT now()")
	private Date modifiedDate;
}
