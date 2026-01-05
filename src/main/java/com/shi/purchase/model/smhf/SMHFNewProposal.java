package com.shi.purchase.model.smhf;


import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

import lombok.Data;

@XmlRootElement(name = "GenerateSmartProFProposal")
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class SMHFNewProposal {
	
	@XmlElement(name="objPolicyEntryETT")
	private SMHFProposalObjectETT objPolicyEntryETT;
	@XmlTransient
	private String productCode;
	@XmlTransient
	private String productType;
	@XmlTransient
	private String callBackUrl;
	@XmlTransient
	private String quoteId;

	
	
}
