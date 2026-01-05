package com.shi.purchase.bancs.prosalreqestDto;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.apiDto.PartyAddress;
import com.shi.purchase.bancs.apiDto.PartyProperty;
import com.shi.purchase.bancs.apiDto.PolicyGenerationRoot;
import com.shi.purchase.bancs.apiDto.PolicyProperty;
import com.shi.purchase.bancs.apiDto.PolicyRelation;
import com.shi.purchase.bancs.apiDto.ProposerDetails;
import com.shi.purchase.bancs.apiDto.SimpleProperty;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.ckyc.PincodeLocation;
import com.shi.purchase.constant.BancsConstant;
import com.shi.purchase.constant.BancsMiddleWareConstant;
import com.shi.purchase.utility.PurchaseUtility;

@Component
public class GenerateProsalData {

	@Autowired
	ProductCodeUtil productUtil;
	@Autowired
	BancsMiddleWareConstant props;
	@Autowired
	PurchaseUtility purchaseuti;
	@Autowired
	ProposalUtil ProsalUtil;
	@Autowired
	riskDetailData riskDetailData;
	@Autowired
	policyPropertySimplePropertyData policyPropertySimplePropertyData;
	@Autowired
	policyPropertyMultiSetProperty policyPropertyMultiSetProperty;
	@Autowired
	PartyPropertySimpleData PartyPropertySimpleData;
	@Autowired
	CommonObjects commonObj;
	@Value("${shi.purchase.env}")
	private String currentEnv;

	private static final Logger logger = LoggerFactory.getLogger(GenerateProsalData.class);

	public PolicyGenerationRoot getGenerateProsalData(ClientRequestRoot root, String partyMemberCode,
			String scrollNumber, Boolean isBankdetailsUpdate) {
		logger.info("inside the bancs proposal Request");
		ObjectMapper objectMapper = new ObjectMapper();
		String json = "";
		PolicyGenerationRoot obj = new PolicyGenerationRoot();
		try {

			String productCode = productUtil.getProductDetails(root.getProductCode()).getProductId();
			obj.setProductCode(productCode);
				
			obj.setPaymentMode(BancsConstant.PAYMENT_MODE_C);	

			RiskInfo riskInfo = ProsalUtil.getRiskObject(root);
			
			String portability = StringUtils.isNotBlank(riskInfo.getPortabilityYN()) ? riskInfo.getPortabilityYN() : BancsConstant.EMPTY_STR;
						
		    String gstRevisedDateStr =	"22/09/2025";
		    
		    String proposalSubmittedDateStr = root.getObjPolicyEntryETT().getPolFmDt();
		    
		    DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy");
		    
		    LocalDate gstRevisedDate = LocalDate.parse(gstRevisedDateStr, dateFormat);
		    
		    LocalDate proposalSubmittedDate = LocalDate.parse(proposalSubmittedDateStr, dateFormat);
		    
		    logger.info("GenerateProsalData.getGenerateProsalData(), leadId :{} - productCode :{} - portability :{} - gstRevisedDate :{} - proposalSubmittedDate :{}",root.getLeadId(),productCode,portability,gstRevisedDate,proposalSubmittedDate);

/*			List<String> productList = Arrays.asList("TDTRIND1", "AACCFLT1", "AACCIND2");
			
			if(Objects.nonNull(root) && Objects.nonNull(root.getObjPolicyEntryETT()) && "true".equals(root.getObjPolicyEntryETT().getIsAssistedBy())
					&& (!BancsConstant.Y.equals(portability) || BancsConstant.Y.equals(portability)) && !productList.contains(productCode) && BancsConstant.ZERO_STRING_0.equals(root.getObjPolicyEntryETT().getGst())) {
				
				obj.setPolicyInceptionDate("22/09/2025");
			} else */ if(BancsConstant.SUPERSTARPRODUCT.equals(root.getProductCode()) && BancsConstant.Y.equals(portability)) {					
				
				DetailsOfPrevPolicy detailsOfPrevPolicy = riskInfo.getDetailsOfPrevPolicy().get(0);
				
				String policyExpireDateStr = detailsOfPrevPolicy.getPolicyToDate();
				
				DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
				
				LocalDate policyExpireDate = LocalDate.parse(policyExpireDateStr, dtf);
				
				LocalDate currentDate = LocalDate.now();							
				
				if(policyExpireDate.isBefore(currentDate)) {
					
					obj.setPolicyInceptionDate(currentDate.format(dtf));
				} else if(policyExpireDate.isAfter(currentDate) || policyExpireDate.equals(currentDate)) {
					
					obj.setPolicyInceptionDate(policyExpireDate.plusDays(1).format(dtf));					
				} 
			} else if(proposalSubmittedDate.isBefore(gstRevisedDate)) {
				
				obj.setPolicyInceptionDate(gstRevisedDateStr);		
			} else if("HCMPIND5".equals(root.getProductCode()) && BancsConstant.Y.equals(portability)) {
					
				List<String> policyToDateList = root.getObjPolicyEntryETT()
					    .getRiskInfo()
					    .stream()
					    .map(RiskInfo::getDetailsOfPrevPolicy)
					    .filter(list -> list != null && !list.isEmpty())
					    .map(list -> list.get(0))
					    .filter(Objects::nonNull)
					    .map(DetailsOfPrevPolicy::getPolicyToDate)
					    .filter(StringUtils::isNotBlank)
					    .collect(Collectors.toList());
				
				logger.info("GenerateProsalData.getGenerateProsalData(), policyToDateList :{}",policyToDateList);

				LocalDate latestDate = policyToDateList.stream()
				    .map(date -> LocalDate.parse(date, dateFormat))
				    .max(LocalDate::compareTo)
				    .orElse(null);
				
				LocalDate currentDate = LocalDate.now();	
				
				logger.info("GenerateProsalData.getGenerateProsalData(), latestDate :{} - currentDate :{}",policyToDateList,currentDate);
				
				if(latestDate.isBefore(currentDate)) {
					
					obj.setPolicyInceptionDate(currentDate.format(dateFormat));
				} else if(latestDate.isAfter(currentDate) || latestDate.equals(currentDate)) {
					
					obj.setPolicyInceptionDate(latestDate.plusDays(1).format(dateFormat));					
				} 	
				
				logger.info("GenerateProsalData.getGenerateProsalData(), policyInceptionDate :{}",obj.getPolicyInceptionDate());
			} else {
			
				obj.setPolicyInceptionDate(root.getObjPolicyEntryETT().getPolFmDt());			
			}
			
			logger.info("GenerateProsalData.getGenerateProsalData(), leadId :{} - policyInceptionDate :{}",root.getLeadId(),obj.getPolicyInceptionDate());
			
			commonObj.setisAddonProduct(root);
			commonObj.setAddonBaseProductId(root.getObjPolicyEntryETT().getBaseProductcode());
			commonObj.setRoot(root);
			obj.setPolicyExpiryDate(root.getObjPolicyEntryETT().getPolToDt());
			if (BancsConstant.TDTRIND1.equals(productCode)) {
				obj.setPolicyDurationunit("");
//				obj.setPolicyDuration("1");
				String travelMode = root.getObjPolicyEntryETT().getTravelMode();
				if ("Multimode".equals(travelMode)) {
					DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

					LocalDate currentDate = LocalDate.now();
					String polFormDate = currentDate.format(formatter);
					LocalDate nextYearDate = currentDate.plusYears(1).minusDays(1);
					String toDate = nextYearDate.format(formatter);
					logger.info("Current Date: " + currentDate);
					logger.info("Date After One Year: " + toDate);

					obj.setPolicyInceptionDate(polFormDate);
					obj.setPolicyExpiryDate(toDate);
				}
			} else {
				obj.setPolicyDurationunit(BancsConstant.POLICYDURATION_G);
//				obj.setPolicyDuration(root.getObjPolicyEntryETT().getPeriod().split(" ")[0]);
			}
			obj.setPolicyDuration(root.getObjPolicyEntryETT().getPeriod().split(" ")[0]);
						
			obj.setPaymentFrequency(ProsalUtil.getPaymentMode(root));
				
			obj.setScrollNumber(scrollNumber);
			// proposerDetails
			ProposerDetails proposerdata = new ProposerDetails();
			proposerdata.setPartyCode(partyMemberCode);
			proposerdata.setStakeCode(BancsConstant.POLICY_HOL);
			proposerdata.setTypeOfParty(BancsConstant.TYPE_OF_PARTY_I);
			proposerdata.setGender(ProsalUtil.getGender(root.getObjPolicyEntryETT().getGender()));
			proposerdata.setTitle(ProsalUtil.getTitle(root));
			String LastName = root.getObjPolicyEntryETT().getLastName();
			if (StringUtils.isEmpty(LastName)) {
				proposerdata.setLastName(" ");
			} else {
				proposerdata.setLastName(root.getObjPolicyEntryETT().getLastName());
			}
			proposerdata.setFirstName(root.getObjPolicyEntryETT().getFirstName());

			proposerdata.setDateOfBirth(root.getObjPolicyEntryETT().getDateOfBirth());
			String occMessageCod = BancsConstant.OCCUPATION;

			logger.info(" is not add on prouduct**" + root.getObjPolicyEntryETT().getIsAddonProduct2());
			if (StringUtils.isNotBlank(root.getObjPolicyEntryETT().getIsAddonProduct2())
					&& BancsConstant.YES.equals(root.getObjPolicyEntryETT().getIsAddonProduct2())) {
//				String strproducCode = ProsalUtil.getCommonMessage(BancsConstant.ADDONPRODCUT_COMM_CODE,
//						BancsConstant.COMMON);
//				if (StringUtils.isNotBlank(strproducCode)) {
//					List<String> allowedProductCodes = Arrays.asList(strproducCode.split(","));
//					logger.info("allowed code list*****" + allowedProductCodes);
//					if (allowedProductCodes.contains(productCode)) {
//						logger.info("allowed product cinside if**" + allowedProductCodes);
//						occMessageCod = BancsConstant.OCCADDONCOMMON + productCode;
//					}
//				}
				proposerdata.setOccupation(root.getObjPolicyEntryETT().getProposerOccupation());
				// occMessageCod = BancsConstant.OCCUPATION;

			} else if (root.getIsRenewalAddOn() != null && root.getIsRenewalAddOn().equalsIgnoreCase("Y")) {
				String occ = root.getObjPolicyEntryETT().getProposerOccupation();
				if (StringUtils.isNotBlank(occ)) {
					proposerdata.setOccupation(root.getObjPolicyEntryETT().getProposerOccupation());
				} else {
					proposerdata.setOccupation("020");
				}
			} else {

				logger.info("final Occupation common Code*****" + occMessageCod);
				String occ = ProsalUtil.getOccupationCode(root.getObjPolicyEntryETT().getProposerOccupation(),
						productCode, occMessageCod);

				proposerdata.setOccupation(occ);
			}
			proposerdata.setNationality(BancsConstant.NATIONALITY);

			// partyProperty

			// partyProperty ->simpleProperty
			ArrayList<SimpleProperty> simpleProrpertyData = PartyPropertySimpleData.getdata(root);
			PartyProperty propertydata = new PartyProperty();
			propertydata.setSimpleProperty(simpleProrpertyData);

			// partyProperty ->simpleProperty->multiSetProperty bank Details

			if (!StringUtils.isEmpty(root.getObjPolicyEntryETT().getProposerBank().getAccountNo())) {
				// Bank Details....
				if (!BancsConstant.YES.equals(root.getObjPolicyEntryETT().getIsAddonProduct2())) {

					propertydata.setMultiSetProperty(MultiSetPropertyData.getData(root, isBankdetailsUpdate));
				}
			}
			// proposedetails.setPartyProperty(propertydata);

			// party Address
			ArrayList<PartyAddress> PartyarrayList = new ArrayList<>();
			PartyAddress address = new PartyAddress();

			address.setAddressType(BancsConstant.ADDRESS_PREMENT);
			String pincode = root.getObjPolicyEntryETT().getPincode();

			String locationId = "";
			logger.info("product Code *****" + productCode);
			if (productCode.equals("HASPSTD1") || productCode.equals("HPRMSTD1")) {

				try {
					PincodeLocation pincodeOb = new PincodeLocation();
					if (!StringUtils.isEmpty(pincode)) {
						pincodeOb = purchaseuti.enquirePincode(pincode);
					}
					locationId = pincodeOb.getLocationCode();
				} catch (Exception e) {
					locationId = "";
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
			logger.info("location Id *****" + locationId);
			address.setAddress1(root.getObjPolicyEntryETT().getAddress1());
			address.setAddress2(root.getObjPolicyEntryETT().getAddress2());
			address.setAddress3(root.getObjPolicyEntryETT().getAddress3());
			address.setCity("");
			address.setDistrict("");
			address.setMobileNo(root.getObjPolicyEntryETT().getMobileNo());
			logger.info("Email Id" + root.getObjPolicyEntryETT().getMailId());
			String ss = root.getObjPolicyEntryETT().getMailId();
			address.seteMailId(ss);
			address.setPincode(pincode);
			if (StringUtils.isNotBlank(partyMemberCode)) {
				address.setOperationCode(BancsConstant.OPERTAION_CODE_UPDATE);
			} else {
				address.setOperationCode(BancsConstant.OPERTAION_CODE_ADD);
			}
			address.setLocationId(locationId);
			PartyarrayList.add(address);
			address = new PartyAddress();

			address.setAddressType(BancsConstant.ADDRESS_OFFICE);

			address.setAddress1(root.getObjPolicyEntryETT().getResiAddres1());
			address.setAddress2(root.getObjPolicyEntryETT().getResiAddres2());
			address.setAddress3(root.getObjPolicyEntryETT().getResiAddres3());
			address.setCity("");
			address.setDistrict("");
			address.setPincode(root.getObjPolicyEntryETT().getResiPinCode());
			address.setMobileNo(root.getObjPolicyEntryETT().getMobileNo());
			address.seteMailId(root.getObjPolicyEntryETT().getMailId());
			address.setPincode(root.getObjPolicyEntryETT().getPincode());
			if (StringUtils.isNotBlank(partyMemberCode)) {
				address.setOperationCode(BancsConstant.OPERTAION_CODE_UPDATE);
			} else {
				address.setOperationCode(BancsConstant.OPERTAION_CODE_ADD);
			}
			address.setLocationId("");// need to get it form client;
			PartyarrayList.add(address);

			proposerdata.setPartyProperty(propertydata);
			proposerdata.setPartyAddress(PartyarrayList);

			obj.setProposerDetails(proposerdata);

			PolicyProperty policyProperty = new PolicyProperty();

			policyProperty.setSimpleProperty(policyPropertySimplePropertyData.getData(root));
			policyProperty.setMultiSetProperty(policyPropertyMultiSetProperty.getData(root));
			obj.setPolicyProperty(policyProperty);

			ArrayList<PolicyRelation> policyRelation = new ArrayList<>();

			policyRelation.add(new PolicyRelation(BancsConstant.OPERTAION_CODE_ADD, BancsConstant.BRANCH,
					root.getObjPolicyEntryETT().getDivnCode(), "3"));

			/*
			 * policyRelation .add(new PolicyRelation(BancsConstant.OPERTAION_CODE_ADD,
			 * BancsConstant.BRANCH, "700002", "3"));
			 */
			String intermediateCode = ProsalUtil.getCommonMessage("INTERMEDIATECODE", BancsConstant.COMMON);
			String configIntermidateCode = ProsalUtil.jsonTohasMap(intermediateCode)
					.get(root.getObjPolicyEntryETT().getDivnCode());

			String StakeCode = ProsalUtil.getCommonMessage("StackCode", BancsConstant.COMMON);
			String StakeCodeconfigCode = ProsalUtil.jsonTohasMap(StakeCode)
					.get(root.getObjPolicyEntryETT().getDivnCode());
			if (StringUtils.isEmpty(configIntermidateCode)) {
				configIntermidateCode = root.getObjPolicyEntryETT().getIntMdryCode();
			}

			String StakeCodeconfigCodeInterMediatery = ProsalUtil.jsonTohasMap(StakeCode)
					.get(root.getObjPolicyEntryETT().getIntMdryCode());
			if (StringUtils.isNotBlank(StakeCodeconfigCodeInterMediatery)) {
				StakeCodeconfigCode = StakeCodeconfigCodeInterMediatery;
			}

			if (StringUtils.isEmpty(StakeCodeconfigCode)) {
				StakeCodeconfigCode = "BROKER";
			}

			logger.info("intermediate Code***" + configIntermidateCode);
			logger.info("Stake Code***" + StakeCodeconfigCode);
			policyRelation.add(new PolicyRelation(BancsConstant.OPERTAION_CODE_ADD, StakeCodeconfigCode,
					root.getObjPolicyEntryETT().getIntMdryCode(), "100"));

			policyRelation.add(new PolicyRelation(BancsConstant.OPERTAION_CODE_ADD, BancsConstant.SO,
					root.getObjPolicyEntryETT().getFfCode(), "0"));

			if ("700026".equals(root.getObjPolicyEntryETT().getDivnCode())
					&& "CO0000000262".equals(root.getObjPolicyEntryETT().getIntMdryCode())) {

				policyRelation.add(new PolicyRelation(BancsConstant.OPERTAION_CODE_ADD, "SITE", "ST2139378184", "0"));
				if (currentEnv.equalsIgnoreCase("uat")) {
					policyRelation.add(new PolicyRelation(BancsConstant.OPERTAION_CODE_ADD, BancsConstant.SP,
							"SP0422315478", "0"));
				} else {
					policyRelation.add(new PolicyRelation(BancsConstant.OPERTAION_CODE_ADD, BancsConstant.SP,
							"SP0101706744", "0"));

				}
				// SP0101706744 prod
			} 
			
			String spCode = ProsalUtil.getCommonMessage("spcode", BancsConstant.COMMON);
			String spCodeConfig = ProsalUtil.jsonTohasMap(spCode).get(root.getObjPolicyEntryETT().getIntMdryCode());
			
			logger.info("GenerateProsalData.getGenerateProsalData(), spCode = " + spCode + ", spCodeConfig = " + spCodeConfig);
			
			if(StringUtils.isNotBlank(spCodeConfig)) {
				
				policyRelation.add(new PolicyRelation(BancsConstant.OPERTAION_CODE_ADD, BancsConstant.SP, spCodeConfig, "0"));
			}

			obj.setPolicyRelations(policyRelation);

			// policyRelations --End

			obj.setRiskDetails(riskDetailData.getRiskDetails(root, productCode));

			obj.setServiceTransactionId(root.getQuoteId() + "_" + root.getLeadId());
			obj.setBusinessChannel(props.getBussinesscode());
			obj.setUserCode(props.getUsercode());
			obj.setRoleCode(props.getRolecode());

			json = objectMapper.writeValueAsString(obj);
			
			logger.info("GenerateProsalData.getGenerateProsalData(), json = " + json);

		} catch (Exception e) {
			e.printStackTrace();
		}
		return obj;
	}	
}
