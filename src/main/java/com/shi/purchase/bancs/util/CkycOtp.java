package com.shi.purchase.bancs.util;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ForkJoinPool;

import org.apache.commons.lang.StringUtils;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.shi.purchase.bancs.entity.CkycOtpEntity;
import com.shi.purchase.bancs.repo.CkycOTPRepo;
import com.shi.purchase.constant.BancsConstant;

@Service
public class CkycOtp implements EncryptionService {
	
	private static final Logger logger = LoggerFactory.getLogger(CkycOtp.class);
	
	@Autowired
	private CkycOTPRepo ckycOtpRepo;
	
	@Autowired
	private PIIDecryption piiDecryption;
	
	@Autowired
	private PIIEncryption piiEncryption;
	
	@Override
	public void doEncryptionOrDecryption(LocalDateTime startDate, LocalDateTime endDate, String encryptionType, int noOfThreads) {
		
		ForkJoinPool customThreadPool = new ForkJoinPool(noOfThreads);
		List<CkycOtpEntity> leadIdList = ckycOtpRepo.findByBetweenDates(startDate, endDate);
		
		logger.info("CkycOtp.doEncryptionOrDecryption(), startDate :{} - endDate :{} - encryptionType :{} - noOfThreads :{} - objectSize :{}", startDate, endDate, encryptionType,noOfThreads,leadIdList.size());
		try {						
			if(!leadIdList.isEmpty()) {
				
				customThreadPool.submit(() -> leadIdList.parallelStream().forEach(ckycOtp -> {
					try {
						
						String request = ckycOtp.getReuest();

						if (request != null) {
						    if ("encryption".equalsIgnoreCase(encryptionType)) {
						    	request = doEncryption(request);
						    } else if ("decryption".equalsIgnoreCase(encryptionType)) {
						    	request = doDecryption(request);
						    }
						    
						    ckycOtp.setReuest(request);
						} else {
						    logger.warn("ClientRequest is null for leadId: {}", ckycOtp.getLeadId());
						}
					} catch (Exception e) {
						
						logger.error("CkycOtp.doEncryptionOrDecryption(), leadId :{} - message :{} - strackTrace :{}",ckycOtp.getLeadId(),e.getMessage(),e.getStackTrace());
					}
				})).get();
			} else {
				
				logger.error("CkycOtp.doEncryptionOrDecryption(), data size :{}",leadIdList.size());
			}
		} catch (InterruptedException | ExecutionException e) {
			
			logger.error("CkycOtp.doEncryptionOrDecryption(), Batch process encountered an error message :{} - strackTrace :{}",e.getMessage(),e.getStackTrace());
			Thread.currentThread().interrupt();
		} finally {
			
			ckycOtpRepo.saveAll(leadIdList);
			customThreadPool.shutdown();
		}			
	}
	
	private String doEncryption(String request) {
		
		logger.info("CkycOtp.doEncryption(), request :{}",request);
		
		try {
			
			JSONObject requestData = new JSONObject(request);
			JSONObject requestDataJson = (!requestData.isEmpty() && requestData.has("requestData")) ? requestData.optJSONObject("requestData") : new JSONObject();
			String mobileNumber = (!requestDataJson.isEmpty() && requestDataJson.has("mobileNumber")) ? requestDataJson.optString("mobileNumber") : BancsConstant.EMPTY_STR; 
			
			if (Objects.nonNull(requestDataJson) && StringUtils.isNotBlank(mobileNumber) && mobileNumber.length() == 10 && mobileNumber.chars().allMatch(Character::isDigit)) {
				
				return piiEncryption.getCkycOtpRequestEncrptData(request).toString();
			} else {
				
				String mobileNo = requestData.optString("mobileNumber");
				if(StringUtils.isNotBlank(mobileNo) && mobileNo.length() == 10 && mobileNo.chars().allMatch(Character::isDigit)) {
					
					return piiEncryption.getCkycOtpRequestEncrptData(request).toString();
				} else {
					
					return request;
				}
			}
		} catch (Exception ex) {
			
			logger.error("CkycOtp.doEncryption(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return request;
		}
	}
	
	private String doDecryption(String request) {
		
		logger.info("CkycOtp.doDecryption(), request :{}",request);
		
		try {
			
			JSONObject requestData = new JSONObject(request);
			JSONObject requestDataJson = (!requestData.isEmpty() && requestData.has("requestData")) ? requestData.optJSONObject("requestData") : new JSONObject();
			String mobileNumber = (!requestDataJson.isEmpty() && requestDataJson.has("mobileNumber")) ? requestDataJson.optString("mobileNumber") : BancsConstant.EMPTY_STR;
			
			if (Objects.nonNull(requestDataJson) && StringUtils.isNotBlank(mobileNumber) && mobileNumber.length() > 10) {
				
				return piiDecryption.getCkycOtpRequestDecryptData(request).toString();
			} else {
				
				String mobileNo = requestData.optString("mobileNumber");
				if(StringUtils.isNotBlank(mobileNo) && mobileNo.length() > 10) {
					
					return piiDecryption.getCkycOtpRequestDecryptData(request).toString();
				} else {
					
					return request;
				}
			}
		} catch (Exception ex) {
			
			logger.error("CkycOtp.doDecryption(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return request;
		}
	}

}
