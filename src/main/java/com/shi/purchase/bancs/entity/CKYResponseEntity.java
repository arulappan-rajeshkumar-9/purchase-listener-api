package com.shi.purchase.bancs.entity;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.Table;

import lombok.Data;

@Entity
@Data
@Table(name = "SHI_BANCS_CKYC_RESPONSE")
public class CKYResponseEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String ckycNumber;
	private String ckycRefIdl;
	private String request;
	@Lob
	@Column(columnDefinition = "LONGTEXT")
	private String response;
	@Column(columnDefinition = "LONGTEXT")
	private String ckycCoreResponse;
	
	private String errorCode;
	private String errorDesc;
	private LocalDateTime createDate;
	private LocalDateTime updateDate;

}
