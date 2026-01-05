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
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.repo.ProposalNumberStatusRepo;

@Service
public class ProposalNumberStatusService implements EncryptionService {
	
	private static final Logger logger = LoggerFactory.getLogger(ProposalNumberStatusService.class);
	
	private ObjectMapper mapper = new ObjectMapper();
	
	@Autowired
	private ProposalNumberStatusRepo proposalNumberStatusRepo;
	
	@Autowired
	private PIIDecryption piiDecryption;
	
	@Autowired
	private PIIEncryption piiEncryption;
	
	@Override
	public void doEncryptionOrDecryption(LocalDateTime startDate, LocalDateTime endDate, String encryptionType, int noOfThreads) {
		
		ForkJoinPool customThreadPool = new ForkJoinPool(noOfThreads);
		List<com.shi.purchase.bancs.entity.ProposalNumberStatus> leadIdList = proposalNumberStatusRepo.findByBetweenDates(startDate, endDate);
		
		logger.info("ProposalNumberStatusService.doEncryptionOrDecryption(), startDate :{} - endDate :{} - encryptionType :{} - noOfThreads :{} - objectSize :{}", startDate, endDate,encryptionType,noOfThreads,leadIdList.size());
		try {						
			if(!leadIdList.isEmpty()) {
				
				customThreadPool.submit(() -> leadIdList.parallelStream().forEach(proposalNumberStatus -> {
					try {
						
						String clientRequest = proposalNumberStatus.getGenerateProposalClientRequest();

						if ("encryption".equalsIgnoreCase(encryptionType)) {
							
							clientRequest = StringUtils.isNotBlank(clientRequest) ? doEncryption(clientRequest) : clientRequest;						   
						} else if ("decryption".equalsIgnoreCase(encryptionType)) {
							
							clientRequest = StringUtils.isNotBlank(clientRequest) ? doDecryption(clientRequest) : clientRequest;							
						}
						    
						proposalNumberStatus.setGenerateProposalClientRequest(clientRequest);						
					} catch (Exception e) {
						
						logger.error("ProposalNumberStatusService.doEncryptionOrDecryption(), leadId :{} - message :{} - strackTrace :{}",proposalNumberStatus.getLeadId(),e.getMessage(),e.getStackTrace());
					}
				})).get();
			} else {
				
				logger.error("ProposalNumberStatusService.doEncryptionOrDecryption(), data size :{}",leadIdList.size());
			}
		} catch (InterruptedException | ExecutionException e) {
			
			logger.error("ProposalNumberStatusService.doEncryptionOrDecryption(), Batch process encountered an error message :{} - strackTrace :{}",e.getMessage(),e.getStackTrace());
			Thread.currentThread().interrupt();
		} finally {
			
			proposalNumberStatusRepo.saveAll(leadIdList);
			customThreadPool.shutdown();
		}			
	}
	
	private String doEncryption(String clientRequest) {
		
		logger.info("ProposalNumberStatusService.doEncryption(), clientRequest :{}",clientRequest);
		
		try {
			
			ClientRequestRoot clientobject = mapper.readValue(clientRequest, ClientRequestRoot.class);
			
			String dateOfBirth = clientobject.getObjPolicyEntryETT().getDateOfBirth();
			
			if(StringUtils.isNotBlank(dateOfBirth) && isValidDate(dateOfBirth, "dd/MM/yyyy")) {
				
				ObjectNode objectNode = piiEncryption.getGenerateProposalClientRequestEncrptData(clientRequest);
				return objectNode.toString();
			}
			
			return clientRequest;
			
		} catch (Exception ex) {
			
			logger.error("ProposalNumberStatusService.doEncryption(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return clientRequest;
		}
	}
	
	private String doDecryption(String clientRequest) {
		
		logger.info("ProposalNumberStatusService.doDecryption(), clientRequest :{}",clientRequest);
		
		try {
			
			ClientRequestRoot clientobject = mapper.readValue(clientRequest, ClientRequestRoot.class);
			
			String dateOfBirth = clientobject.getObjPolicyEntryETT().getDateOfBirth();
			
			if(StringUtils.isNotBlank(dateOfBirth) && !isValidDate(dateOfBirth, "dd/MM/yyyy")) {
				
				ObjectNode objectNode = piiDecryption.getGenerateProposalClientRequestDecrptData(clientRequest);
				return objectNode.toString();
			}
			
			return clientRequest;
			
		} catch (Exception ex) {
			
			logger.error("ProposalNumberStatusService.doDecryption(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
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
