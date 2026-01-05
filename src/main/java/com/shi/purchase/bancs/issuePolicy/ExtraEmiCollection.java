//package com.shi.purchase.bancs.issuePolicy;
//
//import java.math.BigDecimal;
//import java.util.List;
//
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.shi.purchase.bancs.entity.BancsEmiExtraPaymentEntity;
//import com.shi.purchase.bancs.entity.GenerateProposalEntity;
//import com.shi.purchase.bancs.entity.PaymentEntity;
//import com.shi.purchase.bancs.entity.PaymentLogttbEntity;
//import com.shi.purchase.bancs.entity.StarEmiBancsEntity;
//import com.shi.purchase.bancs.generateProsal.Response;
//import com.shi.purchase.bancs.ploicypaymentdetails.ProccedPurchaseRequest;
//import com.shi.purchase.bancs.ploicypaymentdetails.StarPayResponse;
//import com.shi.purchase.bancs.repo.BancsEmiExtraPaymentRepo;
//import com.shi.purchase.bancs.repo.BancsPaymentRepo;
//import com.shi.purchase.bancs.repo.PaymentLogttbRepo;
//import com.shi.purchase.bancs.repo.StarInstallmentBancsRepo;
//import com.shi.purchase.bancs.util.ProposalUtil;
//import com.shi.purchase.constant.BancsConstant;
//import com.shi.purchase.controller.AppConstants;
//import com.shi.purchase.staremi.InstallmentRequest;
//
//@Component
//public class ExtraEmiCollection {
//
//	@Autowired
//	PaymentLogttbRepo paymetlogttp;
//	@Autowired
//	BancsEmiExtraPaymentRepo bancsEmiRepo;
//	@Autowired
//	StarInstallmentBancsRepo bancsEmiRepoquee;
//
//	@Autowired
//	BancsPaymentRepo paymetserv;
//
//	@Autowired
//	ProposalUtil proposalutil;
//
//	private static final Logger logger = LoggerFactory.getLogger(ExtraEmiCollection.class);
//
//	public void doTheExtraEmiColletion(String leadId, GenerateProposalEntity generateProposalEntity,
//			String policyNumber) {
//		logger.info("Extra emi class beging called");
//		BancsEmiExtraPaymentEntity extraPaymentEntity = new BancsEmiExtraPaymentEntity();
//		try {
//			List<PaymentLogttbEntity> Leadids = paymetlogttp.getAllLead(leadId);
//			PaymentLogttbEntity paymentObject = null;
//			if (Leadids != null && Leadids.size() >= 1) {
//				paymentObject = Leadids.get(0);
//			}
//			if (paymentObject != null) {
//				PaymentEntity starpayData = paymetserv.getQuoteId(paymentObject.getQuoteId());
//				extraPaymentEntity.setLeadId(leadId);
//				extraPaymentEntity.setReciptAmount(paymentObject.getRecipitAmount());
//				BigDecimal customerPaidAmount = new BigDecimal(paymentObject.getRecipitAmount());
//				logger.info("customer paind amount****" + customerPaidAmount);
//				ObjectMapper obj = new ObjectMapper();
//				Response generateProsalCoreResponse = obj.readValue(generateProposalEntity.getCoreResponse(),
//						Response.class);
//				String customerpolicyPremiumAmount = generateProsalCoreResponse.getFirstInstallmentPremium();
//				BigDecimal policyPremiumPaidAmount = new BigDecimal(customerpolicyPremiumAmount);
//				extraPaymentEntity.setPremiumAmount(customerpolicyPremiumAmount);
//				logger.info("policy amount****" + customerPaidAmount);
//				BigDecimal balanceAmount = customerPaidAmount.subtract(policyPremiumPaidAmount);
//				logger.info("balance Amount***" + balanceAmount);
//				extraPaymentEntity.setDifferenceAmout(String.valueOf(balanceAmount.intValue()));
//				extraPaymentEntity.setNextEmiAmount(generateProsalCoreResponse.getSubsequentInstallmentPremium());
//
//				BigDecimal customerEmiAmount = new BigDecimal(
//						generateProsalCoreResponse.getSubsequentInstallmentPremium());
//
//				int compareResult = balanceAmount.compareTo(customerEmiAmount);
//
//				// allowing the extra amount
//				if (compareResult == -1) {
//					logger.info("balance Amount is less than EMI amount***");
//
//					BigDecimal customdiffernenceAmount = customerEmiAmount.subtract(balanceAmount);
//					logger.info("Customer EMI Amount***" + customerEmiAmount);
//					logger.info(" balanceAmount*** balanceAmount" + balanceAmount);
//					logger.info(" customdiffernenceAmount***" + customdiffernenceAmount.intValue());
//					if (customdiffernenceAmount.intValue() <= 6) {
//						compareResult = 1;
//					}
//				}
//
//				if (compareResult == 1 || compareResult == 0) {
//					logger.info("balance Amount is greater than***");
//					StarPayResponse starPayResponse = obj.readValue(starpayData.getStarPayApiResponse(),
//							StarPayResponse.class);
//					InstallmentRequest installmentData = new InstallmentRequest();
//					installmentData.setPolicyNo(policyNumber);
//					installmentData.setOrderId(paymentObject.getQuoteId());
//					installmentData.setOrderId(starPayResponse.getOrderId());
//					installmentData.setPolicySysId(generateProposalEntity.getProposalNumber());
//					installmentData.setInstallmentNo(2);
//					installmentData.setAmount(customerEmiAmount.intValue());
//					installmentData.setTransId(
//							starPayResponse.getPaymentId() + "_" + generateProposalEntity.getProposalNumber());
//					// installmentData.setTransId(paymentObject.getQuoteId()+"_"+generateProposalEntity.getProposalNumber());
//					installmentData.setCardType(starPayResponse.getPgType());
//					installmentData.setPaymentDate(proposalutil.getDDMMYYFormatDate(starPayResponse.getPaymentDt()));
//					installmentData.setOldOderId(starPayResponse.getOrderId());
//					installmentData.setProductCode(generateProposalEntity.getProductCode());
//					installmentData.setProductName(generateProposalEntity.getProductDesc());
//					ProccedPurchaseRequest proccedPurchaseJsonReq = obj.readValue(paymentObject.getClientRequest(),
//							ProccedPurchaseRequest.class);
//					installmentData
//							.setCustomerDOB(proposalutil.getDDMMYYFormatDate(proccedPurchaseJsonReq.getDateOfBirth()));
//					installmentData.setCustomerMobile(proccedPurchaseJsonReq.getMobileNo());
//					installmentData.setCustomerMail(proccedPurchaseJsonReq.getEmail());
//					installmentData.setSourceSystem("BANCS");
//
//					String emiRequest = obj.writeValueAsString(installmentData);
//					extraPaymentEntity.setReqest(emiRequest);
//					installmentsCollection(installmentData);
//					extraPaymentEntity.setErrorDesc(BancsConstant.SUCCESS);
//
//				} else {
//					extraPaymentEntity.setErrorDesc(
//							"FAIL --Amount in suffient==>" + customerEmiAmount.subtract(balanceAmount).intValue());
//				}
//
//			}
//		} catch (Exception e) {
//			e.printStackTrace();
//		} finally {
//			extraPaymentEntity.setCreatedDate(new java.sql.Date(new java.util.Date().getTime()));
//			extraPaymentEntity.setUpdateDate(new java.sql.Date(new java.util.Date().getTime()));
//
//			bancsEmiRepo.save(extraPaymentEntity);
//		}
//
//	}
//
//	public Long installmentsCollection(InstallmentRequest installRequest) {
//		logger.info("installmentsCollection Request:{}", installRequest);
//		String source = installRequest.getSourceSystem();
//		java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());
//		Long id = null;
//		try {
//			ObjectMapper obj = new ObjectMapper();
//			String reqest = obj.writeValueAsString(installRequest);
//			StarEmiBancsEntity emi = obj.readValue(reqest, StarEmiBancsEntity.class);
//			emi.setRequestPayload(reqest);
//			emi.setRequestDate(sqlDate);
//			emi.setStatus(AppConstants.STATUS_PENDING);
//			emi.setRetry(AppConstants.RETRY_Y);
//			id = bancsEmiRepoquee.save(emi).getId();
////			if (StringUtils.isBlank(source)) {
////				bancsReceipt.autoDebitInfoPassToCRM(id, source);
////			}
//
//		} catch (Exception e) {
//			logger.error("installmentsCollection Error:{}", e.getMessage());
//			e.printStackTrace();
//		}
//
//		return id;
//
//	}
//
//	public static void main(String[] args) {
//
//		BigDecimal customerPaidAmount = new BigDecimal("1180.00");
//		logger.info("customer paind amount****" + customerPaidAmount);
//
//		String customerpolicyPremiumAmount = "598.00";
//
//		BigDecimal policyPremiumPaidAmount = new BigDecimal(customerpolicyPremiumAmount);
//		logger.info("policy amount****" + customerPaidAmount);
//		BigDecimal balanceAmount = customerPaidAmount.subtract(policyPremiumPaidAmount);
//
//		logger.info("balance Amount***" + balanceAmount);
//
//		BigDecimal customerEmiAmount = new BigDecimal("591.00");
//
//		int compareResult = balanceAmount.compareTo(customerEmiAmount);
//
//		if (compareResult == -1) {
//			logger.info("balance Amount is less than EMI amount***");
//
//			BigDecimal customdiffernenceAmount = customerEmiAmount.subtract(balanceAmount);
//			logger.info("Customer EMI Amount***" + customerEmiAmount);
//			logger.info(" balanceAmount*** balanceAmount" + balanceAmount);
//			logger.info(" customdiffernenceAmount***" + customdiffernenceAmount.intValue());
//			if (customdiffernenceAmount.intValue() <= 6) {
//				compareResult = 1;
//			}
//
//		}
//
//		if (compareResult == 1 || compareResult == 0) {
//			logger.info("balance Amount is greater than***");
//
//		}
//
//		logger.info("cutomer Emi Amount***" + customerEmiAmount);
//
//	}
//
//}
