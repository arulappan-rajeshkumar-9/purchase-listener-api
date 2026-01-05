package com.shi.purchase.bancs.updatepolicyperiod;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.entity.IssueQuutoEntity;
import com.shi.purchase.bancs.entity.NSTPEntityData;
import com.shi.purchase.bancs.entity.UpdatePolicyEntity;
import com.shi.purchase.bancs.policycreation.UIApprovalCallBackThread;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.prosalreqestDto.DetailsOfPrevPolicy;
import com.shi.purchase.bancs.prosalreqestDto.ProductCodeUtil;
import com.shi.purchase.bancs.prosalreqestDto.RiskInfo;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;
import com.shi.purchase.bancs.repo.IssueQoteRepo;
import com.shi.purchase.bancs.repo.NSTPRepo;
import com.shi.purchase.bancs.repo.UpdatePolicyRepo;
import com.shi.purchase.bancs.retry.BancsRetryUtil;
import com.shi.purchase.bancs.util.HttpConnection;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.bancs.util.ResponseObj;
import com.shi.purchase.constant.BancsConstant;
import com.shi.purchase.constant.BancsMiddleWareConstant;

@Component
public class updatePolicyPeriodService {

	@Autowired
	HttpConnection httpConnection;
	@Autowired
	ProposalUtil proposalUtil;
	@Autowired
	BancsMiddleWareConstant props;
	@Autowired
	UpdatePolicyRepo updateRepo;
	@Autowired
	NSTPRepo nstpRepo;

	@Autowired
	IssueQoteRepo issueQutorepo;
	@Autowired
	GenerateProposalRepo generateProsalRepo;
	@Autowired
	UIApprovalCallBackThread createCallback;

	@Autowired
	BancsRetryUtil retryutil;
	
	private ObjectMapper mapper = new ObjectMapper();

	private static final Logger logger = LoggerFactory.getLogger(updatePolicyPeriodService.class);
	
	@Autowired
	private ProductCodeUtil productUtil;

	public Boolean dopolicyUpdate(GenerateProposalEntity generateProposalEntity, String isPolicyDateUpdateReq) {
		UpdatePolicyEntity updateDB = new UpdatePolicyEntity();
		Boolean isIssueCodeSuccess = false;
		ResponseObj resultobj = null;
		String jsonData = "";
		policyperiodResponse reqMap = null;
		try {
			ObjectMapper objectMapper = new ObjectMapper();
			policyperiodRequest request = new policyperiodRequest();
			request.setServiceTransactionId(proposalUtil.getAlphaNumericRandomNumber());
			request.setBusinessChannel(props.getBussinesscode());
			request.setUserCode(props.getUsercode());
			request.setRoleCode(props.getRolecode());
			request.setProposalNumber(generateProposalEntity.getProposalNumber());
			DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
			LocalDate currentDate = LocalDate.now();
			logger.info("PolicyStartDate : " + currentDate.format(dtf));			
			
			ClientRequestRoot clientobject = mapper.readValue(generateProposalEntity.getClientRequest(), ClientRequestRoot.class);
			
//			List<String> productList = Arrays.asList("TDTRIND1", "AACCFLT1", "AACCIND2");
			
			String productCode = productUtil.getProductDetails(clientobject.getProductCode()).getProductId();
			
			RiskInfo riskInfo = proposalUtil.getRiskObject(clientobject);
			
			String portability = StringUtils.isNotBlank(riskInfo.getPortabilityYN()) ? riskInfo.getPortabilityYN() : BancsConstant.EMPTY_STR;
			
			logger.info("updatePolicyPeriodService.dopolicyUpdate(), productCode :{} - portability :{}",productCode,portability);
			
	/*		if(Objects.nonNull(clientobject) && Objects.nonNull(clientobject.getObjPolicyEntryETT()) && "true".equals(clientobject.getObjPolicyEntryETT().getIsAssistedBy())
					&& (!BancsConstant.Y.equals(portability) || BancsConstant.Y.equals(portability)) && !productList.contains(productCode) && BancsConstant.ZERO_STRING_0.equals(clientobject.getObjPolicyEntryETT().getGst())) {
				
				request.setPolicyInceptionDate("22/09/2025");
			} else */ if (BancsConstant.TDTRIND1.equals(generateProposalEntity.getProductCode()) || "DTP-PRD-003".equals(generateProposalEntity.getProductCode())) {
												
				logger.info("updatePolicyPeriodService.dopolicyUpdate(), productCode :{} - policyInceptionDate :{}",generateProposalEntity.getProductCode(),clientobject.getObjPolicyEntryETT().getPolFmDt());
				request.setPolicyInceptionDate(clientobject.getObjPolicyEntryETT().getPolFmDt());
			} else if("HCMPIND5".equals(productCode) && BancsConstant.Y.equals(portability)) {
				
				List<String> policyToDateList = clientobject.getObjPolicyEntryETT()
					    .getRiskInfo()
					    .stream()
					    .map(RiskInfo::getDetailsOfPrevPolicy)
					    .filter(list -> list != null && !list.isEmpty())
					    .map(list -> list.get(0))
					    .filter(Objects::nonNull)
					    .map(DetailsOfPrevPolicy::getPolicyToDate)
					    .filter(StringUtils::isNotBlank)
					    .collect(Collectors.toList());
				
				logger.info("updatePolicyPeriodService.dopolicyUpdate(), policyToDateList :{}",policyToDateList);

				LocalDate latestDate = policyToDateList.stream()
				    .map(date -> LocalDate.parse(date, dtf))
				    .max(LocalDate::compareTo)
				    .orElse(null);
				
				LocalDate currentLocalDate = LocalDate.now();	
				
				logger.info("updatePolicyPeriodService.dopolicyUpdate(), latestDate :{} - currentLocalDate :{}",policyToDateList,currentLocalDate);
				
				if(latestDate.isBefore(currentLocalDate)) {
					
					request.setPolicyInceptionDate(currentLocalDate.format(dtf));
				} else if(latestDate.isAfter(currentLocalDate) || latestDate.equals(currentLocalDate)) {
					
					request.setPolicyInceptionDate(latestDate.plusDays(1).format(dtf));					
				} 	
				
				logger.info("updatePolicyPeriodService.dopolicyUpdate(), policyInceptionDate :{}",request.getPolicyInceptionDate());
			} else {
				
				request.setPolicyInceptionDate(isPolicyDateUpdateReq);
			}
			
			logger.info("updatePolicyPeriodService.dopolicyUpdate(), leadId :{} - policyInceptionDate :{}",generateProposalEntity.getLeadId(),request.getPolicyInceptionDate());
			
//			ClientRequestRoot clientobject = objectMapper.readValue(generateProposalEntity.getClientRequest(), ClientRequestRoot.class);
			logger.info("PolicyexpireDate: " + clientobject.getObjPolicyEntryETT().getPolToDt());

			SimpleDateFormat inputDateFormat = new SimpleDateFormat("dd/MM/yyyy");
			Date date = inputDateFormat.parse(currentDate.format(dtf));
			Calendar c = Calendar.getInstance();
			c.setTime(date);
			logger.info("policy year***" + clientobject.getObjPolicyEntryETT().getPeriod().split(" ")[0]);
			String datend = clientobject.getObjPolicyEntryETT().getPeriod().split(" ")[0];
			Integer Numberyear = Integer.parseInt(datend);
			c.add(Calendar.YEAR, Numberyear);
			c.add(Calendar.DAY_OF_MONTH, -1);
			String policyEndDate = inputDateFormat.format(c.getTime());
			logger.info("policy year end date***" + policyEndDate);
			request.setPolicyExpiryDate(policyEndDate);

			String url = props.getBaseurl().concat(props.getUpdatePolicyPeriod());
			logger.info("URL**** " + url);
			jsonData = objectMapper.writeValueAsString(request);
			resultobj = httpConnection.getResponsefrmApi(url, jsonData, false, "ISSUEQUOTETIMEOUT");
			updateDB.setLeadId(generateProposalEntity.getLeadId());
			updateDB.setProposalNumber(generateProposalEntity.getProposalNumber());
			logger.info("Json Data : " + jsonData);
			updateDB.setRequest(jsonData);

			updateDB.setCreatedDate(new java.sql.Date(new java.util.Date().getTime()));
			updateDB.setUpdateDate(new java.sql.Date(new java.util.Date().getTime()));

			if (resultobj.getIsSuccess()) {
				updateDB.setResponse(resultobj.getCoreResponse());
				reqMap = objectMapper.readValue(resultobj.getCoreResponse(), policyperiodResponse.class);

				if (reqMap.getErrorCode() == 0 && reqMap.getErrorDescription() == null) {
					isIssueCodeSuccess = true;
				} else {
					updateDB.setErrorDesc(reqMap.getErrorDescription());
				}
			}
			if (resultobj.getIsoccureEexcptionCathBlock()) {
				updateDB.setResponse(resultobj.getCoreResponse());
				updateDB.setResponse(resultobj.getErroCodeDesc());
			}

		} catch (Exception e) {
			updateDB.setResponse(e.getMessage());
			updateDB.setResponse(e.getMessage());
			e.printStackTrace();
		} finally {
//			saveData(generateProposalEntity, jsonData, resultobj, reqMap, isIssueCodeSuccess);
			// putting the failure retry message
			if (!isIssueCodeSuccess) {
				retryutil.insertRetry(BancsConstant.ISSUEQuote, reqMap.getErrorDescription(),
						generateProposalEntity.getLeadId(), generateProposalEntity.getRequestId());
			}

			if (!isIssueCodeSuccess) {
				String Nstp = BancsConstant.N;
				if (reqMap.getErrorCode() == 606 || reqMap.getErrorCode() == 605) {

					Nstp = BancsConstant.Y;
				}

				createCallback.UICallBackThread(generateProposalEntity, jsonData, resultobj.getCoreResponse(), Nstp);
			}

			updateRepo.save(updateDB);
		}
		return isIssueCodeSuccess;
	}

	public void saveData(GenerateProposalEntity generateProposalEntity, String jsonData, ResponseObj resultobj,
			policyperiodResponse reqMap, Boolean isIssueCodeSuccess) {

		IssueQuutoEntity issucodData = new IssueQuutoEntity();
		issucodData.setRequestId(generateProposalEntity.getRequestId());
		issucodData.setPolicyNumber(generateProposalEntity.getProposalNumber());
		issucodData.setRequest(jsonData);
		issucodData.setLeadId(generateProposalEntity.getLeadId());
		issucodData.setResponse(resultobj.getCoreResponse());
		issucodData.setErrorCode(Integer.toString(resultobj.getErrorCode()));
		issucodData.setErrorDesc(resultobj.getErroCodeDesc());

		String isSucccess = BancsConstant.FAIL;
		if (resultobj.getIsSuccess() && reqMap.getErrorCode() == 0) {
			isSucccess = BancsConstant.SUCCESS;
		}
		issucodData.setStatus(isSucccess);
		issucodData.setCreatedDate(new java.sql.Date(new java.util.Date().getTime()));
		issucodData.setUpdateDate(new java.sql.Date(new java.util.Date().getTime()));
		// GenerateProposalEntity prosalEntity =
		// generateProsalRepo.getProsalObject(generateProposalEntity.getLeadId());
		if (resultobj.getIsoccureEexcptionCathBlock()) {
			generateProposalEntity.setPolicyErroDesc(resultobj.getErroCodeDesc());
		} else if (resultobj.getIsSuccess() && !isIssueCodeSuccess) {
			generateProposalEntity.setPolicyErroDesc(resultobj.getCoreResponse());
		}
		String Nstp = BancsConstant.N;
		if (reqMap.getErrorCode() == 606) {

			Nstp = BancsConstant.Y;
		}

		logger.info("is Nstpdata****" + Nstp);

		if (!StringUtils.isEmpty(Nstp) && BancsConstant.Y.equals(Nstp)) {
			issucodData.setIsNSTP(BancsConstant.Y);
			logger.info("is Nstpdata****" + Nstp);
			generateProposalEntity.setPolicyErroDesc(resultobj.getCoreResponse());
			generateProposalEntity.setIsNSTP(Nstp);

			saveNSTPData(generateProposalEntity.getProposalNumber(), generateProposalEntity);
		}
		generateProposalEntity.setIssueQutotedStatus(isSucccess);
		generateProsalRepo.save(generateProposalEntity);
		try {
			issueQutorepo.save(issucodData);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	public void saveNSTPData(String propsoalNumber, GenerateProposalEntity prosalEntity) {
		NSTPEntityData data = new NSTPEntityData();
		data.setIS_PatchCompleted(BancsConstant.N);
		data.setProposalNumber(propsoalNumber);
		data.setErrorDesc("");
		data.setStatus(BancsConstant.I);
		data.setLeadId(prosalEntity.getLeadId());
		data.setProductId(prosalEntity.getProductCode());
		data.setCreatedDate(new java.sql.Date(new java.util.Date().getTime()));
		data.setUpdateDate(new java.sql.Date(new java.util.Date().getTime()));
		try {
			nstpRepo.save(data);
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

}