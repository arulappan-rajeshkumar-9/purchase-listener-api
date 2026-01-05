/*
 * package com.shi.purchase.bancs.CollectMultipleAmount;
 * 
 * import java.security.SecureRandom; import java.text.DateFormat; import
 * java.text.SimpleDateFormat; import java.util.Calendar; import java.util.Date;
 * import java.util.concurrent.FutureTask;
 * 
 * import org.apache.commons.lang.StringUtils; import org.slf4j.Logger; import
 * org.slf4j.LoggerFactory; import
 * org.springframework.beans.factory.annotation.Autowired; import
 * org.springframework.stereotype.Component;
 * 
 * import com.fasterxml.jackson.core.JsonProcessingException; import
 * com.fasterxml.jackson.databind.ObjectMapper; import
 * com.shi.purchase.bancs.CollectPremium.CollectPremiumResponse; import
 * com.shi.purchase.bancs.CollectPremium.CollectPremiumService; import
 * com.shi.purchase.bancs.entity.CollectPremiumEntity; import
 * com.shi.purchase.bancs.ploicypaymentdetails.PaymentResponse; import
 * com.shi.purchase.bancs.policycreation.CreateCallback; import
 * com.shi.purchase.bancs.policycreation.UICallBackThreadPaymet; import
 * com.shi.purchase.bancs.repo.CollectPremiunRepo; import
 * com.shi.purchase.bancs.util.HttpConnection; import
 * com.shi.purchase.bancs.util.ProsalUtil; import
 * com.shi.purchase.bancs.util.ResponseObj; import
 * com.shi.purchase.constant.BancsConstant; import
 * com.shi.purchase.constant.BancsMiddleWareConstant;
 * 
 * @Component public class CollectMultipleRecepitServiceTmp {
 * 
 * @Autowired CollectPremiunRepo collecRepo;
 * 
 * @Autowired HttpConnection httpConnection;
 * 
 * @Autowired BancsMiddleWareConstant props;
 * 
 * @Autowired ProsalUtil ProsalUtil;
 * 
 * @Autowired CreateCallback callback; private static final Logger logger =
 * LoggerFactory.getLogger(CollectPremiumService.class);
 * 
 * public Boolean getCollectPremiumData(PaymentResponse paymentObject) {
 * 
 * CollectMultipaymetRequest collectionRequest = new
 * CollectMultipaymetRequest();
 * collectionRequest.setServiceTransactionId(getAlphaNumericRandomNumber(
 * paymentObject.getProsalNumber()));
 * collectionRequest.setBusinessChannel("VO");
 * collectionRequest.setUserCode("CUSTPORTAL");
 * collectionRequest.setRoleCode("UWRITER");
 * collectionRequest.setProposalNumber(paymentObject.
 * getAddProductProposalNumbers());
 * collectionRequest.setCollectionMode(paymentObject.getPaymentMode()); Date
 * date = Calendar.getInstance().getTime(); DateFormat dateFormat = new
 * SimpleDateFormat("yyyy-MM-dd"); String strDate = dateFormat.format(date);
 * paymentObject.setPaymentDt(strDate);
 * collectionRequest.setPaymentDate(ProsalUtil.getDDMMYYFormatDate(paymentObject
 * .getPaymentDt()));
 * collectionRequest.setCreditedOn(ProsalUtil.getDDMMYYFormatDate(paymentObject.
 * getPaymentDt()));
 * collectionRequest.setApprovalCode(getAlphaNumericRandomNumber(paymentObject.
 * getProsalNumber()));
 * collectionRequest.setCardNumber(paymentObject.getPaymentId());
 * collectionRequest.setCardType(paymentObject.getPgType());
 * collectionRequest.setTransactionNumber(paymentObject.getPaymentId());
 * collectionRequest.setCollectionAmount(paymentObject.getFirstInstallmentNumber
 * ()); collectionRequest.setSubCollectionMode(paymentObject.getPgType());
 * collectionRequest.setNarration("Combi online collection");
 * collectionRequest.setScrollDate(ProsalUtil.getDDMMYYFormatDate(paymentObject.
 * getPaymentDt()));
 * collectionRequest.setPartyCode(paymentObject.getMemberCode());
 * collectionRequest.setFulfillerCode(paymentObject.getFFcode());
 * collectionRequest.setIntermediaryCode(paymentObject.getIntermediaryCode());
 * collectionRequest.setReceiptType("Multiple");
 * collectionRequest.setMerchantId("");
 * collectionRequest.setScrollCategory("DR");
 * collectionRequest.setCardExpiryDate("");
 * collectionRequest.setCardholderName("");
 * collectionRequest.setDebitOrCreditCard("");
 * collectionRequest.setPolicyOffice("111129"); ObjectMapper objectMapper = new
 * ObjectMapper(); Boolean isPremiumSuccess = false;
 * 
 * try {
 * 
 * String url = props.getBaseurl().concat(props.getMulticollectapi()); String
 * paymentCoreRequest = objectMapper.writeValueAsString(collectionRequest);
 * 
 * logger.info("collect Premium json data" + paymentCoreRequest.toString());
 * 
 * ResponseObj resultobj = httpConnection.getResponsefrmApi(url,
 * paymentCoreRequest, false); logger.info("collect Premium " +
 * resultobj.toString()); String recepitNumber = ""; if
 * (resultobj.getIsSuccess()) {
 * 
 * CollectPremiumResponse reqMap =
 * objectMapper.readValue(resultobj.getResponse(),
 * CollectPremiumResponse.class); if
 * (reqMap.getErrorCode().equals(BancsConstant.ZERO_STRING_0) &&
 * reqMap.getErrorDescription().equals(BancsConstant.ErrDescription)) {
 * recepitNumber = reqMap.getReceiptNumber(); isPremiumSuccess = true; //
 * callback.setApprovalDataPayment(paymentObject, jsonData, //
 * resultobj.getResponse(), recepitNumber); } else {
 * 
 * isPremiumSuccess = false; }
 * 
 * } else { isPremiumSuccess = false; }
 * 
 * saveData(paymentObject, paymentCoreRequest, resultobj, recepitNumber,
 * collectionRequest); String errorDesc = ""; if (!isPremiumSuccess) { errorDesc
 * = resultobj.getResponse(); } FutureTask<String> callBackFuture = new
 * FutureTask<>(new UICallBackThreadPaymet(recepitNumber,
 * collectionRequest.getTransactionNumber(), paymentObject.getCallBackUrl(),
 * paymentObject.getQuoteId(), errorDesc, recepitNumber, callback));
 * UICallBackThreadPaymet.setCallBack(callBackFuture);
 * 
 * } catch (JsonProcessingException e) { // TODO Auto-generated catch block
 * e.printStackTrace(); } return isPremiumSuccess; }
 * 
 * public void saveData(PaymentResponse paymentObject, String
 * paymentCoreRequest, ResponseObj resultobj, String recepitNumber,
 * CollectMultipaymetRequest collectionRequest) { try { CollectPremiumEntity
 * collectEntity = new CollectPremiumEntity();
 * collectEntity.setRequestId(paymentObject.getRequestedId());
 * collectEntity.setLeadId(paymentObject.getLeadId());
 * collectEntity.setPolicyNumber(paymentObject.getProsalNumber());
 * collectEntity.setApprovalNumber(collectionRequest.getApprovalCode());
 * collectEntity.setTranscationNumber(collectionRequest.getTransactionNumber());
 * collectEntity.setRequest(paymentCoreRequest);
 * collectEntity.setRecepitNumber(recepitNumber); ObjectMapper objectMapper =
 * new ObjectMapper(); if(resultobj.getResponse()!=null) {
 * CollectPremiumResponse collpremiumRes =
 * objectMapper.readValue(resultobj.getResponse(),
 * CollectPremiumResponse.class);
 * collectEntity.setErrorCode(collpremiumRes.getErrorCode());
 * collectEntity.setErrorDesc(collpremiumRes.getErrorDescription()); }
 * 
 * collectEntity.setIsMultiCollect(paymentObject.getIsaddonProduct());
 * collectEntity.setResponse(resultobj.getResponse()); String isSucccess =
 * BancsConstant.FAIL; if (resultobj.getIsSuccess() &&
 * StringUtils.isNotBlank(recepitNumber)) { isSucccess = BancsConstant.SUCCESS;
 * } collectEntity.setStatus(isSucccess); collectEntity.setCreatedDate(new
 * java.sql.Date(new java.util.Date().getTime()));
 * collectEntity.setUpdateDate(new java.sql.Date(new
 * java.util.Date().getTime()));
 * 
 * collecRepo.save(collectEntity); } catch (Exception e) { // TODO
 * Auto-generated catch block e.printStackTrace(); } }
 * 
 * public String getAlphaNumericRandomNumber(String propsoalNumber) {
 * 
 * String ALPHANUMERIC =
 * "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
 * SecureRandom random = new SecureRandom();
 * 
 * StringBuilder sb = new StringBuilder(5); for (int i = 0; i < 5; i++) {
 * sb.append(ALPHANUMERIC.charAt(random.nextInt(ALPHANUMERIC.length()))); }
 * String lastFourChars = ""; if (propsoalNumber.length() > 4) { lastFourChars =
 * propsoalNumber.substring(propsoalNumber.length() - 4); } else { lastFourChars
 * = propsoalNumber; } sb.append(lastFourChars); return sb.toString(); }
 * 
 * 
 * 
 * 
 * 
 * }
 */