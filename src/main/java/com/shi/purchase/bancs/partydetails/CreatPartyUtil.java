package com.shi.purchase.bancs.partydetails;

import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;
import com.shi.purchase.constant.BancsConstant;

@Component
public class CreatPartyUtil {
	@Autowired
	GenerateProposalRepo generateProsalRepo;

	public void makeTheGenerateProposal(String requestId, String proccedRequest, String LeadId, String properCode,
			String recepitAmount) {
		try {
			GenerateProposalEntity generateProposalEntity = generateProsalRepo.getProsalObject(LeadId);
			if (generateProposalEntity == null) {
				generateProposalEntity = new GenerateProposalEntity();
			}
			generateProposalEntity.setProccedPurchuseReuestId(requestId);
			generateProposalEntity.setLeadId(LeadId);
			if(StringUtils.isNotBlank(properCode)){
			generateProposalEntity.setProposerCode(properCode);
			}
			generateProposalEntity.setPolicyStaus(BancsConstant.I);
			if (StringUtils.isNotBlank(proccedRequest)) {
				generateProposalEntity.setRecepitAmount(recepitAmount);
			}
			generateProposalEntity.setProccedPurcReq(proccedRequest);
			generateProsalRepo.save(generateProposalEntity);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public Boolean isProposalGenSuccessfully(GenerateProposalEntity generateProposalEntity) {

		Boolean flag = true;
		if (generateProposalEntity == null) {
			flag = true;
		} else {
			if (StringUtils.isNotBlank(generateProposalEntity.getProposalNumber())) {
				flag = false;
			}

		}

		return flag;
	}

}
