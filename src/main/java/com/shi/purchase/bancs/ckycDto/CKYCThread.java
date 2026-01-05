package com.shi.purchase.bancs.ckycDto;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;

@Component
public class CKYCThread {

	@Autowired
	BancsCKYC ckycUtil;

	public void doTheCkyc(GenerateProposalEntity generateProposalEntity, ClientRequestRoot clientobject) {
		ckycUtil.submitNewckycFrom(generateProposalEntity, clientobject);
	}
}
