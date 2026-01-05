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
@Table(name = "nstp_status_batch_child")
public class NSTPBatchChild {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long barch_child_id;

	private Long barch_master_id;

	private String propNumber;
	
	private String polNumber;

	@Column(name = "core_req_payload", columnDefinition = "LONGTEXT")
	private String core_req_payload;
	
	@Column(name = "core_resp_payload", columnDefinition = "LONGTEXT")
	private String core_resp_payload;

	@Column(name = "created_date", columnDefinition = "DATETIME")
	private Date created_date;

	@Column(name = "updated_date", columnDefinition = "DATETIME")
	private Date updated_date;
	
	private String callBackURL;
	
	@Column(name = "front_req_payload", columnDefinition = "LONGTEXT")
	private String front_req_payload;
	
	@Column(name = "front_resp_payload", columnDefinition = "LONGTEXT")
	private String front_resp_payload;
	private String productCode;
	
}
