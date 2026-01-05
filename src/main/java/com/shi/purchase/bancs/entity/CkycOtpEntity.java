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
@Table(name = "shi_bancs_ckyc_otp")  
public class CkycOtpEntity {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	String otprefid;
	@Column(columnDefinition = "LONGTEXT")
	String reuest;
	@Column(columnDefinition = "LONGTEXT")
	String response;
	String isResendOtp;
	String statusCode;
	String leadId;
	String requestUUID;
	@Column(columnDefinition = "LONGTEXT")
	String errorDesc;
	@Column(nullable = false, updatable = false)
	private LocalDateTime createDate;
	@Column(nullable = false)
	private LocalDateTime updateDate;
}
