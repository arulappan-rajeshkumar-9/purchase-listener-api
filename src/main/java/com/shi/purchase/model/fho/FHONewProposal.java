package com.shi.purchase.model.fho;


import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

import lombok.Data;

@XmlRootElement(name = "GenerateFHONewProposal")
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class FHONewProposal {
	
	
	@XmlTransient
	private String productCode;
	@XmlTransient
	private String productType;
	@XmlTransient
	private String callBackUrl;
	@XmlTransient
	private String quoteId;
	@XmlTransient
	private int parentCount;
	@XmlTransient
	private int adultCount;
	@XmlTransient
	private int childCount;
	@XmlElement(name="objFHONEWProposalEntryETT")
	private FHOProposalObjectETT objPolicyEntryETT;

	
	
}
