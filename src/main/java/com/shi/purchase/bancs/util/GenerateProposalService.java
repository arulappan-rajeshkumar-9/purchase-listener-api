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
import com.shi.purchase.bancs.apiDto.PolicyGenerationRoot;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;

@Service
public class GenerateProposalService implements EncryptionService {
	
	private static final Logger logger = LoggerFactory.getLogger(GenerateProposalService.class);
	
	private ObjectMapper mapper = new ObjectMapper();
	
	@Autowired
	private GenerateProposalRepo generateProposalRepo;
	
	@Autowired
	private PIIDecryption piiDecryption;
	
	@Autowired
	private PIIEncryption piiEncryption;
	
	@Override
	public void doEncryptionOrDecryption(LocalDateTime startDate, LocalDateTime endDate, String encryptionType, int noOfThreads) {
		
		ForkJoinPool customThreadPool = new ForkJoinPool(noOfThreads);
		List<GenerateProposalEntity> leadIdList = generateProposalRepo.findByBetweenDates(startDate, endDate);
		
		logger.info("GenerateProposalService.doEncryptionOrDecryption(), startDate :{} - endDate :{} - encryptionType :{} - noOfThreads :{} - objectSize :{}", startDate, endDate,encryptionType,noOfThreads,leadIdList.size());
		try {						
			if(!leadIdList.isEmpty()) {
				
				customThreadPool.submit(() -> leadIdList.parallelStream().forEach(generateProposal -> {
					try {
						
						String clientRequest = generateProposal.getClientRequest();
						
						String coreRequest = generateProposal.getCoreRequest();

						if ("encryption".equalsIgnoreCase(encryptionType)) {
							
							clientRequest = StringUtils.isNotBlank(clientRequest) ? doEncryption(clientRequest) : clientRequest;
						    coreRequest = StringUtils.isNotBlank(coreRequest) ? doEncryptionCoreRequest(coreRequest) : coreRequest;
						} else if ("decryption".equalsIgnoreCase(encryptionType)) {
							
							clientRequest = StringUtils.isNotBlank(clientRequest) ? doDecryption(clientRequest) : clientRequest;
							coreRequest = StringUtils.isNotBlank(coreRequest) ? doDecryptionCoreRequest(coreRequest) : coreRequest;
						}
						    
						generateProposal.setClientRequest(clientRequest);
						generateProposal.setCoreRequest(coreRequest);						
					} catch (Exception e) {
						
						logger.error("GenerateProposalService.doEncryptionOrDecryption(), leadId :{} - message :{} - strackTrace :{}",generateProposal.getLeadId(),e.getMessage(),e.getStackTrace());
					}
				})).get();
			} else {
				
				logger.error("GenerateProposalService.doEncryptionOrDecryption(), data size :{}",leadIdList.size());
			}
		} catch (InterruptedException | ExecutionException e) {
			
			logger.error("GenerateProposalService.doEncryptionOrDecryption(), Batch process encountered an error message :{} - strackTrace :{}",e.getMessage(),e.getStackTrace());
			Thread.currentThread().interrupt();
		} finally {
			
			generateProposalRepo.saveAll(leadIdList);
			customThreadPool.shutdown();
		}			
	}
	
	private String doEncryption(String clientRequest) {
		
//		logger.info("GenerateProposalService.doEncryption(), clientRequest :{}",clientRequest);
		
		try {
			
			ClientRequestRoot clientobject = mapper.readValue(clientRequest, ClientRequestRoot.class);
			
			String dateOfBirth = clientobject.getObjPolicyEntryETT().getDateOfBirth();
			
			if(StringUtils.isNotBlank(dateOfBirth) && isValidDate(dateOfBirth, "dd/MM/yyyy")) {
				
				ObjectNode objectNode = piiEncryption.getGenerateProposalClientRequestEncrptData(clientRequest);
				return objectNode.toString();
			}
			
			return clientRequest;
			
		} catch (Exception ex) {
			
			logger.error("GenerateProposalService.doEncryption(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return clientRequest;
		}
	}
	
	private String doEncryptionCoreRequest(String coreRequest) {
		
		logger.info("GenerateProposalService.doEncryptionCoreRequest(), coreRequest :{}",coreRequest);
		
		try {
			
			PolicyGenerationRoot policyGenerateRoot = mapper.readValue(coreRequest, PolicyGenerationRoot.class);
			
			String dateOfBirth = policyGenerateRoot.getProposerDetails().getDateOfBirth();
			
			if(StringUtils.isNotBlank(dateOfBirth) && isValidDate(dateOfBirth, "dd/MM/yyyy")) {
				
				ObjectNode objectNode = piiEncryption.getGenerateProposalCoreRequestEncrptData(coreRequest);
				return objectNode.toString();
			}
			
			return coreRequest;
			
		} catch (Exception ex) {
			
			logger.error("GenerateProposalService.doEncryptionCoreRequest(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return coreRequest;
		}
	}
	
	private String doDecryption(String clientRequest) {
		
//		logger.info("GenerateProposalService.doDecryption(), clientRequest :{}",clientRequest);
		
		try {
			
			ClientRequestRoot clientobject = mapper.readValue(clientRequest, ClientRequestRoot.class);
			
			String dateOfBirth = clientobject.getObjPolicyEntryETT().getDateOfBirth();
			
			if(StringUtils.isNotBlank(dateOfBirth) && !isValidDate(dateOfBirth, "dd/MM/yyyy")) {
				
				ObjectNode objectNode = piiDecryption.getGenerateProposalClientRequestDecrptData(clientRequest);
				return objectNode.toString();
			}
			
			return clientRequest;
			
		} catch (Exception ex) {
			
			logger.error("GenerateProposalService.doDecryption(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return clientRequest;
		}
	}
	
	private String doDecryptionCoreRequest(String coreRequest) {
		
		logger.info("GenerateProposalService.doDecryptionCoreRequest(), coreRequest :{}",coreRequest);
		
		try {
			
			PolicyGenerationRoot policyGenerateRoot = mapper.readValue(coreRequest, PolicyGenerationRoot.class);
			
			String dateOfBirth = policyGenerateRoot.getProposerDetails().getDateOfBirth();
			
			if(StringUtils.isNotBlank(dateOfBirth) && !isValidDate(dateOfBirth, "dd/MM/yyyy")) {
				
				ObjectNode objectNode = piiDecryption.getGenerateProposalCoreResponseDecrptData(coreRequest);
				return objectNode.toString();
			}
			
			return coreRequest;
			
		} catch (Exception ex) {
			
			logger.error("GenerateProposalService.doDecryptionCoreRequest(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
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
