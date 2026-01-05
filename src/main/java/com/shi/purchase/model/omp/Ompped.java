package com.shi.purchase.model.omp;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class Ompped {

	@XmlElement(name="PED")
	private String pedname;
	
	@XmlElement(name="Hospitalization_YN")
	private String hospitalization_yn;
    
	@XmlElement(name="PED_Dtls")
	private String ped_dtls;
}
