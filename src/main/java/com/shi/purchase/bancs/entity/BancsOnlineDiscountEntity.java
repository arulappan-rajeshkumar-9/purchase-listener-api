package com.shi.purchase.bancs.entity;



import java.util.Date;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Data;

@Entity
@Data
@Table(name = "SHI_BANCS_ONLINE_DISCOUNT")
public class BancsOnlineDiscountEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	String sourceSystem;
	String productCode;
	String productName;
	String divisonCode;
	String onlineDiscountPerc;
	String flag;
	String prefixName;
	String isActive;
	Date createdTime;
	Date modifiedTime;

}
