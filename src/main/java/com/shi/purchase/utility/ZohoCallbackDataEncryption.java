package com.shi.purchase.utility;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ForkJoinPool;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shi.purchase.bancs.entity.EmiPaymentStatusToCRM;
import com.shi.purchase.bancs.repo.EmiPaymentStatusToCRMRepo;
import com.shi.purchase.bancs.util.EncryptionService;
import com.shi.purchase.bancs.util.PIIDecryption;
import com.shi.purchase.bancs.util.PIIEncryption;

@Service
public class ZohoCallbackDataEncryption implements EncryptionService {
	
	private static final Logger logger = LoggerFactory.getLogger(ZohoCallbackDataEncryption.class);

	@Autowired
	EmiPaymentStatusToCRMRepo emiPaymentStatusToCRMRepo;

	@Autowired
	private PIIDecryption piiDecryption;

	@Autowired
	private PIIEncryption piiEncryption;

	@Override
	public void doEncryptionOrDecryption(LocalDateTime startDate, LocalDateTime endDate, String encryptionType,
			int noOfThreads) {

		ForkJoinPool customThreadPool = new ForkJoinPool(noOfThreads);

		List<EmiPaymentStatusToCRM> leadIdList = emiPaymentStatusToCRMRepo.findByBetweenDates(startDate, endDate);

		logger.info(
				"ZohoCallbackDataEncryption.doEncryptionOrDecryption(), startDate :{} - endDate :{} - encryptionType :{} - noOfThread :{} - objectSize :{}",
				startDate, endDate, encryptionType, noOfThreads, leadIdList.size());

		try {
			if (!leadIdList.isEmpty()) {

				customThreadPool.submit(() -> leadIdList.parallelStream().forEach(paymentLogTTB -> {
					try {

						String clientRequest = paymentLogTTB.getRequestPayload();
						JSONObject jsonData = new JSONObject(clientRequest);
						JSONArray jsonarray = jsonData.getJSONArray("data");
						JSONObject firstObj = jsonarray.getJSONObject(0);
						String paybyType = firstObj.optString("Payby_Type");

						if (clientRequest != null && StringUtils.isNotEmpty(paybyType)) {
							if ("encryption".equalsIgnoreCase(encryptionType)) {
								clientRequest = doEncryptionForZoho(clientRequest);
							} else if ("decryption".equalsIgnoreCase(encryptionType)) {
								clientRequest = doDecryptionForZoho(clientRequest);
							}

							paymentLogTTB.setRequestPayload(clientRequest);
						} else {
							logger.warn("ZohoCallbackDataEncryption is null for leadId: {}",
									paymentLogTTB.getId());
						}
					} catch (Exception e) {

						logger.error(
								"ZohoCallbackDataEncryption.doEncryptionOrDecryption(), leadId :{} - message :{} - strackTrace :{}",
								paymentLogTTB.getId(), e.getMessage(), e.getStackTrace());
					}
				})).get();
			} else {

				logger.error("ZohoCallbackDataEncryption.doEncryptionOrDecryption(), data size :{}",
						leadIdList.size());
			}
		} catch (InterruptedException | ExecutionException e) {

			logger.error(
					"ZohoCallbackDataEncryption.doEncryptionOrDecryption(), Batch process encountered an error message :{} - strackTrace :{}",
					e.getMessage(), e.getStackTrace());
			Thread.currentThread().interrupt();
		} finally {
			emiPaymentStatusToCRMRepo.saveAll(leadIdList);
			customThreadPool.shutdown();
		}
	}

	private String doEncryptionForZoho(String clientRequest) {

		logger.info("ZohoCallbackDataEncryption.doEncryption(), clientRequest :{}", clientRequest);

		try {
			ObjectNode objectNode = piiEncryption.getZohoCallbackEncryptRequest(clientRequest);
			return objectNode.toString();
		} catch (Exception ex) {
			logger.error("ZohoCallbackDataEncryption.doEncryption(), message :{} - strackTrace :{}",
					ex.getMessage(), ex.getStackTrace());
			return clientRequest;
		}
	}

	private String doDecryptionForZoho(String clientRequest) {

		logger.info("ZohoCallbackDataEncryption.doDecryption(), clientRequest :{}", clientRequest);

		try {
			ObjectNode objectNode = piiDecryption.getZohoCallbackRequestDecryptRequest(clientRequest);
			return objectNode.toString();
		} catch (Exception ex) {
			logger.error("ZohoCallbackDataEncryption.doDecryption(), message :{} - strackTrace :{}",
					ex.getMessage(), ex.getStackTrace());
			return clientRequest;
		}
	}

}
