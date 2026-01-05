package com.shi.purchase.bancs.superstar;

import java.util.ArrayList;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.apiDto.SimpleProperty;
import com.shi.purchase.bancs.policycreation.GenerateProposalWithIssueQuote;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.prosalreqestDto.FlexiAddons;
import com.shi.purchase.bancs.prosalreqestDto.RiskInfo;
import com.shi.purchase.constant.BancsConstant;

public class SuperStarOptionalCover {
	
	private static final Logger logger = LoggerFactory.getLogger(SuperStarOptionalCover.class);
	
	private static ObjectMapper mapper = new ObjectMapper();

	public static void addQuestions(ArrayList<SimpleProperty> risksimpleProperty, RiskInfo riskInfo,
			ClientRequestRoot root) throws Exception {
		logger.info("womem care is optetd" + root.getObjPolicyEntryETT().getWomenCareOpted());
		if (StringUtils.isNotBlank(root.getObjPolicyEntryETT().getWomenCareOpted())
				&& BancsConstant.Y.equals(root.getObjPolicyEntryETT().getWomenCareOpted())) {
			logger.info("womem care is optetd if" + root.getObjPolicyEntryETT().getWomenCareOpted());
			if (riskInfo.getInsGender().equals("F") && !riskInfo.getInsRelation().equals("D")) {

				risksimpleProperty.add(new SimpleProperty("Women Care Opted",
						isNotBlank(root.getObjPolicyEntryETT().getWomenCareOpted())));

			}

		}

		risksimpleProperty.add(new SimpleProperty("Super Star Bonus Opted",
				isNotBlank(root.getObjPolicyEntryETT().getSuperStarBonus())));

		risksimpleProperty.add(new SimpleProperty("Annual Health Check-Opted",
				isNotBlank(root.getObjPolicyEntryETT().getAnnualHealthCheck())));
		
		risksimpleProperty.add(new SimpleProperty("Relationship Category", "A"));			
//		risksimpleProperty.add(new SimpleProperty("Women Care Opted Y/N ",
//				isNotBlank(root.getObjPolicyEntryETT().getWomenCareOpted())));
		risksimpleProperty.add(new SimpleProperty("High end Diagnostics Opted",
				isNotBlank(root.getObjPolicyEntryETT().getHighEndDiagnostics())));
		risksimpleProperty.add(new SimpleProperty("PA Cover Opted", isNotBlank(riskInfo.getPaCoverOpted())));

		risksimpleProperty.add(new SimpleProperty("PA Sum Insured", isNotBlank(riskInfo.getPaSumInsured())));
		risksimpleProperty.add(new SimpleProperty("Annual Health Check",
				isNotBlank(root.getObjPolicyEntryETT().getAnnualHealthCheck())));
		
		if(StringUtils.isNotBlank(root.getFlexiAddons())) {
			
			FlexiAddons flexiAddons = mapper.readValue(root.getFlexiAddons(), FlexiAddons.class);	
			
			if(StringUtils.isNotBlank(flexiAddons.getFlimitlesscareCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFlimitlesscareCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFlimitlesscareCoverYN()))) {
				
				risksimpleProperty.add(new SimpleProperty("Limitless Care Opted", BancsConstant.Y));
			} else {
				
				risksimpleProperty.add(new SimpleProperty("Limitless Care Opted", BancsConstant.EMPTY_STR));
			}
			
			if(StringUtils.isNotBlank(flexiAddons.getFconsumablesCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFconsumablesCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFconsumablesCoverYN()))) {
				
				risksimpleProperty.add(new SimpleProperty("Consumables cover opted", BancsConstant.Y));
			} else {
				
				risksimpleProperty.add(new SimpleProperty("Consumables cover opted", BancsConstant.EMPTY_STR));
			}
			
			if(StringUtils.isNotBlank(flexiAddons.getFvoluntaryDeductibleYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFvoluntaryDeductibleYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFvoluntaryDeductibleYN())) && StringUtils.isNotBlank(flexiAddons.getFvoluntaryDeductible())) {
				
				risksimpleProperty.add(new SimpleProperty("Voluntary Deductible Opted", flexiAddons.getFvoluntaryDeductible()));
			} else {
				
				risksimpleProperty.add(new SimpleProperty("Voluntary Deductible Opted", BancsConstant.EMPTY_STR));
			}
			
			if(StringUtils.isNotBlank(flexiAddons.getFcoPaymentYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFcoPaymentYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFcoPaymentYN())) && StringUtils.isNotBlank(flexiAddons.getFcoPayment())) {
				
				risksimpleProperty.add(new SimpleProperty("Voluntary co-payment Opted", flexiAddons.getFcoPayment()));
			} else {
				
				risksimpleProperty.add(new SimpleProperty("Voluntary co-payment Opted", BancsConstant.EMPTY_STR));
			}
			
			if (StringUtils.isNotBlank(riskInfo.getFQuickShield())) {
				
				risksimpleProperty.add(new SimpleProperty("Quick Shield Cover Opted", riskInfo.getFQuickShield().trim()));
			} else {
				
				risksimpleProperty.add(new SimpleProperty("Quick Shield Cover Opted", BancsConstant.EMPTY_STR));
			}
			
			if (StringUtils.isNotBlank(flexiAddons.getFfutureShieldYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFfutureShieldYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFfutureShieldYN()))) {
				
				risksimpleProperty.add(new SimpleProperty("Future Shield Cover Opted", BancsConstant.Y));
			} else {
				
				risksimpleProperty.add(new SimpleProperty("Future Shield Cover Opted", BancsConstant.EMPTY_STR));
			}
			
			if (StringUtils.isNotBlank(flexiAddons.getFmaternityExpensesYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFmaternityExpensesYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFmaternityExpensesYN())) && StringUtils.isNotBlank(flexiAddons.getFmaternityExpensesOption()) && StringUtils.isNotBlank(riskInfo.getInsRelation()) 
					&& (riskInfo.getInsRelation().equalsIgnoreCase("S") || riskInfo.getInsRelation().equalsIgnoreCase("SPOUSE") || riskInfo.getInsRelation().equalsIgnoreCase("L"))) {
				
				
				risksimpleProperty.add(new SimpleProperty("Maternity Benefit Opted", getMaternityOption(flexiAddons.getFmaternityExpensesOption().trim())));
				
				String submetirityLimt = StringUtils.isNotBlank(flexiAddons.getFmaternityExpensesSubLimit()) ? isNotBlank(flexiAddons.getFmaternityExpensesSubLimit()) : BancsConstant.EMPTY_STR;
				String maternityOpted = StringUtils.isNotBlank(flexiAddons.getFmaternityExpensesOption()) ? getMaternityOption(flexiAddons.getFmaternityExpensesOption()): BancsConstant.EMPTY_STR;
		
				if (StringUtils.isNotBlank(maternityOpted) && ("OPTB".equals(maternityOpted) || "OPTBC".equals(maternityOpted))) {
						
					submetirityLimt = "30000";
				}
				risksimpleProperty.add(new SimpleProperty("Sub Limit for Maternity", submetirityLimt));
			} else {
				
				risksimpleProperty.add(new SimpleProperty("Maternity Benefit Opted", BancsConstant.EMPTY_STR));
				risksimpleProperty.add(new SimpleProperty("Sub Limit for Maternity", BancsConstant.EMPTY_STR));
			}		
		} else {
	
			risksimpleProperty.add(new SimpleProperty("Limitless Care Opted", isNotBlank(root.getObjPolicyEntryETT().getLimitlessCare())));
			risksimpleProperty.add(new SimpleProperty("Consumables cover opted", isNotBlank(root.getObjPolicyEntryETT().getConsumablesCover())));
			risksimpleProperty.add(new SimpleProperty("Voluntary Deductible Opted", isNotBlank(root.getObjPolicyEntryETT().getVoluntaryDeductible())));
			risksimpleProperty.add(new SimpleProperty("Voluntary co-payment Opted", isNotBlank(root.getObjPolicyEntryETT().getVoluntaryCoPayment())));
			risksimpleProperty.add(new SimpleProperty("Quick Shield Cover Opted", isNotBlank(riskInfo.getQuickShield())));
			risksimpleProperty.add(new SimpleProperty("Future Shield Cover Opted", isNotBlank(root.getObjPolicyEntryETT().getFutureshield())));
				
			if (riskInfo.getInsRelation().equalsIgnoreCase("S") || riskInfo.getInsRelation().equalsIgnoreCase("SPOUSE") || riskInfo.getInsRelation().equalsIgnoreCase("L")) {
					
				risksimpleProperty.add(new SimpleProperty("Maternity Benefit Opted", isNotBlank(root.getObjPolicyEntryETT().getMaternityBenefitOpted())));
			}
				
			String submetirityLimt = isNotBlank(root.getObjPolicyEntryETT().getSubLimitForMaternity());
			String maternityOpted = root.getObjPolicyEntryETT().getMaternityBenefitOpted();
	
			if (StringUtils.isNotBlank(maternityOpted) && ("OPTB".equals(maternityOpted) || "OPTBC".equals(maternityOpted))) {
					
				submetirityLimt = "30000";
			}
				
			risksimpleProperty.add(new SimpleProperty("Sub Limit for Maternity", submetirityLimt));
		}
		
		risksimpleProperty.add(new SimpleProperty("Reduction of Specific disease waiting period Opted",
				isNotBlank(root.getObjPolicyEntryETT().getReductionSpecificDisease())));

		if (StringUtils.isNotBlank(riskInfo.getReductionPedWaitPeriod())) {
			risksimpleProperty.add(new SimpleProperty("Reduction of PED waiting period Opted",
					isNotBlank(riskInfo.getReductionPedWaitPeriod())));
			;
			risksimpleProperty.add(new SimpleProperty(BancsConstant.Buy_Back_PED, "Y"));

		}

		risksimpleProperty.add(new SimpleProperty("Smart Network Discount Opted",
				isNotBlank(root.getObjPolicyEntryETT().getSmartNetworkdiscount())));

		risksimpleProperty.add(new SimpleProperty("Room Rent Modification",
				isNotBlank(root.getObjPolicyEntryETT().getRoomRentModification())));

		risksimpleProperty.add(new SimpleProperty("International Second Opinion",
				isNotBlank(root.getObjPolicyEntryETT().getInternationalSecondOpinion())));

		risksimpleProperty.add(new SimpleProperty("Durable Medical Equipment",
				isNotBlank(root.getObjPolicyEntryETT().getDurableMedicalEquipment())));

		risksimpleProperty.add(new SimpleProperty("Compassionate Visit Opted",
				isNotBlank(root.getObjPolicyEntryETT().getCompassionateVisit())));

//		if ((riskInfo.getInsRelation().equals("S"))
//				&& riskInfo.getInsGender().equals("M") ) {
//			risksimpleProperty.add(new SimpleProperty("Maternity Benefit Opted",
//					isNotBlank(root.getObjPolicyEntryETT().getMaternityBenefitOpted())));
//		}

//		risksimpleProperty
//				.add(new SimpleProperty("Modern Treatment Opted", isNotBlank(root.getObjPolicyEntryETT().getModernTreatmentOpted())));

		risksimpleProperty.add(new SimpleProperty("Modern Treatment Opted",
				isNotBlank(root.getObjPolicyEntryETT().getModernTreatmentOpted())));

		risksimpleProperty.add(new SimpleProperty("Hospital Cash Opted",
				isNotBlank(root.getObjPolicyEntryETT().getHospitalcashOpted())));

		risksimpleProperty.add(new SimpleProperty("No of Days HOSPCASH",
				isNotBlank(root.getObjPolicyEntryETT().getHospitalCashDays())));
		risksimpleProperty.add(new SimpleProperty("Deductible HOSPCASH",
				getHospitalCashAmount(root.getObjPolicyEntryETT().getHospitalCashBenefitPerDay())));

//		risksimpleProperty.add(new SimpleProperty("NRI Discount Opted",
//				isNotBlank(root.getObjPolicyEntryETT().getNRIDiscountOpted())));

	}

	public static String isNotBlank(String str) {

		if (StringUtils.isNotBlank(str)) {
			return str;
		} else {
			return "";
		}
	}

	public static String getHospitalCashAmount(String str) {
		String returnStr = "";
		if ("1000".equals(str)) {
			returnStr = "1";
		}
		if ("2000".equals(str)) {
			returnStr = "2";
		}
		if ("3000".equals(str)) {
			returnStr = "3";
		}
		if ("4000".equals(str)) {
			returnStr = "4";
		}
		if ("5000".equals(str)) {
			returnStr = "5";
		}

		return returnStr;
	}
	
	public static String getMaternityOption(String str) {
		
		String returnStr = "";
		
		if ("OptionA".equals(str)) {
			returnStr = "OPTA";
		}
		if ("OptionB".equals(str)) {
			returnStr = "OPTB";
		}
		if ("OptionC".equals(str)) {
			returnStr = "OPTC";
		}
		if ("OptionA,OptionC".equals(str)) {
			returnStr = "OPTAC";
		}
		if ("OptionB,OptionC".equals(str)) {
			returnStr = "OPTBC";
		}

		return returnStr;
	}
}
