package com.shi.purchase.bancs.entity;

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
@Table(name = "SHI_BANCS_EMI_EXTRA_PAYMENT")
public class BancsEmiExtraPaymentEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	String leadId;
	String reciptAmount;
	String premiumAmount;
	String nextEmiAmount;
	String differenceAmout;
	@Column(name = "reqest", columnDefinition = "LONGTEXT")
	String reqest;
	String errorDesc;
	@Column(name = "createdDate", columnDefinition = "DATETIME")
	Date createdDate;
	@Column(name = "updateDate", columnDefinition = "DATETIME")
	Date updateDate;
}
