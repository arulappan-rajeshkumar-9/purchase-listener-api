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
@Table(name = "m_eapi_nameprefix_type")
public class EapiNamePrefixType {
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long prefixId;
	
	@Column(length = 10)
	private String prefix;
	@Column(length = 10)
	private String status;
	 @Column(name="createdDate",columnDefinition ="DATETIME")
	    private Date createdDate;
	 @Column(name="modifiedDate",columnDefinition ="DATETIME")
	    private Date modifiedDate;

}
