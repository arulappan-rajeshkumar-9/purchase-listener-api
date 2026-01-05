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
@Table(name = "SHI_BANCS_POILICY_UPDATE_PPERIOD")

public class UpdatePolicyEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "proposalNumber")
	String proposalNumber;
	String LeadId;
	@Column(name = "Request", columnDefinition = "LONGTEXT")
	String Request;
	@Column(name = "Response", columnDefinition = "LONGTEXT")
	String Response;

	@Column(name = "ErrorDesc", columnDefinition = "LONGTEXT")
	String ErrorDesc;
	@Column(name = "createdDate", columnDefinition = "DATETIME")
	Date createdDate;

	@Column(name = "updateDate", columnDefinition = "DATETIME")
	Date updateDate;

}
