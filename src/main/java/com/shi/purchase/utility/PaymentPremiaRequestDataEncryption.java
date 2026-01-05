package com.shi.purchase.utility;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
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
import com.shi.purchase.model.entity.PaymentHistory;
import com.shi.purchase.repo.PaymentRepo;

@Service
public class PaymentPremiaRequestDataEncryption implements EncryptionService {

	private static final Logger logger = LoggerFactory.getLogger(PaymentPremiaRequestDataEncryption.class);

	@Autowired
	PaymentRepo payrepo;

	@Autowired
	private PIIDecryption piiDecryption;

	@Autowired
	private PIIEncryption piiEncryption;

	@Override
	public void doEncryptionOrDecryption(LocalDateTime startDate, LocalDateTime endDate, String encryptionType,
			int noOfThreads) {

		ForkJoinPool customThreadPool = new ForkJoinPool(noOfThreads);

		List<PaymentHistory> leadIdList = payrepo.findByBetweenDates(startDate, endDate);

		logger.info(
				"PaymentHistoryPremia.doEncryptionOrDecryption(), startDate :{} - endDate :{} - encryptionType :{} - noOfThread :{} - objectSize :{}",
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
							logger.warn("ClientRequest is null for leadId: {}", paymentLogTTB.getPay_reqid());
						}
					} catch (Exception e) {

						logger.error(
								"PaymentHistoryPremia.doEncryptionOrDecryption(), leadId :{} - message :{} - strackTrace :{}",
								paymentLogTTB.getPay_reqid(), e.getMessage(), e.getStackTrace());
					}
				})).get();
			} else {

				logger.error("PaymentHistoryPremia.doEncryptionOrDecryption(), data size :{}", leadIdList.size());
			}
		} catch (InterruptedException | ExecutionException e) {

			logger.error(
					"PaymentHistoryPremia.doEncryptionOrDecryption(), Batch process encountered an error message :{} - strackTrace :{}",
					e.getMessage(), e.getStackTrace());
			Thread.currentThread().interrupt();
		} finally {

			payrepo.saveAll(leadIdList);
			customThreadPool.shutdown();
		}
	}

	private String doEncryption(String clientRequest) {

		logger.info("PaymentHistoryPremia.doEncryption(), clientRequest :{}", clientRequest);

		try {

			JSONObject jsonObj = new JSONObject(clientRequest);
			JSONObject objETT = jsonObj.getJSONObject("instantBuyInfo");
			String dateOfBirth = objETT.optString("dateOfBirth", "");
			
			if(StringUtils.isBlank(dateOfBirth)) {
				dateOfBirth = "09/09/1990";
			}

			if (StringUtils.isNotBlank(dateOfBirth) && isValidDate(dateOfBirth, "dd/MM/yyyy")) {

				ObjectNode objectNode = piiEncryption.getPaymentClientRequestEncrptDataPremia(clientRequest);
				return objectNode.toString();
			}

			return clientRequest;

		} catch (Exception ex) {
			logger.error("PaymentHistoryPremia.doEncryption(), message :{} - strackTrace :{}", ex.getMessage(),
					ex.getStackTrace());
			return clientRequest;
		}
	}

	private String doDecryption(String clientRequest) {

		logger.info("PaymentHistoryPremia.doDecryption(), clientRequest :{}", clientRequest);

		try {

			JSONObject jsonObj = new JSONObject(clientRequest);
			JSONObject objETT = jsonObj.getJSONObject("instantBuyInfo");
			String dateOfBirth = objETT.optString("dateOfBirth", "");

			if (StringUtils.isNotBlank(dateOfBirth) && !isValidDate(dateOfBirth, "dd/MM/yyyy")) {

				ObjectNode objectNode = piiDecryption.getPaymentClientRequestDecrptDataPremia(clientRequest);
				return objectNode.toString();
			}

			return clientRequest;
		} catch (Exception ex) {
			logger.error("PaymentHistoryPremia.doDecryption(), message :{} - strackTrace :{}", ex.getMessage(),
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
