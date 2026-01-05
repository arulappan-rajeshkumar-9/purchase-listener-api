package com.shi.purchase.bancs.util;

import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.constant.BancsConstant;

public class GenerateProposalSetData {
public static void setSuccessData(GenerateProposalEntity generateProposalEntity, ClientRequestRoot clientobject) {
	generateProposalEntity.setLeadId(String.valueOf(clientobject.getLeadId()));
	generateProposalEntity.setQuoteId(clientobject.getQuoteId());
	generateProposalEntity.setPolicyStaus(BancsConstant.I);
	generateProposalEntity.setIsGenerateProsalSuccess(false);
	generateProposalEntity.setSourceSystem(clientobject.getSourceSystem());
	generateProposalEntity.setCallBackUrl(clientobject.getCallBackUrl());
}
public static void setFailuredata() {
	
}
}
