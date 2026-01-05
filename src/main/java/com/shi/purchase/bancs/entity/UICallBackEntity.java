package com.shi.purchase.bancs.entity;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Data;

@Entity
@Data
@Table(name = "shi_bancs_ui_request_response")
public class UICallBackEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "LeadId")
	String LeadId;

	@Column(name = "Request", columnDefinition = "LONGTEXT")
	String reqest;

	@Column(name = "CallBackUrl")
	String callBackUrl;
	
	@Column(name = "Response", columnDefinition = "LONGTEXT")
	String response;

	@Column(name = "updateDate", nullable = false, columnDefinition = "DATETIME")
	LocalDateTime createDate;

}
