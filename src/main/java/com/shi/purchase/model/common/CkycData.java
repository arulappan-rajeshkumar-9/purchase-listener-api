package com.shi.purchase.model.common;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class CkycData {
	@XmlElement(name="ProposalNo")
	private String propNumber;
	@XmlElement(name="PartyId")
	private String partyId;
	@XmlElement(name="CkycId")
	private String ckycId;
	@XmlElement(name="AppId")
	private String appId;
	@XmlElement(name="MaritalStatus")
	private String maritalStatus;
	@XmlElement(name="ResidentialStatus")
	private String residentialStatus;
	@XmlElement(name="Gender")
	private String gender;
	@XmlElement(name="DOB")
	private String dob;
	@XmlElement(name="Name")
	private CkycInsuredDetails insuredDetails;
	@XmlElement(name="FatherOrSpouse")
	private CkycFatherOrSpouseDetails fatherOrSpouseDetails;
	@XmlElement(name="MotherName")
	private CkycMotherDetails motherDetails;
	@XmlElement(name="PermanentAddress")
	private CkycAddressDetails permanentAddr;
	@XmlElement(name="CurrentAddress")
	private CkycAddressDetails currentAddr;
	@XmlElement(name="SameAsPermAddr")
	private String sameAsPermAddr;
	@XmlElement(name="ImageDetails")
	private CkycImageDetails imageDetails;
	@XmlElement(name="AmlDetails")
	private CkycAmlDetails amlDetails;
	
	

}
