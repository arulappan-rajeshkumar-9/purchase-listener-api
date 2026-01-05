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
@Table(name = "renewal_office_code_discount")
public class RenewalDiscountOfficeCode {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String officeCode;
	private String discountCode;
	private String discountRate;
	private Timestamp createdTime;
	private Timestamp modifiedTime;
	private String flag;
	private String isActive;
	private String productCode;
	private String productName;

}
