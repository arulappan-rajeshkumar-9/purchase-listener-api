package com.shi.purchase.model.entity;

import java.util.Arrays;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import lombok.Data;

@Entity
@Data
@Table(name = "document_history_log")
public class DocumentHistory {

	@Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long upload_id;
	
	 private Long req_id;
	
	private String fileName;
	
	@Column(columnDefinition = "MEDIUMBLOB")
	private byte[] uploadedFile;
	
	private String proposalNo;
	
	 @Column(name="upload_date",columnDefinition ="DATETIME")
	  private Date uploadDate; 
	 
	 @Transient
	 private byte[] multipartFile;
	 
	 private String status;
	 private String coreStatus;
	 private String coreRemarks;

	 private Date requestedDate;
	@Override
	public String toString() {
		return "DocumentHistory [proposalNo=" + proposalNo + ", multipartFile=" + Arrays.toString(multipartFile) + "]";
	}

	

	 
	 
}