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
@Table(name = "shi_bancs_nstp")
public class NSTPEntityData {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(name = "proposalNumber")
	String proposalNumber;

	@Column(name = "policyNumber")
	String policyNumber;

	@Column(name = "Request", columnDefinition = "LONGTEXT")
	String request;
	@Column(name = "Response", columnDefinition = "LONGTEXT")
	String response;

	@Column(name = "NSTPSTATUS", length = 10)
	String NSTPSTATUS;

	@Column(name = "LeadId")
	String LeadId;
	@Column(name = "IS_PatchCompleted", length = 10)
	String IS_PatchCompleted;
	@Column(name = "Status", length = 10)
	String status;
	@Column(name = "errorDesc", columnDefinition = "LONGTEXT")
	String errorDesc;
	String productId;
	@Column(name = "createdDate", columnDefinition = "DATETIME")
	Date createdDate;
	@Column(name = "updateDate", columnDefinition = "DATETIME")
	Date updateDate;

}
