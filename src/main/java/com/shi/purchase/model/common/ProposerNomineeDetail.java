package com.shi.purchase.model.common;


import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)

@Data
public class ProposerNomineeDetail {
	
	
	@XmlElement(name="NomineeName")
	private String nomineeName;
	@XmlElement(name="NomineeRelationship")
	private String nomineeRelationship;
	@XmlElement(name="NomineeDOB")
	private String nomineeDob;
	@XmlElement(name="NomineeAge")
	private String nomineeAge;
	@XmlElement(name="NomineePercentage")
	private String nomineePercentage;
	@XmlElement(name="AppointeeName")
	private String appointeeName;
	private String appointeeDOB;
	private String appointeeAge;
	@XmlElement(name="AppointeeRelationship")
	private String appointeeRelationship;
	

}
