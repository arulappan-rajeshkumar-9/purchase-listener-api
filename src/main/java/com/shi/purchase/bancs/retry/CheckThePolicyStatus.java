package com.shi.purchase.bancs.retry;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.nstp.GetProposerRequest;
import com.shi.purchase.bancs.policycreation.CreateCallback;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;
import com.shi.purchase.bancs.smarthealthpro.SmartHealthResponse;
import com.shi.purchase.bancs.util.HttpConnection;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.bancs.util.ResponseObj;
import com.shi.purchase.constant.BancsConstant;
import com.shi.purchase.constant.BancsMiddleWareConstant;

@Component

public class CheckThePolicyStatus {
	@Autowired
	GenerateProposalRepo generateProposalRepo;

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
	private static final Logger logger = LoggerFactory.getLogger(CheckThePolicyStatus.class);

	public void checktheProposal(String json) {
		ObjectMapper objectMapper = new ObjectMapper();
		JsonNode jsonNode = null;
		LocalDate startDate = null;
		LocalDate toDate = null;
		try {
			logger.info("request json*****" + json);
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
				String noOfDays = "2";
				startDate = LocalDate.now().minusDays(Integer.parseInt(noOfDays));
				toDate = LocalDate.now();
			}
			logger.info("start date****" + startDate);
			logger.info("start date****" + toDate);

			List<GenerateProposalEntity> GenerateProposalObject = generateProposalRepo.getDaysBetween(startDate,
					toDate);
			logger.info("generate proposal size" + GenerateProposalObject.size());

			List<GenerateProposalEntity> proposalList = GenerateProposalObject.stream().filter(
					s -> StringUtils.isNotBlank(s.getProposalNumber()) && StringUtils.isEmpty(s.getPolicyNumber()))
				.collect(Collectors.toList());
			
			

//			List<GenerateProposalEntity> proposalList = GenerateProposalObject.stream().filter(
//					s -> StringUtils.isNotBlank(s.getProposalNumber()))
//					.collect(Collectors.toList());
			
			logger.info("proposalNumber*****" + proposalList.size());
			for (GenerateProposalEntity generateProposalEntity : proposalList) {
				try {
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
										approvedWorkFlowStatus + approvedWorkRemarks,null);
							} else {
								generateProposalEntity.setPolicyErroDesc(approvedWorkFlowStatus + approvedWorkRemarks);
								generateProposalRepo.save(generateProposalEntity);

								createCallback.setApprovalData(generateProposalEntity, "Failed",
										approvedWorkFlowStatus + approvedWorkRemarks,null);
							}

						} else {
							
							logger.info("CheckThePolicyStatus.checktheProposal(), errorCode :{} - errorDescription :{}",reqMap.getErrorCode(), reqMap.getErrorDescription());
						}
					} else {
						
						logger.info("CheckThePolicyStatus.checktheProposal(), status :{} - bancsResponse :{}",resultobj.getIsSuccess(), resultobj.getCoreResponse());
					}
				} catch (Exception e) {
					logger.error("CheckThePolicyStatus.checktheProposal(), message :{} - strackTrack:{}",e.getMessage(), e.getStackTrace());
					e.printStackTrace();
					continue;
				}
			}
		} catch (Exception e) {
			logger.error("CheckThePolicyStatus.checktheProposal(), main exception message :{} - strackTrack:{}",e.getMessage(), e.getStackTrace());
			e.printStackTrace();
		}
	}
}