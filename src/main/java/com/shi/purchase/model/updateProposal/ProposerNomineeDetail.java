package com.shi.purchase.model.updateProposal;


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
	@XmlElement(name="AppointeeDOB")
	private String appointeeDOB;
	@XmlElement(name="AppointeeAge")
	private String appointeeAge;
	@XmlElement(name="AppointeeRelationship")
	private String appointeeRelationship;

}

