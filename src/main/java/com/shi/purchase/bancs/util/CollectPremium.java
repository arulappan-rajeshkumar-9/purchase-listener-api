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
import com.shi.purchase.bancs.entity.CollectPremiumEntity;
import com.shi.purchase.bancs.ploicypaymentdetails.ProccedPurchaseRequest;
import com.shi.purchase.bancs.repo.CollectPremiunRepo;

@Service
public class CollectPremium implements EncryptionService {
	
	private static final Logger logger = LoggerFactory.getLogger(CollectPremium.class);
	
	private ObjectMapper mapper = new ObjectMapper();
	
	@Autowired
	private CollectPremiunRepo collectPremiunRepo;
	
	@Autowired
	private PIIDecryption piiDecryption;
	
	@Autowired
	private PIIEncryption piiEncryption;
	
	@Override
	public void doEncryptionOrDecryption(LocalDateTime startDate, LocalDateTime endDate, String encryptionType, int noOfThreads) {
		
		ForkJoinPool customThreadPool = new ForkJoinPool(noOfThreads);
		List<CollectPremiumEntity> leadIdList = collectPremiunRepo.findByBetweenDates(startDate, endDate);
		
		logger.info("CollectPremium.doEncryptionOrDecryption(), startDate :{} - endDate :{} - encryptionType :{} - noOfThreads :{} - objectSize :{}", startDate, endDate,encryptionType,noOfThreads,leadIdList.size());
		try {						
			if(!leadIdList.isEmpty()) {
				
				customThreadPool.submit(() -> leadIdList.parallelStream().forEach(paymentLogMTB -> {
					try {
						
						String clientRequest = paymentLogMTB.getProccedPurchaseRequest();

						if (clientRequest != null) {
						    if ("encryption".equalsIgnoreCase(encryptionType)) {
						        clientRequest = doEncryption(clientRequest);
						    } else if ("decryption".equalsIgnoreCase(encryptionType)) {
						        clientRequest = doDecryption(clientRequest);
						    }
						    
						    paymentLogMTB.setProccedPurchaseRequest(clientRequest);
						} else {
						    logger.warn("ClientRequest is null for leadId: {}", paymentLogMTB.getLeadId());
						}
					} catch (Exception e) {
						
						logger.error("CollectPremium.doEncryptionOrDecryption(), leadId :{} - message :{} - strackTrace :{}",paymentLogMTB.getLeadId(),e.getMessage(),e.getStackTrace());
					}
				})).get();
			} else {
				
				logger.error("CollectPremium.doEncryptionOrDecryption(), data size :{}",leadIdList.size());
			}
		} catch (InterruptedException | ExecutionException e) {
			
			logger.error("CollectPremium.doEncryptionOrDecryption(), Batch process encountered an error message :{} - strackTrace :{}",e.getMessage(),e.getStackTrace());
			Thread.currentThread().interrupt();
		} finally {
			
			collectPremiunRepo.saveAll(leadIdList);
			customThreadPool.shutdown();
		}			
	}
	
	private String doEncryption(String clientRequest) {
		
		logger.info("CollectPremium.doEncryption(), clientRequest :{}",clientRequest);
		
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
			logger.error("CollectPremium.doEncryption(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return clientRequest;
		}
	}
	
	private String doDecryption(String clientRequest) {
		
		logger.info("CollectPremium.doDecryption(), clientRequest :{}",clientRequest);
		
		try {
			
			ProccedPurchaseRequest proccedPurchaseRequest = mapper.readValue(clientRequest, ProccedPurchaseRequest.class);
			
			if(StringUtils.isNotBlank(proccedPurchaseRequest.getDateOfBirth()) && !isValidDate(proccedPurchaseRequest.getDateOfBirth(), "yyyy-MM-dd")) {
				
				ObjectNode objectNode = piiDecryption.getPaymentClientRequestDecrptData(clientRequest);
				return objectNode.toString();
			}
			
			return clientRequest;
		} catch (Exception ex) {
			logger.error("CollectPremium.doDecryption(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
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
