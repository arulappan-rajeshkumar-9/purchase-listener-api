package com.shi.purchase.bancs.retry;

import java.time.LocalDate;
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
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.entity.PaymentLogttbEntity;
import com.shi.purchase.bancs.entity.ProsalHistoryEntity;
import com.shi.purchase.bancs.nstp.GetProposerRequest;
import com.shi.purchase.bancs.policycreation.CreateCallback;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;
import com.shi.purchase.bancs.repo.PaymentLogttbRepo;
import com.shi.purchase.bancs.repo.ProsalHistoryRepo;
import com.shi.purchase.bancs.searchpolicy.ResponseData;
import com.shi.purchase.bancs.searchpolicy.SearchPolicyService;
import com.shi.purchase.bancs.smarthealthpro.SmartHealthResponse;
import com.shi.purchase.bancs.util.HttpConnection;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.bancs.util.ResponseObj;
import com.shi.purchase.constant.BancsConstant;
import com.shi.purchase.constant.BancsMiddleWareConstant;
@Component
public class BancsRsssss {
	private static final Logger logger = LoggerFactory.getLogger(CheckThePolicyStatus.class);
	@Autowired
	PaymentLogttbRepo paymetlogttp;
	@Autowired
	GenerateProposalRepo generateProposalRepo;
	@Autowired
	ProsalHistoryRepo proposalhistory;

	@Autowired
	HttpConnection httpConnection;
	@Autowired
	BancsMiddleWareConstant props;
	@Autowired
	GenerateProposalRepo generateProsalRepo;
	@Autowired
	CreateCallback createCallback;
	@Autowired
	ProposalUtil proposalutil;
	@Autowired
	SearchPolicyService searchPolicy;

	public void doproposalTableUpdate(String json) {
		ObjectMapper objectMapper = new ObjectMapper();
		JsonNode jsonNode = null;
		LocalDate startDate = null;
		LocalDate toDate = null;

		logger.info("request json*****" + json);
		StringBuffer sb = new StringBuffer();
		try {
			if (json != null) {
				jsonNode = objectMapper.readTree(json);
				String inputstartDate = jsonNode.get("startDate").asText();
				String inputTodate = jsonNode.get("endDate").asText();

				logger.info("start date****" + inputstartDate);
				logger.info("start date****" + inputTodate);
				if (StringUtils.isNotBlank(inputstartDate) && StringUtils.isNotBlank(inputTodate)) {
					startDate = LocalDate.parse(inputstartDate);
					toDate = LocalDate.parse(inputTodate);
				} else {
					logger.info("Assging the default Date****");
					String noOfDays = "2";
					startDate = LocalDate.now().minusDays(Integer.parseInt(noOfDays));
					toDate = LocalDate.now();
				}
			} else {
				logger.info("Assging the default Date****");
				String noOfDays = "1";
				startDate = LocalDate.now().minusDays(Integer.parseInt(noOfDays));
				toDate = LocalDate.now().minusDays(Integer.parseInt(noOfDays));

			}
			logger.info("start datewww****" + startDate);
			logger.info("start dateww****" + toDate);

			List<PaymentLogttbEntity> paymentLeadIdList = paymetlogttp.getDaysBetween(startDate, toDate);

			paymentLeadIdList = paymentLeadIdList.stream().filter(distinctByKey(PaymentLogttbEntity::getLeadId))
					.collect(Collectors.toList());

			for (PaymentLogttbEntity paymentObject : paymentLeadIdList) {
				GenerateProposalEntity proposaldata = generateProposalRepo.getProsalObject(paymentObject.getLeadId());
				Boolean isProposalSubmited = false;
				String leadIds = "";
				if (proposaldata == null) {
					logger.info("no record found for this lead id , going to check proposal Request history");

					List<ProsalHistoryEntity> leadids = proposalhistory.getAllFailedLeadids(paymentObject.getLeadId());
					if (leadids == null || leadids.size() == 0) {
						logger.info("Request history also null");
					} else {

						ProsalHistoryEntity proposaldata1 = null;

						if (leadids != null && leadids.size() != 0) {
							proposaldata1 = leadids.get(0);

							leadIds = proposaldata1.getLeadId();
						}

						isProposalSubmited = true;
					}
					if (isProposalSubmited) {
						logger.info("proposal reuest present in request history but generate proposal not data");
						sb.append(leadIds);

					}
				} else {
					if (StringUtils.isEmpty(proposaldata.getPolicyNumber())) {
						if (StringUtils.isNotBlank(proposaldata.getProposalNumber())) {
							doTheupdatePolicyNumber(proposaldata);
						} else {
							ResponseData genreate = searchPolicy.getTheProposalNumber(proposaldata);

							if ("Success".equals(genreate.getErrorDesc())) {
								proposaldata.setPolicyNumber(genreate.getPolicyNumber());
								proposaldata.setProposalNumber(genreate.getProposalNumber());
								proposaldata.setPolicyErroDesc("Policy Created Successfully!");
								generateProposalRepo.save(proposaldata);
								createCallback.setApprovalData(proposaldata, "Success", "", null);
							} else {
								proposaldata.setPolicyErroDesc(genreate.getErrorDesc());
								generateProposalRepo.save(proposaldata);
								createCallback.setApprovalData(proposaldata, "Failed", "", null);
							}
						}

					}
				}

			}
			logger.info("error lead ids******" + sb.toString());
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void doTheupdatePolicyNumber(GenerateProposalEntity generateProposalEntity) {
		try {

			// GenerateProposalEntity generateProposalEntity = new GenerateProposalEntity();
			ObjectMapper objectMapper = new ObjectMapper();
			String proposalNumber = generateProposalEntity.getProposalNumber();
			logger.info("proposalNumber*****" + proposalNumber);

			GetProposerRequest request = new GetProposerRequest();
			request.setServiceTransactionId(proposalutil.getAlphaNumericRandomNumber());
			request.setBusinessChannel(props.getBussinesscode());
			request.setUserCode(props.getUsercode());
			request.setRoleCode(props.getRolecode());
			request.setProposalNumber(proposalNumber);
			String url = props.getBaseurl().concat(props.proposalstatus);
			String jsonData = objectMapper.writeValueAsString(request);
			ResponseObj resultobj = httpConnection.getResponsefrmApi(url, jsonData, false, "SMARTHEALTTMEOUT");
			SmartHealthResponse reqMap = new SmartHealthResponse();
			if (resultobj.getIsSuccess()) {
				reqMap = objectMapper.readValue(resultobj.getCoreResponse(), SmartHealthResponse.class);
				if (reqMap.getErrorCode() == BancsConstant.ZERO_INT_0
						&& reqMap.getErrorDescription().equals(BancsConstant.ErrDescription)) {
					// StringBuffer sb = new StringBuffer();
					String approvedWorkRemarks = reqMap.getApprovalWorkflowRemarks();
					String approvedWorkFlowStatus = reqMap.getApprovalWorkflowStatus();
					if (StringUtils.isNotBlank(reqMap.getPolicyNumber())) {
						generateProposalEntity.setPolicyNumber(reqMap.getPolicyNumber());
						generateProposalEntity.setPolicyErroDesc("Policy Created Successfully!");
						generateProposalRepo.save(generateProposalEntity);
						createCallback.setApprovalData(generateProposalEntity, "Success",
								approvedWorkFlowStatus + approvedWorkRemarks, null);
					} else {
						generateProposalEntity.setPolicyErroDesc(approvedWorkFlowStatus + approvedWorkRemarks);
						generateProposalRepo.save(generateProposalEntity);

						createCallback.setApprovalData(generateProposalEntity, "Failed",
								approvedWorkFlowStatus + approvedWorkRemarks, null);
					}

				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	private <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
		Set<Object> seen = ConcurrentHashMap.newKeySet();
		return t -> seen.add(keyExtractor.apply(t));
	}
}
