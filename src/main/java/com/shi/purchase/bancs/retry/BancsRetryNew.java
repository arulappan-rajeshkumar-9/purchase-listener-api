package com.shi.purchase.bancs.retry;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shi.purchase.bancs.CollectMultipleAmount.CollectMultipleRecepitService;
import com.shi.purchase.bancs.ckycDto.BancsCKYC;
import com.shi.purchase.bancs.entity.BancsRetryEntity;
import com.shi.purchase.bancs.entity.CollectPremiumEntity;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.entity.PaymentEntity;
import com.shi.purchase.bancs.entity.PaymentLogttbEntity;
import com.shi.purchase.bancs.entity.ProsalHistoryEntity;
import com.shi.purchase.bancs.generateProsal.GenerateProposalRetry;
import com.shi.purchase.bancs.ploicypaymentdetails.PaymentValidationFliter;
import com.shi.purchase.bancs.policycreation.PaymentFirstFlow;
import com.shi.purchase.bancs.policycreation.PolicyIssueQuote;
import com.shi.purchase.bancs.policycreation.ProposalFirstAfterPaymentFlow;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.repo.BancsPaymentRepo;
import com.shi.purchase.bancs.repo.BancsRetryRepo;
import com.shi.purchase.bancs.repo.CollectPremiunRepo;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;
import com.shi.purchase.bancs.repo.PaymentLogttbRepo;
import com.shi.purchase.bancs.repo.ProsalHistoryRepo;
import com.shi.purchase.bancs.uploaddocumentDetails.DocumentDetailService;
import com.shi.purchase.bancs.util.PIIDecryption;
import com.shi.purchase.bancs.util.ProccedPurchaseUtil;
import com.shi.purchase.constant.BancsConstant;
import com.shi.purchase.controller.KafkaProducer;

@Component
public class BancsRetryNew {

	@Autowired
	BancsRetryRepo bancsRetryRepo;
	@Autowired
	GenerateProposalRetry generateProposal;
	@Autowired
	BancsCKYC ckycUtil;
	@Autowired
	DocumentDetailService documentService;
	@Autowired
	GenerateProposalRepo generateProsalRepo;
	@Autowired
	ProccedPurchaseUtil proccedPuchaseUtil;
	@Autowired
	PaymentValidationFliter paymentUtil;
	@Autowired
	BancsPaymentRepo paymentRepo;
	@Autowired
	CollectMultipleRecepitService collectpremium;
	@Autowired
	PolicyIssueQuote policyissueQuote;
	@Autowired
	KafkaProducer kafkaRetry;

	@Autowired
	ProsalHistoryRepo prosalHistoryRepo;
	@Autowired
	PaymentLogttbRepo paymetlogttp;
	@Autowired
	CollectPremiunRepo collectPremiunRepo;
	@Autowired
	PaymentFirstFlow paymentFirstFlow;

	@Autowired
	ProposalFirstAfterPaymentFlow proposalFirstAfterPayment;

	private static final Logger logger = LoggerFactory.getLogger(BancsRetry.class);
	
	private ObjectMapper om = new ObjectMapper();
	
	@Autowired	
	private PIIDecryption piiDecryption;

	public void doRetry() {
		
		List<BancsRetryEntity> bancsRetryList = bancsRetryRepo.getRetryList();
		logger.info("BancsRetryNew.doRetry(), bancsRetryList size :{}",bancsRetryList.size());
		
		for (BancsRetryEntity bancsRetryEntity : bancsRetryList) {
			
			try {

				GenerateProposalEntity generateProposalEntiy = null;
				ClientRequestRoot clientobject = null;
				String isGenerateProposalRetry = bancsRetryEntity.getIsGenprierateProposalSuccess();
				String proposalRequestId = bancsRetryEntity.getClientRequestid();
				
				if (StringUtils.isNotBlank(proposalRequestId) && StringUtils.isEmpty(isGenerateProposalRetry)) {
					
					ProsalHistoryEntity propsoalReq = prosalHistoryRepo.findById(Long.parseLong(proposalRequestId)).get();

					if (propsoalReq != null && !bancsRetryEntity.getLeadId().equals(propsoalReq.getLeadId())) {
						logger.info("BancsRetryNew.doRetry(), generate Proposal stoped request id is wrong " + bancsRetryEntity.getClientRequestid()+ " for this Lead id " + bancsRetryEntity.getLeadId());
						break;
					}
				}

				logger.info("BancsRetryNew.doRetry(), isGenerateProposalRetry :{}",isGenerateProposalRetry);
				
				if (StringUtils.isNotBlank(isGenerateProposalRetry) && BancsConstant.FAIL.equals(isGenerateProposalRetry)) {
					
					generateProposalEntiy = generateProposal.creatPolicy(bancsRetryEntity.getClientRequestid());
				}
				
					generateProposalEntiy = generateProsalRepo.getProsalObject(bancsRetryEntity.getLeadId());
				
					if(generateProposalEntiy!=null) {
						
						try {
							
							clientobject = om.readValue(generateProposalEntiy.getClientRequest(), ClientRequestRoot.class);
							String dateOfBirth = clientobject.getObjPolicyEntryETT().getDateOfBirth();
							
							logger.info("BancsRetryNew.doRetry(), dateOfBirth :{}",dateOfBirth);
							
							if(StringUtils.isNotBlank(dateOfBirth) && !isValidDate(dateOfBirth, "dd/MM/yyyy")) {
								
								clientobject = om.readValue(getDecryptData(generateProposalEntiy.getClientRequest()), ClientRequestRoot.class);
							}
						} catch (Exception e) {
	
							e.printStackTrace();
							continue;
						}
				  }
					
				String isCkycSuccess = bancsRetryEntity.getIsCkycSuccess();
				logger.info("BancsRetryNew.doRetry(), isCkycSuccess :{}",isCkycSuccess);
				
				if (StringUtils.isNotBlank(isCkycSuccess) && BancsConstant.FAIL.equals(isCkycSuccess)) {
					
					if (generateProposalEntiy != null) {
						
						Boolean isckycSuccess = ckycUtil.submitNewckycFrom(generateProposalEntiy, clientobject);
						logger.info("BancsRetryNew.doRetry(), isckycSuccess :{}",isckycSuccess);
					}

					logger.info("BancsRetryNew.doRetry(), generate proposal Null failed");
				}

				String isdocUploadSuccess = bancsRetryEntity.getIsdocUploadSuccess();
				logger.info("BancsRetryNew.doRetry(), isdocUploadSuccess: {}",isdocUploadSuccess);
				
				if (StringUtils.isNotBlank(isdocUploadSuccess) && BancsConstant.FAIL.equals(isdocUploadSuccess)) {
					
					documentService.uploadDocument(generateProposalEntiy, clientobject);
				} else {

					logger.info("BancsRetryNew.doRetry(), documentUpload due the reason generate proposal null");
				}

				// collectpreium -rety
				String collectPreiumProposalRetry = bancsRetryEntity.getIsCollectPreiumSuccess();
				logger.info("BancsRetryNew.doRetry(), collectPreiumProposalRetry :{}",collectPreiumProposalRetry);
				
				if (StringUtils.isNotBlank(collectPreiumProposalRetry) && BancsConstant.FAIL.equals(collectPreiumProposalRetry)) {

					List<PaymentLogttbEntity> allPaymetLeadIds = paymetlogttp.getAllLead(bancsRetryEntity.getLeadId());

					List<String> allQuoteIds = allPaymetLeadIds.stream().distinct().map(s -> s.getQuoteId()).collect(Collectors.toList());
					logger.info("BancsRetryNew.doRetry(), allQuoteIds :{}",allQuoteIds);
					
					for (String quoteId : allQuoteIds) {

						logger.info("BancsRetryNew.doRetry(), quoteId :{}",quoteId);
						
						PaymentLogttbEntity paymentLogTable = allPaymetLeadIds.stream().filter(s -> s.getQuoteId().equals(quoteId)).findAny().orElse(null);
						CollectPremiumEntity collectPreiumdata = collectPremiunRepo.getbyQuoteId(quoteId);
						GenerateProposalEntity generateProposalobj = generateProsalRepo.getProsalObject(bancsRetryEntity.getLeadId());
						
						logger.info("BancsRetryNew.doRetry(), collectPreiumdata :{}",collectPreiumdata);
						
						if (collectPreiumdata == null || (generateProposalobj == null || StringUtils.isEmpty(generateProposalobj.getProposalNumber()))) {
							
							PaymentEntity quoteIdDetails = paymentRepo.getQuoteId(quoteId);
							if (quoteIdDetails != null) {
								
								// resetting the Quote id Validation
								quoteIdDetails.setLeadId(String.valueOf(quoteIdDetails.getId()));
								quoteIdDetails.setQuoteId(null);
								quoteIdDetails.setRequestId(null);
								quoteIdDetails.setClientRequest(null);
								quoteIdDetails.setErrorDesc(null);
								quoteIdDetails.setPartyId(null);
								quoteIdDetails.setStarPayApiRequest(null);
								quoteIdDetails.setStarPayApiResponse(null);
								quoteIdDetails.setUpdateDate(null);
								quoteIdDetails.setTranscationId(null);
								quoteIdDetails.setIsValidationSuccess(null);
								paymentRepo.save(quoteIdDetails);																
							}
							paymentFirstFlow.dopaymentFirstFlow(String.valueOf(paymentLogTable.getId()));

						} else {
							
							logger.info("BancsRetryNew.doRetry(), errorDesc :{}",collectPreiumdata.getErrorDesc());
							
							if (collectPreiumdata == null || (collectPreiumdata != null&& !"Success".equals(collectPreiumdata.getErrorDesc()))) {
								
								PaymentEntity quoteIdDetails = paymentRepo.getQuoteId(quoteId);
								if (quoteIdDetails != null) {
									
									// resetting the Quote id Validation
									quoteIdDetails.setLeadId(String.valueOf(quoteIdDetails.getId()));
									quoteIdDetails.setQuoteId(null);
									quoteIdDetails.setRequestId(null);
									quoteIdDetails.setClientRequest(null);
									quoteIdDetails.setErrorDesc(null);
									quoteIdDetails.setPartyId(null);
									quoteIdDetails.setStarPayApiRequest(null);
									quoteIdDetails.setStarPayApiResponse(null);
									quoteIdDetails.setUpdateDate(null);
									quoteIdDetails.setTranscationId(null);
									quoteIdDetails.setIsValidationSuccess(null);
									paymentRepo.save(quoteIdDetails);		
								}
								proposalFirstAfterPayment.doProposalFirst(String.valueOf(paymentLogTable.getId()));

							} else {
								
								logger.info("BancsRetryNew.doRetry(), collect PeriumcollectPreiumdata recorded Skipped");
							}

						}
					}
				}
				String issueQuote = bancsRetryEntity.getIsIssueQuoteSuccess();
				logger.info("BancsRetryNew.doRetry(), issueQuote :{}", issueQuote);
				
				if (StringUtils.isNotBlank(issueQuote) && BancsConstant.FAIL.equals(issueQuote)) {
					try {
						kafkaRetry.doTheissueQuote(generateProposalEntiy.getLeadId());
					} catch (Exception e) {
						e.printStackTrace();
						continue;
					}
				}
				
				String issuePolicy = bancsRetryEntity.getIsIssuePolicySuccess();
				if (StringUtils.isNotBlank(issuePolicy) && BancsConstant.FAIL.equals(issuePolicy)) {

					try {
						kafkaRetry.doPolicyIssue(generateProposalEntiy.getLeadId());
					} catch (Exception e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
						continue;
					}
				}
			} catch (Exception e) {
				e.printStackTrace();
				continue;

			} finally {
				
				//	bancsRetryRepo.deleteById(bancsRetryEntity.getId());
			}
		}
	}
	
	private String getDecryptData(String clientRequest) {
		
    	logger.info("BancsRetryNew.doProposalWithPayment(), clientRequest :{}",clientRequest);
    		
    	try {
    			
    		ObjectNode objectNode = piiDecryption.getGenerateProposalClientRequestDecrptData(clientRequest);
    		return objectNode.toString();
    	} catch (Exception ex) {
    		logger.error("BancsRetryNew.doProposalWithPayment(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
    		return clientRequest;
    	}
    }
	
	private boolean isValidDate(String dateStr, String format) {
		
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
        
        try {
            LocalDate.parse(dateStr, formatter);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}