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

/*Entity used to capture Policy details send to customer email and mobile number*/

@Entity
@Data
@Table(name = "whatsapp_email_details")
@EntityListeners(EncryptionEntityListener.class)
public class WhatsappAndEmailDetails {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long aprovalReqid;

	@Column(name = "pol_number")
	private String polNumber;

	private String polSysId;

	@HashField
	@EncryptField
	@Column(name = "mob_number")
	private String MobNumber;

	@Column(name = "mob_number_h", length = 128)
	private String MobNumberH;
	
	@Column(name = "mob_number_e")
	private byte[] MobNumberE;

	@HashField
	@EncryptField
	@Column(name = "mail_id")
	private String mailId;

	@Column(name = "mail_id_h", length = 256)
	private String mailIdH;
	
	@Column(name = "mail_id_e")
	private byte[] mailIdE;

	private String leadId;

	@HashField
	@Column(name = "req_payload", columnDefinition = "LONGTEXT")
	private String requestPayload;

	@Column(name = "req_payload_h", columnDefinition = "LONGTEXT")
	private String requestPayloadH;

	@Column(name = "res_payload", columnDefinition = "LONGTEXT")
	private String responsePayload;

	private String description;

	@Column(name = "res_date", columnDefinition = "DATETIME")
	private Date responseDate;

	@Column(name = "created_date", columnDefinition = "DATETIME")
	private Date createdDate;

	private String retryCount;

}
