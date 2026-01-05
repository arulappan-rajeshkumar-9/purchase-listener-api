package com.shi.purchase.bancs.retry;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.shi.purchase.bancs.entity.BancsRetryEntity;
import com.shi.purchase.bancs.repo.BancsRetryRepo;
import com.shi.purchase.constant.BancsConstant;

@Component
public class BancsRetryUtil {

	@Autowired
	BancsRetryRepo bancsRetryRepo;
	private static final Logger logger = LoggerFactory.getLogger(BancsRetryUtil.class);

	public void insertRetry(String moduleName, String errorDesc, String leadId, String requestid) {

		logger.info("retry Lead id***" + leadId);
		logger.info("ModuleName***" + moduleName);
		BancsRetryEntity retryenetity = bancsRetryRepo.getRetryobj(leadId);
		if (retryenetity == null) {
			retryenetity = new BancsRetryEntity();
			retryenetity.setCreatedDate(new java.sql.Date(new java.util.Date().getTime()));
			// retryenetity.setRetryCount(3);
		}
		retryenetity.setUpdateDate(new java.sql.Date(new java.util.Date().getTime()));
		retrySetData(leadId, moduleName, retryenetity, errorDesc, requestid);
	}

	public void insertCollectPreiumRetry(String leadid, String requestid, String errorDesc) {

		BancsRetryEntity retryenetity = bancsRetryRepo.getRetryobj(leadid);
		if (retryenetity == null) {
			retryenetity = new BancsRetryEntity();
			retryenetity.setCreatedDate(new java.sql.Date(new java.util.Date().getTime()));

			// retryenetity.setRetryCount(3);
		}
		retryenetity.setUpdateDate(new java.sql.Date(new java.util.Date().getTime()));
		retryenetity.setLeadId(leadid);
		retryenetity.setPaymentrequestId(requestid);
		// retryenetity.setErrorDesc(errorDesc);
		retryenetity.setCollectpreiumErrorlogs(errorDesc);
		
		retryenetity.setIsCollectPreiumSuccess(BancsConstant.FAIL);
		retryenetity.setIsRetryDone(BancsConstant.I);
		bancsRetryRepo.save(retryenetity);

	}

	public void retrySetData(String LeadId, String moduleName, BancsRetryEntity retryenetity, String errorDesc,
			String requestid) {

		if (StringUtils.isNotBlank(LeadId)) {
			retryenetity.setClientRequestid(LeadId);
		}

		retryenetity.setClientRequestid(requestid);

		retryenetity.setErrorDesc(errorDesc);

		retryenetity.setLeadId(LeadId);
		if (moduleName.equals(BancsConstant.GENRATE_PROPOSAL)) {
			retryenetity.setIsGenprierateProposalSuccess(BancsConstant.FAIL);
			 retryenetity.setIsdocUploadSuccess(BancsConstant.FAIL);
			retryenetity.setIsCkycSuccess(BancsConstant.FAIL);
			retryenetity.setIsIssueQuoteSuccess(BancsConstant.FAIL);
			// retryenetity.setIsIssuePolicySuccess(BancsConstant.FAIL);
			retryenetity.setIsRetryDone(BancsConstant.I);

		}

//		if (moduleName.equals(BancsConstant.DOCUPLOAD)) {
//			retryenetity.setIsGenprierateProposalSuccess("");
//			// retryenetity.setIsCkycSuccess(BancsConstant.FAIL);
//			retryenetity.setIsdocUploadSuccess(BancsConstant.FAIL);
//			retryenetity.setIsIssueQuoteSuccess(BancsConstant.FAIL);
//			retryenetity.setIsIssuePolicySuccess(BancsConstant.FAIL);
//			retryenetity.setIsRetryDone(BancsConstant.N);
//
//		}
		if (moduleName.equals(BancsConstant.CKYC)) {
			retryenetity.setIsGenprierateProposalSuccess("");
			retryenetity.setIsCkycSuccess(BancsConstant.FAIL);
			retryenetity.setIsIssueQuoteSuccess(BancsConstant.FAIL);
			//retryenetity.setIsIssuePolicySuccess(BancsConstant.FAIL);
			retryenetity.setIsRetryDone(BancsConstant.I);

		}

		if (moduleName.equals(BancsConstant.ISSUEQuote)) {
			if (StringUtils.isNotBlank(errorDesc)
					&& (errorDesc.contains("tMandatory documents are missing") || errorDesc.contains("documents"))) {
				retryenetity.setIsdocUploadSuccess(BancsConstant.FAIL);
			}
			if (StringUtils.isNotBlank(errorDesc)
					&& (errorDesc.contains("tCKYC") || errorDesc.contains("tCKYC information") ||errorDesc.contains("CKYC") )) {
				retryenetity.setIsdocUploadSuccess(BancsConstant.FAIL);
				retryenetity.setIsCkycSuccess(BancsConstant.FAIL);
			}

			retryenetity.setIsIssueQuoteSuccess(BancsConstant.FAIL);
			//retryenetity.setIsIssuePolicySuccess(BancsConstant.FAIL);
			retryenetity.setIsRetryDone(BancsConstant.I);

		}
		if (moduleName.equals(BancsConstant.ISSUEPOLICY)) {
			retryenetity.setIsIssuePolicySuccess(BancsConstant.FAIL);
			retryenetity.setIsRetryDone(BancsConstant.I);

		}
		bancsRetryRepo.save(retryenetity);
		// retryenetity.setIsCollectPreiumSuccess(BancsConstant.FAIL);

	}
	
	
	

}
