package com.shi.purchase.bancs.ckycDto;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shi.purchase.bancs.dmsfileupload.DMSFileUpload;
import com.shi.purchase.bancs.entity.BancsCkycDetails;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.getckyc.apiDto.ALreadyCkyRequest;
import com.shi.purchase.bancs.ocr.OcrUtils;
import com.shi.purchase.bancs.prosalreqestDto.CkycDetails;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.prosalreqestDto.CurrentAddr;
import com.shi.purchase.bancs.prosalreqestDto.DifferentlyAble;
import com.shi.purchase.bancs.prosalreqestDto.FatherOrSpouseDetails;
import com.shi.purchase.bancs.prosalreqestDto.Image;
import com.shi.purchase.bancs.prosalreqestDto.ImageDetails;
import com.shi.purchase.bancs.prosalreqestDto.PermanentAddr;
import com.shi.purchase.bancs.repo.BancsCkycRepo;
import com.shi.purchase.bancs.retry.BancsRetryUtil;
import com.shi.purchase.bancs.util.HttpConnection;
import com.shi.purchase.bancs.util.PIIEncryption;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.constant.BancsConstant;
import com.shi.purchase.constant.BancsMiddleWareConstant;

@Component
public class BancsCKYC {
	@Autowired
	ProposalUtil ProsalUtil;
	@Autowired
	DMSFileUpload dmsFileUpload;

	@Autowired
	HttpConnection connection;
	@Autowired
	BancsMiddleWareConstant bancsMiddleWareConstant;
	@Autowired
	BancsCkycRepo ckycRepo;
	@Autowired
	ALreadyCkyRequest alreadyckyc;
	@Autowired
	BancsRetryUtil bancsRetry;
	@Autowired
	ProposalUtil prosalUtil;
	@Autowired
	OcrUtils ocrUtils;

	@Value("${shi.purchase.ocr.supported.docdetails}")
	private String docDetails;
	
	private static final Logger logger = LoggerFactory.getLogger(BancsCKYC.class);
	
	@Autowired	
	private PIIEncryption piiEncryption;

	public Boolean submitNewckycFrom(GenerateProposalEntity policyobj, ClientRequestRoot requestPayload) {
		
		Boolean isckycSuccess = false;
		
		try {
			
			String ckycNumber = requestPayload.getObjPolicyEntryETT().getCkycNumber();
			logger.info("BancsCKYC.submitNewckycFrom(), ckycNumber :{}",ckycNumber);
			
			if (StringUtils.isNotBlank(ckycNumber)) {
				
				logger.info("BancsCKYC.submitNewckycFrom(), ckyc number is already present!.");
				isckycSuccess = alreadyckyc.submitNewckycFrom(policyobj, requestPayload);
			} else {
				
				logger.info("BancsCKYC.submitNewckycFrom(), ckyc number is not present!.");
				isckycSuccess = getCkycDetails(policyobj, requestPayload);
			}
			if (!isckycSuccess) {
				
				bancsRetry.insertRetry(BancsConstant.CKYC, "Ckcy Failed", policyobj.getLeadId(), policyobj.getRequestId());
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return isckycSuccess;
	}

	public Boolean getCkycDetails(GenerateProposalEntity policyobj, ClientRequestRoot requestPayload) {
		BancsCkycDetails ckycDB = new BancsCkycDetails();
		String ckycJson = "";
		Boolean isCkycSuccess = false;
		try {

			ckycDB.setServiceType("CKYC");
			ckycDB.setProposalnumber(policyobj.getProposalNumber());
			ckycDB.setLeadid(policyobj.getLeadId());
			ckycDB.setCreatedDate(new java.sql.Date(new java.util.Date().getTime()));
			HashMap<String, String> ckycDocCodeList = dmsFileUpload.getDocIdDetails(policyobj);
			ObjectMapper om = new ObjectMapper();
//			ClientRequestRoot requestPayload = om.readValue(policyobj.getClientRequest(), ClientRequestRoot.class); // policyobj.getClinetObject();
			String proposalNumber = policyobj.getProposalNumber();
			CkycDetails ckyc = requestPayload.getObjPolicyEntryETT().getCkycDetails();
			RequestData requestCkycData = new RequestData();
			requestCkycData.setCkycId("");
			String gender = requestPayload.getObjPolicyEntryETT().getGender(); // ckyc.getRequestData().getGender();
			if ("M".equalsIgnoreCase(gender)) {
				requestCkycData.setGender("Male");
			} else if ("F".equals(gender)) {
				requestCkycData.setGender("Female");
			} else {
				requestCkycData.setGender("Other");
			}
			logger.info("object gender *****" + gender);
			// String amDetailsJson =
			// om.writeValueAsString(ckyc.getRequestData().getAmlDetails());
			// AmlDetails amlDetails = om.readValue(amDetailsJson, AmlDetails.class);
			// 1
			AmlDetails amDetails = new AmlDetails();

			amDetails.setIncomeSource(ckyc.getRequestData().getAmlDetails().getIncomeSource());
			amDetails.setOccupation(ProsalUtil.getOccupationCode(ckyc.getRequestData().getAmlDetails().getOccupation(),
					BancsConstant.COMMON, BancsConstant.OCCUPATION));
			PEPDetails pepDetails = new PEPDetails();
			pepDetails.setPEP(isnull(ckyc.getRequestData().getAmlDetails().getPepDetails().getPep()));
			pepDetails.setPEPName(isnull(ckyc.getRequestData().getAmlDetails().getPepDetails().getPEPName()));
			pepDetails.setPEPRel(isnull(ckyc.getRequestData().getAmlDetails().getPepDetails().getPEPRel()));
			pepDetails.setPEPRemarks(isnull(ckyc.getRequestData().getAmlDetails().getPepDetails().getPepRemarks()));
			amDetails.setPEPDetails(pepDetails);
			requestCkycData.setAmlDetails(amDetails);
			ImageDetails image = ckyc.getRequestData().getImageDetails();
			com.shi.purchase.bancs.ckycDto.ImageDetails imagedetailsReq = new com.shi.purchase.bancs.ckycDto.ImageDetails();
			ArrayList<Image> imageList = image.getImages();
			ArrayList<com.shi.purchase.bancs.ckycDto.Image> imagesList = new ArrayList<>();

			Map<String, String> list = ocrUtils.fetchSupportedDocList(docDetails);
			for (Image image2 : imageList) {
				com.shi.purchase.bancs.ckycDto.Image imgreq = new com.shi.purchase.bancs.ckycDto.Image();
				imgreq.setDoccode(image2.getDocCode());
				if(list.containsKey(image2.getDocCode()) && StringUtils.isNotBlank(image2.getDmsUploadId())){
					imgreq.setDocid(image2.getDmsUploadId());
				} else {
					imgreq.setDocid(ckycDocCodeList.get(image2.getDocCode()));
				}
				imagesList.add(imgreq);
			}
			imagedetailsReq.setCount(image.getCount());
			imagedetailsReq.setImages(imagesList);
			// 2
			requestCkycData.setImageDetails(imagedetailsReq);
			
//			DifferentlyAble differentlyAble = new DifferentlyAble();
//			differentlyAble.setHasDisability(0);
//			differentlyAble.setCategory("1");
//			differentlyAble.setPercentage("1");
//			differentlyAble.setUdidno("ssjksjs287871871");
//			requestCkycData.setDifferentlyAble(differentlyAble);

			// 3
			MotherName motherDetails = new MotherName();
			motherDetails.setfName(isnull(ckyc.getRequestData().getMotherDetails().getFirstName()));
			motherDetails.setlName(isnull(ckyc.getRequestData().getMotherDetails().getLastName()));
			motherDetails.setmName(isnull(ckyc.getRequestData().getMotherDetails().getMiddleName()));
			motherDetails.setPrefix(isnull(ckyc.getRequestData().getMotherDetails().getPrefix()));
			requestCkycData.setMotherName(motherDetails);
			// 4
			CurrentAddr curradd = ckyc.getRequestData().getCurrentAddr();
			CurrentAddress curraddress = new CurrentAddress();
			curraddress.setCountry(isnull(curradd.getCountry()));
			curraddress.setDistrict(isnull(curradd.getDistrict()));
			curraddress.setLine1(isnull(curradd.getLine1()));
			curraddress.setLine2(isnull(curradd.getLine2()));
			curraddress.setLine3(isnull(curradd.getLine3()));
			curraddress.setPincode(isnull(curradd.getPincode()));
			curraddress.setState(isnull(curradd.getState()));
			curraddress.setVtc(isnull(curradd.getVtc()));
			requestCkycData.setCurrentAddress(curraddress);

			// RequestData requDatapi = new RequestData();
			// proposal 
			// proposalNo
			// dob
			String panNo = (Objects.nonNull(requestPayload.getObjPolicyEntryETT()) && StringUtils.isNotBlank(requestPayload.getObjPolicyEntryETT().getPanNo())) ? requestPayload.getObjPolicyEntryETT().getPanNo() : BancsConstant.EMPTY_STR;
			requestCkycData.setProposalNo(proposalNumber);
			requestCkycData.setPAN(panNo);
			requestCkycData.setDob(requestPayload.getObjPolicyEntryETT().getDateOfBirth().replace("/", "-"));
			String resdientStatus = "";
			if (ckyc.getRequestData().getResidentialStatus().equals("Non Resident")) {
				resdientStatus = "Foreign National";
			} else {
				resdientStatus = "Resident";
			}
			requestCkycData.setResidentialStatus(resdientStatus);
			requestCkycData.setSameaspermaddr(ckyc.getRequestData().getSameAsPermAddr());
			requestCkycData.setAppid("AR001");

			// 5 fatheror Suppose
			FatherOrSpouseDetails fatherorSpouse = ckyc.getRequestData().getFatherOrSpouseDetails();
			FatherOrSpouse fatherorspouseReq = new FatherOrSpouse();
			fatherorspouseReq.setFatherOrSpouseFlag(isnull(fatherorSpouse.getFatherOrSpouse()));
			fatherorspouseReq.setfName(isnull(fatherorSpouse.getFirstName()));
			fatherorspouseReq.setlName(isnull(fatherorSpouse.getLastName()));
			fatherorspouseReq.setmName(isnull(fatherorSpouse.getMiddleName()));
			fatherorspouseReq.setPrefix(isnull(fatherorSpouse.getPrefix()));
			requestCkycData.setFatherOrSpouse(fatherorspouseReq);

			// InsuredDetails insureDetails = ckyc.getRequestData().getInsuredDetails();

			String lastName = requestPayload.getObjPolicyEntryETT().getLastName();
			if (StringUtils.isEmpty(lastName)) {
				lastName = " ";
			}
			String firstName = requestPayload.getObjPolicyEntryETT().getFirstName();

			Name namedetails = new Name();
			namedetails.setfName(isnull(firstName));
			namedetails.setlName(isnull(lastName));
			namedetails.setmName("");
			namedetails.setPrefix(isnull(getTitle(ProsalUtil.getTitle(requestPayload))));
			requestCkycData.setName(namedetails);
			requestCkycData.setDestSystem("BANCS");
			requestCkycData.setSameaspermaddr(ckyc.getRequestData().getSameAsPermAddr());
			requestCkycData.setMaritalStatus("");
			requestCkycData.setKycDocumentUploadType("EKYC");
			requestCkycData.setPartyId(policyobj.getProposerCode());

			// 5
			PermanentAddr premAddress = ckyc.getRequestData().getPermanentAddr();
			com.shi.purchase.bancs.ckycDto.PermanentAddress premantAddress = om.readValue(
					om.writeValueAsString(premAddress), com.shi.purchase.bancs.ckycDto.PermanentAddress.class);
			requestCkycData.setPermanentAddress(premantAddress);
			RootCkyc requestresponseckyc = new RootCkyc();			
			requestresponseckyc.setRequestData(requestCkycData);
			ckycJson = om.writeValueAsString(requestresponseckyc);
			String request = getEncryptData(ckycJson);
			ckycDB.setRequest(request);
			logger.info("ckycRequest****" + ckycJson);
			try {

				ResponseEntity<String> response = connection.getResponse(ckycJson,
						bancsMiddleWareConstant.getCkycproposalurl(), getCkycHeader(policyobj.getProposalNumber()),
						"CKYCAPITIMEOUT");

				if (response != null) {
					ckycDB.setResponse(response.toString());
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
			} catch (Exception e) {
				logger.info("execption is ***" + e.getMessage());
				ckycDB.setResponse(e.getMessage());
				ckycDB.setErrorDesc(BancsConstant.FAIL);
				ckycDB.setStatus(BancsConstant.FAIL);
				e.printStackTrace();
			} finally {
				ckycRepo.save(ckycDB);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		logger.info("is ckyc success**" + isCkycSuccess);
		return isCkycSuccess;

	}

	public String getTitle(String request) {

		String gender = request;
		String genderTitle = "";
		if (!StringUtils.isEmpty(gender)) {

			if ("F".equals(gender)) {
				genderTitle = "Ms.";
			} else {
				genderTitle = "Mr.";
			}
		}

		return genderTitle;
	}

	public String getAlphaNumericRandomNumber(String propsoalNumber) {

		String ALPHANUMERIC = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
		SecureRandom random = new SecureRandom();

		StringBuilder sb = new StringBuilder(5);
		for (int i = 0; i < 5; i++) {
			sb.append(ALPHANUMERIC.charAt(random.nextInt(ALPHANUMERIC.length())));
		}
		String lastFourChars = "";
		if (propsoalNumber.length() > 4) {
			lastFourChars = propsoalNumber.substring(propsoalNumber.length() - 4);
		} else {
			lastFourChars = propsoalNumber;
		}
		sb.append(lastFourChars);
		return sb.toString();
	}

	public HttpHeaders getCkycHeader(String proposalNumber) {

		HttpHeaders header = null;
		try {
			String ss2 = bancsMiddleWareConstant.shcontexsearch;
			header = new HttpHeaders();
			header.add(HttpHeaders.CONTENT_TYPE, "application/json");
			header.add("SH-CLIENT-CONTEXT", ss2);
			header.add("requestUID", prosalUtil.getAlphaNumericRandomNumber() + proposalNumber);
			header.add("apiKey", bancsMiddleWareConstant.getApikeysearch());
			header.add("clientId", bancsMiddleWareConstant.getClientidsearch());

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return header;

	}

	public String isnull(String str) {
		if (StringUtils.isEmpty(str)) {
			return "";
		}
		return str;
	}
	
	private String getEncryptData(String clientRequest) {
		
		logger.info("BancsCKYC.getEncryptData(), clientRequest :{}",clientRequest);
		
		try {
			
			ObjectNode objectNode = piiEncryption.getCkycDetailsRequestEncrptData(clientRequest);
			return objectNode.toString();
		} catch (Exception ex) {
			logger.error("BancsCKYC.getEncryptData(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return clientRequest;
		}
	}

}
