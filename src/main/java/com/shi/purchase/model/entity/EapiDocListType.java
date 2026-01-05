package com.shi.purchase.model.entity;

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
@Table(name = "m_eapi_doclist_type")
public class EapiDocListType {
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long docId;
	
	@Column(length = 10)
	private String docCode;
	@Column(name="docName",columnDefinition ="LONGTEXT")
	private String docName;
	@Column(length = 10)
	private String isIdType;
	@Column(length = 10)
	private String isCurAddressType;
	@Column(length = 10)
	private String isApplicableForSearch;
	@Column(length = 10)
	private String docUploadApplicable;
	@Column(length = 25)
	private String docApplicable;
	@Column(length = 10)
	private String orderby;
	@Column(length = 10)
	private String idNumberApplicable;
	@Column(length = 10)
	private String idNumberSize;
	@Column(length = 10)
	private String status;
	 @Column(name="createdDate",columnDefinition ="DATETIME")
	    private Date createdDate;
	 @Column(name="modifiedDate",columnDefinition ="DATETIME")
	    private Date modifiedDate;

}
