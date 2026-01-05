package com.shi.purchase.model.ysi;


import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

import lombok.Data;

@XmlRootElement(name = "GenerateYSIProposal")
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class YSINewProposal {
	
	@XmlElement(name="objPolicyEntryETT")
	private YSIProposalObjectETT objPolicyEntryETT;
	@XmlTransient
	private String productCode;
	@XmlTransient
	private String productType;
	@XmlTransient
	private String callBackUrl;
	@XmlTransient
	private String quoteId;

	
	
}
