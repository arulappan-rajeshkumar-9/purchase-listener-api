package com.shi.purchase.utility;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;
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
import com.shi.purchase.model.entity.ProposalHistory;
import com.shi.purchase.model.document.DocumentDetails;
import com.shi.purchase.model.entity.PropCkycDetails;
import com.shi.purchase.repo.CkycRepo;
import com.shi.purchase.repo.DocumentRepo;
import com.shi.purchase.repo.ProposalRepo;

@Service
public class ProposalHistoryDataEncryption implements EncryptionService {

	private static final Logger logger = LoggerFactory.getLogger(ProposalHistoryDataEncryption.class);

	@Autowired
	private ProposalRepo proposalRepo;

	@Autowired
	DocumentRepo docrepo;

	@Autowired
	CkycRepo ckycRepo;

	@Autowired
	private PIIDecryption piiDecryption;

	@Autowired
	private PIIEncryption piiEncryption;

	@Override
	public void doEncryptionOrDecryption(LocalDateTime startDate, LocalDateTime endDate, String encryptionType,
			int noOfThreads) {

		ForkJoinPool customThreadPool = new ForkJoinPool(noOfThreads);

		List<ProposalHistory> leadIdList = proposalRepo.findByBetweenDates(startDate, endDate);

		logger.info(
				"ProposalHistoryTTB.doEncryptionOrDecryption(), startDate :{} - endDate :{} - encryptionType :{} - noOfThread :{} - objectSize :{}",
				startDate, endDate, encryptionType, noOfThreads, leadIdList.size());

		try {
			if (!leadIdList.isEmpty()) {
				customThreadPool.submit(() -> leadIdList.stream().forEach(paymentLogTTB -> {
					try {
						String clientRequest = paymentLogTTB.getRequest_payload();
						if (clientRequest != null) {
							if ("encryption".equalsIgnoreCase(encryptionType)) {
								try {
									List<DocumentDetails> docList = paymentLogTTB.getDocDetails();
									if (docList != null) {
										for (DocumentDetails doc : docList) {
											String encFlag = Objects.toString(doc.getEncFlag(), "");
											if (StringUtils.isBlank(encFlag) || encFlag.equalsIgnoreCase("N")) {
												doc.setEncFlag("Y");
											}
										}
										docrepo.saveAll(docList);
									}
								} catch (Exception e) {
									logger.error("Error saving DocumentDetails for leadId: {}", paymentLogTTB.getLeadId(), e);
								}

								try {
									PropCkycDetails ckycDetails = paymentLogTTB.getCkycData();
									if (ckycDetails != null) {
										String encFlag = Objects.toString(ckycDetails.getEncFlag(), "");
										if (StringUtils.isBlank(encFlag) || encFlag.equalsIgnoreCase("N")) {
											ckycDetails.setEncFlag("Y");
										}
										ckycRepo.saveAndFlush(ckycDetails);
									}
								} catch (Exception e) {
									logger.error("Error saving PropCkycDetails for leadId: {}", paymentLogTTB.getLeadId(), e);
								}
								clientRequest = doEncryption(clientRequest);
							} else if ("decryption".equalsIgnoreCase(encryptionType)) {
								clientRequest = doDecryption(clientRequest);
							}
							paymentLogTTB.setRequest_payload(clientRequest);
						} else {
							logger.warn("ClientRequest is null for leadId: {}", paymentLogTTB.getLeadId());
						}
					} catch (Exception e) {
						logger.error("Error processing request_payload for leadId: {}", paymentLogTTB.getLeadId(), e);
					}
				})).get();
			} else {
				logger.error("PaymentReceiptTTB.doEncryptionOrDecryption(), data size :{}", leadIdList.size());
			}
		} catch (InterruptedException | ExecutionException e) {

			logger.error(
					"PaymentReceiptTTB.doEncryptionOrDecryption(), Batch process encountered an error message :{} - strackTrace :{}",
					e.getMessage(), e.getStackTrace());
			Thread.currentThread().interrupt();
		} finally {

			proposalRepo.saveAll(leadIdList);
			customThreadPool.shutdown();
		}
	}

	private String doEncryption(String clientRequest) {

		logger.info("ProposalHistoryTTB.doEncryption(), clientRequest :{}", clientRequest);

		try {

			JSONObject jsonObj = new JSONObject(clientRequest);
			JSONObject objETT = jsonObj.getJSONObject("objPolicyEntryETT");
			String dateOfBirth = objETT.optString("dateOfBirth", "");

			if (StringUtils.isNotBlank(dateOfBirth) && isValidDate(dateOfBirth, "dd/MM/yyyy")) {

				ObjectNode objectNode = piiEncryption.getGenerateProposalClientRequestEncrptData(clientRequest);
				return objectNode.toString();
			}

			return clientRequest;

		} catch (Exception ex) {
			logger.error("ProposalHistoryTTB.doEncryption(), message :{} - strackTrace :{}", ex.getMessage(),
					ex.getStackTrace());
			return clientRequest;
		}
	}

	private String doDecryption(String clientRequest) {

		logger.info("ProposalHistoryTTB.doDecryption(), clientRequest :{}", clientRequest);

		try {

			JSONObject jsonObj = new JSONObject(clientRequest);
			JSONObject objETT = jsonObj.getJSONObject("objPolicyEntryETT");
			String dateOfBirth = objETT.optString("dateOfBirth", "");

			if (StringUtils.isNotBlank(dateOfBirth) && !isValidDate(dateOfBirth, "dd/MM/yyyy")) {

				ObjectNode objectNode = piiDecryption.getGenerateProposalClientRequestDecrptData(clientRequest);
				return objectNode.toString();
			}

			return clientRequest;
		} catch (Exception ex) {
			logger.error("ProposalHistoryTTB.doDecryption(), message :{} - strackTrace :{}", ex.getMessage(),
					ex.getStackTrace());
			return clientRequest;
		}
	}

	private boolean isValidDate(String dateStr, String format) {

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);

		try {
			LocalDate.parse(dateStr, formatter);
			return true;
		} catch (DateTimeParseException e) {
			return false;
		}
	}

}
