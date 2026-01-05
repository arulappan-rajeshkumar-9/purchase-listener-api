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
import com.shi.purchase.model.entity.PaymentRequestURLGenerate;
import com.shi.purchase.repo.PayURLRepo;

@Service
public class PaymentClientRequestDataEncryption implements EncryptionService {

	private static final Logger logger = LoggerFactory.getLogger(PaymentClientRequestDataEncryption.class);

	@Autowired
	PayURLRepo urlRepo;

	@Autowired
	private PIIDecryption piiDecryption;

	@Autowired
	private PIIEncryption piiEncryption;

	@Override
	public void doEncryptionOrDecryption(LocalDateTime startDate, LocalDateTime endDate, String encryptionType,
			int noOfThreads) {

		ForkJoinPool customThreadPool = new ForkJoinPool(noOfThreads);

		List<PaymentRequestURLGenerate> leadIdList = urlRepo.findByBetweenDates(startDate, endDate);

		logger.info(
				"PaymentRequestDetPremia.doEncryptionOrDecryption(), startDate :{} - endDate :{} - encryptionType :{} - noOfThread :{} - objectSize :{}",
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
							logger.warn("PaymentRequestDetPremia is null for leadId: {}", paymentLogTTB.getLeadId());
						}
					} catch (Exception e) {

						logger.error(
								"PaymentRequestDetPremia.doEncryptionOrDecryption(), leadId :{} - message :{} - strackTrace :{}",
								paymentLogTTB.getLeadId(), e.getMessage(), e.getStackTrace());
					}
				})).get();
			} else {

				logger.error("PaymentRequestDetPremia.doEncryptionOrDecryption(), data size :{}", leadIdList.size());
			}
		} catch (InterruptedException | ExecutionException e) {

			logger.error(
					"PaymentRequestDetPremia.doEncryptionOrDecryption(), Batch process encountered an error message :{} - strackTrace :{}",
					e.getMessage(), e.getStackTrace());
			Thread.currentThread().interrupt();
		} finally {

			urlRepo.saveAll(leadIdList);
			customThreadPool.shutdown();
		}
	}

	private String doEncryption(String clientRequest) {

		logger.info("PaymentRequestDetPremia.doEncryption(), clientRequest :{}", clientRequest);

		try {

			JSONObject jsonObj = new JSONObject(clientRequest);
			String dateOfBirth = jsonObj.optString("dateOfBirth", "");
			
			if(StringUtils.isBlank(dateOfBirth)) {
				dateOfBirth = "09/09/1990";
			}

			if (StringUtils.isNotBlank(dateOfBirth) && isValidDate(dateOfBirth, "dd/MM/yyyy")) {

				ObjectNode objectNode = piiEncryption.getPaymentClientRequestEncrptData(clientRequest);
				return objectNode.toString();
			}

			return clientRequest;

		} catch (Exception ex) {
			logger.error("PaymentRequestDetPremia.doEncryption(), message :{} - strackTrace :{}", ex.getMessage(),
					ex.getStackTrace());
			return clientRequest;
		}
	}

	private String doDecryption(String clientRequest) {

		logger.info("PaymentRequestDetPremia.doDecryption(), clientRequest :{}", clientRequest);

		try {

			JSONObject jsonObj = new JSONObject(clientRequest);
			JSONObject objETT = jsonObj.getJSONObject("instantBuyInfo");
			String dateOfBirth = objETT.optString("dateOfBirth", "");

			if (StringUtils.isNotBlank(dateOfBirth) && !isValidDate(dateOfBirth, "dd/MM/yyyy")) {

				ObjectNode objectNode = piiDecryption.getPaymentClientRequestDecrptData(clientRequest);
				return objectNode.toString();
			}

			return clientRequest;
		} catch (Exception ex) {
			logger.error("PaymentRequestDetPremia.doDecryption(), message :{} - strackTrace :{}", ex.getMessage(),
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
