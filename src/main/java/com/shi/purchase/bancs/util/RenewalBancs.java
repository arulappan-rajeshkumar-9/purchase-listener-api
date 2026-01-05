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
import com.shi.purchase.bancs.repo.AdditionalRenewalReqRepo;
import com.shi.purchase.bancs.repo.CRMRenewalBaNCSRepo;
import com.shi.purchase.renewal.pojo.AdditionalRenewalReq;
import com.shi.purchase.renewal.pojo.CRMRenewalBaNCSVO;

@Service
public class RenewalBancs implements EncryptionService {

	private static final Logger logger = LoggerFactory.getLogger(RenewalBancs.class);
	
	@Autowired
	private PIIDecryption piiDecryption;
	
	@Autowired
	private PIIEncryption piiEncryption;
	
	@Autowired
	CRMRenewalBaNCSRepo crmRenewalBaNCSRepo;
	
	@Autowired
	AdditionalRenewalReqRepo additionalRenewalReqRepo;
	
	@Override
	public void doEncryptionOrDecryption(LocalDateTime startDate, LocalDateTime endDate, String encryptionType,
			int noOfThreads) {
		
		ForkJoinPool customThreadPool = new ForkJoinPool(noOfThreads);
		List<CRMRenewalBaNCSVO> proposalNumberList = crmRenewalBaNCSRepo.findByBetweenDates(startDate,endDate);
		
		logger.info("CRMRenewalBaNCSVO.doEncryptionOrDecryption(), startDate :{} - endDate :{} - encryptionType :{} - noOfThreads :{} - objectSize :{}", startDate, endDate,encryptionType,noOfThreads,proposalNumberList.size());
		
		try {						
			if(!proposalNumberList.isEmpty()) {
				
				customThreadPool.submit(() -> proposalNumberList.parallelStream().forEach(cRMRenewalBaNCSVO -> {
					try {
						
//						if(StringUtils.isNotBlank(cRMRenewalBaNCSVO.getSourceSystem()) && cRMRenewalBaNCSVO.getSourceSystem().equalsIgnoreCase("STAR_RENEWAL")) {
//							
//							String policyRenewalReq = cRMRenewalBaNCSVO.getPolicyRenewalReq();
//
//							if (policyRenewalReq != null) {
//							    if ("encryption".equalsIgnoreCase(encryptionType)) {
//							    	policyRenewalReq = doEncryption(policyRenewalReq);
//							    } else if ("decryption".equalsIgnoreCase(encryptionType)) {
//							    	policyRenewalReq = doDecryption(policyRenewalReq);
//							    }
//							    
//							    cRMRenewalBaNCSVO.setPolicyRenewalReq(policyRenewalReq);
//							} else {
//							    logger.warn("policyRenewalReq is null for proposal number: {}", cRMRenewalBaNCSVO.getProposalNumber());
//							}
//						}
						
						if(StringUtils.isNotBlank(cRMRenewalBaNCSVO.getSourceSystem()) && cRMRenewalBaNCSVO.getSourceSystem().equalsIgnoreCase("BANCS")) {
							AdditionalRenewalReq renewalReqs  = additionalRenewalReqRepo.getReqByProposalNumber(cRMRenewalBaNCSVO.getProposalNumber());	
								if(null != renewalReqs){
									
									renewalReqs.setGetFullPolicyDetailsReq("");
									renewalReqs.setGetFullPolicyDetailsRes("");
									renewalReqs.setGetPreviousFullPolicyDetailsReq("");
									renewalReqs.setGetPreviousFullPolicyDetailsRes("");
									
									String req = renewalReqs.getUpdateRenewalQuoteDetailReq();
									String res = renewalReqs.getUpdateRenewalQuoteDetailRes();
									
									if(StringUtils.isNotBlank(req)) {
										if ("encryption".equalsIgnoreCase(encryptionType)) {
											renewalReqs.setUpdateRenewalQuoteDetailReq(piiEncryption.encryptUpdateRenewalQuoteDetailReq(req).toString());
										} else if ("decryption".equalsIgnoreCase(encryptionType)) {
											renewalReqs.setUpdateRenewalQuoteDetailReq(piiDecryption.decryptUpdateRenewalQuoteDetailReq(req).toString());
									    }
									}
									if(StringUtils.isNotBlank(res)) {
										if ("encryption".equalsIgnoreCase(encryptionType)) {
											renewalReqs.setUpdateRenewalQuoteDetailRes(piiEncryption.encryptUpdateRenewalQuoteDetailsRes(res).toString());
										} else if ("decryption".equalsIgnoreCase(encryptionType)) {
											renewalReqs.setUpdateRenewalQuoteDetailRes(piiDecryption.decryptUpdateRenewalQuoteDetailsRes(res).toString());
									    }
									}
									
									additionalRenewalReqRepo.save(renewalReqs);
								} else {
								
									logger.warn("AdditionalRenewalReq is null for proposal number: {}", cRMRenewalBaNCSVO.getProposalNumber());
							}
						}
						
					} catch (Exception e) {
						
						logger.error("CRMRenewalBaNCSVO.doEncryptionOrDecryption(), proposal number :{} - message :{} - strackTrace :{}",cRMRenewalBaNCSVO.getProposalNumber(),e.getMessage(),e.getStackTrace());
					}
				})).get();
			} else {
				
				logger.error("CRMRenewalBaNCSVO.doEncryptionOrDecryption(), data size :{}",proposalNumberList.size());
			}
		} catch (InterruptedException | ExecutionException e) {
			
			logger.error("CRMRenewalBaNCSVO.doEncryptionOrDecryption(), Batch process encountered an error message :{} - strackTrace :{}",e.getMessage(),e.getStackTrace());
			Thread.currentThread().interrupt();
		} finally {
			
			crmRenewalBaNCSRepo.saveAll(proposalNumberList);
			customThreadPool.shutdown();
		}
	}
	
	private String doEncryption(String policyRenewalReq) {
		
		logger.info("CRMRenewalBaNCSVO.doEncryption(), clientRequest :{}",policyRenewalReq);
		
		try {
			
			JSONObject renewalObj = new JSONObject(policyRenewalReq);
			
			if(renewalObj.has("sourceSystem") && ("STAR_RENEWAL").equalsIgnoreCase(renewalObj.getString("sourceSystem"))
					&& !renewalObj.has("isEncrypted")) {
				
				ObjectNode objectNode = piiEncryption.encryptRenewalReq(policyRenewalReq);
				return objectNode.toString();
			}
			
			return policyRenewalReq;
			
		} catch (Exception ex) {
			logger.error("CRMRenewalBaNCSVO.doEncryption(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return policyRenewalReq;
		}
	}
	
	private String doDecryption(String policyRenewalReq) {
		
		logger.info("CRMRenewalBaNCSVO.doDecryption(), clientRequest :{}",policyRenewalReq);
		
		try {
			
			JSONObject renewalObj = new JSONObject(policyRenewalReq);
			
			if(renewalObj.has("sourceSystem") && ("STAR_RENEWAL").equalsIgnoreCase(renewalObj.getString("sourceSystem"))
					&& renewalObj.has("isEncrypted") && ("Y").equalsIgnoreCase(renewalObj.getString("isEncrypted"))) {
				
				ObjectNode objectNode = piiDecryption.decryptRenewalReq(policyRenewalReq);
				return objectNode.toString();
			}
			
			return policyRenewalReq;
			
		} catch (Exception ex) {
			logger.error("CRMRenewalBaNCSVO.doDecryption(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return policyRenewalReq;
		}
	}

}
