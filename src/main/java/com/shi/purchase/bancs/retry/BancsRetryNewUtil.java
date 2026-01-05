package com.shi.purchase.bancs.retry;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang.StringUtils;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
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
import com.shi.purchase.bancs.ploicypaymentdetails.PaymentValidationFliter;
import com.shi.purchase.bancs.policycreation.GenerateProsalRetry;
import com.shi.purchase.bancs.policycreation.PaymentFirstFlow;
import com.shi.purchase.bancs.policycreation.PolicyIssueQuote;
import com.shi.purchase.bancs.policycreation.ProposalFirstAfterPaymentFlow;
import com.shi.purchase.bancs.policycreation.RetryPaymetFlow;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.repo.BancsPaymentRepo;
import com.shi.purchase.bancs.repo.BancsRetryRepo;
import com.shi.purchase.bancs.repo.CollectPremiunRepo;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;
import com.shi.purchase.bancs.repo.PaymentLogttbRepo;
import com.shi.purchase.bancs.repo.ProsalHistoryRepo;
import com.shi.purchase.bancs.uploaddocumentDetails.DocumentDetailService;
import com.shi.purchase.bancs.util.PIIDecryption;
import com.shi.purchase.bancs.util.PIIEncryption;
import com.shi.purchase.bancs.util.ProccedPurchaseUtil;
import com.shi.purchase.constant.BancsConstant;
import com.shi.purchase.controller.KafkaProducer;

@Component
public class BancsRetryNewUtil {

	@Autowired
	BancsRetryRepo bancsRetryRepo;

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
	PaymentLogttbRepo paymetlogttp;
	@Autowired
	CollectPremiunRepo collectPremiunRepo;
	@Autowired
	PaymentFirstFlow paymentFirstFlow;
	@Autowired
	ProposalFirstAfterPaymentFlow proposalFirstAfterPayment;
	// @Autowired
//	GenerateProsal generateProposalretry;
	@Autowired
	ProsalHistoryRepo proposalrepo;
	@Autowired
	CollectPremiunRepo collectPreiumRepo;
	@Autowired
	RetryPaymetFlow paymentRetryUtil;

	@Autowired
	GenerateProsalRetry generateProposal;
	@Autowired
	ProsalHistoryRepo prosalHistoryRepo;

	private static final Logger logger = LoggerFactory.getLogger(BancsRetryNewUtil.class);
	
	private ObjectMapper om = new ObjectMapper();
	
	@Autowired	
	private PIIDecryption piiDecryption;
	
	@Autowired	
	private PIIEncryption piiEncryption;

	public void doRetry(List<BancsRetryEntity> bancsRetryList) {

		if (bancsRetryList == null) {
			bancsRetryList = bancsRetryRepo.getRetryList();
		}

		logger.info("BancsRetryNewUtil.doRetry(), bancs retry list :{}",bancsRetryList.size());
		
		for (BancsRetryEntity bancsRetryEntity : bancsRetryList) {
			
			try {
				
				List<ProsalHistoryEntity> proposalReqquestList = proposalrepo.getAllFailedLeadids(bancsRetryEntity.getLeadId());
				proposalReqquestList.sort(Comparator.comparing(ProsalHistoryEntity::getCreatedDate).reversed());
				
				GenerateProposalEntity generateProposalEntiy = generateProsalRepo.getProsalObject(bancsRetryEntity.getLeadId());
				ClientRequestRoot clientobject = om.readValue(generateProposalEntiy.getClientRequest(), ClientRequestRoot.class);
				
				String dateOfBirth = clientobject.getObjPolicyEntryETT().getDateOfBirth();
				if(StringUtils.isNotBlank(dateOfBirth) && !isValidDate(dateOfBirth, "dd/MM/yyyy")) {
					
					clientobject = om.readValue(getDecryptData(generateProposalEntiy.getClientRequest()), ClientRequestRoot.class);
				}
				
				if (proposalReqquestList != null && proposalReqquestList.size() >= 1) {
					
					ProsalHistoryEntity proposalRequest = proposalReqquestList.get(0);					
					
					if (generateProposalEntiy == null || (generateProposalEntiy != null && StringUtils.isEmpty(generateProposalEntiy.getProposalNumber()))) {
						
						// marking the entry of proposal history..
						Long id = saveTheProposalHistoryLogs(proposalRequest);

						generateProposal.doGenerateProposal(String.valueOf(id));
						Boolean isPaymentSuccess = checkPayametSuccessOrNot(bancsRetryEntity.getLeadId());
						
						if (StringUtils.isNotEmpty(proposalRequest.getScrollNumber())) {
							isPaymentSuccess = true;
						}
						generateProposalEntiy = generateProsalRepo.getProsalObject(bancsRetryEntity.getLeadId());
						
						if (generateProposalEntiy != null && StringUtils.isNotBlank(generateProposalEntiy.getProposalNumber()) && "SUCCESS".equals(generateProposalEntiy.getIssueQutotedStatus()) && isPaymentSuccess) {
							
							kafkaRetry.doPolicyIssue(generateProposalEntiy.getLeadId());
						}
					} else {
						
						// check the document upload is failed or not
						checkPayametSuccessOrNot(bancsRetryEntity.getLeadId());
						String isdocUploadSuccess = bancsRetryEntity.getIsdocUploadSuccess();
						logger.info("BancsRetryNewUtil.doRetry(), isdocUploadSuccess :{}",isdocUploadSuccess);
						
						if (StringUtils.isNotBlank(isdocUploadSuccess) && BancsConstant.FAIL.equals(isdocUploadSuccess)) {
							
							documentService.uploadDocument(generateProposalEntiy, clientobject);
						}
						String isCkycSuccess = bancsRetryEntity.getIsCkycSuccess();
						logger.info("BancsRetryNewUtil.doRetry(), isCkycSuccess :{}",isCkycSuccess);
						
						if (StringUtils.isNotBlank(isCkycSuccess) && BancsConstant.FAIL.equals(isCkycSuccess)) {
							
							Boolean isckycSuccess = ckycUtil.submitNewckycFrom(generateProposalEntiy, clientobject);
							logger.info("BancsRetryNewUtil.doRetry(), isckycSuccess :{}",isckycSuccess);
						}
						
						// check the payment as well......
						Boolean isPaymentSuccess = checkPayametSuccessOrNot(bancsRetryEntity.getLeadId());
						String issueQuote = bancsRetryEntity.getIsIssueQuoteSuccess();
						logger.info("BancsRetryNewUtil.doRetry(), issueQuote :{}",issueQuote);
						
						if (StringUtils.isNotBlank(issueQuote) && BancsConstant.FAIL.equals(issueQuote)) {
							
							kafkaRetry.doTheissueQuote(generateProposalEntiy.getLeadId());
						}
						if (StringUtils.isNotEmpty(proposalRequest.getScrollNumber())) {
							
							isPaymentSuccess = true;
						}

						String issuePolicy = bancsRetryEntity.getIsIssuePolicySuccess();
						
						if (StringUtils.isNotBlank(issuePolicy) && BancsConstant.FAIL.equals(issuePolicy)) {
							
							if ("SUCCESS".equals(generateProposalEntiy.getIssueQutotedStatus()) && isPaymentSuccess) {
								try {
									kafkaRetry.doPolicyIssue(generateProposalEntiy.getLeadId());
								} catch (Exception e) {
									// TODO Auto-generated catch block
									e.printStackTrace();
									continue;
								}
							}
						}
					}

				} else {
					// no proposal Request Found so checking the whether payment done or not
					// completed or not
					checkPayametSuccessOrNot(bancsRetryEntity.getLeadId());
				}
			} catch (Exception e) {
				e.printStackTrace();
				continue;

			}
		}
	}

	public Boolean checkPayametSuccessOrNot(String leadId) {
		Boolean isPaymentTrue = false;
		try {
			// checking the payment received or not
			List<PaymentLogttbEntity> Leadids = paymetlogttp.getAllLead(leadId);
			logger.info("AiRetryScanEngine start Payment scan");
			if (Leadids == null || Leadids.isEmpty()) {
				logger.info("[AiRetryScanEngine] payment not received");
			} else {

				List<String> allQuoteIds = Leadids.stream().map(s -> s.getQuoteId()).distinct()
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
								.getbyQuoteId(paymentObject.getQuoteId());
						if (collectpreiumdata == null
								|| (collectpreiumdata != null && !"Success".equals(collectpreiumdata.getErrorDesc()))) {
							GenerateProposalEntity generateProposalEntiy = generateProsalRepo.getProsalObject(leadId);
							String proposalNumber = "";
							if (generateProposalEntiy != null
									&& StringUtils.isNotBlank(generateProposalEntiy.getProposalNumber())) {
								proposalNumber = generateProposalEntiy.getProposalNumber();
							}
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
							isPaymentTrue = paymentRetryUtil.doThePayment(String.valueOf(paymentObject.getId()),
									proposalNumber);
						} else if (collectpreiumdata != null && "Success".equals(collectpreiumdata.getErrorDesc())) {
							isPaymentTrue = true;
						}

					}
				}

			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return isPaymentTrue;
	}

	public Long saveTheProposalHistoryLogs(ProsalHistoryEntity proposalRequest) {
		Long id = null;
		try {
			
			ProsalHistoryEntity data = new ProsalHistoryEntity();
			
			ClientRequestRoot clientobject = om.readValue(proposalRequest.getClientRequest(), ClientRequestRoot.class);			
			String dateOfBirth = clientobject.getObjPolicyEntryETT().getDateOfBirth();
			
			if(StringUtils.isNotBlank(dateOfBirth) && isValidDate(dateOfBirth, "dd/MM/yyyy")) {
				
				data.setClientRequest(getEncryptData(proposalRequest.getClientRequest()));
			} else {
				
				data.setClientRequest(proposalRequest.getClientRequest());
			}
					
			String request = proposalRequest.getClientRequest();			
			data.setCreatedDate(LocalDateTime.now());
			data.setUpdateDate(new java.sql.Date(new java.util.Date().getTime()));
			JSONObject parntEtt = new JSONObject(proposalRequest);
			ObjectMapper mapper = new ObjectMapper();
			JsonNode node = mapper.readTree(request);
			data.setProductCode(parntEtt.get("productCode").toString());
			data.setProductType("");
			data.setQuoteId(parntEtt.get("quoteId").toString());
			data.setLeadId(Integer.toString(node.get("leadId").asInt()));
			data.setSourceSystem(parntEtt.get("sourceSystem").toString());
			data.setProposeCode(proposalRequest.getProposeCode());
			data.setReceiptAmount(proposalRequest.getReceiptAmount());
			data.setScrollNumber(proposalRequest.getScrollNumber());
			// data.setProposerCode(apiresponse.getProposerCode());
			data.setRetryCount("2");
			id = prosalHistoryRepo.save(data).getId();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return id;
	}
	
	private String getDecryptData(String clientRequest) {
		
    	logger.info("BancsRetryNewUtil.getDecryptData(), clientRequest :{}",clientRequest);
    		
    	try {
    			
    		ObjectNode objectNode = piiDecryption.getGenerateProposalClientRequestDecrptData(clientRequest);
    		return objectNode.toString();
    	} catch (Exception ex) {
    		logger.error("BancsRetryNewUtil.getDecryptData(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
    		return clientRequest;
    	}
    }
	
	private String getEncryptData(String clientRequest) {
		
    	logger.info("BancsRetryNewUtil.getEncryptData(), clientRequest :{}",clientRequest);
    		
    	try {
    			
    		ObjectNode objectNode = piiEncryption.getGenerateProposalClientRequestEncrptData(clientRequest);
    		return objectNode.toString();
    	} catch (Exception ex) {
    		logger.error("BancsRetryNewUtil.getEncryptData(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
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