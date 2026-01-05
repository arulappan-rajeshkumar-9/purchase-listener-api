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
@Table(name = "product_scheme_master")
public class ProductSchemeMaster {
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long schemeId;
	private String source;
	private String sourceSchemeDesc;
	private String coreSchemeDesc;
	private String product;
	private int status;
	private String remarks;

	@Column(name="createdDate",columnDefinition ="DATETIME")
    private Date createdDate;
  
    @Column(name="modifiedDate",columnDefinition ="DATETIME")
    private Date  modifiedDate;
	
}
