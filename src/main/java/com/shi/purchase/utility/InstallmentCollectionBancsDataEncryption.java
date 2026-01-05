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
import com.shi.purchase.bancs.entity.StarEmiBancsEntity;
import com.shi.purchase.bancs.repo.StarInstallmentBancsRepo;
import com.shi.purchase.bancs.util.EncryptionService;
import com.shi.purchase.bancs.util.PIIDecryption;
import com.shi.purchase.bancs.util.PIIEncryption;

@Service
public class InstallmentCollectionBancsDataEncryption implements EncryptionService {

	private static final Logger logger = LoggerFactory.getLogger(InstallmentCollectionBancsDataEncryption.class);

	@Autowired
	StarInstallmentBancsRepo starInstallmentBancsRepo;

	@Autowired
	private PIIDecryption piiDecryption;

	@Autowired
	private PIIEncryption piiEncryption;

	@Override
	public void doEncryptionOrDecryption(LocalDateTime startDate, LocalDateTime endDate, String encryptionType,
			int noOfThreads) {

		ForkJoinPool customThreadPool = new ForkJoinPool(noOfThreads);

		List<StarEmiBancsEntity> leadIdList = starInstallmentBancsRepo.findByBetweenDates(startDate, endDate);

		logger.info(
				"InstallmentCollectionBancsDataEncryption.doEncryptionOrDecryption(), startDate :{} - endDate :{} - encryptionType :{} - noOfThread :{} - objectSize :{}",
				startDate, endDate, encryptionType, noOfThreads, leadIdList.size());

		try {
			if (!leadIdList.isEmpty()) {

				customThreadPool.submit(() -> leadIdList.parallelStream().forEach(paymentLogTTB -> {
					try {

						String clientRequest = paymentLogTTB.getRequestPayload();

						if (clientRequest != null) {
							if ("encryption".equalsIgnoreCase(encryptionType)) {
								clientRequest = doEncryption(clientRequest);
							} else if ("decryption".equalsIgnoreCase(encryptionType)) {
								clientRequest = doDecryption(clientRequest);
							}

							paymentLogTTB.setRequestPayload(clientRequest);
						} else {
							logger.warn("InstallmentCollectionBancsDataEncryption is null for leadId: {}",
									paymentLogTTB.getId());
						}
					} catch (Exception e) {

						logger.error(
								"InstallmentCollectionBancsDataEncryption.doEncryptionOrDecryption(), leadId :{} - message :{} - strackTrace :{}",
								paymentLogTTB.getId(), e.getMessage(), e.getStackTrace());
					}
				})).get();
			} else {

				logger.error("InstallmentCollectionBancsDataEncryption.doEncryptionOrDecryption(), data size :{}",
						leadIdList.size());
			}
		} catch (InterruptedException | ExecutionException e) {

			logger.error(
					"InstallmentCollectionBancsDataEncryption.doEncryptionOrDecryption(), Batch process encountered an error message :{} - strackTrace :{}",
					e.getMessage(), e.getStackTrace());
			Thread.currentThread().interrupt();
		} finally {

			starInstallmentBancsRepo.saveAll(leadIdList);
			customThreadPool.shutdown();
		}
	}

	private String doEncryption(String clientRequest) {

		logger.info("InstallmentCollectionBancsDataEncryption.doEncryption(), clientRequest :{}", clientRequest);

		try {

			JSONObject jsonObj = new JSONObject(clientRequest);
			String dateOfBirth = jsonObj.optString("customerMobile", "");

			if (StringUtils.isNotBlank(dateOfBirth) && dateOfBirth.length() < 20) {

				ObjectNode objectNode = piiEncryption.getEmiBancsEncryptRequest(clientRequest);
				return objectNode.toString();
			}

			return clientRequest;

		} catch (Exception ex) {
			logger.error("InstallmentCollectionBancsDataEncryption.doEncryption(), message :{} - strackTrace :{}",
					ex.getMessage(), ex.getStackTrace());
			return clientRequest;
		}
	}

	private String doDecryption(String clientRequest) {

		logger.info("InstallmentCollectionBancsDataEncryption.doDecryption(), clientRequest :{}", clientRequest);

		try {

			JSONObject jsonObj = new JSONObject(clientRequest);
			String dateOfBirth = jsonObj.optString("customerMobile", "");

			if (StringUtils.isNotBlank(dateOfBirth) && dateOfBirth.length() > 20) {

				ObjectNode objectNode = piiDecryption.getEmiBancsDecryptRequest(clientRequest);
				return objectNode.toString();
			}

			return clientRequest;
		} catch (Exception ex) {
			logger.error("InstallmentCollectionBancsDataEncryption.doDecryption(), message :{} - strackTrace :{}",
					ex.getMessage(), ex.getStackTrace());
			return clientRequest;
		}
	}
}
