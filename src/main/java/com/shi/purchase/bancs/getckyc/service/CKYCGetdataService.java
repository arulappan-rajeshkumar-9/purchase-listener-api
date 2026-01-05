package com.shi.purchase.bancs.getckyc.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shi.purchase.bancs.entity.CKYResponseEntity;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.getckyc.apiDto.CkycGetDataResponse;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.repo.CkycResponseRepo;
import com.shi.purchase.bancs.util.HttpConnection;
import com.shi.purchase.bancs.util.PIIDecryption;
import com.shi.purchase.constant.BancsMiddleWareConstant;

@Component
public class CKYCGetdataService {
	@SuppressWarnings("unused")
	private static final Logger logger = LoggerFactory.getLogger(CKYCGetdataService.class);
	@Autowired
	BancsMiddleWareConstant bancsmiddleWareConstant;
	@Autowired
	HttpConnection connection;
	@Autowired
	CkycResponseRepo ckycRepo;
	
	@Autowired
	PIIDecryption piiDecryption;

	public CkycGetDataResponse getCkycRequest(GenerateProposalEntity policyobj, ClientRequestRoot clientObject) {
		try {
			ObjectMapper obj = new ObjectMapper();
		
			String ckycNumber = clientObject.getObjPolicyEntryETT().getCkycNumber();
//
//			request.setCkycNumber(ckycNumber);
//			String dateofBirth = clientObject.getObjPolicyEntryETT().getDateOfBirth();
//			request.setDob(clientObject.getObjPolicyEntryETT().getDateOfBirth().replace("/", "-"));
//			request.setPincode("");
//			if (StringUtils.isNotBlank(dateofBirth)) {
//				request.setBirthYear(dateofBirth.split("/")[2]);
//			} else {
//				logger.info("date biirth empty");
//			}
//			request.setMobileNumber("");
//
//			CKYCGetDataRequest ckyrequest = new CKYCGetDataRequest();
//			ckyrequest.setRequestData(request);
//			String ckycJson = obj.writeValueAsString(ckyrequest);
//			logger.info("ckyc Request***" + ckycJson);
//
//			ResponseEntity<String> Getcky = connection.getResponse(ckycJson, bancsmiddleWareConstant.getSearchckycurl(),
//					getCkycHeader(), "CKYCAPITIMEOUT");
//			String getckycResponse = "";
//			if (Getcky.getBody() != null) {
//				getckycResponse = Getcky.getBody();
//				// logger.info("ckyc response***" + getckycResponse);
//			} else {
//				logger.info("ckyc lead id"+ policyobj.getLeadId()+ "ckyc response***" + getckycResponse);
//			}
			List<CKYResponseEntity> data = ckycRepo.getCkycResponse(ckycNumber);
			CKYResponseEntity ckycentity =  data.stream().findFirst().get();
			logger.info("core response***" + ckycentity.getCkycCoreResponse());
			CkycGetDataResponse ckycresponse = obj.readValue(ckycentity.getCkycCoreResponse(),CkycGetDataResponse.class);
			if(Objects.nonNull(ckycresponse) && Objects.nonNull(ckycresponse.getResults()) 
					&& Objects.nonNull(ckycresponse.getResults().get(0)) && Objects.nonNull(ckycresponse.getResults().get(0).getResponseData()) 
					&& Objects.nonNull(ckycresponse.getResults().get(0).getResponseData().getPersonalDetails()) && StringUtils.isNotBlank(ckycresponse.getResults().get(0).getResponseData().getPersonalDetails().getDob()) 
					&& !isValidDate(ckycresponse.getResults().get(0).getResponseData().getPersonalDetails().getDob(), "dd-MM-yyyy")) {
				
				ckycresponse = obj.readValue(getDecryptCkycCoreResponse(ckycentity.getCkycCoreResponse()),CkycGetDataResponse.class);
			} 
			logger.info("ckyc nymbereeee"+ckycresponse.getResults().get(0).getResponseData());
			return ckycresponse;
		} catch (Exception e) {
			logger.info("ckyc lead id" + policyobj.getLeadId());
			e.printStackTrace();
		}
		return null;

	}
	
private String getDecryptCkycCoreResponse(String ckycCoreResponse) {
		
//		logger.info("CKYCGetdataService.getDecryptCkycCoreResponse(), ckycCoreResponse :{}",ckycCoreResponse);
		
		try {
			
			ObjectNode objectNode = piiDecryption.getCkycCoreResponseDecryptData(ckycCoreResponse);
    		return objectNode.toString();					
		} catch (Exception ex) {
			
			logger.error("CKYCGetdataService.getDecryptCkycCoreResponse(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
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

//	public HttpHeaders getCkycHeader() {
//		HttpHeaders header = new HttpHeaders();
//		header.add(HttpHeaders.CONTENT_TYPE, "application/json");
//		header.add("SH-CLIENT-CONTEXT", bancsmiddleWareConstant.getClientcontexgetckyc());
//		header.add("requestUID", bancsmiddleWareConstant.getUuidgetckyc());
//		header.add("clientId", bancsmiddleWareConstant.getClientidgetckyc());
//		header.add("apikey", bancsmiddleWareConstant.getApikeygetckyc());
//		logger.info("get ckyc Header ****" + header);
//		return header;
//
//	}

//	public HttpHeaders getCkycHeader() {
//		HttpHeaders header = new HttpHeaders();
//		header.add(HttpHeaders.CONTENT_TYPE, "application/json");
//		header.add("SH-CLIENT-CONTEXT",
//				"ewoicmVxdWVzdFVJRCI6ImZmM2UwN2U2LWUzZGItNGY1NS04OTg2LWVmMzYyZjU2MDYxZSIsCiJjb3VudHJ5IjoiSU4iLAoiY2hhbm5lbElEIjoiMTAyOCIsCiJjbGllbnRJcCI6IjEwLjIyLjEwLjEzIiwKImxhbmciOiJFTiIsCiJzcmNTeXN0ZW1OYW1lIjoiVFZDIiwKInNyY0NsaWVudElkIjoiIiwKInJ1bUV2ZW50cyI6IiIKCn0=");
//		header.add("requestUID", "ff3e07e6-e3db-4f55-8986-ef362f56061e");
//		header.add("Authorization", "Basic ZWFwaXR2YzozZWMxMDlhYS0xMDI4LTQ2NDItOTA5OS0wMzkwMzgzMWYxYjc=");
//		header.add("Cookie", "b7bb4aef056a0aaeca7370a6e58618e0=d8b4fd6469ed09a382ab8dd5dd0366dc");
//		return header;
//
//	}

}
