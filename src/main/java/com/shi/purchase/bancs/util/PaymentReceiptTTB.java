package com.shi.purchase.bancs.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ForkJoinPool;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shi.purchase.bancs.entity.PaymentLogttbEntity;
import com.shi.purchase.bancs.ploicypaymentdetails.ProccedPurchaseRequest;
import com.shi.purchase.bancs.repo.PaymentLogttbRepo;

@Service
public class PaymentReceiptTTB implements EncryptionService {
	
	private static final Logger logger = LoggerFactory.getLogger(PaymentReceiptTTB.class);
	
	private ObjectMapper mapper = new ObjectMapper();
	
	@Autowired
	private PaymentLogttbRepo paymentLogttbRepo;
	
	@Autowired
	private PIIDecryption piiDecryption;
	
	@Autowired
	private PIIEncryption piiEncryption;
	
	@Override
	public void doEncryptionOrDecryption(LocalDateTime startDate, LocalDateTime endDate, String encryptionType, int noOfThreads) {
		
		ForkJoinPool customThreadPool = new ForkJoinPool(noOfThreads);
		
		List<PaymentLogttbEntity> leadIdList = paymentLogttbRepo.findByBetweenDates(startDate, endDate);
		
		logger.info("PaymentReceiptTTB.doEncryptionOrDecryption(), startDate :{} - endDate :{} - encryptionType :{} - noOfThread :{} - objectSize :{}", startDate, endDate, encryptionType,noOfThreads, leadIdList.size());
		
		try {						
			if(!leadIdList.isEmpty()) {
				
				customThreadPool.submit(() -> leadIdList.parallelStream().forEach(paymentLogTTB -> {
					try {
						
						String clientRequest = paymentLogTTB.getClientRequest();

						if (clientRequest != null) {
						    if ("encryption".equalsIgnoreCase(encryptionType)) {
						        clientRequest = doEncryption(clientRequest);
						    } else if ("decryption".equalsIgnoreCase(encryptionType)) {
						        clientRequest = doDecryption(clientRequest);
						    }
						    
						    paymentLogTTB.setClientRequest(clientRequest);
						} else {
						    logger.warn("ClientRequest is null for leadId: {}", paymentLogTTB.getLeadId());
						}
					} catch (Exception e) {
						
						logger.error("PaymentReceiptTTB.doEncryptionOrDecryption(), leadId :{} - message :{} - strackTrace :{}",paymentLogTTB.getLeadId(),e.getMessage(),e.getStackTrace());
					}
				})).get();
			} else {
				
				logger.error("PaymentReceiptTTB.doEncryptionOrDecryption(), data size :{}",leadIdList.size());
			}
		} catch (InterruptedException | ExecutionException e) {
			
			logger.error("PaymentReceiptTTB.doEncryptionOrDecryption(), Batch process encountered an error message :{} - strackTrace :{}",e.getMessage(),e.getStackTrace());
			Thread.currentThread().interrupt();
		} finally {
			
			paymentLogttbRepo.saveAll(leadIdList);
			customThreadPool.shutdown();
		}			
	}
	
	private String doEncryption(String clientRequest) {
		
		logger.info("PaymentReceiptTTB.doEncryption(), clientRequest :{}",clientRequest);
		
		try {
			
			ProccedPurchaseRequest proccedPurchaseJsonReq = mapper.readValue(clientRequest, ProccedPurchaseRequest.class);
			
			if(StringUtils.isBlank(proccedPurchaseJsonReq.getDateOfBirth())) {
				
				proccedPurchaseJsonReq.setDateOfBirth("1990-03-26");
			}
			
			if(StringUtils.isNotBlank(proccedPurchaseJsonReq.getDateOfBirth()) && isValidDate(proccedPurchaseJsonReq.getDateOfBirth(),"yyyy-MM-dd")) {
				
				ObjectNode objectNode = piiEncryption.getPaymentClientRequestEncrptData(clientRequest);
				return objectNode.toString();
			}  
			
			return clientRequest;
			
		} catch (Exception ex) {
			logger.error("PaymentReceiptTTB.doEncryption(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return clientRequest;
		}
	}
	
	private String doDecryption(String clientRequest) {
		
		logger.info("PaymentReceiptTTB.doDecryption(), clientRequest :{}",clientRequest);
		
		try {
			
			ProccedPurchaseRequest proccedPurchaseRequest = mapper.readValue(clientRequest, ProccedPurchaseRequest.class);
			
			if(StringUtils.isNotBlank(proccedPurchaseRequest.getDateOfBirth()) && !isValidDate(proccedPurchaseRequest.getDateOfBirth(), "yyyy-MM-dd")) {
				
				ObjectNode objectNode = piiDecryption.getPaymentClientRequestDecrptData(clientRequest);
				return objectNode.toString();
			}
			
			return clientRequest;
		} catch (Exception ex) {
			logger.error("PaymentReceiptTTB.doDecryption(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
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
