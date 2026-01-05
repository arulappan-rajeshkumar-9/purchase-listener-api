package com.shi.purchase.model.common;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class CkycAmlDetails {
	@XmlElement(name="Occupation")
	private String occupation;
	@XmlElement(name="IncomeSource")
	private String incomeSource;
	@XmlElement(name="PEPDetails")
	private CkycPEPDetails pepDetails;
	
	

}
