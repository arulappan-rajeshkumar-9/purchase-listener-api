package com.shi.purchase.model.entity;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Entity
@Data
@Table(name = "payment_recipt")
public class PaymentRecipt {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	private String tranId;
	
	private String multiPolicyYN;
	
	private String pymtRecdDate;
	
	private String receiptAmt;
	
	private String quoteId;
	
	private String cardNo;
	
	private String proposalNumber;
	
	private String cardType;

}
