package com.shi.purchase.bancs.policycreation;

import java.util.Arrays;
import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.shi.purchase.bancs.IssueQuote.IssueQuoteService;
import com.shi.purchase.bancs.IssueQuote.PolicyDateUpdate;
import com.shi.purchase.bancs.entity.CollectPremiumEntity;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.issuePolicy.IssuePolicyService;
import com.shi.purchase.bancs.repo.CollectPremiunRepo;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;
import com.shi.purchase.bancs.util.AmountValidationUtil;
import com.shi.purchase.bancs.util.CreateJsonAddonProdduct;
import com.shi.purchase.constant.BancsConstant;
import com.shi.purchase.controller.KafkaProducer;

@Component
public class PolicyIssueQuote {

	@Autowired
	GenerateProposalRepo generateProsalRepo;
	private KafkaProducer kafkaProducer;
	@Autowired
	CreateJsonAddonProdduct addonProductList;
	@Autowired
	IssueQuoteService issueQuote;
	@Autowired
	IssuePolicyService issuPolicyService;
	@Autowired
	PolicyDateUpdate updatepolicy;
	@Autowired
	CollectPremiunRepo collectPreiumRepo;
	@Autowired
	AmountValidationUtil amtValidationUtil;

	public PolicyIssueQuote(KafkaProducer kafkaProducer) {
		this.kafkaProducer = kafkaProducer;
	}

	private static final Logger logger = LoggerFactory.getLogger(PolicyIssueQuote.class);

	public void sendTheIssueQuote(GenerateProposalEntity generateProposalEntity) {
		try {

			kafkaProducer.doTheissueQuote(generateProposalEntity.getLeadId());

			if (BancsConstant.Y.equals(generateProposalEntity.getIsAddonProduct())) {
				List<String> addonLeadIds = Arrays.asList(generateProposalEntity.getAddProductLeadIDs().split(","));
				logger.info("addon leadIds****" + addonLeadIds);
				for (String addonleadIdstr : addonLeadIds) {

					for (int i = 0; i < 3; i++) {

						try {
							logger.info("lead id null enterting waitting " + addonleadIdstr);
							// Sleep for 60 seconds
							GenerateProposalEntity generateProposalAddEntity = generateProsalRepo
									.getProsalObject(addonleadIdstr);
							if (generateProposalAddEntity == null
									|| StringUtils.isEmpty(generateProposalAddEntity.getIssueQutotedStatus())) {
								Thread.sleep(20000);

								logger.info("lead id with waitting time " + addonleadIdstr);
							}
							if (generateProposalAddEntity != null
									&& StringUtils.isNotBlank(generateProposalAddEntity.getIssueQutotedStatus())
									&& !BancsConstant.Y.equals(generateProposalAddEntity.getIsNSTP())) {
								kafkaProducer.doPolicyIssue(addonleadIdstr);
								break;
							}
							// kafkaProducer.doTheissueQuote(addonleadIdstr);

						} catch (Exception e) {
							e.printStackTrace();

						}
					}

				}
			}

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void doTheIssueQuote(String leadId) {
		logger.info("entering the kafa issuePolicy***");
		Boolean isSuccess = issueQuote.getPloicyIssueQuoteData(leadId);
		logger.info("isssue Policy is success***" + isSuccess);
		Boolean iscollecPreium = false;
		try {
			// collect Premium cross check
			List<CollectPremiumEntity> collectPreiumList = collectPreiumRepo.getbyAllLeadid(leadId);
			CollectPremiumEntity collectPreiumData = null;

			if (collectPreiumList != null && collectPreiumList.size() >= 1) {
				collectPreiumData = collectPreiumList.get(0);
			}

			iscollecPreium = false;
			if (collectPreiumData != null && "Success".equals(collectPreiumData.getErrorDesc())) {
				iscollecPreium = true;
			}
		} catch (Exception e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
		logger.info("isssue iscollecPreium is success***" + iscollecPreium);
		if (isSuccess && iscollecPreium) {
			try {
				kafkaProducer.doPolicyIssue(leadId);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			logger.info("isssue Quote Ended");

		}
	}

	public void doIssuePolicy(GenerateProposalEntity generateProposalObj) {
		logger.info("entering the kafa issuePolicy***" + generateProposalObj.getLeadId());
		try {
			logger.info("issque quote is success***" + generateProposalObj.getIssueQutotedStatus());
		
			if (BancsConstant.HSHPSTD1.equals(generateProposalObj.getProductCode())) {

				kafkaProducer.doPolicyIssue(generateProposalObj.getLeadId());
			}
			logger.info("issue Quote insided the else part do the once again issueQuote");
			String issueQuoteStatus = generateProposalObj.getIssueQutotedStatus();
			if (generateProposalObj != null && StringUtils.isNotBlank(issueQuoteStatus)
					&& "SUCCESS".equals(issueQuoteStatus) && !BancsConstant.Y.equals(generateProposalObj.getIsNSTP())) {

				kafkaProducer.doPolicyIssue(generateProposalObj.getLeadId());

			}
			if (BancsConstant.Y.equals(generateProposalObj.getIsAddonProduct())) {
				List<String> addonLeadIds = Arrays.asList(generateProposalObj.getAddProductLeadIDs().split(","));
				for (String addonleadIdstr : addonLeadIds) {
					GenerateProposalEntity generateProposalAddEntity = generateProsalRepo
							.getProsalObject(addonleadIdstr);

					if (!BancsConstant.Y.equals(generateProposalAddEntity.getIsNSTP())
							&& "SUCCESS".equals(generateProposalAddEntity.getIssueQutotedStatus())) {
						Thread.sleep(6000);
						kafkaProducer.doPolicyIssue(addonleadIdstr);
					}
				}
			}

			// doTheIssueQuote(generateProposalObj.getLeadId());

		
		}catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		logger.info("isssue policy Ended");
	}

	public void issuePolicy(String leadId) {
		try {
			issuPolicyService.IssuePolicyGetData(leadId);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

}
