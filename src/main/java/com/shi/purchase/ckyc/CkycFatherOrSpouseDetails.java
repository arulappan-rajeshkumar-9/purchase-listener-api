package com.shi.purchase.ckyc;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlTransient;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class CkycFatherOrSpouseDetails {
	//1=Father 
	@XmlTransient
	private String fatherOrSpouse;
	@XmlElement(name="Prefix")
	private String prefix;
	@XmlElement(name="FName")
	private String firstName;
	@XmlElement(name="MName")
	private String middleName;
	@XmlElement(name="LName")
	private String lastName;

}
