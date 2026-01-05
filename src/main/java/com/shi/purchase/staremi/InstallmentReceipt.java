package com.shi.purchase.staremi;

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
@Table(name = "installment_receipt")
public class InstallmentReceipt {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long Id;

	private String errDesc;
	private int status;

	@Column(name = "createdDate", columnDefinition = "DATETIME")
	private Date createdDate;

	@Column(name = "modifiedDate", columnDefinition = "DATETIME")
	private Date modifiedDate;

	private String retry;

}
