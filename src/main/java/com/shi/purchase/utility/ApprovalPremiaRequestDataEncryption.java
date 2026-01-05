package com.shi.purchase.utility;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ForkJoinPool;
import org.apache.commons.lang.StringUtils;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shi.purchase.bancs.util.EncryptionService;
import com.shi.purchase.bancs.util.PIIDecryption;
import com.shi.purchase.bancs.util.PIIEncryption;
import com.shi.purchase.model.entity.ApprovalHistory;
import com.shi.purchase.repo.ApprovalRepo;

@Service
public class ApprovalPremiaRequestDataEncryption implements EncryptionService {
	
	private static final Logger logger = LoggerFactory.getLogger(ApprovalPremiaRequestDataEncryption.class);

	@Autowired
	ApprovalRepo approvalRepo;

	@Autowired
	private PIIDecryption piiDecryption;

	@Autowired
	private PIIEncryption piiEncryption;
	
	@Override
	public void doEncryptionOrDecryption(LocalDateTime startDate, LocalDateTime endDate, String encryptionType,
			int noOfThreads) {

		ForkJoinPool customThreadPool = new ForkJoinPool(noOfThreads);

		List<ApprovalHistory> leadIdList = approvalRepo.findByBetweenDates(startDate, endDate);

		logger.info(
				"ApprovalPremiaRequest.doEncryptionOrDecryption(), startDate :{} - endDate :{} - encryptionType :{} - noOfThread :{} - objectSize :{}",
				startDate, endDate, encryptionType, noOfThreads, leadIdList.size());

		try {
			if (!leadIdList.isEmpty()) {

				customThreadPool.submit(() -> leadIdList.parallelStream().forEach(paymentLogTTB -> {
					try {

						String clientRequest = paymentLogTTB.getRequest_payload();

						if (clientRequest != null) {
							if ("encryption".equalsIgnoreCase(encryptionType)) {
								clientRequest = doEncryption(clientRequest);
							} else if ("decryption".equalsIgnoreCase(encryptionType)) {
								clientRequest = doDecryption(clientRequest);
							}

							paymentLogTTB.setRequest_payload(clientRequest);
						} else {
							logger.warn("ApprovalPremiaRequest is null for leadId: {}", paymentLogTTB.getLeadId());
						}
					} catch (Exception e) {

						logger.error(
								"ApprovalPremiaRequest.doEncryptionOrDecryption(), leadId :{} - message :{} - strackTrace :{}",
								paymentLogTTB.getLeadId(), e.getMessage(), e.getStackTrace());
					}
				})).get();
			} else {

				logger.error("ApprovalPremiaRequest.doEncryptionOrDecryption(), data size :{}", leadIdList.size());
			}
		} catch (InterruptedException | ExecutionException e) {

			logger.error(
					"ApprovalPremiaRequest.doEncryptionOrDecryption(), Batch process encountered an error message :{} - strackTrace :{}",
					e.getMessage(), e.getStackTrace());
			Thread.currentThread().interrupt();
		} finally {

			approvalRepo.saveAll(leadIdList);
			customThreadPool.shutdown();
		}
	}

	private String doEncryption(String clientRequest) {

		logger.info("ApprovalPremiaRequest.doEncryption(), clientRequest :{}", clientRequest);

		try {

			JSONObject jsonObj = new JSONObject(clientRequest);
			JSONObject objPolicyApprovalETT = jsonObj.optJSONObject("objPolicyApprovalETT");
			String createdBy = objPolicyApprovalETT.optString("createdBy", "");

			if (StringUtils.isNotBlank(createdBy) && createdBy.length()<=300) {

				ObjectNode objectNode = piiEncryption.getApprovalClientRequestEncrptDataPremia(clientRequest);
				return objectNode.toString();
			}

			return clientRequest;

		} catch (Exception ex) {
			logger.error("ApprovalPremiaRequest.doEncryption(), message :{} - strackTrace :{}", ex.getMessage(),
					ex.getStackTrace());
			return clientRequest;
		}
	}

	private String doDecryption(String clientRequest) {

		logger.info("ApprovalPremiaRequest.doDecryption(), clientRequest :{}", clientRequest);

		try {

			JSONObject jsonObj = new JSONObject(clientRequest);
			JSONObject objPolicyApprovalETT = jsonObj.optJSONObject("objPolicyApprovalETT");
			String createdBy = objPolicyApprovalETT.optString("createdBy", "");

			if (StringUtils.isNotBlank(createdBy) && createdBy.length()>300) {

				ObjectNode objectNode = piiDecryption.getApprovalClientRequestDecryptDataPremia(clientRequest);
				return objectNode.toString();
			}

			return clientRequest;
		} catch (Exception ex) {
			logger.error("ApprovalPremiaRequest.doDecryption(), message :{} - strackTrace :{}", ex.getMessage(),
					ex.getStackTrace());
			return clientRequest;
		}
	}
}
