package com.shi.purchase.bancs.CollectMultipleAmount;

import java.security.SecureRandom;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shi.purchase.bancs.CollectPremium.CollectPremiumResponse;
import com.shi.purchase.bancs.entity.CollectPremiumEntity;
import com.shi.purchase.bancs.entity.CollectPremiumEntityLogttb;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.entity.PaymentEntity;
import com.shi.purchase.bancs.entity.PaymentLogttbEntity;
import com.shi.purchase.bancs.entity.ProsalHistoryEntity;
import com.shi.purchase.bancs.ploicypaymentdetails.ProccedPurchaseRequest;
import com.shi.purchase.bancs.ploicypaymentdetails.StarPayResponse;
import com.shi.purchase.bancs.policycreation.UICallBackThreadPaymet;
import com.shi.purchase.bancs.repo.BancsPaymentRepo;
import com.shi.purchase.bancs.repo.CollectPremiumLogTTBRepo;
import com.shi.purchase.bancs.repo.CollectPremiunRepo;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;
import com.shi.purchase.bancs.repo.ProsalHistoryRepo;
import com.shi.purchase.bancs.retry.BancsRetryUtil;
import com.shi.purchase.bancs.util.BancsThreadPoolConfigUtil;
import com.shi.purchase.bancs.util.HttpConnection;
import com.shi.purchase.bancs.util.PIIDecryption;
import com.shi.purchase.bancs.util.PIIEncryption;
import com.shi.purchase.bancs.util.ProccedPurchaseUtil;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.bancs.util.ResponseObj;
import com.shi.purchase.constant.BancsConstant;
import com.shi.purchase.constant.BancsMiddleWareConstant;

@Component
public class CollectMultipleRecepitService {
	@Autowired
	CollectPremiunRepo collecRepo;
	@Autowired
	CollectPremiumLogTTBRepo colleclogttbRepo;
	@Autowired
	HttpConnection httpConnection;
	@Autowired
	BancsMiddleWareConstant props;
	@Autowired
	ProposalUtil ProsalUtil;

	@Autowired
	BancsPaymentRepo paymentRepo;
	@Autowired
	ObjectMapper obj;
	@Autowired
	GenerateProposalRepo generateProsalRepo;
	@Autowired
	ProccedPurchaseUtil proccedPuchaseUtil;
	@Autowired
	BancsRetryUtil bancsRetry;
	@Value("${spring.profiles.active:}")
	private String activeProfiles;
	@Autowired
	ProsalHistoryRepo proposalRequestHistory;
	@Autowired
	UICallBackThreadPaymet uiCallback;

	private static final Logger logger = LoggerFactory.getLogger(CollectMultipleRecepitService.class);
	
	@Autowired	
	private PIIDecryption piiDecryption;
	
	@Autowired	
	private PIIEncryption piiEncryption;

	public Boolean getCollectPremiumData(String QuoteId, PaymentLogttbEntity proccedPuchaselogttb) {

		CollectMultipaymetRequest collectionRequest = new CollectMultipaymetRequest();
		ResponseObj resultobj = new ResponseObj();
		try {
			logger.info("CollectMultipleRecepitService starting");
			PaymentEntity paymentobj = paymentRepo.getQuoteId(QuoteId);
			GenerateProposalEntity generateProposalEntity = generateProsalRepo.getProsalObject(paymentobj.getLeadId());
			logger.info("CollectMultipleRecepitService collect lead id" + paymentobj.getLeadId());			
			
			ProccedPurchaseRequest proccedPurchaseJsonReq = obj.readValue(paymentobj.getClientRequest(), ProccedPurchaseRequest.class);
			
			if(StringUtils.isNotBlank(proccedPurchaseJsonReq.getDateOfBirth()) && !isValidDate(proccedPurchaseJsonReq.getDateOfBirth(), "yyyy-MM-dd")) {
				
				String clientRequest = getDecryptData(paymentobj.getClientRequest());
				proccedPurchaseJsonReq = obj.readValue(clientRequest, ProccedPurchaseRequest.class);
			}
			
			String partyCode = "";

			String proposalNumber = "";
			if (generateProposalEntity != null) {

				partyCode = generateProposalEntity.getProposerCode();
				if (BancsConstant.Y.equals(generateProposalEntity.getIsAddonProduct())) {

					proposalNumber = generateProsalRepo.getProsalObjectPartyId(partyCode).stream()
							.map(s -> s.getProposalNumber()).collect(Collectors.joining(","));

				} else {
					proposalNumber = generateProposalEntity.getProposalNumber();
				}
			}

			if (proccedPuchaselogttb != null && StringUtils.isEmpty(partyCode)) {

				partyCode = proccedPuchaselogttb.getPartyId();
				logger.info("CollectMultipleRecepitService procced purchase party id****" + partyCode);
			}
			if (generateProposalEntity != null) {

				partyCode = generateProposalEntity.getProposerCode();
				logger.info("CollectMultipleRecepitService generate proposal party id****" + partyCode);
			}

			StarPayResponse starPayResponse = obj.readValue(paymentobj.getStarPayApiResponse(), StarPayResponse.class);
			String collectPreiumTransId = QuoteId;
			logger.info("current env****" + activeProfiles.toString());
			if (activeProfiles != null && activeProfiles.contains("dev")) {

				collectPreiumTransId = collectPreiumTransId
						+ getAlphaNumericRandomNumber(paymentobj.getLeadId() + "q3jhj");
				logger.info("current Trans id****" + collectPreiumTransId);
			}

			logger.info("CollectMultipleRecepitService collectPreiumTransId****" + collectPreiumTransId);
			collectionRequest.setServiceTransactionId(collectPreiumTransId+"_"+paymentobj.getLeadId());
			collectionRequest.setBusinessChannel(props.getBussinesschanel());
			collectionRequest.setUserCode("CUSTPORTAL");
			collectionRequest.setRoleCode(props.getRolecode());
			if (StringUtils.isNotBlank(proposalNumber)) {
				collectionRequest.setProposalNumber(proposalNumber);
			} else {
				collectionRequest.setProposalNumber("");
			}

			collectionRequest.setCollectionMode(starPayResponse.getPaymentMode());
			Date date = Calendar.getInstance().getTime();
			DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
			String strDate = dateFormat.format(date);
			starPayResponse.setPaymentDt(strDate);
			collectionRequest.setPaymentDate(ProsalUtil.getDDMMYYFormatDate(starPayResponse.getPaymentDt()));
			collectionRequest.setCreditedOn(ProsalUtil.getDDMMYYFormatDate(starPayResponse.getPaymentDt()));
			collectionRequest.setApprovalCode(QuoteId +"_"+paymentobj.getLeadId() );
			collectionRequest.setCardNumber(starPayResponse.getPaymentId());
			collectionRequest.setCardType(starPayResponse.getPgType());
			collectionRequest.setTransactionNumber(starPayResponse.getPaymentId());

//			if ("700026".equals(proccedPurchaseJsonReq.getDivnCode())
//					&& "CO0000000262".equals(proccedPurchaseJsonReq.getIntMdryCode())) {
//				collectionRequest.setCollectionAmount(getIntermeditiarySpecifcAmount(proccedPurchaseJsonReq.getReceiptAmount()));
//			} else {
//				collectionRequest.setCollectionAmount(proccedPurchaseJsonReq.getReceiptAmount());
//			}
			collectionRequest.setCollectionAmount(proccedPurchaseJsonReq.getReceiptAmount());
			collectionRequest.setSubCollectionMode(starPayResponse.getPgType());
			collectionRequest.setNarration(proccedPurchaseJsonReq.getDivnCode() + " scroll collection");
			collectionRequest.setScrollDate(ProsalUtil.getDDMMYYFormatDate(starPayResponse.getPaymentDt()));
			collectionRequest.setPartyCode(partyCode);
			collectionRequest.setFulfillerCode(proccedPurchaseJsonReq.getFfCode());
			// String intermediateCode = ProsalUtil.getCommonMessage("INTERMEDIATECODE",
			// BancsConstant.COMMON);
//			String configIntermidateCode = ProsalUtil.jsonTohasMap(intermediateCode)
//					.get(proccedPurchaseJsonReq.getDivnCode());

			logger.info("intermediate Code***" + proccedPurchaseJsonReq.getIntMdryCode());

			collectionRequest.setIntermediaryCode(proccedPurchaseJsonReq.getIntMdryCode());

			collectionRequest.setReceiptType("Multiple");
			collectionRequest.setMerchantId("");
			collectionRequest.setScrollCategory("DR");
			collectionRequest.setCardExpiryDate("");
			collectionRequest.setCardholderName("");
			collectionRequest.setDebitOrCreditCard("");
			collectionRequest.setPolicyOffice(proccedPurchaseJsonReq.getDivnCode());
			String url = props.getBaseurl().concat(props.getMulticollectapi());
			String paymentCoreRequest = obj.writeValueAsString(collectionRequest);
			logger.info("collect Premium json data" + paymentCoreRequest.toString());
			resultobj = httpConnection.getResponsefrmApi(url, paymentCoreRequest, false, "COLLECTIMEOUT");

			/***
			 * These code for Addon product for entering the scroll number for generate
			 * proposal
			 ***/

			if (resultobj.getIsSuccess()) {
				CollectPremiumResponse collectPremiumResponse = obj.readValue(resultobj.getCoreResponse(),
						CollectPremiumResponse.class);
				if (collectPremiumResponse.getErrorCode().equals(BancsConstant.ZERO_STRING_0)
						&& collectPremiumResponse.getErrorDescription().equals(BancsConstant.ErrDescription)) {
					if (StringUtils.isNotBlank(collectPremiumResponse.getScrollNumber())
							&& StringUtils.isNotBlank(collectPremiumResponse.getReceiptNumber())) {

						List<String> addonLeadList = generateProsalRepo.getProsalObjectPartyId(partyCode).stream()
								.map(s -> s.getLeadId()).collect(Collectors.toList());

						for (String LeadId : addonLeadList) {

							List<ProsalHistoryEntity> proposalReqquestList = proposalRequestHistory.getAllFailedLeadids(LeadId);						
							proposalReqquestList.sort(Comparator.comparing(ProsalHistoryEntity::getCreatedDate).reversed());
							
							if (proposalReqquestList != null && proposalReqquestList.size() >= 1) {
								
								ProsalHistoryEntity proposalRequest = proposalReqquestList.get(0);

								if (proposalRequest != null) {
									proposalRequest.setScrollNumber(collectPremiumResponse.getScrollNumber());
									proposalRequest.setProposeCode(partyCode);
									proposalRequestHistory.save(proposalRequest);
								}
							}

						}
					}

				}
			}
			// End
		} catch (Exception e) {
			bancsRetry.insertCollectPreiumRetry(proccedPuchaselogttb.getLeadId(),
					String.valueOf(proccedPuchaselogttb.getId()), e.getMessage());
			resultobj.setIsSuccess(false);
			resultobj.setIsoccureEexcptionCathBlock(true);
			resultobj.setErroCodeDesc(e.getMessage());
			resultobj.setCoreResponse(null);

			// TODO Auto-generated catch block
			e.printStackTrace();
		} finally {
			saveDataCollectPremiumLogttb(proccedPuchaselogttb, collectionRequest, resultobj);
			saveData(proccedPuchaselogttb, collectionRequest, resultobj);

		}
		return resultobj.getIsSuccess();
	}

	public void saveData(PaymentLogttbEntity proccedPuchaselogttb, CollectMultipaymetRequest collectionRequest,
			ResponseObj resultobj) {
		CollectPremiumEntity collectEntity = new CollectPremiumEntity();
		ProccedPurchaseRequest proccedPurchaseJsonReq = null;
		try {
//			collectEntity = collecRepo.getbyQuoteId(proccedPuchaselogttb.getQuoteId());
//			if (collectEntity == null) {
//				collectEntity =  new CollectPremiumEntity();;
//			}

			proccedPurchaseJsonReq = obj.readValue(proccedPuchaselogttb.getClientRequest(), ProccedPurchaseRequest.class);
			
			if(StringUtils.isNotBlank(proccedPurchaseJsonReq.getDateOfBirth()) && !isValidDate(proccedPurchaseJsonReq.getDateOfBirth(), "yyyy-MM-dd")) {
				
				String clientRequest = getDecryptData(proccedPuchaselogttb.getClientRequest());
				proccedPurchaseJsonReq = obj.readValue(clientRequest, ProccedPurchaseRequest.class);
			}
			
			collectEntity.setRequestId(String.valueOf(proccedPuchaselogttb.getId()));
			collectEntity.setQuoteId(proccedPuchaselogttb.getQuoteId());
			collectEntity.setLeadId(String.valueOf(proccedPuchaselogttb.getLeadId()));
			collectEntity.setPolicyNumber(collectionRequest.getProposalNumber());
			collectEntity.setApprovalNumber(collectionRequest.getApprovalCode());
			collectEntity.setTranscationNumber(collectionRequest.getTransactionNumber());
			String paymentCoreRequest = obj.writeValueAsString(collectionRequest);
			collectEntity.setRequest(paymentCoreRequest);
			if (resultobj.getIsSuccess()) {
				collectEntity.setResponse(resultobj.getCoreResponse());

				CollectPremiumResponse collectPremiumResponse = obj.readValue(resultobj.getCoreResponse(),
						CollectPremiumResponse.class);
				if (collectPremiumResponse.getErrorCode().equals(BancsConstant.ZERO_STRING_0)
						&& collectPremiumResponse.getErrorDescription().equals(BancsConstant.ErrDescription)) {

					collectEntity.setRecepitNumber(collectPremiumResponse.getReceiptNumber());
					collectEntity.setReceiptAmount(proccedPuchaselogttb.getRecipitAmount());
					collectEntity.setPartyId(proccedPuchaselogttb.getPartyId());
					collectEntity.setScrollNumber(collectPremiumResponse.getScrollNumber());
					collectEntity.setRecepitNumber(collectPremiumResponse.getReceiptNumber());
					String isSucccess = BancsConstant.FAIL;
					if (StringUtils.isNotBlank(collectPremiumResponse.getScrollNumber())
							&& StringUtils.isNotBlank(collectPremiumResponse.getReceiptNumber())) {
						isSucccess = BancsConstant.SUCCESS;
					}
					collectEntity.setStatus(isSucccess);
					collectEntity.setErrorDesc(collectPremiumResponse.getErrorDescription());
				} else {
					collectEntity.setResponse(resultobj.getCoreResponse());
					collectEntity.setStatus(BancsConstant.FAIL);
					collectEntity.setErrorDesc(resultobj.getErroCodeDesc());
				}
			} else {

				if (resultobj.getIsoccureEexcptionCathBlock()) {
					collectEntity.setResponse(resultobj.getCoreResponse());
					collectEntity.setStatus(BancsConstant.FAIL);
					collectEntity.setErrorDesc(resultobj.getErroCodeDesc());
					bancsRetry.insertCollectPreiumRetry(proccedPuchaselogttb.getLeadId(),
							String.valueOf(proccedPuchaselogttb.getId()), resultobj.getCoreResponse());

				} else {
					CollectPremiumResponse collectPremiumResponse = obj.readValue(resultobj.getCoreResponse(),
							CollectPremiumResponse.class);
					collectEntity.setErrorDesc(collectPremiumResponse.getErrorDescription());
					collectEntity.setErrorCode(collectPremiumResponse.getErrorCode());
					collectEntity.setStatus(BancsConstant.FAIL);
					collectEntity.setErrorDesc(resultobj.getCoreResponse());
					bancsRetry.insertCollectPreiumRetry(proccedPuchaselogttb.getLeadId(),
							String.valueOf(proccedPuchaselogttb.getId()), resultobj.getCoreResponse());
				}
			}

			collectEntity.setResponse(resultobj.getCoreResponse());
			
			if(StringUtils.isNotBlank(proccedPurchaseJsonReq.getDateOfBirth()) && isValidDate(proccedPurchaseJsonReq.getDateOfBirth(), "yyyy-MM-dd")) {
				
				String clientRequest = getEncryptData(proccedPuchaselogttb.getClientRequest());
				collectEntity.setProccedPurchaseRequest(clientRequest);
			} else {
				
				collectEntity.setProccedPurchaseRequest(proccedPuchaselogttb.getClientRequest());
			}
			
			collectEntity.setCreatedDate(new java.sql.Date(new java.util.Date().getTime()));
			collectEntity.setUpdateDate(new java.sql.Date(new java.util.Date().getTime()));

			Long savid = collecRepo.save(collectEntity).getId();
			logger.info("save id****" + savid);

		} catch (Exception e) {

			// TODO Auto-generated catch block
			e.printStackTrace();

			bancsRetry.insertCollectPreiumRetry(proccedPuchaselogttb.getLeadId(),
					String.valueOf(proccedPuchaselogttb.getId()), resultobj.getCoreResponse());

		} finally {
//			FutureTask<String> callBackFuture = new FutureTask<>(
//					new UICallBackThreadPaymet(collectEntity.getRecepitNumber(), collectEntity.getTranscationNumber(),
//							proccedPurchaseJsonReq.getCallBackUrl(), proccedPurchaseJsonReq.getQuoteId(),
//							collectEntity.getErrorDesc(), collectEntity.getRecepitNumber(), callback, ""));
//			UICallBackThreadPaymet.setCallBack(callBackFuture);

//			uiCallback.dotheUICallBackForPayment(collectEntity.getRecepitNumber(), collectEntity.getTranscationNumber(),
//					proccedPurchaseJsonReq.getCallBackUrl(), proccedPurchaseJsonReq.getQuoteId(), "",
//					collectEntity.getErrorDesc(), "", "");

			final ProccedPurchaseRequest proccedPurchaseJsonReq1 = proccedPurchaseJsonReq;
			CompletableFuture.runAsync(
					() -> uiCallback.dotheUICallBackForPayment(collectEntity.getRecepitNumber(),
							collectEntity.getTranscationNumber(), proccedPurchaseJsonReq1.getCallBackUrl(),
							proccedPurchaseJsonReq1.getQuoteId(), "", collectEntity.getErrorDesc(), "", ""),
					BancsThreadPoolConfigUtil.paymentResponseThread).join();

		}
	}

	public void saveDataCollectPremiumLogttb(PaymentLogttbEntity proccedPuchaselogttb,
			CollectMultipaymetRequest collectionRequest, ResponseObj resultobj) {

		try {
			CollectPremiumEntityLogttb collectEntity = new CollectPremiumEntityLogttb();
			collectEntity.setRequestId(String.valueOf(proccedPuchaselogttb.getId()));
			collectEntity.setQuoteId(proccedPuchaselogttb.getQuoteId());
			collectEntity.setLeadId(String.valueOf(proccedPuchaselogttb.getLeadId()));
			collectEntity.setPolicyNumber(collectionRequest.getProposalNumber());
			collectEntity.setApprovalNumber(collectionRequest.getApprovalCode());
			collectEntity.setTranscationNumber(collectionRequest.getTransactionNumber());
			String paymentCoreRequest = obj.writeValueAsString(collectionRequest);
			collectEntity.setRequest(paymentCoreRequest);
			if (resultobj.getIsSuccess()) {
				collectEntity.setResponse(resultobj.getCoreResponse());

				CollectPremiumResponse collectPremiumResponse = obj.readValue(resultobj.getCoreResponse(),
						CollectPremiumResponse.class);
				if (collectPremiumResponse.getErrorCode().equals(BancsConstant.ZERO_STRING_0)
						&& collectPremiumResponse.getErrorDescription().equals(BancsConstant.ErrDescription))

					collectEntity.setRecepitNumber(collectPremiumResponse.getReceiptNumber());

				collectEntity.setPartyId(proccedPuchaselogttb.getPartyId());

				collectEntity.setRecepitNumber(collectPremiumResponse.getReceiptNumber());
				String isSucccess = BancsConstant.FAIL;
				if (StringUtils.isNotBlank(collectPremiumResponse.getScrollNumber())
						&& StringUtils.isNotBlank(collectPremiumResponse.getReceiptNumber())) {
					isSucccess = BancsConstant.SUCCESS;
				}
				collectEntity.setStatus(isSucccess);
				collectEntity.setErrorDesc(collectPremiumResponse.getErrorDescription());
			} else {

				if (resultobj.getIsoccureEexcptionCathBlock()) {
					collectEntity.setResponse(resultobj.getCoreResponse());
					collectEntity.setStatus(BancsConstant.FAIL);
					collectEntity.setErrorDesc(resultobj.getErroCodeDesc());
				} else {
					CollectPremiumResponse collectPremiumResponse = obj.readValue(resultobj.getCoreResponse(),
							CollectPremiumResponse.class);
					collectEntity.setErrorDesc(collectPremiumResponse.getErrorDescription());
					collectEntity.setErrorCode(collectPremiumResponse.getErrorCode());
					collectEntity.setStatus(BancsConstant.FAIL);
					collectEntity.setErrorDesc(resultobj.getCoreResponse());

				}
			}

			collectEntity.setResponse(resultobj.getCoreResponse());

			collectEntity.setCreatedDate(new java.sql.Date(new java.util.Date().getTime()));
			collectEntity.setUpdateDate(new java.sql.Date(new java.util.Date().getTime()));

			Long savid = colleclogttbRepo.save(collectEntity).getId();
			logger.info("save id****" + savid);

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} finally {

		}
	}

	public String getAlphaNumericRandomNumber(String propsoalNumber) {

		String ALPHANUMERIC = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
		SecureRandom random = new SecureRandom();

		StringBuilder sb = new StringBuilder(5);
		for (int i = 0; i < 5; i++) {
			sb.append(ALPHANUMERIC.charAt(random.nextInt(ALPHANUMERIC.length())));
		}
		String lastFourChars = "";
		if (propsoalNumber.length() > 4) {
			lastFourChars = propsoalNumber.substring(propsoalNumber.length() - 4);
		} else {
			lastFourChars = propsoalNumber;
		}
		sb.append(lastFourChars);
		return sb.toString();
	}

	private String getDecryptData(String clientRequest) {
		
		logger.info("CollectMultipleRecepitService.getDecryptData(), clientRequest :{}",clientRequest);
		
		try {
			
			ObjectNode objectNode = piiDecryption.getPaymentClientRequestDecrptData(clientRequest);
			return objectNode.toString();
		} catch (Exception ex) {
			logger.error("CollectMultipleRecepitService.getDecryptData(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return clientRequest;
		}
	}
	
	private String getEncryptData(String clientRequest) {
		
		logger.info("CollectMultipleRecepitService.getEncryptData(), clientRequest :{}",clientRequest);
		
		try {
			
			ObjectNode objectNode = piiEncryption.getPaymentClientRequestEncrptData(clientRequest);
			return objectNode.toString();
		} catch (Exception ex) {
			logger.error("CollectMultipleRecepitService.getEncryptData(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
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
