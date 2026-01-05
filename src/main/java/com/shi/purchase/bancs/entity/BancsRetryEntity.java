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
@Table(name = "SHI_BANCS_RETRY_POLICY")
public class BancsRetryEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String LeadId;
	private String isGenprierateProposalSuccess;
	private String isCkycSuccess;
	private String isdocUploadSuccess;
	private String isCollectPreiumSuccess;
	private String isIssueQuoteSuccess;
	private String isIssuePolicySuccess;
	private String isRetryDone;
	private String clientRequestid;
	private String paymentrequestId;
	private String retryCount;
	//private int retryCount;
	@Column(name = "ErrorDesc", columnDefinition = "LONGTEXT")
	String errorDesc;
	@Column(name = "collectpreiumErrorlogs", columnDefinition = "LONGTEXT")
	String collectpreiumErrorlogs;
	@Column(name = "createdDate", columnDefinition = "DATETIME")
	Date createdDate;
	@Column(name = "updateDate", columnDefinition = "DATETIME")
	Date updateDate;

}
