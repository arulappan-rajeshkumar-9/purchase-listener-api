package com.shi.purchase.model.dto;

import javax.xml.bind.annotation.XmlElement;
import lombok.Data;

@Data
public class OMPProposerNomineeDetail {

	private String nomineeName;
	private String nomineeRelationship;
	private String nomineeAge;
	private String nomineePercentage;
	private String appointeeName;
	private String appointeeAge;
	private String appointeeRelationship;

}