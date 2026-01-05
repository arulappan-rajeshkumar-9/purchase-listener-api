package com.shi.purchase.model.entity;

import java.sql.Timestamp;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Data;

@Entity
@Data
@Table(name = "product_name_list")
public class ProductNameList {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String productCode;
	private String productName;
	private String paymentReciptYN;
	private Timestamp createdTime;
	private Timestamp modifiedTime;
	private String flag;
	private String isActive;
	private String ckycYN;
	private String nameIR;

}
