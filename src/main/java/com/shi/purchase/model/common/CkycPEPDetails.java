package com.shi.purchase.model.common;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;


import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class CkycPEPDetails {
	@XmlElement(name="PEP")
	private String pep;
	@XmlElement(name="PEPRemarks")
	private String pepRemarks;

}
