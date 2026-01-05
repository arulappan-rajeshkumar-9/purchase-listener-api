package com.shi.purchase.bancs.util;

import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;

@Component
public class GenerateProposalObj {

	@Autowired
	GenerateProposalRepo generateProsalrepo;

	GenerateProposalEntity generateProposalobj;
	Boolean isPaymentFirstFlow;
	Boolean isProposalFirstFlow;

	public Boolean getIsPaymentFirstFlow() {
		return isPaymentFirstFlow;
	}

	public void setIsPaymentFirstFlow(Boolean isPaymentFirstFlow) {
		this.isPaymentFirstFlow = isPaymentFirstFlow;
	}

	public Boolean getIsProposalFirstFlow() {
		return isProposalFirstFlow;
	}

	public void setIsProposalFirstFlow(Boolean isProposalFirstFlow) {
		this.isProposalFirstFlow = isProposalFirstFlow;
	}

	public GenerateProposalEntity getGenerateProposalobj() {
		return generateProposalobj;
	}

	public void setGenerateProposalobj(GenerateProposalEntity generateProposalobj) {
		this.generateProposalobj = generateProposalobj;
	}

	public GenerateProposalEntity getproposalData(String leadId) {
		GenerateProposalEntity generateProposalData = null;
		if (getGenerateProposalobj() == null) {
			generateProposalData = generateProsalrepo.getProsalObject(leadId);
			setGenerateProposalobj(generateProposalData);
		}
		return generateProposalData;

	}

	public Boolean isPaymentFirstFlow(String LeadId) {
		GenerateProposalEntity generateProposalData = getproposalData(LeadId);
		Boolean isPaymentFirstFlow = false;
		if (generateProposalData == null) {
			isPaymentFirstFlow = true;
		} else {
			if (StringUtils.isNotBlank(generateProposalData.getProposalNumber())) {
				isPaymentFirstFlow = false;
			}
		}
		return isPaymentFirstFlow;

	}
	public Boolean isProposalFirstFlow(String LeadId) {
		GenerateProposalEntity generateProposalData = getproposalData(LeadId);
		Boolean isProposalFirstFlow = false;
		if (generateProposalData == null) {
			isProposalFirstFlow = true;
		} else {
			if (StringUtils.isNotBlank(generateProposalData.getProposalNumber())) {
				isProposalFirstFlow = false;
			}
		}
		return isProposalFirstFlow;

	}
	

}
