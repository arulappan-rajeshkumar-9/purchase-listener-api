package com.shi.purchase.bancs.util;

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
import com.shi.purchase.bancs.entity.CreatParyEntity;
import com.shi.purchase.bancs.repo.CreatePartyRepo;

@Service
public class PartyDetails implements EncryptionService {
	
	private static final Logger logger = LoggerFactory.getLogger(PartyDetails.class);
	
	@Autowired
	private CreatePartyRepo createPartyRepo;
	
	@Autowired
	private PIIDecryption piiDecryption;
	
	@Autowired
	private PIIEncryption piiEncryption;
	
	@Override
	public void doEncryptionOrDecryption(LocalDateTime startDate, LocalDateTime endDate, String encryptionType, int noOfThreads) {
		
		ForkJoinPool customThreadPool = new ForkJoinPool(noOfThreads);
		List<CreatParyEntity> leadIdList = createPartyRepo.findByBetweenDates(startDate, endDate);
		
		logger.info("PartyDetails.doEncryptionOrDecryption(), startDate :{} - endDate :{} - encryptionType :{} - noOfThreads :{} - objectSize :{}", startDate, endDate, encryptionType,noOfThreads,leadIdList.size());
		try {						
			if(!leadIdList.isEmpty()) {
				
				customThreadPool.submit(() -> leadIdList.parallelStream().forEach(createParty -> {
					try {
						
						String coreRequest = createParty.getCoreRequest();

						if (coreRequest != null) {
						    if ("encryption".equalsIgnoreCase(encryptionType)) {
						    	coreRequest = doEncryption(coreRequest);
						    } else if ("decryption".equalsIgnoreCase(encryptionType)) {
						    	coreRequest = doDecryption(coreRequest);
						    }
						    
						    createParty.setCoreRequest(coreRequest);
						} else {
							
						    logger.warn("CoreRequest is null for leadId: {}", createParty.getLeadId());
						}
					} catch (Exception e) {
						
						logger.error("PartyDetails.doEncryptionOrDecryption(), leadId :{} - message :{} - strackTrace :{}",createParty.getLeadId(),e.getMessage(),e.getStackTrace());
					}
				})).get();
			} else {
				
				logger.error("PartyDetails.doEncryptionOrDecryption(), data size :{}",leadIdList.size());
			}
		} catch (InterruptedException | ExecutionException e) {
			
			logger.error("PartyDetails.doEncryptionOrDecryption(), Batch process encountered an error message :{} - strackTrace :{}",e.getMessage(),e.getStackTrace());
			Thread.currentThread().interrupt();
		} finally {
			
			createPartyRepo.saveAll(leadIdList);
			customThreadPool.shutdown();
		}			
	}
	
	private String doEncryption(String coreRequest) {
		
		logger.info("PartyDetails.doEncryption(), coreRequest :{}",coreRequest);
		
		try {
			
			JSONObject coreRequestObject = new JSONObject(coreRequest);
			String dateOfBirth = coreRequestObject.optString("dateOfBirth", "");
			
			if(StringUtils.isNotBlank(dateOfBirth) && (isValidDate(dateOfBirth, "dd-MM-yyyy") || isValidDate(dateOfBirth, "dd/MM/yyyy"))) {
				
				ObjectNode objectNode = piiEncryption.getPartyDetailsCoreRequestEncrptData(coreRequest);
				return objectNode.toString();
			}
			
			return coreRequest;
			
		} catch (Exception ex) {
			
			logger.error("PartyDetails.doEncryption(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return coreRequest;
		}
	}
	
	private String doDecryption(String coreRequest) {
		
		logger.info("PartyDetails.doDecryption(), coreRequest :{}",coreRequest);
		
		try {
			
			JSONObject coreRequestObject = new JSONObject(coreRequest);
			String dateOfBirth = coreRequestObject.optString("dateOfBirth", "");
			
			if(StringUtils.isNotBlank(dateOfBirth) && !(isValidDate(dateOfBirth, "dd-MM-yyyy") || isValidDate(dateOfBirth, "dd/MM/yyyy"))) {
				
				ObjectNode objectNode = piiDecryption.getPartyDetailsCoreRequestDecrptData(coreRequest);
				return objectNode.toString();
			}
			
			return coreRequest;
		} catch (Exception ex) {
			
			logger.error("PartyDetails.doDecryption(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return coreRequest;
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
