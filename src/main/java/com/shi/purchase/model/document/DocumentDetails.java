package com.shi.purchase.model.document;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.annotations.DynamicUpdate;

import com.starhealth.encryption.annotation.EncryptField;
import com.starhealth.encryption.annotation.HashField;
import com.starhealth.encryption.listener.EncryptionEntityListener;

import lombok.Data;

@Entity
@DynamicUpdate
@Data
@Table(name = "document_details")
@EntityListeners(EncryptionEntityListener.class)
public class DocumentDetails {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long doc_reqid;

	private String quoteId;

	private String custid;

	private String prop_number;

	@HashField
	@EncryptField
	@Column(name = "insured_name")
	private String insuredName;

	@Column(name = "insured_name_h", length = 256)
	private String insuredNameH;
	
	@Column(name = "insured_name_e")
	private byte[] insuredNameE;

	private String insRelation;

	@HashField
	@EncryptField
	@Column(name = "date_of_birth")
	private String dateOfBirth;

	@Column(name = "date_of_birth_h", length = 128)
	private String dateOfBirthH;
	
	@Column(name = "date_of_birth_e")
	private byte[] dateOfBirthE;

	@HashField
	@EncryptField
	@Column(name = "ins_gender")
	private String insGender;

	@Column(name = "ins_gender_h", length = 128)
	private String insGenderH;
	
	@Column(name = "ins_gender_e")
	private byte[] insGenderE;

	private String docType;

	private String docName;

	private String coreDocName;

	private String coreRemarks;

	private String coreStatus;

	private Long prop_req_id;

	@Column(name = "created_date", columnDefinition = "DATETIME")
	private Date created_date;
	
	private String encFlag;

}
