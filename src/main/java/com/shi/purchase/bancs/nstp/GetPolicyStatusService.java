package com.shi.purchase.bancs.nstp;

import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.entity.NSTPEntityData;
import com.shi.purchase.bancs.policycreation.CreateCallback;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;
import com.shi.purchase.bancs.repo.NSTPRepo;
import com.shi.purchase.bancs.smarthealthpro.SmartHealthResponse;
import com.shi.purchase.bancs.util.HttpConnection;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.bancs.util.ResponseObj;
import com.shi.purchase.constant.BancsConstant;
import com.shi.purchase.constant.BancsMiddleWareConstant;

@Component
public class GetPolicyStatusService {
	@Autowired
	NSTPRepo nstprepo;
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

	private static final Logger logger = LoggerFactory.getLogger(GetPolicyStatusService.class);

	public String getNstpStatus() {
		List<NSTPEntityData> nstpDataLsit = nstprepo.getNSTPData("N");
		logger.info("nstpDataLsit start***");
		logger.info("nstpDataLsit size***" + nstpDataLsit.size());
		
		ObjectMapper objectMapper = new ObjectMapper();

		List<NSTPEntityData> nstpDataLsitfliter = nstpDataLsit.stream()
				.filter(s -> !s.getProductId().equals(BancsConstant.HSHPSTD1)).collect(Collectors.toList());

		for (NSTPEntityData nstpEntityData : nstpDataLsitfliter) {
			logger.info("nstpDataLsit size***" + nstpEntityData.getProposalNumber());
			
			GetProposerRequest request = new GetProposerRequest();
			request.setServiceTransactionId(proposalutil.getAlphaNumericRandomNumber());
			request.setBusinessChannel(props.getBussinesscode());
			request.setUserCode(props.getUsercode());
			request.setRoleCode(props.getRolecode());
			request.setProposalNumber(nstpEntityData.getProposalNumber());
			try {
				String url = props.getBaseurl().concat(props.proposalstatus);
				String retry = BancsConstant.N;
				String jsonData = objectMapper.writeValueAsString(request);

				ResponseObj resultobj = httpConnection.getResponsefrmApi(url, jsonData, false, "SMARTHEALTTMEOUT");

				SmartHealthResponse reqMap = new SmartHealthResponse();
				GenerateProposalEntity generateProposalEntity = generateProsalRepo
						.getProsalObject(nstpEntityData.getLeadId());
				if (resultobj.getIsSuccess()) {
					
					reqMap = objectMapper.readValue(resultobj.getCoreResponse(), SmartHealthResponse.class);
					String jsonresponse = objectMapper.writeValueAsString(reqMap);
					if (reqMap.getErrorCode() == BancsConstant.ZERO_INT_0
							&& reqMap.getErrorDescription().equals(BancsConstant.ErrDescription)) {

						StringBuffer sb = new StringBuffer();

						String approvedWorkRemarks = reqMap.getApprovalWorkflowRemarks();
						String approvedWorkFlowStatus = reqMap.getApprovalWorkflowStatus();

						if (StringUtils.isNotBlank(approvedWorkRemarks)) {
							sb.append(approvedWorkRemarks);
						}
						if (StringUtils.isNotBlank(approvedWorkFlowStatus)) {
							sb.append(" ");
							sb.append(approvedWorkFlowStatus);
						}
						String errorDesc = sb.toString();
						logger.info("work flow errror desc*****" + errorDesc);
					
						if (StringUtils.isNotBlank(reqMap.getPolicyNumber())) {
							
							retry = BancsConstant.Y;
							saveNSTPData(reqMap, nstpEntityData, jsonresponse, jsonData, generateProposalEntity,
									errorDesc, retry);

						} else if (StringUtils.isNotBlank(reqMap.getPolicyStatus())
								&& "REJECTED APPLICATION".equalsIgnoreCase(reqMap.getPolicyStatus())) {
							retry = BancsConstant.Y;
							logger.info("inside the rejected proposal");
						
							saveNSTPData(reqMap, nstpEntityData, jsonresponse, jsonData, generateProposalEntity,
									"REJECTED APPLICATION", retry);
						} else if (StringUtils.isNotBlank(reqMap.getApprovalWorkflowStatus())
								&& (reqMap.getApprovalWorkflowStatus().startsWith("Rejected by")
										|| reqMap.getApprovalWorkflowStatus().contains("Rejected"))) {
							retry = BancsConstant.Y;
							logger.info("inside the rejected proposal");
							
							saveNSTPData(reqMap, nstpEntityData, jsonresponse, jsonData, generateProposalEntity,
									"REJECTED APPLICATION", retry);
						} else if (StringUtils.isNotBlank(reqMap.getApprovalWorkflowStatus())&& reqMap.getApprovalWorkflowStatus().contains("Assigned to ")) {
							logger.info("inside the assingent");
							retry = BancsConstant.N;
							saveNSTPData(reqMap, nstpEntityData, jsonresponse, jsonData, generateProposalEntity,
									errorDesc, retry);
						}

						else {

						
							retry = BancsConstant.Y;
						
							saveNSTPData(reqMap, nstpEntityData, jsonresponse, jsonData, generateProposalEntity,
									jsonresponse, retry);
						}
						logger.info("Retry  Status******" + retry);

					} else if (resultobj.getIsoccureEexcptionCathBlock()) {
						saveFailedNSTPData(nstpEntityData, resultobj, generateProposalEntity);
					}
				}

			} catch (Exception e) {
				e.printStackTrace();
				continue;

			}

		}
		logger.info("nstpDataLsit start End***");
		return "ss";
	}

	public void saveNSTPData(SmartHealthResponse reqMap, NSTPEntityData data, String response,
			String jsonData, GenerateProposalEntity generateProposalEntity, String errorDesc, String retry) {

		data.setErrorDesc(reqMap.getErrorDescription());
		data.setRequest(jsonData);
		data.setResponse(response);

		String policyNumber = reqMap.getPolicyNumber();
		if (!StringUtils.isEmpty(policyNumber)) {
			data.setStatus(BancsConstant.SUCCESS);
			data.setIS_PatchCompleted(BancsConstant.Y);
			data.setPolicyNumber(policyNumber);
			// updating the policy number

			generateProposalEntity.setPolicyNumber(policyNumber);
			generateProposalEntity.setUpdateDate(new java.sql.Date(new java.util.Date().getTime()));
			createCallback.setApprovalData(generateProposalEntity, "Success", errorDesc,null);
		} else {
			data.setStatus(BancsConstant.FAIL);
			data.setIS_PatchCompleted(retry);
			data.setPolicyNumber(null);
			createCallback.setApprovalData(generateProposalEntity, "Fail", errorDesc,null);
		}
		logger.info("policy Nymber****" + policyNumber);

		// data.setCreatedDate(new java.sql.Date(new java.util.Date().getTime()));
		data.setUpdateDate(new java.sql.Date(new java.util.Date().getTime()));
		try {
			nstprepo.save(data);
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public void saveNSTPDatawithoutCallback(String nstStatus, SmartHealthResponse reqMap, NSTPEntityData data,
			String response, String jsonData, GenerateProposalEntity generateProposalEntity) {

		data.setErrorDesc(reqMap.getErrorDescription());
		data.setRequest(jsonData);
		data.setResponse(response);
		// GenerateProposalEntity generateProposalEntity =
		// generateProsalRepo.getProsalObject(data.getLeadId());
		if (BancsConstant.SUCCESS.equals(nstStatus)) {

			String policyNumber = reqMap.getPolicyNumber();
			if (!StringUtils.isEmpty(policyNumber)) {
				data.setStatus(BancsConstant.SUCCESS);
				data.setIS_PatchCompleted(BancsConstant.Y);
				data.setPolicyNumber(policyNumber);
				// updating the policy number

				generateProposalEntity.setPolicyNumber(policyNumber);
				generateProposalEntity.setUpdateDate(new java.sql.Date(new java.util.Date().getTime()));
				// createCallback.setApprovalData(generateProposalEntity, "Success", "Success");
			} else {
				data.setStatus(BancsConstant.FAIL);
				data.setIS_PatchCompleted(BancsConstant.Y);
				data.setPolicyNumber(null);
				// createCallback.setApprovalData(generateProposalEntity, "Fail", jsonData);
			}
			logger.info("policy Nymber****" + policyNumber);
		}

		data.setCreatedDate(new java.sql.Date(new java.util.Date().getTime()));
		data.setUpdateDate(new java.sql.Date(new java.util.Date().getTime()));
		try {
			nstprepo.save(data);
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public void saveFailedNSTPData(NSTPEntityData data, ResponseObj resultobj,
			GenerateProposalEntity generateProposalEntity) {

		data.setErrorDesc(resultobj.getErroCodeDesc());
		data.setRequest(resultobj.getRequest());
		data.setResponse(resultobj.getErroCodeDesc());
		// GenerateProposalEntity generateProposalEntity =
		// generateProsalRepo.getProsalObject(data.getLeadId());
		data.setStatus(BancsConstant.FAIL);
		data.setIS_PatchCompleted(BancsConstant.N);
		data.setPolicyNumber(null);
		// createCallback.setApprovalData(generateProposalEntity, "Fail", "Fail");
		data.setCreatedDate(new java.sql.Date(new java.util.Date().getTime()));
		data.setUpdateDate(new java.sql.Date(new java.util.Date().getTime()));
		try {
			nstprepo.save(data);
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

}
