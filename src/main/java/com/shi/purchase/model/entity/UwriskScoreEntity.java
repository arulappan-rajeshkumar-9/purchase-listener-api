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
@Table(name = "uwriskscoredetails")
public class UwriskScoreEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	public String proposalNumber;
	public Integer sumInsured;
	public String productCode;
	public String dob;
	public Integer pinCode;
	public String channelCode;
	public String ped;
	public String address;
	public Integer officeCode;
	public String policyriskScore;
	public String chennalriskScore;
	public String flag;
	@Column(name = "created_date", columnDefinition = "DATETIME")
	private Date created_date;

	@Column(name = "updated_date", columnDefinition = "DATETIME")
	private Date updated_date;
	
	@Column(name = "init_request_payload", columnDefinition = "LONGTEXT")
	private String  init_request_payload;

	@Column(name = "request_payload", columnDefinition = "LONGTEXT")
	private String request_payload;

	@Column(name = "response_payload", columnDefinition = "LONGTEXT")
	private String response_payload;

}
