package com.shi.purchase.bancs.proposalpdfcreation;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.prosalreqestDto.DetailsOfPrevPolicy;
import com.shi.purchase.bancs.prosalreqestDto.PortabilityDetail;
import com.shi.purchase.bancs.prosalreqestDto.ProposalAnswers;
import com.shi.purchase.bancs.prosalreqestDto.RiskInfo;

public class PortabilityFormMappingReq {
	
	private static final Logger logger = LoggerFactory.getLogger(PortabilityFormAPDFGeneration.class);
	
	private ObjectMapper mapper = new ObjectMapper();

	public PortabilityFormReq mappingReqToPojo(GenerateProposalEntity prosalEntity, ClientRequestRoot clientobject)

	{
		PortabilityFormReq formReq = null;
		try {

			formReq = new PortabilityFormReq();

			ArrayList<PortabilityInsureDetails> portabilityInsureDetails = new ArrayList<PortabilityInsureDetails>();

			ArrayList<PortabilityFamilyMemberDetails> portabilityFamilyMemberDetails = new ArrayList<PortabilityFamilyMemberDetails>();

			ArrayList<RiskInfo> riskInfo = clientobject.getObjPolicyEntryETT().getRiskInfo();

			for (RiskInfo info : riskInfo) {
				
				List<DetailsOfPrevPolicy> detailsOfPrevPolicies = info.getDetailsOfPrevPolicy();
				
				if(Objects.isNull(detailsOfPrevPolicies)) {
					
					continue;
				}
				
				PortabilityDetail detail = info.getPortabilityDetail();				
				PortabilityInsureDetails portabilityInsureDetails2 = new PortabilityInsureDetails();	
				PortabilityFamilyMemberDetails portabilityFamilyMemberDetails2 = new PortabilityFamilyMemberDetails();
				DetailsOfPrevPolicy prevPolicy = getDetailsOfPrevPolicy(detailsOfPrevPolicies);
				portabilityInsureDetails2.setNameOfThePolicyHolder(info.getInsuredName());
				portabilityInsureDetails2.setNameOfTheInsurer(detail.getPreInsurerName());
				portabilityInsureDetails2.setAddressLine1(clientobject.getObjPolicyEntryETT().getResiAddres1());
				portabilityInsureDetails2.setAddressLine2(clientobject.getObjPolicyEntryETT().getResiAddres2());
				portabilityInsureDetails2.setPincode(clientobject.getObjPolicyEntryETT().getResiPinCode());
				portabilityInsureDetails2.setState(clientobject.getObjPolicyEntryETT().getResiCity());
				portabilityInsureDetails2.setCity(clientobject.getObjPolicyEntryETT().getResiCity());
				portabilityInsureDetails2.setArea(clientobject.getObjPolicyEntryETT().getResiArea());
				portabilityInsureDetails2.setTelephoneNo(clientobject.getObjPolicyEntryETT().getMobileNo());
				portabilityInsureDetails2.setEmailId(clientobject.getObjPolicyEntryETT().getMailId());
				portabilityInsureDetails2.setAadhaarNo(clientobject.getObjPolicyEntryETT().getAadharEnrollmentNo());
				portabilityInsureDetails2.setPanNo(detail.getPanNo());
				portabilityInsureDetails2.setNameOfTheProduct(prevPolicy.getProductName());
				portabilityInsureDetails2.setPolicyNumber(detail.getPrePolicyNo());

				portabilityInsureDetails2.setPeriodOfInsurance(getUpdatedDateFormat(prevPolicy));
				String policyType = prevPolicy.getPolicyType();
				portabilityInsureDetails2.setTypeOfPolicy(policyType.substring(0, 1).toUpperCase()+policyType.substring(1));

				portabilityInsureDetails2.setPolicyInceptionDate(detail.getInceptionDate());
				portabilityInsureDetails2.setNameOfTheProductProposed(prosalEntity.getProductDesc());
				portabilityInsureDetails2.setSumInsuredProposed(info.getSumInsured());
				portabilityInsureDetails2.setReasonOfPortability(
						getReasonValue(clientobject.getObjPolicyEntryETT().getPortabilityReason()));

				portabilityInsureDetails.add(portabilityInsureDetails2);

				portabilityFamilyMemberDetails2.setNameOfClaimExperienceTheFamilyMember(info.getInsuredName());
				portabilityFamilyMemberDetails2.setGender(info.getInsGender());
				portabilityFamilyMemberDetails2.setMemberId("");
				portabilityFamilyMemberDetails2.setDateOfBirth(info.getDateOfBirth());
				portabilityFamilyMemberDetails2.setAgeInCompletedYears(info.getAgeInYears());
				
				if(StringUtils.isNotBlank(prevPolicy.getPolicyToDate()) && StringUtils.isNotBlank(detail.getFirstRiskInceptionDate())) {
					
					String policyToDate = StringUtils.isNotBlank(prevPolicy.getPolicyToDate()) ? prevPolicy.getPolicyToDate() : "12/12/2025" ;
					String firstRiskInceptionDate = StringUtils.isNotBlank(detail.getFirstRiskInceptionDate()) ? detail.getFirstRiskInceptionDate() : "25/10/2025";
					portabilityFamilyMemberDetails2.setNoOfYearOfContinousCoverage(getNoOfContinuesCoverage(policyToDate, firstRiskInceptionDate));
				} else {
					
					portabilityFamilyMemberDetails2.setNoOfYearOfContinousCoverage(String.valueOf(detailsOfPrevPolicies.size()));
				}
								
				portabilityFamilyMemberDetails2.setSumInsured(prevPolicy.getSumInsured());
				portabilityFamilyMemberDetails2.setCumulativeBonus(calculateValue(detailsOfPrevPolicies, "cumBonus"));
				portabilityFamilyMemberDetails2.setNoOfClaims(calculateValue(detailsOfPrevPolicies, "noOfClaims"));
				portabilityFamilyMemberDetails2.setAmount(calculateValue(detailsOfPrevPolicies, "claimAmount"));

				portabilityFamilyMemberDetails.add(portabilityFamilyMemberDetails2);
			}
			portabilityInsureDetails = portabilityInsureDetails.stream().filter(pid -> StringUtils.isNotBlank(pid.getNameOfTheInsurer())).filter(distinctByKey(PortabilityInsureDetails::getNameOfTheInsurer)).collect(Collectors.toCollection(ArrayList::new));
			formReq.setPortabilityInsureDetails(portabilityInsureDetails);

			formReq.setPortabilityFamilyMemberDetails(portabilityFamilyMemberDetails);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return formReq;
	}

	public DetailsOfPrevPolicy getDetailsOfPrevPolicy(List<DetailsOfPrevPolicy> detailsOfPrevPolicies) {
		
		DetailsOfPrevPolicy detailsOfPrevPolicy = new DetailsOfPrevPolicy();
		try {
			DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

			detailsOfPrevPolicy = detailsOfPrevPolicies.stream().filter(obj -> StringUtils.isNotBlank(obj.getPolicyToDate())).max(Comparator.comparing(obj -> LocalDate.parse(obj.getPolicyToDate(), dateTimeFormatter))).orElse(null);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return detailsOfPrevPolicy;
	}

	public String getUpdatedDateFormat(DetailsOfPrevPolicy prevPolicy) {
		String dateStr1 = prevPolicy.getPolicyFormDate();
		String dateStr2 = prevPolicy.getPolicyToDate();
		String formattedResult = "";
		SimpleDateFormat inputFormat = new SimpleDateFormat("dd/MM/yyyy");
		SimpleDateFormat outputFormat = new SimpleDateFormat("MMMM dd, yyyy");
		try {

			Date date1 = inputFormat.parse(dateStr1);
			Date date2 = inputFormat.parse(dateStr2);

			formattedResult = outputFormat.format(date1) + " - " + outputFormat.format(date2);

		} catch (Exception e) {
			e.printStackTrace();
		}
		return formattedResult;
	}

	public String calculateValue(List<DetailsOfPrevPolicy> detailsOfPrevPolicies, String status) {
		int sum = 0;
		String value = "";
		try {
			for (DetailsOfPrevPolicy detailsOfPrevPolicy : detailsOfPrevPolicies) {
				if (status.equalsIgnoreCase("claimAmount")) {
					sum = sum + (StringUtils.isNotBlank(detailsOfPrevPolicy.getClaimAmount()) ? Integer.parseInt(detailsOfPrevPolicy.getClaimAmount()) : 0);
				} else if (status.equalsIgnoreCase("cumBonus")) {
					sum = sum + (StringUtils.isNotBlank(detailsOfPrevPolicy.getCumBonus()) ? Integer.parseInt(detailsOfPrevPolicy.getCumBonus()) : 0);
				} else if (status.equalsIgnoreCase("noOfClaims")) {
					sum = sum + (StringUtils.isNotBlank(detailsOfPrevPolicy.getNoOfClaims()) ? Integer.parseInt(detailsOfPrevPolicy.getNoOfClaims()) : 0);
				}
			}
			value = String.valueOf(sum);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return value;
	}

	public String getReasonValue(String data) {

		String reason = "";
		try {
			String jsonData = "{\r\n" + "    \"POR_RSN_001\": \"Service problem\",\r\n"
					+ "\"POR_RSN_002\": \"Price is better\",\r\n" + "\"POR_RSN_003\": \"Product is not suitable\",\r\n"
					+ "\"POR_RSN_004\": \"Dissatisfied with existing insurer\",\r\n"
					+ "\"POR_RSN_005\": \"Claim not handled properly\",\r\n"
					+ "\"POR_RSN_006\": \"Policy servicing by current insurer is not good\",\r\n"
					+ "\"POR_RSN_007\": \"Premium rates with existing insurer is high/costly\",\r\n"
					+ "\"POR_RSN_008\": \"Wider coverage available with new insurer\",\r\n"
					+ "\"POR_RSN_009\": \"Wrong repudiation of claims by current insurer\",\r\n"
					+ "\"POR_RSN_010\": \"Wrong deductions in claims/Claims settled for less amounts\",\r\n"
					+ "\"POR_RSN_011\": \"Delay in claim settlements\",\r\n"
					+ "\"POR_RSN_012\": \"Delay in policy issuance\",\r\n"
					+ "\"POR_RSN_013\": \"Renewal notices not received\",\r\n"
					+ "\"POR_RSN_014\": \"Existing agent not providing service\",\r\n"
					+ "\"POR_RSN_015\": \"Any Other\"\r\n" + "}";
			HashMap<String, String> hm = jsonTohasMap(jsonData);
			reason = hm.get(data);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return reason;
	}

	public HashMap<String, String> jsonTohasMap(String str) {
		HashMap<String, String> hashMap = null;

		try {
			ObjectMapper objectMapper = new ObjectMapper();
			hashMap = objectMapper.readValue(str, new TypeReference<HashMap<String, String>>() {
			});
		} catch (Exception e) {
			e.printStackTrace();
		}
		return hashMap;
	}

	private <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
		Set<Object> seen = ConcurrentHashMap.newKeySet();
		return t -> seen.add(keyExtractor.apply(t));
	}
	
	private static String getNoOfContinuesCoverage(String policyToDate, String firstRiskInceptionDate) {
		
		String rVal = "0";
		
		logger.info("PortabilityFormMappingReq.getNoOfContinuesCoverage(), policyToDate :{} - firstRiskInceptionDate :{}",policyToDate,firstRiskInceptionDate);
		
		try {
		
			if(StringUtils.isNotBlank(policyToDate) && StringUtils.isNotBlank(firstRiskInceptionDate)) {
							
		        SimpleDateFormat inputFormat = new SimpleDateFormat("dd/MM/yyyy");
		        SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd");
		        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
		        
		        Date date = inputFormat.parse(policyToDate);
		        String formattedDate = outputFormat.format(date);
		        
		        Date firstInceptionDate = inputFormat.parse(firstRiskInceptionDate);
		        String formattedDate1 = outputFormat.format(firstInceptionDate);
		        
		        LocalDate date1 = LocalDate.parse(formattedDate1, formatter);
		        LocalDate date2 = LocalDate.parse(formattedDate, formatter);

		        return Long.toString(ChronoUnit.YEARS.between(date1, date2));
			} else {
				
				return rVal;
			}
		} catch (ParseException ex) {
			
			logger.error("PortabilityFormMappingReq.getNoOfContinuesCoverage(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			ex.printStackTrace();
			return rVal;
		}				
	}
}