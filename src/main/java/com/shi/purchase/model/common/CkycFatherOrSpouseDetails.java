package com.shi.purchase.model.common;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class CkycFatherOrSpouseDetails {
	//1=Father 
	@XmlElement(name="FatherOrSpouseFlag")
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
