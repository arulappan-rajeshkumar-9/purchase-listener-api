/*
 * package com.shi.purchase.bancs.ploicypaymentdetails;
 * 
 * import org.json.JSONObject; import org.slf4j.Logger; import
 * org.slf4j.LoggerFactory; import
 * org.springframework.beans.factory.annotation.Autowired; import
 * org.springframework.stereotype.Component;
 * 
 * import com.fasterxml.jackson.databind.ObjectMapper; import
 * com.shi.purchase.bancs.entity.GenerateProposalEntity; import
 * com.shi.purchase.bancs.entity.PaymentEntity; import
 * com.shi.purchase.bancs.repo.GenerateProposalRepo; import
 * com.shi.purchase.bancs.repo.PaymentReceiptMTBRepo;
 * 
 * @Component
 * 
 * public class PolicyPaymentService {
 * 
 * @Autowired PaymentReceiptMTBRepo paymetserv;
 * 
 * @Autowired GenerateProposalRepo generateProsalRepo; private static final
 * Logger logger = LoggerFactory.getLogger(PolicyPaymentService.class);
 * 
 * public PaymentResponse getPolicyPaymentDetails(String Id,PaymentEntity
 * paymentreq) {
 * 
 * PaymentEntity paymentObject = paymetserv.getFindByQuoteId(Id);
 * logger.info("payment object****" + paymentObject);
 * logger.info("payment prosalNumber****" + paymentObject.getLeadId());
 * logger.info("payment prosalNumber****" + paymentObject.getPolicyNumber());
 * GenerateProposalEntity generateProsalEntity =
 * generateProsalRepo.getProsalObject(paymentObject.getLeadId());
 * PaymentResponse paymentResponse = new PaymentResponse(); JSONObject jsonObj =
 * new JSONObject(generateProsalEntity.getClientRequest()); String callBackUrl =
 * jsonObj.getString("callBackUrl"); try { ObjectMapper om = new ObjectMapper();
 * logger.info("payment paymentResponse****" +
 * paymentObject.getPaymentResponse()); String
 * paymentRequest=paymentObject.getPaymentResponse(); if(paymentRequest==null) {
 * paymentRequest=paymentreq.getPaymentResponse(); } paymentResponse =
 * om.readValue(paymentRequest, PaymentResponse.class);
 * 
 * logger.info("payment paymentResponse* date***" +
 * paymentResponse.getPaymentDt()); String
 * paymentClientResponse=paymentObject.getPaymentClientRequst();
 * if(paymentClientResponse==null) { paymentClientResponse=
 * paymentreq.getPaymentClientRequst(); } PaymentClientResponse paymentclient =
 * om.readValue(paymentClientResponse, PaymentClientResponse.class);
 * paymentResponse.setFirstInstallmentNumber(paymentObject.
 * getPaymentRecepitAmount());
 * paymentResponse.setProsalNumber(generateProsalEntity.getProposalNumber());
 * paymentResponse.setRequestedId(generateProsalEntity.getRequestId());
 * paymentResponse.setProsalIdRestid(generateProsalEntity.getId()); //
 * paymentResponse.setPaymentId(getRandomNumber());
 * paymentResponse.setLeadId(generateProsalEntity.getLeadId());
 * paymentResponse.setCallBackUrl(paymentclient.getCallBackUrl());
 * paymentResponse.setApprovalApicallBack(callBackUrl);
 * paymentResponse.setQuoteId(paymentclient.getQuoteId());
 * paymentResponse.setMemberCode(generateProsalEntity.getProposerCode());
 * paymentResponse.setIsaddonProduct(generateProsalEntity.getIsAddonProduct());
 * paymentResponse.setAddProductProposalNumbers(generateProsalEntity.
 * getBaseProductProposalNumbers());
 * paymentResponse.setAddProductLeadIds(generateProsalEntity.
 * getAddProductLeadIDs());
 * paymentResponse.setFFcode(paymentclient.getFfCode());
 * paymentResponse.setIntermediaryCode("LC0000000343");
 * 
 * paymentResponse.setPaymentMode("PG");
 * paymentResponse.setPaymentDt("22-11-2023");
 * paymentResponse.setPaymentId(getRandomNumber());
 * paymentResponse.setPgType("PAYTM");
 * 
 * 
 * } catch (Exception e) { // TODO Auto-generated catch block
 * e.printStackTrace(); }
 * 
 * return paymentResponse;
 * 
 * }
 * 
 * 
 * public static String getRandomNumber() { Random randNumber = new Random();
 * 
 * int randno = randNumber.nextInt(1000000000); logger.info("Rand number ****" +
 * randno); String stringRando = Integer.toString(randno);
 * 
 * return stringRando; }
 * 
 * 
 * }
 */