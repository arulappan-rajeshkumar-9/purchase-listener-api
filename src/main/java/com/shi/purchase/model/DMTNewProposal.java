package com.shi.purchase.model;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

import lombok.Data;
@XmlRootElement(name = "GenerateDomesticTravelProposal")
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class DMTNewProposal {
	private DMTProposalObjectEtt objPolicyEntryETT;
	@XmlTransient
	private String productCode;
	@XmlTransient
	private String productType;
	@XmlTransient
	private String callBackUrl;
	@XmlTransient
	private String quoteId;

}
