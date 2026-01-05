package com.shi.purchase.bancs.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;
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
import com.shi.purchase.bancs.entity.CKYResponseEntity;
import com.shi.purchase.bancs.repo.CkycResponseRepo;

@Service
public class CkycResponseService implements EncryptionService {
	
	private static final Logger logger = LoggerFactory.getLogger(CkycResponseService.class);
	
	@Autowired
	private CkycResponseRepo ckycResponseRepo;
	
	@Autowired
	private PIIDecryption piiDecryption;
	
	@Autowired
	private PIIEncryption piiEncryption;
	
	@Override
	public void doEncryptionOrDecryption(LocalDateTime startDate, LocalDateTime endDate, String encryptionType, int noOfThreads) {
		
		ForkJoinPool customThreadPool = new ForkJoinPool(noOfThreads);
		List<CKYResponseEntity> leadIdList = ckycResponseRepo.findByBetweenDates(startDate, endDate);
		
		logger.info("CkycResponseService.doEncryptionOrDecryption(), startDate :{} - endDate :{} - encryptionType :{} - noOfThreads :{} - objectSize :{}", startDate, endDate, encryptionType,noOfThreads,leadIdList.size());
		try {						
			if(!leadIdList.isEmpty()) {
				
				customThreadPool.submit(() -> leadIdList.parallelStream().forEach(ckycCoreResponse -> {
					try {
						
						String response = ckycCoreResponse.getResponse();
						
						String coreResponse = ckycCoreResponse.getCkycCoreResponse();

						if ("encryption".equalsIgnoreCase(encryptionType)) {
							
							response = StringUtils.isNotBlank(response) ? doEncryption(response) : response;
							coreResponse = StringUtils.isNotBlank(coreResponse) ? doEncryptionCkycCoreResponse(coreResponse) : coreResponse;
						} else if ("decryption".equalsIgnoreCase(encryptionType)) {
							
							response = StringUtils.isNotBlank(response) ? doDecryption(response) : response;
							coreResponse = StringUtils.isNotBlank(coreResponse) ? doDecryptionCkycCoreResponse(coreResponse) : coreResponse;
						}
						    
						ckycCoreResponse.setResponse(response);
						ckycCoreResponse.setCkycCoreResponse(coreResponse);	
					} catch (Exception e) {
						
						logger.error("CkycResponseService.doEncryptionOrDecryption(), ckycRefIdl :{} - message :{} - strackTrace :{}",ckycCoreResponse.getCkycRefIdl(),e.getMessage(),e.getStackTrace());
					}
				})).get();
			} else {
				
				logger.error("CkycResponseService.doEncryptionOrDecryption(), data size :{}",leadIdList.size());
			}
		} catch (InterruptedException | ExecutionException e) {
			
			logger.error("CkycResponseService.doEncryptionOrDecryption(), Batch process encountered an error message :{} - strackTrace :{}",e.getMessage(),e.getStackTrace());
			Thread.currentThread().interrupt();
		} finally {
			
			ckycResponseRepo.saveAll(leadIdList);
			customThreadPool.shutdown();
		}			
	}
	
	private String doEncryption(String response) {
		
//		logger.info("CkycResponseService.doEncryption(), clientRequest :{}",clientRequest);
		
		try {
			
			JSONObject responseData = new JSONObject(response);
			
			JSONObject ckycDetails = responseData.optJSONObject("CKYCDetails");
			
			if(!ckycDetails.isEmpty()) {
				
				JSONObject personalDetails = ckycDetails.optJSONObject("personalDetails");
				
				if(!personalDetails.isEmpty()) {
					
					String dateOfBirth = personalDetails.optString("dob");
					
					if(StringUtils.isNotBlank(dateOfBirth) && isValidDate(dateOfBirth, "dd-MM-yyyy")) {
						
						ObjectNode objectNode = piiEncryption.getCkycResponseEncrptData(response);
						return objectNode.toString();
					} 
				} 
			}
			
			return response;			
		} catch (Exception ex) {
			
			logger.error("CkycResponseService.doEncryption(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return response;
		}
	}
	
	private String doEncryptionCkycCoreResponse(String ckycCoreResponse) {
		
//		logger.info("CkycResponseService.doEncryptionCkycCoreResponse(), ckycCoreResponse :{}",ckycCoreResponse);
		
		try {
			
			JSONObject responseData = new JSONObject(ckycCoreResponse);
			
			JSONArray results = responseData.optJSONArray("results");
			
			if(!results.isEmpty() && Objects.nonNull(results.get(0))) {
				
				JSONObject result = (JSONObject) results.get(0);
				
				if(!result.isEmpty()) {
					
					JSONObject response = result.optJSONObject("responseData");
					
					if(!response.isEmpty()) {
					
						JSONObject personalDetails = response.optJSONObject("personalDetails");
						
						if(!personalDetails.isEmpty()) {
							
							String dateOfBirth = personalDetails.optString("dob");
							
							if(StringUtils.isNotBlank(dateOfBirth) && isValidDate(dateOfBirth, "dd-MM-yyyy")) {
								
								ObjectNode objectNode = piiEncryption.getCkycCoreResponseEncrptData(ckycCoreResponse);
								return objectNode.toString();
							} 
						} 
					}
				} 
			} 
			return ckycCoreResponse;
		} catch (Exception ex) {
			
			logger.error("CkycResponseService.doEncryptionCkycCoreResponse(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return ckycCoreResponse;
		}
	}
	
	private String doDecryption(String response) {
		
//		logger.info("CkycResponseService.doDecryption(), clientRequest :{}",clientRequest);
		
		try {
			
			JSONObject responseData = new JSONObject(response);
			
			JSONObject ckycDetails = responseData.optJSONObject("CKYCDetails");
			
			if(!ckycDetails.isEmpty()) {
				
				JSONObject personalDetails = ckycDetails.optJSONObject("personalDetails");
				
				if(!personalDetails.isEmpty()) {
					
					String dateOfBirth = personalDetails.optString("dob");
					
					if(StringUtils.isNotBlank(dateOfBirth) && !isValidDate(dateOfBirth, "dd-MM-yyyy")) {
						
						ObjectNode objectNode = piiDecryption.getCkycResponseDecryptData(response);
						return objectNode.toString();
					} 
				} 
			}
			
			return response;			
		} catch (Exception ex) {
			
			logger.error("CkycResponseService.doDecryption(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return response;
		}
	}
	
	private String doDecryptionCkycCoreResponse(String ckycCoreResponse) {
		
//		logger.info("CkycResponseService.doDecryptionCkycCoreResponse(), ckycCoreResponse :{}",ckycCoreResponse);
		
		try {
			
			JSONObject responseData = new JSONObject(ckycCoreResponse);
			
			JSONArray results = responseData.optJSONArray("results");
			
			if(!results.isEmpty() && Objects.nonNull(results.get(0))) {
				
				JSONObject result = (JSONObject) results.get(0);
				
				if(!result.isEmpty()) {
					
					JSONObject response = result.optJSONObject("responseData");
					
					if(!response.isEmpty()) {
					
						JSONObject personalDetails = response.optJSONObject("personalDetails");
						
						if(!personalDetails.isEmpty()) {
							
							String dateOfBirth = personalDetails.optString("dob");
							
							if(StringUtils.isNotBlank(dateOfBirth) && !isValidDate(dateOfBirth, "dd-MM-yyyy")) {
								
								ObjectNode objectNode = piiDecryption.getCkycCoreResponseDecryptData(ckycCoreResponse);
								return objectNode.toString();
							} 
						} 
					}
				} 
			} 
			return ckycCoreResponse;
		} catch (Exception ex) {
			
			logger.error("CkycResponseService.doDecryptionCkycCoreResponse(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return ckycCoreResponse;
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
