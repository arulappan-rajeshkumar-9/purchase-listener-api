package com.shi.purchase.model.updateProposal;

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;
import javax.xml.bind.annotation.XmlTransient;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class ProposalEtt {

	@XmlElement(name = "ProposalHeader")
	private ProposalHeader objPolicyEntryETT;
	@XmlTransient
	private InsuredScheme insuredScheme;
	@XmlElementWrapper(name = "ProposalInsured")
	@XmlElement(name = "ProposalInsured")
	private List<ProposalInsured> riskInfo;
}
