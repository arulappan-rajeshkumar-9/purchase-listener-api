package com.shi.purchase.bancs.partydetails;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Date;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shi.purchase.bancs.createpartyDto.CreatPartyRequest;
import com.shi.purchase.bancs.createpartyDto.CreatPartyResponse;
import com.shi.purchase.bancs.createpartyDto.PartyAddress;
import com.shi.purchase.bancs.createpartyDto.PartyProperty;
import com.shi.purchase.bancs.createpartyDto.SimpleProperty;
import com.shi.purchase.bancs.entity.CreatParyEntity;
import com.shi.purchase.bancs.entity.PaymentLogttbEntity;
import com.shi.purchase.bancs.policycreation.GenerateProsal;
import com.shi.purchase.bancs.repo.CreatePartyRepo;
import com.shi.purchase.bancs.repo.PaymentLogttbRepo;
import com.shi.purchase.bancs.retry.BancsRetryUtil;
import com.shi.purchase.bancs.util.HttpConnection;
import com.shi.purchase.bancs.util.PIIDecryption;
import com.shi.purchase.bancs.util.PIIEncryption;
import com.shi.purchase.bancs.util.ProccedPurchaseUtil;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.bancs.util.ResponseObj;
import com.shi.purchase.constant.BancsConstant;
import com.shi.purchase.constant.BancsMiddleWareConstant;

@Component
public class SerachOrCreatParty {
	@Autowired
	ProposalUtil proposalUtil;
	@Autowired
	PaymentLogttbRepo paymetlogttp;
	@Autowired
	BancsMiddleWareConstant bancsMiddleWareConstant;
	@Autowired
	ObjectMapper obj;
	@Autowired
	HttpConnection connectionUtil;
	@Autowired
	CreatePartyRepo createPartyRepo;
	@Autowired
	CreatPartyUtil createPartyUtil;
	@Autowired
	ProccedPurchaseUtil proccedPuchaseUtil;
	@Autowired
	BancsRetryUtil bancsretry;
	private static final Logger logger = LoggerFactory.getLogger(GenerateProsal.class);
	
	@Autowired	
	private PIIDecryption piiDecryption;
	
	@Autowired	
	private PIIEncryption piiEncryption;

	public Boolean createParty(String id, PaymentLogttbEntity proccedPuchaseRequest) {
		CreatParyEntity createPartyEntity = new CreatParyEntity();
		ProccedPruchaseRquest proccedPurchaseRequest = null;
		String proccedReuest = "";

		Boolean flag = false;
		try {
			createPartyEntity = createPartyRepo.getdataByLeadId(proccedPuchaseRequest.getLeadId());
			if (createPartyEntity == null) {
				createPartyEntity = new CreatParyEntity();
			}
			CreatPartyRequest creatPartyRequest = new CreatPartyRequest();
			proccedPurchaseRequest = obj.readValue(proccedPuchaseRequest.getClientRequest(), ProccedPruchaseRquest.class);
			
			if(StringUtils.isNotBlank(proccedPurchaseRequest.getDateOfBirth()) && !isValidDate(proccedPurchaseRequest.getDateOfBirth(), "yyyy-MM-dd")) {
				
				proccedReuest = getDecryptData(proccedPuchaseRequest.getClientRequest());
				proccedPurchaseRequest = obj.readValue(proccedReuest, ProccedPruchaseRquest.class);
			}
			
			creatPartyRequest.setServiceTransactionId(proposalUtil.getAlphaNumericRandomNumber());
			creatPartyRequest.setBusinessChannel(bancsMiddleWareConstant.getBussinesschanel());
			creatPartyRequest.setUserCode(bancsMiddleWareConstant.getUsercode());
			creatPartyRequest.setRoleCode(bancsMiddleWareConstant.getRolecode());
			creatPartyRequest.setStakeCode(BancsConstant.POLICY_HOL);
			creatPartyRequest.setTypeOfParty(BancsConstant.I);
			String gender = proccedPurchaseRequest.getGender();
			if (StringUtils.isEmpty(gender)) {
				gender = "M";
			}
			creatPartyRequest.setGender(gender);
			creatPartyRequest.setFirstName(proccedPurchaseRequest.getFirstName());
			creatPartyRequest.setMiddleName("");
			creatPartyRequest.setLastName(proccedPurchaseRequest.getLasttName());
			String DOB = proccedPurchaseRequest.getDateOfBirth();
			if (StringUtils.isNotBlank(DOB)) {
				creatPartyRequest.setDateOfBirth(getDob(DOB));
			} else {
				creatPartyRequest.setDateOfBirth("26/03/1990");
			}
			logger.info("DOB ****" + DOB);
			creatPartyRequest.setTitle(proposalUtil.getTitle(gender));
			PartyProperty partyproperties = new PartyProperty();
			ArrayList<SimpleProperty> simpleProperty = new ArrayList<>();
			simpleProperty.add(new SimpleProperty(BancsConstant.PHYSICALLY_CHALLENGED, BancsConstant.NO));
			simpleProperty.add(new SimpleProperty(BancsConstant.PARTY_PAYMENT_MODE, ""));
			simpleProperty.add(new SimpleProperty(BancsConstant.POLICY_HOL_TYPE, BancsConstant.CUSTOMER));
			simpleProperty.add(new SimpleProperty(BancsConstant.PARTY_CLASSFICATION, BancsConstant.GC));

			partyproperties.setSimpleProperty(simpleProperty);
			creatPartyRequest.setPartyProperty(partyproperties);
			ArrayList<PartyAddress> partyAddressList = new ArrayList<>();
			PartyAddress partyAddress = new PartyAddress();
			partyAddress.setOperationCode(BancsConstant.ADD);
			partyAddress.setAddressType(BancsConstant.ADDRESS_PREMENT);
			partyAddress.setAddress1(proccedPurchaseRequest.getAddress1());
			partyAddress.setAddress2(proccedPurchaseRequest.getAddress2());
			partyAddress.setAddress3("");
			partyAddress.setCountry("");
			partyAddress.setState("");
			partyAddress.setDistrict("");
			partyAddress.setCity("");
			partyAddress.setLocationId("");
			partyAddress.setPincode(proccedPurchaseRequest.getPincode());
			partyAddress.setMobileNo(proccedPurchaseRequest.getMobileNo());
			partyAddress.seteMailId(proccedPurchaseRequest.getEmail());
			partyAddressList.add(partyAddress);
			creatPartyRequest.setPartyAddress(partyAddressList);
			String createPartyRequest = obj.writeValueAsString(creatPartyRequest);
			logger.info("SerachOrCreatParty.createParty(), createPartyRequest :{}",createPartyRequest);
			String clientRequest = getEncrptData(createPartyRequest);
			logger.info("SerachOrCreatParty.createParty(), clientRequest :{}",clientRequest);
			createPartyEntity.setCoreRequest(clientRequest);
			createPartyEntity.setLeadId(proccedPurchaseRequest.getLeadId());
			String url = bancsMiddleWareConstant.getBaseurl() + bancsMiddleWareConstant.getCreatePartyurl();

			ResponseObj resposeObj = connectionUtil.getResponsefrmApi(url, createPartyRequest, false,
					"CREATEPATYTIMOUT");
			createPartyEntity.setCoreResponse(resposeObj.getCoreResponse());
			if (resposeObj.getIsSuccess()) {
				CreatPartyResponse resobj = obj.readValue(resposeObj.getCoreResponse(), CreatPartyResponse.class);
				if (resobj.getErrorCode() == BancsConstant.ZERO_INT_0
						&& resobj.getErrorDescription().equalsIgnoreCase(BancsConstant.ErrDescription)) {
					createPartyEntity.setPartyCode(resobj.getPartyCode());
					flag = true;
					proccedPuchaseRequest.setPartyId(resobj.getPartyCode());
					createPartyEntity.setCoreResponse(resposeObj.getCoreResponse());
				} else {
					createPartyEntity.setPartyCode(null);
					createPartyEntity.setErrorCode(String.valueOf(resobj.getErrorCode()));
					createPartyEntity.setErrorDesc(resobj.getErrorDescription());
					bancsretry.insertCollectPreiumRetry(proccedPuchaseRequest.getLeadId(),
							String.valueOf(proccedPuchaseRequest.getId()), "Create Party Failed");
					flag = false;
				}

			} else {
				if (resposeObj.getIsoccureEexcptionCathBlock()) {
					createPartyEntity.setErrorCode(null);
					createPartyEntity.setErrorDesc(resposeObj.getErrorDesc());
					bancsretry.insertCollectPreiumRetry(proccedPuchaseRequest.getLeadId(),
							String.valueOf(proccedPuchaseRequest.getId()), "Create Party Failed");
					flag = false;
				}
			}
			createPartyEntity.setCreatedDate(new java.sql.Date(new java.util.Date().getTime()));
			createPartyEntity.setUpdateDate(new java.sql.Date(new java.util.Date().getTime()));
		} catch (Exception e) {
			flag = false;
			bancsretry.insertCollectPreiumRetry(proccedPuchaseRequest.getLeadId(),
					String.valueOf(proccedPuchaseRequest.getId()), "Create Party Failed");
			createPartyEntity.setErrorDesc(e.getMessage());
			e.printStackTrace();
		} finally {
			createPartyRepo.save(createPartyEntity);
		}
		return flag;

	}

	public static String getDob(String dob) {
		SimpleDateFormat outputDateFormat = new SimpleDateFormat("dd/MM/yyyy");

		SimpleDateFormat inputDateFormat = new SimpleDateFormat("yyyy-MM-dd");

		try {

			Date date = inputDateFormat.parse(dob);

			String customerDob = outputDateFormat.format(date);

			return customerDob;
		} catch (Exception e) {

			e.printStackTrace();

		}
		return null;
	}
	
	private String getDecryptData(String clientRequest) {
		
		logger.info("SerachOrCreatParty.getDecryptData(), clientRequest :{}",clientRequest);
		
		try {
			
			ObjectNode objectNode = piiDecryption.getPaymentClientRequestDecrptData(clientRequest);
			return objectNode.toString();
		} catch (Exception ex) {
			logger.error("SerachOrCreatParty.getDecryptData(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return clientRequest;
		}
	}
	
	private String getEncrptData(String clientRequest) {
		
		logger.info("SerachOrCreatParty.getEncrptData(), clientRequest :{}",clientRequest);
		
		try {
			
			ObjectNode objectNode = piiEncryption.getPartyDetailsCoreRequestEncrptData(clientRequest);
			return objectNode.toString();
		} catch (Exception ex) {
			logger.error("SerachOrCreatParty.getDecryptData(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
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
