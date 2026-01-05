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

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.repo.ProposalRiskScoreEntityRepo;
import com.shi.purchase.model.entity.ProposalRiskScoreEntity;

@Service
public class ProposalRiskScore implements EncryptionService {
	
	private static final Logger logger = LoggerFactory.getLogger(ProposalRiskScore.class);
	
	private ObjectMapper mapper = new ObjectMapper();
	
	@Autowired
	private ProposalRiskScoreEntityRepo proposalRiskScoreEntityRepo;
	
	@Autowired
	private PIIDecryption piiDecryption;
	
	@Autowired
	private PIIEncryption piiEncryption;
	
	@Override
	public void doEncryptionOrDecryption(LocalDateTime startDate, LocalDateTime endDate, String encryptionType, int noOfThreads) {
		
		ForkJoinPool customThreadPool = new ForkJoinPool(noOfThreads);
		List<ProposalRiskScoreEntity> leadIdList = proposalRiskScoreEntityRepo.findByBetweenDates(startDate, endDate);
		
		logger.info("ProposalRiskScore.doEncryptionOrDecryption(), startDate :{} - endDate :{} - encryptionType :{} - noOfThreads :{} - objectSize :{}", startDate, endDate, encryptionType,noOfThreads,leadIdList.size());
		try {						
			if(!leadIdList.isEmpty()) {
				
				customThreadPool.submit(() -> leadIdList.parallelStream().forEach(proposalRiskScore -> {
					try {
						
						String clientRequest = proposalRiskScore.getClientRequest();
						
						String coreRequest = proposalRiskScore.getEndpointRequest();

						if ("encryption".equalsIgnoreCase(encryptionType)) {
							
							clientRequest = StringUtils.isNotBlank(clientRequest) ? doEncryption(clientRequest) : clientRequest;
						    coreRequest = StringUtils.isNotBlank(coreRequest) ? doEncryptionCoreRequest(coreRequest) : coreRequest;
						} else if ("decryption".equalsIgnoreCase(encryptionType)) {
							
							clientRequest = StringUtils.isNotBlank(clientRequest) ? doDecryption(clientRequest) : clientRequest;
							coreRequest = StringUtils.isNotBlank(coreRequest) ? doDecryptionCoreRequest(coreRequest) : coreRequest;
						}
						    
						proposalRiskScore.setClientRequest(clientRequest);
						proposalRiskScore.setEndpointRequest(coreRequest);						
					} catch (Exception e) {
						
						logger.error("ProposalRiskScore.doEncryptionOrDecryption(), leadId :{} - message :{} - strackTrace :{}",proposalRiskScore.getLeadId(),e.getMessage(),e.getStackTrace());
					}
				})).get();
			} else {
				
				logger.error("ProposalRiskScore.doEncryptionOrDecryption(), data size :{}",leadIdList.size());
			}
		} catch (InterruptedException | ExecutionException e) {
			
			logger.error("ProposalRiskScore.doEncryptionOrDecryption(), Batch process encountered an error message :{} - strackTrace :{}",e.getMessage(),e.getStackTrace());
			Thread.currentThread().interrupt();
		} finally {
			
			proposalRiskScoreEntityRepo.saveAll(leadIdList);
			customThreadPool.shutdown();
		}			
	}
	
	private String doEncryption(String clientRequest) {
		
		logger.info("ProposalRiskScore.doEncryption(), clientRequest :{}",clientRequest);
		
		try {
			
			ClientRequestRoot clientobject = mapper.readValue(clientRequest, ClientRequestRoot.class);
			
			String dateOfBirth = clientobject.getObjPolicyEntryETT().getDateOfBirth();
			
			if(StringUtils.isNotBlank(dateOfBirth) && isValidDate(dateOfBirth, "dd/MM/yyyy")) {
				
				ObjectNode objectNode = piiEncryption.getGenerateProposalClientRequestEncrptData(clientRequest);
				return objectNode.toString();
			}
			
			return clientRequest;
			
		} catch (Exception ex) {
			
			logger.error("ProposalRiskScore.doEncryption(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return clientRequest;
		}
	}
	
	private String doEncryptionCoreRequest(String coreRequest) {
		
		logger.info("ProposalRiskScore.doEncryptionCoreRequest(), coreRequest :{}",coreRequest);
		
		try {
			
			JSONObject jsonObject = new JSONObject(coreRequest);			
			JSONObject dataObject = jsonObject.optJSONObject("data");
			String dateOfBirth = dataObject.optString("DOB", "");
			
			if(StringUtils.isNotBlank(dateOfBirth) && isValidDate(dateOfBirth, "dd-MM-yyyy")) {
				
				ObjectNode objectNode = piiEncryption.getUWRequestEncrptData(coreRequest);
				return objectNode.toString();
			}
			
			return coreRequest;
			
		} catch (Exception ex) {
			
			logger.error("ProposalRiskScore.doEncryptionCoreRequest(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return coreRequest;
		}
	}
	
	private String doDecryption(String clientRequest) {
		
		logger.info("ProposalRiskScore.doDecryption(), clientRequest :{}",clientRequest);
		
		try {
			
			ClientRequestRoot clientobject = mapper.readValue(clientRequest, ClientRequestRoot.class);
			
			String dateOfBirth = clientobject.getObjPolicyEntryETT().getDateOfBirth();
			
			if(StringUtils.isNotBlank(dateOfBirth) && !isValidDate(dateOfBirth, "dd/MM/yyyy")) {
				
				ObjectNode objectNode = piiDecryption.getGenerateProposalClientRequestDecrptData(clientRequest);
				return objectNode.toString();
			}
			
			return clientRequest;
			
		} catch (Exception ex) {
			
			logger.error("ProposalRiskScore.doDecryption(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return clientRequest;
		}
	}
	
	private String doDecryptionCoreRequest(String coreRequest) {
		
		logger.info("ProposalRiskScore.doDecryptionCoreRequest(), coreRequest :{}",coreRequest);
		
		try {
			
			JSONObject jsonObject = new JSONObject(coreRequest);			
			JSONObject dataObject = jsonObject.optJSONObject("data");
			String dateOfBirth = dataObject.optString("DOB", "");
			
			if(StringUtils.isNotBlank(dateOfBirth) && !isValidDate(dateOfBirth, "dd-MM-yyyy")) {
				
				ObjectNode objectNode = piiDecryption.getUWRequestDecryptData(coreRequest);
				return objectNode.toString();
			}
			
			return coreRequest;
			
		} catch (Exception ex) {
			
			logger.error("ProposalRiskScore.doDecryptionCoreRequest(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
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
