package com.shi.purchase.renewal.pojo;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class UpdateInsured {
	@XmlElement(name = "IDCardNo")
	public String idCardNo;
	@XmlElement(name = "InsuredSI")
	public String insuredSI;
	@XmlElement(name = "SSDeductible")
	public String ssDeductible;
	@XmlElement(name = "MCI_Plan")
	public String plan;
	@XmlElement(name = "AddOnCvrSec1YN")
	public String addOnCvrSec1YN;
	@XmlElement(name = "VaccineCount")
	public String vaccineCount;
}
