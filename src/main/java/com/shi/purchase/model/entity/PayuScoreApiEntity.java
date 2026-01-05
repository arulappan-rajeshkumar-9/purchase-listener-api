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
@Table(name = "payuscore_history")
@Data
@EntityListeners(EncryptionEntityListener.class)
public class PayuScoreApiEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	public Long reqId;

	@HashField
	@EncryptField
	@Column(name = "mobile")
	private String mobile;

	@Column(name = "mobile_h", length = 128)
	private String mobileH;
	
	@Column(name = "mobile_e")
	private byte[] mobileE;

	@HashField
	@EncryptField
	@Column(name = "email")
	private String email;

	@Column(name = "email_h", length = 128)
	private String emailH;
	
	@Column(name = "email_e")
	private byte[] emailE;

	public String id;

	public int affluenceIndex;

	public int giPropensityTier;

	public int engagementBucket;

	@HashField
	@Column(name = "request_payload", columnDefinition = "LONGTEXT")
	private String request;
	
	@Column(name = "request_payload_h", columnDefinition = "LONGTEXT")
	private String requestH;

	@Column(name = "convert_request_payload", columnDefinition = "LONGTEXT")
	private String convert_request;

	@Column(name = "response_payload", columnDefinition = "LONGTEXT")
	private String response;

	@Column(name = "createdDate", columnDefinition = "DATETIME")
	private Date createdDate;

	@Column(name = "updatedDate", columnDefinition = "DATETIME")
	private Date updatedDate;
}
