package com.shi.purchase.model.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.starhealth.encryption.annotation.EncryptField;
import com.starhealth.encryption.annotation.HashField;
import com.starhealth.encryption.listener.EncryptionEntityListener;

import lombok.Data;

@Entity
@Data
@Table(name = "proposer_ckyc_details")
@EntityListeners(EncryptionEntityListener.class)
public class PropCkycDetails {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long ckycId;

	private Long propId;

	@HashField
	@EncryptField
	@Column(name = "ckyc_details", columnDefinition = "LONGTEXT")
	private String ckycDetails;
	
	@Column(name = "ckyc_details_h", columnDefinition = "LONGTEXT")
	private String ckycDetailsH;
	
	@Column(name = "ckyc_details_e")
	private byte[] ckycDetailsE;

	@HashField
	@EncryptField
	@Column(name = "ckyc_alf_details", columnDefinition = "LONGTEXT")
	private String ckycAlfDetails;
	
	@Column(name = "ckyc_alf_details_h", columnDefinition = "LONGTEXT")
	private String ckycAlfDetailsH;
	
	@Column(name = "ckyc_alf_details_e")
	private byte[] ckycAlfDetailsE;

	@HashField
	@Column(name = "ckyc_req_payload", columnDefinition = "LONGTEXT")
	private String ckycReqPayload;
	
	@Column(name = "ckyc_req_payload_h", columnDefinition = "LONGTEXT")
	private String ckycReqPayloadH;

	@HashField
	@Column(name = "ckyc_res_payload", columnDefinition = "LONGTEXT")
	private String ckycResPayload;
	
	@Column(name = "ckyc_res_payload_h", columnDefinition = "LONGTEXT")
	private String ckycResPayloadH;

	@Column(name = "createdDate", columnDefinition = "DATETIME NOT NULL DEFAULT now()")
	private Date createdDate;

	@Column(name = "modifiedDate", columnDefinition = "DATETIME DEFAULT now()")
	private Date modifiedDate;

	private String errorCode;

	private String errorDesc;
	
	private String encFlag;

}
