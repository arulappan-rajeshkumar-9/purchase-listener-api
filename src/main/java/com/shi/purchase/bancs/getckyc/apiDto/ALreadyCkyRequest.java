package com.shi.purchase.bancs.getckyc.apiDto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shi.purchase.bancs.ckycDto.AmlDetails;
import com.shi.purchase.bancs.ckycDto.BancsCKYC;
import com.shi.purchase.bancs.ckycDto.CkycResponse;
import com.shi.purchase.bancs.ckycDto.CurrentAddress;
import com.shi.purchase.bancs.ckycDto.FatherOrSpouse;
import com.shi.purchase.bancs.ckycDto.MotherName;
import com.shi.purchase.bancs.ckycDto.Name;
import com.shi.purchase.bancs.ckycDto.PEPDetails;
import com.shi.purchase.bancs.ckycDto.PermanentAddress;
import com.shi.purchase.bancs.ckycDto.RequestData;
import com.shi.purchase.bancs.ckycDto.RootCkyc;
import com.shi.purchase.bancs.dmsfileupload.DMSFileUpload;
import com.shi.purchase.bancs.entity.BancsCkycDetails;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.getckyc.service.CKYCGetdataService;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.repo.BancsCkycRepo;
import com.shi.purchase.bancs.util.HttpConnection;
import com.shi.purchase.bancs.util.PIIEncryption;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.constant.BancsConstant;
import com.shi.purchase.constant.BancsMiddleWareConstant;

@Component
public class ALreadyCkyRequest {

	@Autowired
	CKYCGetdataService getCkycDetails;
	@Autowired
	HttpConnection connection;
	@Autowired
	BancsMiddleWareConstant bancsMiddleWareConstant;
	@Autowired
	BancsCkycRepo ckycRepo;
	@Autowired
	DMSFileUpload dmsFileUpload;
	private static final Logger logger = LoggerFactory.getLogger(BancsCKYC.class);
	Boolean isCkycSuccess = false;
	@Autowired
	ProposalUtil proposaluil;
	
	@Autowired	
	private PIIEncryption piiEncryption;

	public Boolean submitNewckycFrom(GenerateProposalEntity policyobj1, ClientRequestRoot clientRequest) {
		BancsCkycDetails ckycDB = new BancsCkycDetails();
		String ckycJson = "";
		try {
			logger.info("lead id *****"+policyobj1.getLeadId());
			CkycGetDataResponse ckycresponse = getCkycDetails.getCkycRequest(policyobj1, clientRequest);
			ckycDB.setServiceType("CKYCEXIST");
			ckycDB.setProposalnumber(policyobj1.getProposalNumber());
			ckycDB.setLeadid(policyobj1.getLeadId());
			ckycDB.setCreatedDate(new java.sql.Date(new java.util.Date().getTime()));

			HashMap<String, String> ckycDocCodeList = dmsFileUpload.getDocIdDetailsExitingCkyc(ckycresponse,
					policyobj1);

			ObjectMapper om = new ObjectMapper();
			// ClientRequestRoot requestPayload = policyobj.getClinetObject();
			String proposalNumber = policyobj1.getProposalNumber();
			// CkycDetails ckyc = requestPayload.getObjPolicyEntryETT().getCkycDetails();
			RequestData requestCkycData = new RequestData();
			String gender = ckycresponse.getResults().get(0).getResponseData().getPersonalDetails().getGender();
			String ckycRefrenceId = ckycresponse.getResults().get(0).getResponseData().getAccountDetails()
					.getCkycRefId();
			logger.info(" ckyc reference id****" + ckycRefrenceId);
			if (StringUtils.isNotBlank(ckycRefrenceId)) {
				requestCkycData.setCkycRefId(
						ckycresponse.getResults().get(0).getResponseData().getAccountDetails().getCkycRefId());
			}
				requestCkycData
				.setCkycId(ckycresponse.getResults().get(0).getResponseData().getAccountDetails().getCkycNumber());
	
			
			if ("M".equalsIgnoreCase(gender)) {
				requestCkycData.setGender("Male");
			} else if ("F".equals(gender)) {
				requestCkycData.setGender("Female");
			} else {
				requestCkycData.setGender("Other");
			}

			// 1
			AmlDetails amDetails = new AmlDetails();

			amDetails.setIncomeSource("");
			amDetails.setOccupation("");
			PEPDetails pepDetails = new PEPDetails();
			pepDetails.setPEP("N");
			pepDetails.setPEPName("");
			pepDetails.setPEPRel("");
			pepDetails.setPEPRemarks("");
			amDetails.setPEPDetails(pepDetails);
			amDetails.setOccupation("");
			amDetails.setIncomeSource("");
			requestCkycData.setAmlDetails(amDetails);
			ckycresponse.getResults().get(0).getResponseData().getPersonalDetails().getImageDetails().getImages();
			com.shi.purchase.bancs.ckycDto.ImageDetails imagedetailsReq = new com.shi.purchase.bancs.ckycDto.ImageDetails();
			ArrayList<com.shi.purchase.bancs.ckycDto.Image> imagesList = new ArrayList<>();

			ckycDocCodeList.forEach((key, value) -> {
				com.shi.purchase.bancs.ckycDto.Image imgreq = new com.shi.purchase.bancs.ckycDto.Image();

				imgreq.setDoccode(key);
				imgreq.setDocid(value);
				imagesList.add(imgreq);

			});
			imagedetailsReq.setCount(Integer.toString(ckycDocCodeList.size()));
			imagedetailsReq.setImages(imagesList);
			// 2
			requestCkycData.setImageDetails(imagedetailsReq);
			
//			DifferentlyAbled differentlyAbled = ckycresponse.getResults().get(0).getResponseData().getPersonalDetails().getDifferentlyAbled();
//			
//			if(Objects.nonNull(differentlyAbled)) {
//				
//				DifferentlyAble differentlyAble = new DifferentlyAble();
//				differentlyAble.setHasDisability(StringUtils.isBlank(differentlyAbled.getHasDisability()) ? 0 : Integer.parseInt(differentlyAbled.getHasDisability()));
//				differentlyAble.setCategory(StringUtils.isBlank(differentlyAbled.getCategory()) ? "1" : differentlyAbled.getCategory());
//				differentlyAble.setPercentage(StringUtils.isBlank(differentlyAbled.getPercentage()) ? "1" : differentlyAbled.getPercentage());
//				differentlyAble.setUdidno(differentlyAbled.getUdidno());
//			}

			// 3
			MotherName motherDetails = new MotherName();

			motherDetails.setfName("");

			motherDetails.setlName("");
			motherDetails.setmName("");
			motherDetails.setPrefix("");
			requestCkycData.setMotherName(motherDetails);
			// 4
			com.shi.purchase.bancs.getckyc.apiDto.CurrentAddress Ckyexistcurradd = ckycresponse.getResults().get(0)
					.getResponseData().getPersonalDetails().getCurrentAddress();
			CurrentAddress curraddress = new CurrentAddress();
			curraddress.setCountry(Ckyexistcurradd.getCountry());
			curraddress.setDistrict(Ckyexistcurradd.getDistrict());
			curraddress.setLine1(Ckyexistcurradd.getLine1());
			curraddress.setLine2(Ckyexistcurradd.getLine2());
			curraddress.setLine3(Ckyexistcurradd.getLine3());
			curraddress.setPincode(Ckyexistcurradd.getPin());
			curraddress.setState(Ckyexistcurradd.getState());
			curraddress.setVtc(Ckyexistcurradd.getVtc());
			requestCkycData.setCurrentAddress(curraddress);
	
			String panNo = (Objects.nonNull(clientRequest) && Objects.nonNull(clientRequest.getObjPolicyEntryETT()) && StringUtils.isNotBlank(clientRequest.getObjPolicyEntryETT().getPanNo())) ? clientRequest.getObjPolicyEntryETT().getPanNo() : BancsConstant.EMPTY_STR;
			requestCkycData.setProposalNo(proposalNumber);
			requestCkycData.setPAN(panNo);
			requestCkycData.setDob(ckycresponse.getResults().get(0).getResponseData().getPersonalDetails().getDob());

			requestCkycData.setResidentialStatus("Resident");
			requestCkycData.setSameaspermaddr("Y");
			requestCkycData.setAppid("AR001");

			// 5 fatheror Suppose
			com.shi.purchase.bancs.getckyc.apiDto.FatherOrSpouse fatherorSpouse = ckycresponse.getResults().get(0)
					.getResponseData().getPersonalDetails().getFatherOrSpouse();
			FatherOrSpouse fatherorspouseReq = new FatherOrSpouse();
			fatherorspouseReq.setFatherOrSpouseFlag(fatherorSpouse.getFatherOrSpouseFlag());
			fatherorspouseReq.setfName(fatherorSpouse.getFName());
			fatherorspouseReq.setlName(fatherorSpouse.getLName());
			fatherorspouseReq.setmName(fatherorSpouse.getMName());
			fatherorspouseReq.setPrefix(fatherorSpouse.getPrefix());
			requestCkycData.setFatherOrSpouse(fatherorspouseReq);

			Name namedetails = new Name();
			com.shi.purchase.bancs.getckyc.apiDto.Name ckycResponseName = ckycresponse.getResults().get(0)
					.getResponseData().getPersonalDetails().getName();
			namedetails.setfName(ckycResponseName.getFName());
			namedetails.setlName(ckycResponseName.getLName());
			namedetails.setmName(ckycResponseName.getMName());
			namedetails.setPrefix(ckycResponseName.getPrefix());

			requestCkycData.setName(namedetails);
			requestCkycData.setDestSystem("BANCS");
			requestCkycData.setSameaspermaddr("Y");
			requestCkycData.setMaritalStatus("");
			requestCkycData.setKycDocumentUploadType("EKYC");
			requestCkycData.setPartyId(policyobj1.getProposerCode());

			// 5
			IdentityAddress identeyAddress = ckycresponse.getResults().get(0).getResponseData().getPersonalDetails()
					.getIdentityAddress();

			PermanentAddress permeantAddress = new PermanentAddress();
			permeantAddress.setLine1(identeyAddress.getLine1());
			permeantAddress.setLine2(identeyAddress.getLine2());
			permeantAddress.setLine3(identeyAddress.getLine3());
			permeantAddress.setVtc(identeyAddress.getVtc());
			permeantAddress.setDistrict(identeyAddress.getDistrict());
			permeantAddress.setState(identeyAddress.getState());
			permeantAddress.setCountry(identeyAddress.getCountry());
			permeantAddress.setPincode(identeyAddress.getPin());
			requestCkycData.setPermanentAddress(permeantAddress);

			RootCkyc requestresponseckyc = new RootCkyc();
			requestresponseckyc.setRequestData(requestCkycData);

			ckycJson = om.writeValueAsString(requestresponseckyc);
			logger.info("ckyc request json****" + ckycJson);
			logger.info("ckyc url is*****" + bancsMiddleWareConstant.getCkycproposalurl());
			String request = getEncryptData(ckycJson);
			ckycDB.setRequest(request);
			ResponseEntity<String> response = connection.getResponse(ckycJson,
					bancsMiddleWareConstant.getCkycproposalurl(), getCkycHeader(policyobj1.getProposalNumber()),
					"CKYCAPITIMEOUT");

			if (response != null) {
				ckycDB.setResponse(response.getBody());
				logger.info("ckyc response status code****" + response.getStatusCode());
				if (response.getStatusCode().is2xxSuccessful()) {
					logger.info("response Body****" + response.getBody());
					ckycDB.setResponse(response.getBody());
					CkycResponse ckycResponse = om.readValue(response.getBody(), CkycResponse.class);
					if ("200".equals(ckycResponse.getStatusCode())
							&& "OK".equalsIgnoreCase(ckycResponse.getStatusDescription())) {
						ckycDB.setStatus(BancsConstant.SUCCESS);
						isCkycSuccess = true;
					} else {
						ckycDB.setStatus(BancsConstant.FAIL);
					}
				} else {
					if (response.getBody() != null) {
						ckycDB.setErrorDesc(response.getBody());
						ckycDB.setErrorDesc(BancsConstant.FAIL);
						ckycDB.setStatus(BancsConstant.FAIL);
					} else {
						ckycDB.setErrorDesc(BancsConstant.FAIL);
						ckycDB.setErrorDesc("response body is null");
					}
				}
			} else {
				logger.info("ckyc response  is nulll");
			}
			logger.info("Already exit ckyc flag ****" + isCkycSuccess);
		} catch (Exception e) {
			ckycDB.setResponse(e.getMessage());
			ckycDB.setErrorDesc(BancsConstant.FAIL);
			ckycDB.setStatus(BancsConstant.FAIL);
			logger.info("error lead id *****"+policyobj1.getLeadId());
			e.printStackTrace();
		} finally {
			ckycRepo.save(ckycDB);
		}
		return isCkycSuccess;

	}

	public HttpHeaders getCkycHeader(String proposalNumber) {

		HttpHeaders header = null;
		try {
			String ss = bancsMiddleWareConstant.getShcontexsearch();
			logger.info("sss****8" + ss);
			String ss2 = bancsMiddleWareConstant.shcontexsearch;
			header = new HttpHeaders();
			header.add(HttpHeaders.CONTENT_TYPE, "application/json");
			header.add("SH-CLIENT-CONTEXT", ss2);
			header.add("requestUID", proposaluil.getAlphaNumericRandomNumber() + proposalNumber);
			header.add("apiKey", bancsMiddleWareConstant.getApikeysearch());
			header.add("clientId", bancsMiddleWareConstant.getClientidsearch());
			logger.info("header******" + header.toString());
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return header;

	}
	
	private String getEncryptData(String clientRequest) {
		
		logger.info("ALreadyCkyRequest.getEncryptData(), clientRequest :{}",clientRequest);
		
		try {
			
			ObjectNode objectNode = piiEncryption.getCkycDetailsRequestEncrptData(clientRequest);
			return objectNode.toString();
		} catch (Exception ex) {
			logger.error("ALreadyCkyRequest.getEncryptData(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return clientRequest;
		}
	}
	
}