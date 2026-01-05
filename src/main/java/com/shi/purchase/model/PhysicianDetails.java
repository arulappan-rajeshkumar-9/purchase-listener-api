package com.shi.purchase.model;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class PhysicianDetails {
	@XmlElement(name="PhysicianName")
	private String physicianName;
	@XmlElement(name="PhysicianAddress")
	private String physicianAddress;
	@XmlElement(name="PhysicianCity")
	private String physicianCity;
	@XmlElement(name="PhysicianState")
	private String physicianState;
	@XmlElement(name="PhysicianPinCode")
	private String physicianPinCode;
	@XmlElement(name="STDCode")
	private String stdCode;
	@XmlElement(name="PhysicianPhone")
	private String physicianPhone;
	@XmlElement(name="PhysicianMobile")
	private String physicianMobile;
	@XmlElement(name="PhysicianRegnNo")
	private String physicianRegnNo;
	

}
