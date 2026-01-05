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
@Table(name = "SHI_BANCS_PARTYDETAILS")
public class CreatParyEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(name = "LeadId")
	String LeadId;
	@Column(name = "coreRequest", columnDefinition = "LONGTEXT")
	String coreRequest;
	@Column(name = "coreResponse", columnDefinition = "LONGTEXT")
	String coreResponse;
	@Column(name = "partyCode")
	String partyCode;
	@Column(name = "serviceType")
	String serviceType;
	@Column(name = "errorCode")
	String errorCode;
	@Column(name = "errorDesc", columnDefinition = "LONGTEXT")
	String errorDesc;
	@Column(name = "createdDate", columnDefinition = "DATETIME")
	Date createdDate;
	@Column(name = "updateDate", columnDefinition = "DATETIME")
	Date updateDate;
}
