package com.shi.purchase.bancs.util;

import java.time.LocalDateTime;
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
import com.shi.purchase.bancs.repo.CRMRenewalPremiaRepo;
import com.shi.purchase.renewal.pojo.CRMRenewalPremiaVO;

@Service
public class RenewalPrema implements EncryptionService {

private static final Logger logger = LoggerFactory.getLogger(RenewalPrema.class);
	
	@Autowired
	private PIIDecryption piiDecryption;
	
	@Autowired
	private PIIEncryption piiEncryption;
	
	@Autowired
	private CRMRenewalPremiaRepo crmRenewalPremiaRepo;
	
	@Override
	public void doEncryptionOrDecryption(LocalDateTime startDate, LocalDateTime endDate, String encryptionType,
			int noOfThreads) {
		
		ForkJoinPool customThreadPool = new ForkJoinPool(noOfThreads);
		List<CRMRenewalPremiaVO> proposalNumberList = crmRenewalPremiaRepo.findByBetweenDates(startDate, endDate);
		
		logger.info("CRMRenewalPremiaVO.doEncryptionOrDecryption(), startDate :{} - endDate :{} - encryptionType :{} - noOfThreads :{} - objectSize :{}", startDate, endDate,encryptionType,noOfThreads,proposalNumberList.size());
		
		try {						
			if(!proposalNumberList.isEmpty()) {
				
				customThreadPool.submit(() -> proposalNumberList.parallelStream().forEach(cRMRenewalPremiaVO -> {
					try {
						
						if(StringUtils.isNotBlank(cRMRenewalPremiaVO.getSourceSystem()) && cRMRenewalPremiaVO.getSourceSystem().equalsIgnoreCase("STAR_RENEWAL")) {
							
							String policyRenewalReq = cRMRenewalPremiaVO.getPolicyRenewalReq();

							if (policyRenewalReq != null) {
							    if ("encryption".equalsIgnoreCase(encryptionType)) {
							    	policyRenewalReq = doEncryption(policyRenewalReq);
							    } else if ("decryption".equalsIgnoreCase(encryptionType)) {
							    	policyRenewalReq = doDecryption(policyRenewalReq);
							    }
							    
							    cRMRenewalPremiaVO.setPolicyRenewalReq(policyRenewalReq);
							} else {
							    logger.warn("premia policyRenewalReq is null for proposal number: {}", cRMRenewalPremiaVO.getProposalNumber());
							}
						}
						
//							String renewalDetailsRes = cRMRenewalPremiaVO.getGetrenewaldetailsRes();
//							
//							String prerenewaldtlsRes = cRMRenewalPremiaVO.getGetprerenewaldtlsRes();
//
//							if (StringUtils.isNotBlank(renewalDetailsRes)) {
//							    if ("encryption".equalsIgnoreCase(encryptionType)) {
//							    	renewalDetailsRes = piiEncryption.getEncrptData(renewalDetailsRes);
//							    } else if ("decryption".equalsIgnoreCase(encryptionType)) {
//							    	renewalDetailsRes = piiDecryption.getDecrptData(renewalDetailsRes);
//							    }
//							    
//							    cRMRenewalPremiaVO.setGetrenewaldetailsRes(renewalDetailsRes);
//							} else {
//							    logger.warn("policyRenewalReq is null for proposal number: {}", cRMRenewalPremiaVO.getProposalNumber());
//							}
//							
//							if (StringUtils.isNotBlank(prerenewaldtlsRes)) {
//							    if ("encryption".equalsIgnoreCase(encryptionType)) {
//							    	prerenewaldtlsRes = piiEncryption.getEncrptData(prerenewaldtlsRes);
//							    } else if ("decryption".equalsIgnoreCase(encryptionType)) {
//							    	prerenewaldtlsRes = piiDecryption.getDecrptData(prerenewaldtlsRes);
//							    }
//							    
//							    cRMRenewalPremiaVO.setGetprerenewaldtlsRes(prerenewaldtlsRes);
//							} else {
//							    logger.warn("policyRenewalReq is null for proposal number: {}", cRMRenewalPremiaVO.getProposalNumber());
//							}
							
					} catch (Exception e) {
						
						logger.error("CRMRenewalPremiaVO.doEncryptionOrDecryption(), proposal number :{} - message :{} - strackTrace :{}",cRMRenewalPremiaVO.getProposalNumber(),e.getMessage(),e.getStackTrace());
					}
				})).get();
			} else {
				
				logger.error("CRMRenewalPremiaVO.doEncryptionOrDecryption(), data size :{}",proposalNumberList.size());
			}
		} catch (InterruptedException | ExecutionException e) {
			
			logger.error("CRMRenewalPremiaVO.doEncryptionOrDecryption(), Batch process encountered an error message :{} - strackTrace :{}",e.getMessage(),e.getStackTrace());
			Thread.currentThread().interrupt();
		} finally {
			
			crmRenewalPremiaRepo.saveAll(proposalNumberList);
			customThreadPool.shutdown();
		}
		
	}

private String doEncryption(String policyRenewalReq) {
		
		logger.info("CRMRenewalPremiaVO.doEncryption(), clientRequest :{}",policyRenewalReq);
		
		try {
			
			JSONObject renewalObj = new JSONObject(policyRenewalReq);
			
			if(renewalObj.has("sourceSystem") && ("STAR_RENEWAL").equalsIgnoreCase(renewalObj.getString("sourceSystem"))
					&& !renewalObj.has("isEncrypted")) {
				
				ObjectNode objectNode = piiEncryption.encryptRenewalReq(policyRenewalReq);
				return objectNode.toString();
			}
			
			return policyRenewalReq;
			
		} catch (Exception ex) {
			logger.error("CRMRenewalPremiaVO.doEncryption(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return policyRenewalReq;
		}
	}
	
	private String doDecryption(String policyRenewalReq) {
		
		logger.info("CRMRenewalPremiaVO.doDecryption(), clientRequest :{}",policyRenewalReq);
		
		try {
			
			JSONObject renewalObj = new JSONObject(policyRenewalReq);
			
			if(renewalObj.has("sourceSystem") && ("STAR_RENEWAL").equalsIgnoreCase(renewalObj.getString("sourceSystem"))
					&& renewalObj.has("isEncrypted") && ("Y").equalsIgnoreCase(renewalObj.getString("isEncrypted"))) {
				
				ObjectNode objectNode = piiDecryption.decryptRenewalReq(policyRenewalReq);
				return objectNode.toString();
			}
			
			return policyRenewalReq;
			
		} catch (Exception ex) {
			logger.error("CRMRenewalPremiaVO.doDecryption(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return policyRenewalReq;
		}
	}
}
