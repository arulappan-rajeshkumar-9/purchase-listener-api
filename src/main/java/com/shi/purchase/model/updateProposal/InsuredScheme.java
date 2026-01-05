package com.shi.purchase.model.updateProposal;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@Data

public class InsuredScheme {

	@XmlElement(name = "Scheme")
	private String scheme;
	@XmlElement(name = "SumInsured")
	private String sumInsured;
	@XmlElement(name = "Deduction")
	private String deduction;
	@XmlElement(name = "AddOnCvrSec1YN")
	private String addOnCvrSec1YN;
}
