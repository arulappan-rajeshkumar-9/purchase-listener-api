package com.shi.purchase.model.omp;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class OMPProposerNomineeDetail {

	@XmlElement(name = "Nom_FirstName")
	private String nomineeName;
	@XmlElement(name = "Nom_Relwith")
	private String nomineeRelationship;
	@XmlElement(name = "Nom_Age")
	private String nomineeAge;
	@XmlElement(name = "Nom_Percentage")
	private String nomineePercentage;
	@XmlElement(name = "Appe_FirstName")
	private String appointeeName;
	@XmlElement(name = "Appe_Age")
	private String appointeeAge;
	@XmlElement(name = "Appe_Relwith")
	private String appointeeRelationship;

}
