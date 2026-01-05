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
@Table(name = "SHI_BANCS_POLICY_ISSUE_QUOTE")
public class IssueQuutoEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "RequestId")
	String RequestId;

	@Column(name = "proposalNumber")
	String policyNumber;

	@Column(name = "Request", columnDefinition = "LONGTEXT")
	String request;
	@Column(name = "Response", columnDefinition = "LONGTEXT")
	String response;
	@Column(name = "LeadId")
	String LeadId;
	@Column(name = "Status")
	String status;

	@Column(name = "ISNSTP", length = 10)
	String isNSTP;

	@Column(name = "ErrorCode")
	String errorCode;
	@Column(name = "ErrorDesc",columnDefinition = "LONGTEXT")
	String errorDesc;
	
	@Column(name = "createdDate", columnDefinition = "DATETIME")
	Date createdDate;

	@Column(name = "updateDate", columnDefinition = "DATETIME")
	Date updateDate;

}
