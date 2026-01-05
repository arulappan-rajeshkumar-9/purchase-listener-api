package com.shi.purchase.model.mcsf;


import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

import lombok.Data;

@XmlRootElement(name = "GenerateMCSFloaterProposal")
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class MCSFNewProposal {
	
	@XmlElement(name="objPolicyEntryETT")
	private MCSFProposalObjectETT objPolicyEntryETT;
	@XmlTransient
	private String productCode;
	@XmlTransient
	private String productType;
	@XmlTransient
	private String callBackUrl;
	@XmlTransient
	private String quoteId;

	
	
}
