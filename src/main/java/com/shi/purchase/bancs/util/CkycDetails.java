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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shi.purchase.bancs.ckycDto.RequestData;
import com.shi.purchase.bancs.ckycDto.RootCkyc;
import com.shi.purchase.bancs.entity.BancsCkycDetails;
import com.shi.purchase.bancs.repo.BancsCkycRepo;

@Service
public class CkycDetails implements EncryptionService {
	
	private static final Logger logger = LoggerFactory.getLogger(CkycDetails.class);
	
	private ObjectMapper mapper = new ObjectMapper();
	
	@Autowired
	private BancsCkycRepo ckycRepo;
	
	@Autowired
	private PIIDecryption piiDecryption;
	
	@Autowired
	private PIIEncryption piiEncryption;
	
	@Override
	public void doEncryptionOrDecryption(LocalDateTime startDate, LocalDateTime endDate, String encryptionType, int noOfThreads) {
		
		ForkJoinPool customThreadPool = new ForkJoinPool(noOfThreads);
		List<BancsCkycDetails> leadIdList = ckycRepo.findByBetweenDates(startDate, endDate);
		
		logger.info("CkycDetails.doEncryptionOrDecryption(), startDate :{} - endDate :{} - encryptionType :{} - noOfThreads :{} - objectSize :{}", startDate, endDate, encryptionType,noOfThreads,leadIdList.size());
		try {						
			if(!leadIdList.isEmpty()) {
				
				customThreadPool.submit(() -> leadIdList.parallelStream().forEach(ckycDetails -> {
					try {
						
						String request = ckycDetails.getRequest();

						if (request != null) {
						    if ("encryption".equalsIgnoreCase(encryptionType)) {
						    	request = doEncryption(request);
						    } else if ("decryption".equalsIgnoreCase(encryptionType)) {
						    	request = doDecryption(request);
						    }
						    
						    ckycDetails.setRequest(request);
						} else {
						    logger.warn("ClientRequest is null for leadId: {}", ckycDetails.getLeadid());
						}
					} catch (Exception e) {
						
						logger.error("CkycDetails.doEncryptionOrDecryption(), leadId :{} - message :{} - strackTrace :{}",ckycDetails.getLeadid(),e.getMessage(),e.getStackTrace());
					}
				})).get();
			} else {
				
				logger.error("CkycDetails.doEncryptionOrDecryption(), data size :{}",leadIdList.size());
			}
		} catch (InterruptedException | ExecutionException e) {
			
			logger.error("CkycDetails.doEncryptionOrDecryption(), Batch process encountered an error message :{} - strackTrace :{}",e.getMessage(),e.getStackTrace());
			Thread.currentThread().interrupt();
		} finally {
			
			ckycRepo.saveAll(leadIdList);
			customThreadPool.shutdown();
		}			
	}
	
	private String doEncryption(String request) {
		
		logger.info("CkycDetails.doEncryption(), request :{}",request);
		
		try {
			
			RootCkyc rootCkyc = mapper.readValue(request, RootCkyc.class);
			
			if(Objects.nonNull(rootCkyc) && StringUtils.isNotBlank(rootCkyc.getRequestData().getDob()) && isValidDate(rootCkyc.getRequestData().getDob(),"dd-MM-yyyy")) {
				
				ObjectNode objectNode = piiEncryption.getCkycDetailsRequestEncrptData(request);
				return objectNode.toString();
			}  
			
			return request;
			
		} catch (Exception ex) {
			logger.error("CkycDetails.doEncryption(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return request;
		}
	}
	
	private String doDecryption(String request) {
		
		logger.info("CkycDetails.doDecryption(), request :{}",request);
		
		try {
			
			RootCkyc rootCkyc = mapper.readValue(request, RootCkyc.class);
			
			if(Objects.nonNull(rootCkyc) && StringUtils.isNotBlank(rootCkyc.getRequestData().getDob()) && !isValidDate(rootCkyc.getRequestData().getDob(), "dd-MM-yyyy")) {
				
				ObjectNode objectNode = piiDecryption.getCkycDetailsRequestDecrptData(request);
				return objectNode.toString();
			}
			
			return request;
		} catch (Exception ex) {
			
			logger.error("CkycDetails.doDecryption(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return request;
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
