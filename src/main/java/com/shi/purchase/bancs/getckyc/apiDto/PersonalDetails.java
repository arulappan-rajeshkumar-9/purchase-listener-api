package com.shi.purchase.bancs.getckyc.apiDto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PersonalDetails {
	 public Name name;
	    public MaidenName maidenName;
	    public FatherOrSpouse fatherOrSpouse;
	    public MotherName motherName;
	    public IdentityAddress identityAddress;
	    public CurrentAddress currentAddress;
	    public ContactDetails contactDetails;
	    public Declaration declaration;
	    public KycVerification kycVerification;
	    public IdentityDetails identityDetails;
	    public ImageDetails imageDetails;
	    public String gender;
	    public String dob;
	    @JsonProperty("PANorFORM60") 
	    public String pANorFORM60;
	    public String remarks;
//	    public DifferentlyAbled differentlyAbled;
}
