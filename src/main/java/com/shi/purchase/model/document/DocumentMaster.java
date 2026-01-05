package com.shi.purchase.model.document;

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
@Table(name = "m_doc_list")
public class DocumentMaster {

	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long docId;
	
	private String docKey;
	
	private String docType;
	
	private String docStatus;
	
	private String docRemarks;
	
	@Column(name="modified_date",columnDefinition ="DATETIME")
	private String modifiedDate;
   @Column(name="created_date",columnDefinition ="DATETIME")
   private Date createdDate;
	
}

