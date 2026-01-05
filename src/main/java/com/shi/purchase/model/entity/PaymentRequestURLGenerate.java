package com.shi.purchase.model.entity;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.starhealth.encryption.annotation.HashField;
import com.starhealth.encryption.listener.EncryptionEntityListener;

import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Entity
@Data
@Table(name = "payment_request_det")
@EntityListeners(EncryptionEntityListener.class)
public class PaymentRequestURLGenerate {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long reqid;
	
	@HashField
	@Column(name="first_name")
	private String firstName;
	
	@Column(name = "first_name_h", length=200)
	private String firstNameH;
	
	@HashField
	@Column(name="lastt_name")
	private String lasttName;
	
	@Column(name = "lastt_name_h", length=200)
	private String lasttNameH;
	
	@HashField
	@Column(name="date_of_birth")
	private String dateOfBirth;
	
	@Column(name = "date_of_birth_h", length=100)
	private String dateOfBirthH;
	
	@HashField
	@Column(name="mobile_no")
	private String mobileNo;
	
	@Column(name = "mobile_no_h", length=100)
	private String mobileNoH;
	
	@HashField
	@Column(name="email")
	private String email;
	
	@Column(name = "email_h", length=200)
	private String emailH;
	
	@HashField
	@Column(name="address1")
	private String address1;
	
	@Column(name = "address1_h", length=50)
	private String address1H;
	
	@HashField
	@Column(name="address2")
	private String address2;
	
	@Column(name = "address2_h", length=200)
	private String address2H;
	
	@HashField
	@Column(name="pincode")
	private String pincode;
	
	@Column(name = "pincode_h", length=200)
	private String pincodeH;
	
	@HashField
	@Column(name="state")
	private String state;
	
	@Column(name = "state_h", length=100)
	private String stateH;
	
	@HashField
	@Column(name="city")
	private String city;
	
	@Column(name = "city_h", length=50)
	private String cityH;
	
	@HashField
	@Column(name="district")
	private String district;
	
	@Column(name = "district_h", length=50)
	private String districtH;
	
	@HashField
	@Column(name="sub_district")
	private String subDistrict;
	
	@Column(name = "sub_district_h", length=50)
	private String subDistrictH;

	private String intMdryCode;

	private String ffCode;

	private String divnCode;

	private String paymentReceivedDate;

	private String transId;

	private String cardNumber;

	private String cardType;

	private String bankName;

	private String merchantId;
	
	@HashField
	@Column(name="created_by")
	private String createdBy;
	
	@Column(name = "created_by_h", length=128)
	private String createdByH;

	private String receiptAmount;

	private String receiptDocNo;

	@Column(name = "request_payload", columnDefinition = "LONGTEXT")
	private String request_payload;

	@Column(name = "requestedDate", columnDefinition = "DATETIME")
	private Date requestedDate;

	private String productType;

	private String callBackUrl;

	private String quoteId;

	private String productCode;

	private String proposalNumber;

	private String sourceSystem;

	private String providerSource;

	private String camsPayCallbackUrl;

	private String expiryOn;

	private String leadId;

	private String statusPushbackUrl;

	private String addOnProductYN;
}
