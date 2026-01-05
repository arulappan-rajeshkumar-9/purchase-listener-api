package com.shi.purchase.bancs.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Data;

@Entity
@Data
@Table(name = "SHI_BANCS_PRODUCT_MASTER")
public class ProductMasterList {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "ProductId")
	String ProductId;

	@Column(name = "ProductName")
	String ProductName;
	@Column(name = "ProductDesc")
	String ProductDesc;
	@Column(name = "BranchCode")
	String BranchCode;

}
