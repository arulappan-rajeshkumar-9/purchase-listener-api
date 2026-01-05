package com.shi.purchase.bancs.policycreation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.shi.purchase.bancs.entity.GenerateProposalEntity;

@Component
public class UICallBackThread {
@Autowired
CreateCallback createCallback;
	public void dotTheUICallBack(GenerateProposalEntity obj, String message) {
		createCallback.setProposalFailed(obj, message);
	}
}
