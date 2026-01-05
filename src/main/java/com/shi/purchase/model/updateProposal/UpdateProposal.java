package com.shi.purchase.model.updateProposal;


import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@XmlRootElement(name = "UpdateProposalInfo")
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class UpdateProposal {
	
	@XmlElement(name="ProposalETT")
	private ProposalEtt objPolicyEntryETTBase;
	@XmlTransient
	private String productCode;
	@XmlTransient
	private String productType;
	@XmlTransient
	private String leadId;
	@XmlTransient
	private String quoteId;
	
}
