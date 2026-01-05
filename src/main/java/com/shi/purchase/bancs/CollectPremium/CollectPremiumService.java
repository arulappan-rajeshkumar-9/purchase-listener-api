package com.shi.purchase.bancs.CollectPremium;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shi.purchase.bancs.entity.CollectPremiumEntity;
import com.shi.purchase.bancs.entity.PaymentLogttbEntity;
import com.shi.purchase.bancs.ploicypaymentdetails.PaymentValidationFliter;
import com.shi.purchase.bancs.ploicypaymentdetails.ProccedPurchaseRequest;
import com.shi.purchase.bancs.ploicypaymentdetails.StarPayResponse;
import com.shi.purchase.bancs.ploicypaymentdetails.StarPaymentService;
import com.shi.purchase.bancs.policycreation.UICallBackThreadPaymet;
import com.shi.purchase.bancs.repo.CollectPremiunRepo;
import com.shi.purchase.bancs.repo.PaymentLogttbRepo;
import com.shi.purchase.bancs.util.HttpConnection;
import com.shi.purchase.bancs.util.PIIDecryption;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.bancs.util.ResponseObj;
import com.shi.purchase.constant.BancsConstant;
import com.shi.purchase.constant.BancsMiddleWareConstant;

@Component
public class CollectPremiumService {

	@Autowired
	CollectPremiunRepo collecRepo;

	@Autowired
	HttpConnection httpConnection;

	@Autowired
	BancsMiddleWareConstant props;
	@Autowired
	ProposalUtil ProsalUtil;

	@Autowired
	ObjectMapper obj;
	@Autowired
	PaymentLogttbRepo paymetRepo;

	@Autowired
	PaymentValidationFliter paymentUtil;

	@Autowired
	StarPaymentService starpayService;
	@Autowired
	UICallBackThreadPaymet uiCallback;

	private static final Logger logger = LoggerFactory.getLogger(CollectPremiumService.class);
	
	@Autowired	
	private PIIDecryption piiDecryption;

	public Boolean getCollectPremiumData(String leadId, String proposalNumber) {
		Boolean isPremiumSuccess = false;
		PaymentLogttbEntity paymentObject = null;
		CollectPremiumResponse collectPreiumResponse = null;
		ResponseObj resultobj = null;
		CollectPremiumRequest collectionRequest = new CollectPremiumRequest();
		try {

			List<PaymentLogttbEntity> listLeadId = paymetRepo.getAllLead(leadId);

			if (listLeadId != null && listLeadId.size() >= 1) {
				paymentObject = listLeadId.get(0);
			}

			if (paymentObject == null) {
				return false;
			}

			String clientRequest = getDecryptData(paymentObject.getClientRequest());
			ProccedPurchaseRequest proccedPurchaseReq = new ProccedPurchaseRequest();
			proccedPurchaseReq = obj.readValue(clientRequest, ProccedPurchaseRequest.class);

			ResponseObj paymentResponseobj = starpayService.getServiceCall(proccedPurchaseReq.getQuoteId());

			if (paymentResponseobj != null && paymentResponseobj.getCoreResponse() != null) {
				StarPayResponse paymentRes = obj.readValue(paymentResponseobj.getCoreResponse(), StarPayResponse.class);

				if ("SUCCESS".equalsIgnoreCase(paymentRes.getStatusDesc())
						|| "CHARGED".equalsIgnoreCase(paymentRes.getStatusDesc())
						|| "PAID".equalsIgnoreCase(paymentRes.getStatusDesc())) {

					collectionRequest.setServiceTransactionId(proccedPurchaseReq.getQuoteId()+"_"+proccedPurchaseReq.getLeadId());
					collectionRequest.setBusinessChannel(props.getBussinesscode());
					collectionRequest.setUserCode(props.getUsercode());
					collectionRequest.setRoleCode(props.getRolecode());
					collectionRequest.setProposalNumber(proposalNumber);
					collectionRequest.setCollectionMode(paymentRes.getPaymentMode());
					collectionRequest.setPaymentDate(ProsalUtil.getDDMMYYFormatDate(paymentRes.getPaymentDt()));
					collectionRequest.setCreditedOn(ProsalUtil.getDDMMYYFormatDate(paymentRes.getPaymentDt()));
					collectionRequest.setApprovalCode(proccedPurchaseReq.getQuoteId()+"_"+proccedPurchaseReq.getLeadId());
					collectionRequest.setCardNumber(paymentRes.getPaymentId());

					collectionRequest.setCardType(paymentRes.getPgType());

					collectionRequest.setTransactionNumber(paymentRes.getPaymentId());

//					if ("700026".equals(proccedPurchaseReq.getDivnCode())
//							&& "CO0000000262".equals(proccedPurchaseReq.getIntMdryCode())) {
//						collectionRequest.setCollectionAmount(
//								getIntermeditiarySpecifcAmount(proccedPurchaseReq.getReceiptAmount()));
//					} else {
						collectionRequest.setCollectionAmount(proccedPurchaseReq.getReceiptAmount());
					//}

					collectionRequest.setCollectionAmount(proccedPurchaseReq.getReceiptAmount());

					collectionRequest.setSubCollectionMode(paymentRes.getPgType());
					ObjectMapper objectMapper = new ObjectMapper();
					isPremiumSuccess = false;

					try {
						String url = props.getBaseurl().concat(props.getCollectpremiumurl());
						String paymentCoreRequest = objectMapper.writeValueAsString(collectionRequest);
						logger.info("collect Premium json data" + paymentCoreRequest.toString());
						resultobj = httpConnection.getResponsefrmApi(url, paymentCoreRequest, false, "COLLECTIMEOUT");
						logger.info("collect Premium " + resultobj.toString());
						String recepitNumber = "";
						if (resultobj.getIsSuccess()) {
							collectPreiumResponse = objectMapper.readValue(resultobj.getCoreResponse(),
									CollectPremiumResponse.class);
							if (collectPreiumResponse.getErrorCode().equals(BancsConstant.ZERO_STRING_0)
									&& collectPreiumResponse.getErrorDescription()
											.equals(BancsConstant.ErrDescription)) {
								recepitNumber = collectPreiumResponse.getReceiptNumber();
								isPremiumSuccess = true;

							} else {
								isPremiumSuccess = false;
							}
						}

					} catch (Exception e) { // TODO Auto-generated catch block
						e.printStackTrace();

					}
				} else {
					logger.info("star Pay  failed");
				}
			} else {

				logger.info("star Pay API core response failed or null");
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			saveData(paymentObject, collectionRequest, resultobj);
		}
		return isPremiumSuccess;

	}

	public void saveData(PaymentLogttbEntity proccedPuchaselogttb, CollectPremiumRequest collectionRequest,
			ResponseObj resultobj) {
		CollectPremiumEntity collectEntity = new CollectPremiumEntity();
		ProccedPurchaseRequest proccedPurchaseJsonReq = null;
		try {
//			collectEntity = collecRepo.getbyQuoteId(proccedPuchaselogttb.getQuoteId());
//			if (collectEntity == null) {
//				collectEntity =  new CollectPremiumEntity();;
//			}
			proccedPurchaseJsonReq = obj.readValue(proccedPuchaselogttb.getClientRequest(),
					ProccedPurchaseRequest.class);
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
					if (StringUtils.isNotBlank(collectPremiumResponse.getReceiptNumber())) {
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
			collectEntity.setProccedPurchaseRequest(proccedPuchaselogttb.getClientRequest());
			collectEntity.setCreatedDate(new java.sql.Date(new java.util.Date().getTime()));
			collectEntity.setUpdateDate(new java.sql.Date(new java.util.Date().getTime()));

			Long savid = collecRepo.save(collectEntity).getId();
			logger.info("save id****" + savid);

		} catch (Exception e) {

			// TODO Auto-generated catch block
			e.printStackTrace();

		} finally {

			uiCallback.dotheUICallBackForPayment(collectEntity.getRecepitNumber(), collectEntity.getTranscationNumber(),
					proccedPurchaseJsonReq.getCallBackUrl(), proccedPurchaseJsonReq.getQuoteId(), "",
					collectEntity.getErrorDesc(), "", "");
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

	public static String getIntermeditiarySpecifcAmount(String reciptAmount) {

		BigDecimal userReciptAmount = new BigDecimal(reciptAmount);
		BigDecimal divisor = new BigDecimal(2);
		BigDecimal singleReciptAmount = userReciptAmount.divide(divisor);
		int value = singleReciptAmount.intValue();

		System.out.println("value is ***** " + singleReciptAmount);
		return String.valueOf(value);
	}
	
	private String getDecryptData(String clientRequest) {
		
		logger.info("CollectPremiumService.getDecryptData(), clientRequest :{}",clientRequest);
		
		try {
			
			ObjectNode objectNode = piiDecryption.getPaymentClientRequestDecrptData(clientRequest);
			return objectNode.toString();
		} catch (Exception ex) {
			logger.error("CollectPremiumService.getDecryptData(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return clientRequest;
		}
	}
}
