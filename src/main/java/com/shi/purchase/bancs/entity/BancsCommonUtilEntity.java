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
@Table(name = "SHI_BANCS_COMMON_UTILS")
public class BancsCommonUtilEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String appCode;
	@Column(name = "appMessage", columnDefinition = "LONGTEXT")
	private String appMessage;
	private String productId;
	private String dataLevel;
}
