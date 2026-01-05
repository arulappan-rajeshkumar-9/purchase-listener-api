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
@Table(name = "SHI_BANCS_POLICY_DOCUMENT_UPLOAD")
public class UploadDocumentEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(name = "proposalNumber")
	String policyNumber;
	@Column(name = "RequestId")
	String RequestId;
	@Column(name = "Request" ,columnDefinition = "LONGTEXT")
	String request;
	@Column(name = "Response",columnDefinition = "LONGTEXT")
	String response;
	@Column(name = "MemberCode")
	String MemberCode;
	@Column(name = "MemberName")
	String MemberName;
	@Column(name = "DocType", columnDefinition = "LONGTEXT")
	String DocType;

	@Column(name = "LeadId")
	String LeadId;
	@Column(name = "Status", length = 10)
	String status;

	@Column(name = "createdDate", columnDefinition = "DATETIME")
	Date createdDate;
	@Column(name = "updateDate", columnDefinition = "DATETIME")
	Date updateDate;

}
