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
@Table(name = "error_status_log")
public class ErrorStatus {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "error", columnDefinition = "LONGTEXT")
	private String error;

	private String lead_id;
	
	private String quote_id;

	@Column(name = "updated_date", columnDefinition = "DATETIME")
	private Date updated_date;
}
