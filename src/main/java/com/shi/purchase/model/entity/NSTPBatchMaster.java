package com.shi.purchase.model.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import lombok.Data;

@Entity
@Data
@DynamicInsert
@DynamicUpdate
@Table(name = "nstp_status_batch_master")
public class NSTPBatchMaster {
	
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long batch_id;
	
	private int record_count;

	@Column(name="created_date",columnDefinition ="DATETIME")
    private Date created_date;
  
    @Column(name="updated_date",columnDefinition ="DATETIME")
    private Date updated_date;
	
}
