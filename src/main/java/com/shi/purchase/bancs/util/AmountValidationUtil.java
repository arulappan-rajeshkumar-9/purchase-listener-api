package com.shi.purchase.bancs.util;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.entity.PaymentEntity;
import com.shi.purchase.bancs.entity.PaymentLogttbEntity;
import com.shi.purchase.bancs.ploicypaymentdetails.StarPayResponse;
import com.shi.purchase.bancs.ploicypaymentdetails.StarPaymentService;
import com.shi.purchase.bancs.policycreation.CreateCallback;
import com.shi.purchase.bancs.repo.BancsPaymentRepo;
import com.shi.purchase.bancs.repo.CollectPremiunRepo;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;
import com.shi.purchase.bancs.repo.PaymentLogttbRepo;
import com.shi.purchase.bancs.retry.BancsRetryUtil;
import com.shi.purchase.constant.BancsConstant;

@Component
public class AmountValidationUtil {
	private static final Logger logger = LoggerFactory.getLogger(AmountValidationUtil.class);
	@Autowired
	ProposalUtil proposalutil;
	@Autowired
	ObjectMapper obj;
	@Autowired
	StarPaymentService starpayService;
	@Autowired
	BancsPaymentRepo paymentRepo;
	@Autowired
	GenerateProposalRepo generateProsalrepo;
	@Autowired
	ProccedPurchaseUtil proccedPuchaseUtil;
	@Autowired
	CreateCallback callback;
	@Autowired
	CollectPremiunRepo collectPreimumRepo;
	@Autowired
	BancsRetryUtil bancsRetry;
	@Value("${spring.profiles.active:}")
	private String activeProfiles;
	@Autowired
	PaymentLogttbRepo paymetlogttp;
 
	
	private String webUiUserId;
	@Value("${shi.purchase.webui.pwd}")
	private String webUiPassword;
	@Autowired
	CreateCallback createCallback;

	public Boolean getamountValidation(GenerateProposalEntity generateProposalentity) {
		Boolean ValidationFlag = false;
		String policyAmount = "";
		String paidAmountreq = "";
		try {
			policyAmount = generateProposalentity.getFirstInstallmentAmout();
			paidAmountreq = generateProposalentity.getRecepitAmount();
			logger.info("diffence 1 in paidAmountreq***" + paidAmountreq);
			logger.info("diffence 1 in policyAmount***" + policyAmount);
			BigDecimal policyAmountbigdecimal = new BigDecimal(policyAmount);
			BigDecimal paidAmount = new BigDecimal(paidAmountreq);
			int exactDifferenceAmount = 0;
			ValidationFlag = false;
			if (generateProposalentity != null && BancsConstant.Y.equals(generateProposalentity.getIsAddonProduct())) {
				return true;
			}
			if (generateProposalentity != null
					&& BancsConstant.HSHPSTD1.equals(generateProposalentity.getProductCode())) {
				return true;
			}
			int results = paidAmount.compareTo(policyAmountbigdecimal);
			if (results == 0) {
				ValidationFlag = true;
			}
			if (results == 1) {
				// creatplolicy
				BigDecimal result = paidAmount.subtract(policyAmountbigdecimal);
				logger.info("diffence 1 in bigdecimal***" + result);
				exactDifferenceAmount = result.intValue();
				logger.info("paid diffence 1 extact***" + exactDifferenceAmount);
				ValidationFlag = true;
			} else if (results == -1) {

				BigDecimal result = policyAmountbigdecimal.subtract(paidAmount);
				logger.info("diffence -1 in bigdecimal***" + result);
				exactDifferenceAmount = result.intValue();
				logger.info("paid diffence -1 extact***" + exactDifferenceAmount);

				String diffAmountCnf = proposalutil.getCommonMessage("ALLOWEDDIFFAMOUT", BancsConstant.COMMON);
				logger.info("config Amount is ****" + diffAmountCnf);
				int diffAmount = 6;
				if (StringUtils.isNotBlank(paidAmountreq)) {
					diffAmount = Integer.parseInt(diffAmountCnf);
				}
				if (exactDifferenceAmount <= diffAmount) {
					ValidationFlag = true;
				}
			}
		
			if (!ValidationFlag) {
//				List<CollectPremiumEntity> collectEntityList = collectPreimumRepo
//						.getbyAllLeadid(generateProposalentity.getLeadId());
//				CollectPremiumEntity collectEntity = null;
//				if (collectEntityList != null && collectEntityList.size() >= 1) {
//					collectEntity = collectEntityList.get(0);
//				}
//				
//				
//
//				if (collectEntity != null) {
//					ProccedPurchaseRequest proccedPurchaseJsonReq = obj
//							.readValue(collectEntity.getProccedPurchaseRequest(), ProccedPurchaseRequest.class);
//					FutureTask<String> callBackFuture = new FutureTask<>(new UICallBackThreadPaymet(
//							collectEntity.getRecepitNumber(), "", proccedPurchaseJsonReq.getCallBackUrl(),
//							collectEntity.getQuoteId(), "", "In-sufficient", callback,String.valueOf(exactDifferenceAmount)));
//					UICallBackThreadPaymet.setCallBack(callBackFuture);
//				}
				generateProposalentity.setPolicyErroDesc("Amount is In-suffienct...!");
				generateProsalrepo.save(generateProposalentity);
			createCallback.pedLoadingProposal(generateProposalentity, String.valueOf(exactDifferenceAmount));
			}
		} catch (Exception e) {

			e.printStackTrace();
		}
		logger.info("validation flag***" + ValidationFlag);
		return ValidationFlag;
	}

	public Boolean doamountValidation(GenerateProposalEntity generateProposalentity,
			PaymentLogttbEntity proccedPuchaseRequest) {

		List<PaymentLogttbEntity> Leadids = paymetlogttp.getAllLead(proccedPuchaseRequest.getLeadId());
		if (Leadids != null) {
			logger.info("do amout validation check******" + Leadids.size());
			if (Leadids != null && Leadids.size() >= 1) {

				Leadids = Leadids.stream().filter(distinctByKey(s -> s.getQuoteId())).collect(Collectors.toList());
				logger.info("do amout validation distinct lead id size******" + Leadids.size());
				if (Leadids.size() >= 1) {
					int tottalAmount = Leadids.stream()
							.map(s -> (int) Math.round(Double.parseDouble(s.getRecipitAmount())))
							.mapToInt(Integer::intValue).sum();
					proccedPuchaseRequest.setRecipitAmount(Integer.toString(tottalAmount));
				}
			}
		}
		Boolean ValidationFlag = false;

		String policyAmount = "";
		String paidAmountreq = "";
		try {
			policyAmount = generateProposalentity.getFirstInstallmentAmout();
			paidAmountreq = proccedPuchaseRequest.getRecipitAmount();
			logger.info("diffence 1 in paidAmountreq***" + paidAmountreq);
			logger.info("diffence 1 in policyAmount***" + policyAmount);
			BigDecimal policyAmountbigdecimal = new BigDecimal(policyAmount);
			BigDecimal paidAmount = new BigDecimal(paidAmountreq);
			ValidationFlag = false;
			int exactDifferenceAmount = 0;
			int results = paidAmount.compareTo(policyAmountbigdecimal);
			if (generateProposalentity != null
					&& BancsConstant.YES.equals(generateProposalentity.getIsAddonProduct())) {

				return true;
			}
			if (generateProposalentity != null
					&& BancsConstant.HSHPSTD1.equals(generateProposalentity.getProductCode())) {
				return true;
			}

			if (results == 0) {
				ValidationFlag = true;
			}
			if (results == 1) {
				// creatplolicy
				BigDecimal result = paidAmount.subtract(policyAmountbigdecimal);
				logger.info("diffence 1 in bigdecimal***" + result);
				exactDifferenceAmount = result.intValue();
				logger.info("paid diffence 1 extact***" + exactDifferenceAmount);
				ValidationFlag = true;
			} else if (results == -1) {

				BigDecimal result = policyAmountbigdecimal.subtract(paidAmount);
				logger.info("diffence -1 in bigdecimal***" + result);
				exactDifferenceAmount = result.intValue();
				logger.info("paid diffence -1 extact***" + exactDifferenceAmount);

				String diffAmountCnf = proposalutil.getCommonMessage("ALLOWEDDIFFAMOUT", BancsConstant.COMMON);
				logger.info("config Amount is ****" + diffAmountCnf);
				int diffAmount = 6;
				if (StringUtils.isNotBlank(paidAmountreq)) {
					diffAmount = Integer.parseInt(diffAmountCnf);
				}
				if (exactDifferenceAmount <= diffAmount) {
					ValidationFlag = true;
				}
			}
	
			if (!ValidationFlag) {

//				ProccedPurchaseRequest proccedPurchaseJsonReq = obj.readValue(proccedPuchaseRequest.getClientRequest(),
//						ProccedPurchaseRequest.class);
//				FutureTask<String> callBackFuture = new FutureTask<>(
//						new UICallBackThreadPaymet("", "", proccedPurchaseJsonReq.getCallBackUrl(),
//								proccedPurchaseJsonReq.getQuoteId(), "", "In-sufficient", callback,String.valueOf(exactDifferenceAmount)));
//				UICallBackThreadPaymet.setCallBack(callBackFuture);

				generateProposalentity.setPolicyErroDesc("Amount is In-suffienct...!");
				generateProsalrepo.save(generateProposalentity);
				createCallback.pedLoadingProposal(generateProposalentity, String.valueOf(exactDifferenceAmount));
			}

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		logger.info("validation flag***" + ValidationFlag);
		return ValidationFlag;
	}

	public PaymentEntity doTheQuoteIdValidation(PaymentLogttbEntity proccedPuchaseRequest) {
		logger.info("Quote Id validation is Starting");
		String errorDesc = BancsConstant.FAIL;
		PaymentEntity paymentEntity = new PaymentEntity();
		try {

			String quoteId = proccedPuchaseRequest.getQuoteId();
			logger.info("[AmountValidationUtil] Recived Quote id is****" + quoteId);
			logger.info("[AmountValidationUtil] lead id****" + proccedPuchaseRequest.getLeadId());
			PaymentEntity quoteIdDetails = paymentRepo.getQuoteId(quoteId);
			paymentEntity.setLeadId(proccedPuchaseRequest.getLeadId());
			paymentEntity.setQuoteId(quoteId);
			paymentEntity.setClientRequest(proccedPuchaseRequest.getClientRequest());
			paymentEntity.setRequestId(String.valueOf(proccedPuchaseRequest.getId()));
			paymentEntity.setIsValidationSuccess(false);
			logger.info("Fetch Quote Id from ****" + quoteIdDetails);
//			if (activeProfiles != null && activeProfiles.contains("dev")) {
//				 if(quoteIdDetails!=null) {
//					 paymentRepo.deleteById(quoteIdDetails.getId());
//				 }
//				
//				quoteIdDetails=null;
//				//paymentEntity.setQuoteId("");
//			}
//			
			if (quoteIdDetails == null) {
				ResponseObj paymentResponseobj = starpayService.getServiceCall(quoteId);

				if (paymentResponseobj != null && paymentResponseobj.getCoreResponse() != null) {
					StarPayResponse paymentRes = obj.readValue(paymentResponseobj.getCoreResponse(),
							StarPayResponse.class);
					paymentEntity.setStarPayApiRequest(paymentResponseobj.getRequest());
					if ("SUCCESS".equalsIgnoreCase(paymentRes.getStatusDesc())
							|| "CHARGED".equalsIgnoreCase(paymentRes.getStatusDesc())
							|| "PAID".equalsIgnoreCase(paymentRes.getStatusDesc())) {
						errorDesc = BancsConstant.SUCCESS;
						paymentEntity.setStarPayApiResponse(paymentResponseobj.getCoreResponse());
						paymentEntity.setIsValidationSuccess(true);
					} else {
						errorDesc = paymentResponseobj.getCoreResponse();
						paymentEntity.setIsValidationSuccess(false);
						paymentEntity.setErrorDesc(errorDesc);
					}
				} else {
					errorDesc = "Star pay response Object is null";
					paymentEntity.setIsValidationSuccess(false);
					paymentEntity.setErrorDesc(errorDesc);
				}
			} else {
				errorDesc = "Requested Quote Id is not null" + quoteIdDetails.getQuoteId();
				paymentEntity.setIsValidationSuccess(false);
				paymentEntity.setErrorDesc(errorDesc);
				logger.info("Quote is not Null" + errorDesc);
			}
		} catch (Exception e) {

			errorDesc = e.getMessage();
			bancsRetry.insertCollectPreiumRetry(proccedPuchaseRequest.getLeadId(),
					String.valueOf(proccedPuchaseRequest.getId()), errorDesc);
			paymentEntity.setStarPayApiResponse(e.getMessage());
			paymentEntity.setIsValidationSuccess(false);
			paymentEntity.setErrorDesc(e.getMessage());
			e.printStackTrace();
		} finally {

			// paymentRepo.save(paymentEntity);
		}

		return paymentEntity;
	}

	public Boolean isProposalGenSuccessfully(GenerateProposalEntity generateProposalEntity) {

		Boolean flag = false;
		if (generateProposalEntity == null) {
			flag = false;
		} else {
			if (StringUtils.isNotBlank(generateProposalEntity.getProposalNumber())) {
				flag = true;
			}

		}

		return flag;
	}

	public static <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
		Set<Object> seen = ConcurrentHashMap.newKeySet();
		return t -> seen.add(keyExtractor.apply(t));
	}

}
