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
import com.shi.purchase.bancs.entity.CancelEmiEntity;
import com.shi.purchase.bancs.repo.CancelEmiRestoreRepo;
import com.shi.purchase.bancs.util.EncryptionService;
import com.shi.purchase.bancs.util.PIIDecryption;
import com.shi.purchase.bancs.util.PIIEncryption;

@Service
public class CancelEMIRestoreBancsDataEncryption implements EncryptionService {

	private static final Logger logger = LoggerFactory.getLogger(CancelEMIRestoreBancsDataEncryption.class);

	@Autowired
	CancelEmiRestoreRepo cancelEmiRestoreRepo;

	@Autowired
	private PIIDecryption piiDecryption;

	@Autowired
	private PIIEncryption piiEncryption;

	@Override
	public void doEncryptionOrDecryption(LocalDateTime startDate, LocalDateTime endDate, String encryptionType,
			int noOfThreads) {

		ForkJoinPool customThreadPool = new ForkJoinPool(noOfThreads);

		List<CancelEmiEntity> leadIdList = cancelEmiRestoreRepo.findByBetweenDates(startDate, endDate);

		logger.info(
				"CancelEMIRestoreBancsDataEncryption.doEncryptionOrDecryption(), startDate :{} - endDate :{} - encryptionType :{} - noOfThread :{} - objectSize :{}",
				startDate, endDate, encryptionType, noOfThreads, leadIdList.size());

		try {
			if (!leadIdList.isEmpty()) {

				customThreadPool.submit(() -> leadIdList.parallelStream().forEach(paymentLogTTB -> {
					try {

						String clientRequest = paymentLogTTB.getRequestPayload();
						String emiBancsRequest = paymentLogTTB.getUpdatedReq();

						if (clientRequest != null) {
							if ("encryption".equalsIgnoreCase(encryptionType)) {
								clientRequest = doEncryption(clientRequest);
								emiBancsRequest = doEncryptionEmibancsReq(emiBancsRequest);
							} else if ("decryption".equalsIgnoreCase(encryptionType)) {
								clientRequest = doDecryption(clientRequest);
								emiBancsRequest = doDecryptionEmibancsReq(emiBancsRequest);
							}

							paymentLogTTB.setRequestPayload(clientRequest);
							paymentLogTTB.setUpdatedReq(emiBancsRequest);
						} else {
							logger.warn("CancelEMIRestoreBancsDataEncryption is null for leadId: {}",
									paymentLogTTB.getId());
						}
					} catch (Exception e) {

						logger.error(
								"CancelEMIRestoreBancsDataEncryption.doEncryptionOrDecryption(), leadId :{} - message :{} - strackTrace :{}",
								paymentLogTTB.getId(), e.getMessage(), e.getStackTrace());
					}
				})).get();
			} else {

				logger.error("CancelEMIRestoreBancsDataEncryption.doEncryptionOrDecryption(), data size :{}",
						leadIdList.size());
			}
		} catch (InterruptedException | ExecutionException e) {

			logger.error(
					"CancelEMIRestoreBancsDataEncryption.doEncryptionOrDecryption(), Batch process encountered an error message :{} - strackTrace :{}",
					e.getMessage(), e.getStackTrace());
			Thread.currentThread().interrupt();
		} finally {

			cancelEmiRestoreRepo.saveAll(leadIdList);
			customThreadPool.shutdown();
		}
	}

	private String doEncryption(String clientRequest) {

		logger.info("CancelEMIRestoreBancsDataEncryption.doEncryption(), clientRequest :{}", clientRequest);

		try {

			JSONObject jsonObj = new JSONObject(clientRequest);
			String dateOfBirth = jsonObj.optString("customerMobile", "");

			if (StringUtils.isNotBlank(dateOfBirth) && dateOfBirth.length() < 20) {

				ObjectNode objectNode = piiEncryption.getEmiBancsEncryptRequest(clientRequest);
				return objectNode.toString();
			}

			return clientRequest;

		} catch (Exception ex) {
			logger.error("CancelEMIRestoreBancsDataEncryption.doEncryption(), message :{} - strackTrace :{}",
					ex.getMessage(), ex.getStackTrace());
			return clientRequest;
		}
	}

	private String doDecryption(String clientRequest) {

		logger.info("CancelEMIRestoreBancsDataEncryption.doDecryption(), clientRequest :{}", clientRequest);

		try {

			JSONObject jsonObj = new JSONObject(clientRequest);
			String dateOfBirth = jsonObj.optString("customerMobile", "");

			if (StringUtils.isNotBlank(dateOfBirth) && dateOfBirth.length() > 20) {

				ObjectNode objectNode = piiDecryption.getEmiBancsDecryptRequest(clientRequest);
				return objectNode.toString();
			}

			return clientRequest;
		} catch (Exception ex) {
			logger.error("CancelEMIRestoreBancsDataEncryption.doDecryption(), message :{} - strackTrace :{}",
					ex.getMessage(), ex.getStackTrace());
			return clientRequest;
		}
	}

	private String doEncryptionEmibancsReq(String clientRequest) {

		logger.info("InstallmentFailureDataEncryption.doEncryption(), clientRequest :{}", clientRequest);

		try {

			JSONObject jsonObj = new JSONObject(clientRequest);
			String dateOfBirth = jsonObj.optString("customerMobile", "");

			if (StringUtils.isNotBlank(dateOfBirth) && dateOfBirth.length() < 20) {

				ObjectNode objectNode = piiEncryption.getEmiBancsEncryptRequest(clientRequest);
				return objectNode.toString();
			}

			return clientRequest;

		} catch (Exception ex) {
			logger.error("InstallmentFailureDataEncryption.doEncryption(), message :{} - strackTrace :{}",
					ex.getMessage(), ex.getStackTrace());
			return clientRequest;
		}
	}

	private String doDecryptionEmibancsReq(String clientRequest) {

		logger.info("InstallmentFailureDataEncryption.doDecryption(), clientRequest :{}", clientRequest);

		try {

			JSONObject jsonObj = new JSONObject(clientRequest);
			String dateOfBirth = jsonObj.optString("customerMobile", "");

			if (StringUtils.isNotBlank(dateOfBirth) && dateOfBirth.length() > 20) {

				ObjectNode objectNode = piiDecryption.getEmiBancsDecryptRequest(clientRequest);
				return objectNode.toString();
			}

			return clientRequest;
		} catch (Exception ex) {
			logger.error("InstallmentFailureDataEncryption.doDecryption(), message :{} - strackTrace :{}",
					ex.getMessage(), ex.getStackTrace());
			return clientRequest;
		}
	}
}
