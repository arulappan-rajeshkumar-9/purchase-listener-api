package com.shi.purchase.bancs.ckycDto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class RequestData {

	public String ckycId;

	@JsonInclude(JsonInclude.Include.NON_NULL)
	public String ckycRefId;

	public String gender;
	public AmlDetails amlDetails;
	public ImageDetails imageDetails;
	public MotherName motherName;
	public CurrentAddress currentAddress;
	public String proposalNo;
	public String dob;
	public FatherOrSpouse fatherOrSpouse;
	public String appid;
	public String residentialStatus;
	public Name name;
	public String destSystem;
	public PermanentAddress permanentAddress;
	public String sameaspermaddr;
	public String partyId;
	public String maritalStatus;
	public String kycDocumentUploadType;
	
	@JsonProperty("PAN")
	public String PAN;
	
//	public DifferentlyAble differentlyAble;
}
