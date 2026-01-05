package com.shi.purchase.bancs.IssueQuote;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.entity.PaymentLogttbEntity;
import com.shi.purchase.bancs.ploicypaymentdetails.ProccedPurchaseRequest;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.prosalreqestDto.DetailsOfPrevPolicy;
import com.shi.purchase.bancs.prosalreqestDto.RiskInfo;
import com.shi.purchase.bancs.repo.PaymentLogttbRepo;
import com.shi.purchase.bancs.updatepolicyperiod.updatePolicyPeriodService;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.constant.BancsConstant;

@Component
public class PolicyDateUpdate {

	@Autowired
	PolicyDateUpdate policyDateUpdateUtil;
	@Autowired
	updatePolicyPeriodService updatePolicyService;

	@Autowired
	PaymentLogttbRepo paymetlogttp;

	private static final Logger logger = LoggerFactory.getLogger(IssueQuoteService.class);
	
	@Autowired
	private ProposalUtil proposalUtil;

	public Boolean doPolicyUpdateDate(GenerateProposalEntity generateProposalEntity, String isPolicyDateUpdateReq) {
		Boolean isUpdateDate = false;
		try {

			logger.info("IssueQuoteService ***** from inside update proposl");
			isUpdateDate = updatePolicyService.dopolicyUpdate(generateProposalEntity, isPolicyDateUpdateReq);

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return isUpdateDate;

	}

	public String ispolicyDateUpdateRequired(GenerateProposalEntity generateProposalEntity) {

		try {
			ObjectMapper objectMapper = new ObjectMapper();
			ClientRequestRoot clientobject = objectMapper.readValue(generateProposalEntity.getClientRequest(),
					ClientRequestRoot.class);

			List<PaymentLogttbEntity> Leadids = paymetlogttp.getAllLead(generateProposalEntity.getLeadId());
			
			String policyFromDate = clientobject.getObjPolicyEntryETT().getPolFmDt();
			
			RiskInfo riskInfo = proposalUtil.getRiskObject(clientobject);
			
			if (Leadids != null && !Leadids.isEmpty()) {
				
				PaymentLogttbEntity paymentObject = Leadids.get(0);

				ProccedPurchaseRequest proccedPurchaseJsonReq = objectMapper.readValue(paymentObject.getClientRequest(), ProccedPurchaseRequest.class);
				
				String paymentMadeDate = proccedPurchaseJsonReq.getPaymentReceivedDate().split(" ")[0];		
				
				String portability = StringUtils.isNotBlank(riskInfo.getPortabilityYN()) ? riskInfo.getPortabilityYN() : BancsConstant.EMPTY_STR;
				
				String gstRevisedDateStr =	"22/09/2025";
				
				DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy");
			    
			    LocalDate gstRevisedDate = LocalDate.parse(gstRevisedDateStr, dateFormat);
			    
			    LocalDate paymntDate = LocalDate.parse(paymentMadeDate, dateFormat);
				
			    logger.info("PolicyDateUpdate.ispolicyDateUpdateRequired(), leadId :{} - policyFromDate :{} - paymentMadeDate :{} - portability :{} - gstRevisedDate :{}",clientobject.getLeadId(),policyFromDate,paymntDate,portability,gstRevisedDate);
				
				if(BancsConstant.SUPERSTARPRODUCT.equals(generateProposalEntity.getProductCode()) && BancsConstant.Y.equals(portability)) {					
					
					DetailsOfPrevPolicy detailsOfPrevPolicy = riskInfo.getDetailsOfPrevPolicy().get(0);
					
					String policyExpireDateStr = detailsOfPrevPolicy.getPolicyToDate();
					
					DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
					
					LocalDate policyExpireDate = LocalDate.parse(policyExpireDateStr, dtf);
					
					LocalDate paymentDate = LocalDate.parse(paymentMadeDate, dtf);					
					
					if(policyExpireDate.isBefore(paymentDate)) {
						
						return paymentDate.format(dtf);
					} else if(policyExpireDate.isAfter(paymentDate) || policyExpireDate.equals(paymentDate)) {
						
						return policyExpireDate.plusDays(1).format(dtf);
					}
						
					return BancsConstant.EMPTY_STR;
				} else if(paymntDate.isBefore(gstRevisedDate)) {
					
					 return gstRevisedDateStr;		
				} else if (!policyFromDate.equals(paymentMadeDate)) {

					logger.info("policy from datae and payment date are misss matching so taking the payment date"+ paymentMadeDate);
					return paymentMadeDate;
				} 
				
				return null;
			} else {
				
				Boolean isPolicyDateUpdateReq = policyDateUpdateUtil.isPolicyDateBefore(clientobject.getObjPolicyEntryETT().getPolFmDt());
				
				logger.info("PolicyDateUpdate.ispolicyDateUpdateRequired(), isPolicyDateUpdateReq :{} - leadId :{}",isPolicyDateUpdateReq,clientobject.getLeadId());
				
				if (isPolicyDateUpdateReq) {
					DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
//				LocalDate policyStartDate = LocalDate.parse(policyInceptionDate, dtf);
					LocalDate currentDate = LocalDate.now();
					logger.info("PolicyStartDate : " + currentDate.format(dtf));

					return currentDate.format(dtf);
				}

				return null;
			}		

		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return null;
	}

	public Boolean isPolicyDateBefore(String policyInceptionDate) {
		Boolean flag = false;
		try {

			DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
			LocalDate policyStartDate = LocalDate.parse(policyInceptionDate, dtf);

			LocalDate currentDate = LocalDate.now();

			logger.info("PolicyStartDate : " + policyStartDate);
			logger.info("CurrentDate : " + currentDate);
			if (policyStartDate.isBefore(currentDate)) {
				flag = true;
				logger.info("policyInceptionDate is Before****" + policyInceptionDate);
			}
		} catch (Exception e) {
			flag = false;
			e.printStackTrace();
		}
		logger.info("is date is before****" + flag);
		return flag;

	}
}