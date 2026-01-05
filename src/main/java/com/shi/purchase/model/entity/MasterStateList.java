package com.shi.purchase.model.entity;

import java.sql.Timestamp;

import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import javax.persistence.Entity;

import lombok.Data;

@Entity
@Data
@Table(name = "state_list")
public class MasterStateList {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String stateName;
	private String coreName;
	private Timestamp createdTime;
	private Timestamp modifiedTime;	
	private String flag;
	private String isActive;


}
