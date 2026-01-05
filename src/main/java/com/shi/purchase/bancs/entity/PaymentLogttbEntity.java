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
@Table(name = "SHI_BANCS_PAYMENT_RECEIPT_TTB")
public class PaymentLogttbEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(name = "quoteId")
	String quoteId;
	@Column(name = "leadId")
	String leadId;
	@Column(name = "ClientRequest", columnDefinition = "LONGTEXT")
	String ClientRequest;
	@Column(name = "StarPayAPiRequest", columnDefinition = "LONGTEXT")
	String PaymentAPiRequest;
	@Column(name = "PaymentAPiResponse", columnDefinition = "LONGTEXT")
	String PaymentAPiResponse;
	@Column(name = "recipitAmount")
	String recipitAmount;
	@Column(name = "Starpay_ErrorDesc", columnDefinition = "LONGTEXT")
	String ErrorDesc;
	@Column(name = "partyId")
	String partyId;
	@Column(name = "createdDate", columnDefinition = "DATETIME")
	Date createdDate;
	@Column(name = "updateDate", columnDefinition = "DATETIME")
	Date updateDate;
   
}
