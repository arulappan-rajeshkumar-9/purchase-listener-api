package com.shi.purchase.renewal.pojo;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;

import lombok.Data;

@XmlRootElement(name = "UpdatePolicyDuringRenewal")
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class UpdatePolicyDuringRenewal {
	public UpdateProposalRenewal oUpdateProposal;

}
