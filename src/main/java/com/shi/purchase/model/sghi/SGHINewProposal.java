package com.shi.purchase.model.sghi;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

import lombok.Data;

@XmlRootElement(name = "GenerateSGHIBenefitPlusPlatinumCert")
@XmlAccessorType(XmlAccessType.FIELD)
@Data

public class SGHINewProposal {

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
	@XmlElement(name = "objSGHIBenefitPlusPlatinumCert")
	private SGHIProposalObjectETT objPolicyEntryETT;

}
