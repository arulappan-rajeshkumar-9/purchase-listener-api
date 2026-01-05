package com.shi.purchase.bancs.retry;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.entity.CollectPremiumEntity;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.entity.IssuePolicyEntity;
import com.shi.purchase.bancs.entity.IssueQuutoEntity;
import com.shi.purchase.bancs.entity.PaymentLogttbEntity;
import com.shi.purchase.bancs.entity.ProsalHistoryEntity;
import com.shi.purchase.bancs.repo.BancsRetryRepo;
import com.shi.purchase.bancs.repo.CollectPremiunRepo;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;
import com.shi.purchase.bancs.repo.IssueQoteRepo;
import com.shi.purchase.bancs.repo.IsuePolicyRepo;
import com.shi.purchase.bancs.repo.PaymentLogttbRepo;
import com.shi.purchase.bancs.repo.PaymetQuoteDetailsRepo;
import com.shi.purchase.bancs.repo.ProsalHistoryRepo;
import com.shi.purchase.bancs.responseDto.IssueQuoteResponse;
import com.shi.purchase.constant.BancsConstant;

/** This class All the failure proposal and do the entry into failure table **/
@Component
public class AiRetryScanEngine {

	@Autowired
	ProsalHistoryRepo proposalrepo;
	@Autowired
	GenerateProposalRepo generateProsalRepo;
	@Autowired
	BancsRetryUtil bancsRetry;
	@Autowired
	PaymetQuoteDetailsRepo quoteValidationRepo;
	@Autowired
	IssueQoteRepo issueQutorepo;
	@Autowired
	ObjectMapper objectMapper;
	@Autowired
	PaymentLogttbRepo paymetlogttp;
	@Autowired
	CollectPremiunRepo collectPreiumRepo;

	@Autowired
	BancsRetryRepo bancsRetryRepo;
	@Autowired
	IsuePolicyRepo issuePolicyRepo;
	private static final Logger logger = LoggerFactory.getLogger(AiRetryScanEngine.class);

	public void getLastThreeDaysRecords(String noOfDays) {
		logger.info("no of days***" + noOfDays);
//		bancsRetryRepo.deleteAll();
		LocalDate daysAgoDate = LocalDate.now().minusDays(Integer.parseInt(noOfDays));

		List<ProsalHistoryEntity> proposalList = proposalrepo.getAllLeadids(daysAgoDate);
		proposalList = proposalList.stream().distinct().collect(Collectors.toList());
		logger.info("proposal LIST size****" + proposalList.size());

		for (ProsalHistoryEntity prosalHistory : proposalList) {
			try {

				logger.info("proposal date****" + prosalHistory.getCreatedDate());
				String leadId = prosalHistory.getLeadId();
				String requestId = String.valueOf(prosalHistory.getId());
				logger.info("requestId Id****" + requestId);
				logger.info("Lead Id****" + leadId);
				GenerateProposalEntity generateProposalObject = generateProsalRepo.getProsalObject(leadId);

				if (generateProposalObject != null
						&& StringUtils.isNotBlank(generateProposalObject.getPolicyNumber())) {
					continue;
				}
				IssueQuutoEntity issqoteObject = null;
				if (generateProposalObject == null || (generateProposalObject != null
						&& StringUtils.isEmpty(generateProposalObject.getProposalNumber()))) {
					String errorDesc = "";
					if (generateProposalObject != null
							&& StringUtils.isNotBlank(generateProposalObject.getProposalErrorDesc())) {
						errorDesc = generateProposalObject.getProposalErrorDesc();
					} else {
						errorDesc = "generate Proposal Failed";
					}
					bancsRetry.insertRetry(BancsConstant.GENRATE_PROPOSAL, errorDesc, leadId, requestId);
				} else if (generateProposalObject != null
						&& StringUtils.isNotBlank(generateProposalObject.getProposalNumber())) {
					List<IssueQuutoEntity> issqoteList = issueQutorepo.getissqeQuoteLeadId(leadId);
					issqoteList.sort(Comparator.comparing(IssueQuutoEntity::getCreatedDate).reversed());

					logger.info("issque quote size****" + issqoteList.size());
					if (issqoteList != null && issqoteList.size() >= 1) {
						issqoteObject = issqoteList.get(0);
					}
					if (issqoteObject == null) {
						bancsRetry.insertRetry(BancsConstant.ISSUEQuote, "issqueQuote Failed",
								generateProposalObject.getLeadId(), generateProposalObject.getRequestId());
					}
					if (issqoteObject != null && StringUtils.isNotBlank(issqoteObject.getResponse())) {
						IssueQuoteResponse issquoteResponse = new IssueQuoteResponse();
						try {
							try {
								issquoteResponse = objectMapper.readValue(issqoteObject.getResponse(),
										IssueQuoteResponse.class);
							} catch (Exception e) {
								bancsRetry.insertRetry(BancsConstant.ISSUEQuote, issqoteObject.getResponse(),
										generateProposalObject.getLeadId(), generateProposalObject.getRequestId());
								e.printStackTrace();
							}
							String isNstp = issquoteResponse.getNSTP();
							String errorDesc = issquoteResponse.getErrorDescription();
							logger.info("AiRetryScanEngine issqueQuote****" + errorDesc);
							if (!BancsConstant.Y.equals(issqoteObject.getIsNSTP())
									&& !"SUCCESS".equals(issqoteObject.getStatus())) {
								bancsRetry.insertRetry(BancsConstant.ISSUEQuote, errorDesc,
										generateProposalObject.getLeadId(), generateProposalObject.getRequestId());
							}
						} catch (Exception e) {
							e.printStackTrace();
						}
					}

				}
				if (generateProposalObject != null
						&& "SUCCESS".equals(generateProposalObject.getIssueQutotedStatus())) {

					List<CollectPremiumEntity> collectPreiumList = collectPreiumRepo.getbyAllLeadid(leadId);
					CollectPremiumEntity collectPreiumData = null;

					if (collectPreiumList != null && collectPreiumList.size() >= 1) {
						collectPreiumData = collectPreiumList.get(0);
					}
					if (collectPreiumData != null && "Success".equals(collectPreiumData.getErrorDesc())) {

						List<IssuePolicyEntity> issuePolicyData = issuePolicyRepo.getListOfLeadId(leadId);
						issuePolicyData.sort(Comparator.comparing(IssuePolicyEntity::getCreatedDate).reversed());
						logger.info("issuePolicyData quote size****" + issuePolicyData.size());
						IssuePolicyEntity issuPolicyobject = null;
						if (issuePolicyData != null && issuePolicyData.size() >= 1) {
							issuPolicyobject = issuePolicyData.get(0);
						}
						if (issuPolicyobject == null) {
							bancsRetry.insertRetry(BancsConstant.ISSUEPOLICY, "IssuePolicyFailed",
									generateProposalObject.getLeadId(), generateProposalObject.getRequestId());
						} else {
							if (!"Success".equals(issuPolicyobject.getErrorDesc())) {
								bancsRetry.insertRetry(BancsConstant.ISSUEPOLICY, issuPolicyobject.getErrorDesc(),
										generateProposalObject.getLeadId(), generateProposalObject.getRequestId());
							}
						}
					}
				}

				// checking the payment received or not
				List<PaymentLogttbEntity> Leadids = paymetlogttp.getAllLead(leadId);
				logger.info("AiRetryScanEngine start Payment scan");
				if (Leadids == null || Leadids.isEmpty()) {
					logger.info("[AiRetryScanEngine] payment not received");
				} else {

					List<String> allQuoteIds = Leadids.stream().distinct().map(s -> s.getQuoteId())
							.collect(Collectors.toList());

					logger.info("[AiRetryScanEngine] allQuoteIds Id List***** " + allQuoteIds);

					for (String quoteId : allQuoteIds) {

						PaymentLogttbEntity paymentObject = Leadids.stream().filter(s -> s.getQuoteId().equals(quoteId))
								.findAny().orElse(null);

						if (paymentObject == null) {
							logger.info("[AiRetryScanEngine] payment logs not yet received ");
						} else {
							logger.info("[AiRetryScanEngine] logs are received checking the collect preium table"
									+ paymentObject.getLeadId());
							CollectPremiumEntity collectpreiumdata = collectPreiumRepo
									.getbyLeadid(paymentObject.getLeadId());
							// logger.info("[AiRetryScanEngine] collect preium error desc" +
							// collectpreiumdata.getErrorDesc());
							if (collectpreiumdata == null || (collectpreiumdata != null
									&& !"Success".equals(collectpreiumdata.getErrorDesc()))) {
								bancsRetry.insertCollectPreiumRetry(paymentObject.getLeadId(),
										String.valueOf(paymentObject.getId()), paymentObject.getErrorDesc());
							}
						}
					}
				}
			} catch (Exception e) {

				e.printStackTrace();
				continue;
			}

		}

		// scaning the payment retry List
		List<PaymentLogttbEntity> paymentLeadIdList = paymetlogttp.getdateWiseLeadId(daysAgoDate);
		Map<String, List<PaymentLogttbEntity>> Leadids = paymentLeadIdList.stream()
				.sorted(Comparator.comparing(PaymentLogttbEntity::getCreatedDate))
				.collect(Collectors.groupingBy(PaymentLogttbEntity::getQuoteId));

		Leadids.forEach((key, value) -> {

			logger.info("[AiRetryScanEngine] Quote ids*** " + key);
			List<PaymentLogttbEntity> paymeobject = paymentLeadIdList.stream().filter(s -> s.getQuoteId().equals(key))
					.sorted(Comparator.comparing(PaymentLogttbEntity::getCreatedDate).reversed())
					.collect(Collectors.toList());

			if (paymeobject != null && paymeobject.size() >= 1) {
				PaymentLogttbEntity data = paymeobject.get(0);
				logger.info("[AiRetryScanEngine] soreted Quote ids date*** " + data.getCreatedDate() + "quoted"
						+ data.getLeadId());

				logger.info(
						"[AiRetryScanEngine] logs are received checking the collect preium table" + data.getLeadId());
				CollectPremiumEntity collectpreiumdata = collectPreiumRepo.getbyQuoteId(data.getQuoteId());
				// logger.info("[AiRetryScanEngine] collect preium error desc" +
				// collectpreiumdata.getErrorDesc());
				if (collectpreiumdata == null
						|| (collectpreiumdata != null && !"Success".equals(collectpreiumdata.getErrorDesc()))) {
					bancsRetry.insertCollectPreiumRetry(data.getLeadId(), String.valueOf(data.getId()),
							data.getErrorDesc());
				}

			}

		});

//		Map<String, List<PaymentLogttbEntity>> groupbylead=Leadids.stream().collect(Collectors.groupingBy(PaymentLogttbEntity::getLeadId));
//		
//		
//		
//		logger.info("[AiRetryScanEngine] group by lead ids*** "+groupbylead);
//		for (PaymentLogttbEntity paymentLogttbEntity : Leadids) {
//		
//		List<PaymentLogttbEntity> paymentList=	Leadids.stream().filter(s->s.getLeadId().equals(paymentLogttbEntity.getLeadId())).collect(Collectors.toList());
//			
//			logger.info("[AiRetryScanEngine] lead ids*** "+paymentLogttbEntity.getLeadId());
//		}
//		
//		List<String> allQuoteIds = Leadids.stream().map(s -> s.getQuoteId()).distinct().collect(Collectors.toList());
//		logger.info("[AiRetryScanEngine] payment distinc lead id list**** "+allQuoteIds);
//		for (String quoteId : allQuoteIds) {
//
//			PaymentLogttbEntity paymentObject = Leadids.stream().filter(s -> s.getQuoteId().equals(quoteId)).findAny()
//					.orElse(null);
//			logger.info("[AiRetryScanEngine] payment mathced quote id against payment object**** "+paymentObject);
//			if (paymentObject == null) {
//				logger.info("[AiRetryScanEngine] payment logs not yet received ");
//			} else {
//				logger.info("[AiRetryScanEngine] logs are received checking the collect preium table"
//						+ paymentObject.getLeadId());
//				CollectPremiumEntity collectpreiumdata = collectPreiumRepo.getbyLeadid(paymentObject.getLeadId());
//				// logger.info("[AiRetryScanEngine] collect preium error desc" +
//				// collectpreiumdata.getErrorDesc());
//				if (collectpreiumdata == null
//						|| (collectpreiumdata != null && !"Success".equals(collectpreiumdata.getErrorDesc()))) {
//					bancsRetry.insertCollectPreiumRetry(paymentObject.getLeadId(),
//							String.valueOf(paymentObject.getId()), paymentObject.getErrorDesc());
//				}
//
//			}
//		}
//
	}
}
