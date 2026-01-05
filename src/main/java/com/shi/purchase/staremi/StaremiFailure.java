package com.shi.purchase.staremi;

import java.util.Date;

import javax.persistence.Column;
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
@Table(name = "installment_failure")
public class StaremiFailure {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String policyNo;

	private String orderId;

	private String policySysId;

	private String installmentNo;

	private String amount;

	@Column(name = "request_payload", columnDefinition = "LONGTEXT")
	private String requestPayload;

	@Column(name = "request_date", columnDefinition = "DATETIME")
	private Date requestDate;

	private String status;

	private String remarks;

	private String sourceSystem;

	@Column(name = "zoho_pay_req", columnDefinition = "LONGTEXT")
	private String zohoPayReq;

	@Column(name = "zoho_pay_res", columnDefinition = "LONGTEXT")
	private String zohoPayRes;

}
