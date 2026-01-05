package com.shi.purchase.bancs.util;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.entity.ProsalHistoryEntity;
import com.shi.purchase.bancs.repo.ProsalHistoryRepo;
import com.shi.purchase.constant.BancsConstant;

@Component
public class GenereateProposalUtil {
	private static final Logger logger = LoggerFactory.getLogger(GenereateProposalUtil.class);
	@Autowired
	ProsalHistoryRepo prosalHistoryRepo;

	public Boolean isAlreadyProposalPresent(GenerateProposalEntity proposalEntity) {
		Boolean isproposalAlreadyPresent = false;
		if (proposalEntity == null) {
			isproposalAlreadyPresent = false;
		} else {
			if (StringUtils.isNotBlank(proposalEntity.getPolicyNumber())) {
				logger.info(proposalEntity.getPolicyNumber() + " trying to take alredy created policy");
				isproposalAlreadyPresent = true;
			}
			if (StringUtils.isNotBlank(proposalEntity.getProposalNumber())) {
				logger.info(proposalEntity.getProposalNumber() + "already proposal Number present in data base");
				isproposalAlreadyPresent = true;
			}
			if (StringUtils.isNotBlank(proposalEntity.getIsNSTP())
					&& proposalEntity.getIsNSTP().equals(BancsConstant.Y)) {
				logger.info("This proposal in NSTP");
				isproposalAlreadyPresent = true;
			}
			logger.info("isproposalAlreadyPresent====>" + isproposalAlreadyPresent);

		}
		return isproposalAlreadyPresent;
	}

	public void saveTheErrorLogs(ProsalHistoryEntity propsoalReq) {
		propsoalReq.setErrorDesc("Policy alredy created!!!");
		prosalHistoryRepo.save(propsoalReq);
	}

	public Boolean isPremiumPaid(GenerateProposalEntity proposalEntity) {
		String proposeCode = proposalEntity.getProposerCode();
		if (StringUtils.isNotBlank(proposeCode)) {

		}
		return null;

	}

}