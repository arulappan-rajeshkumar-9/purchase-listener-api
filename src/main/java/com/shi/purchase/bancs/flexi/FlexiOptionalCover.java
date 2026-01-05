package com.shi.purchase.bancs.flexi;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.apiDto.SimpleProperty;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.prosalreqestDto.FlexiAddons;
import com.shi.purchase.bancs.prosalreqestDto.RiskInfo;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.constant.BancsConstant;

public class FlexiOptionalCover {
	
	private static final Logger logger = LoggerFactory.getLogger(FlexiOptionalCover.class);
	
	private static ObjectMapper mapper = new ObjectMapper();
	
	public static void addQuestions(ArrayList<SimpleProperty> risksimpleProperty, RiskInfo riskInfoReq, ClientRequestRoot root) throws Exception {
		
		FlexiAddons flexiAddons = mapper.readValue(root.getFlexiAddons(), FlexiAddons.class);		
		
		if(StringUtils.isNotBlank(flexiAddons.getFlimitLoyaltyBonusCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFlimitLoyaltyBonusCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFlimitLoyaltyBonusCoverYN()))) {
			
			logger.info("FlexiOptionalCover.addQuestions(), flimitLoyaltyBonusCoverYN = " + flexiAddons.getFlimitLoyaltyBonusCoverYN());
			
			risksimpleProperty.add(new SimpleProperty("Flexi Limitless Loyalty Bonus", BancsConstant.Y));
		} else {
			
			risksimpleProperty.add(new SimpleProperty("Flexi Limitless Loyalty Bonus", BancsConstant.EMPTY_STR));
		}
		
//		risksimpleProperty.add(new SimpleProperty("Flexi Limitless Care", isNotBlank("")));
		
		if(StringUtils.isNotBlank(flexiAddons.getFsumInsuredMultiplierCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFsumInsuredMultiplierCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFsumInsuredMultiplierCoverYN()))) {
			
			logger.info("FlexiOptionalCover.addQuestions(), fsumInsuredMultiplierCoverYN = " + flexiAddons.getFsumInsuredMultiplierCoverYN());
			
			risksimpleProperty.add(new SimpleProperty("Flexi Sum Insured Multiplier", BancsConstant.Y));
		} else {
			
			risksimpleProperty.add(new SimpleProperty("Flexi Sum Insured Multiplier", BancsConstant.EMPTY_STR));
		}
		
		if(StringUtils.isNotBlank(flexiAddons.getFpremiumReturnCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFpremiumReturnCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFpremiumReturnCoverYN()))) {
		
			logger.info("FlexiOptionalCover.addQuestions(), fpremiumReturnCoverYN = " + flexiAddons.getFpremiumReturnCoverYN());
			
			risksimpleProperty.add(new SimpleProperty("Flexi Premium Return", BancsConstant.Y));
		} else {
			
			risksimpleProperty.add(new SimpleProperty("Flexi Premium Return", BancsConstant.EMPTY_STR));
		}
		
		if(StringUtils.isNotBlank(flexiAddons.getFhealthBoosterCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFhealthBoosterCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFhealthBoosterCoverYN()))) {
			
			logger.info("FlexiOptionalCover.addQuestions(), fhealthBoosterCoverYN = " + flexiAddons.getFhealthBoosterCoverYN());
			
			risksimpleProperty.add(new SimpleProperty("Flexi Health Booster", BancsConstant.Y));
		} else {
			
			risksimpleProperty.add(new SimpleProperty("Flexi Health Booster", BancsConstant.EMPTY_STR));
		}
		
//		risksimpleProperty.add(new SimpleProperty("Flexi Global Cover", isNotBlank("")));
		
//		risksimpleProperty.add(new SimpleProperty("Flexi Global Cover Sum Insured", isNotBlank("")));
		
//		risksimpleProperty.add(new SimpleProperty("Flexi Global Cover Voluntary Copay", isNotBlank("")));
		
//		risksimpleProperty.add(new SimpleProperty("Flexi Durable Medical Equiment Cover", isNotBlank("")));
		
		if(StringUtils.isNotBlank(flexiAddons.getFdurableMedicalEquipmentYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFdurableMedicalEquipmentYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFdurableMedicalEquipmentYN())) && StringUtils.isNotBlank(flexiAddons.getFdurableMedicalEquipment())) {
			
			logger.info("FlexiOptionalCover.addQuestions(), fdurableMedicalEquipmentYN = " + flexiAddons.getFdurableMedicalEquipmentYN() + ", fdurableMedicalEquipment = " + flexiAddons.getFdurableMedicalEquipment());
			
			risksimpleProperty.add(new SimpleProperty("Flexi Durable Medical Equiment Cover", BancsConstant.Y));
			
			risksimpleProperty.add(new SimpleProperty("Flexi Durable Medical Equiment Sum Insured", getAmountForCoreFormat(flexiAddons.getFdurableMedicalEquipment()).trim()));
		} else {
			
			risksimpleProperty.add(new SimpleProperty("Flexi Durable Medical Equiment Cover", BancsConstant.EMPTY_STR));
			
			risksimpleProperty.add(new SimpleProperty("Flexi Durable Medical Equiment Sum Insured", BancsConstant.EMPTY_STR));
		}
		
		if(StringUtils.isNotBlank(flexiAddons.getFnursingatHomeYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFnursingatHomeYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFnursingatHomeYN())) && StringUtils.isNotBlank(flexiAddons.getFnursingatHomePremium())) {
		
			logger.info("FlexiOptionalCover.addQuestions(), fnursingatHomeYN = " + flexiAddons.getFnursingatHomeYN() + ", fnursingatHomePremium = " + flexiAddons.getFnursingatHomePremium());
			
			risksimpleProperty.add(new SimpleProperty("Flexi Nursing At Home", BancsConstant.Y));
			risksimpleProperty.add(new SimpleProperty("Flexi Nursing At Home Cash Limit", getAmountForCoreFormat(flexiAddons.getFnursingatHomePremium())));
		} else {
			
			risksimpleProperty.add(new SimpleProperty("Flexi Nursing At Home", BancsConstant.EMPTY_STR));
			risksimpleProperty.add(new SimpleProperty("Flexi Nursing At Home Cash Limit", BancsConstant.EMPTY_STR));
		}		
		
		if(StringUtils.isNotBlank(flexiAddons.getFpreventiveHealthCheckupYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFpreventiveHealthCheckupYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFpreventiveHealthCheckupYN())) && StringUtils.isNotBlank(flexiAddons.getFpreventiveHealthCheckup())
				&& StringUtils.isNotBlank(riskInfoReq.getAgeInYears()) && Integer.parseInt(riskInfoReq.getAgeInYears()) >= 18) {
		
			logger.info("FlexiOptionalCover.addQuestions(), fpreventiveHealthCheckupYN = " + flexiAddons.getFpreventiveHealthCheckupYN() + ", fpreventiveHealthCheckup = " + flexiAddons.getFpreventiveHealthCheckup() + ", age = " + riskInfoReq.getAgeInYears());
			
			risksimpleProperty.add(new SimpleProperty("Flexi Preventive Health Checkup", BancsConstant.Y));		
			risksimpleProperty.add(new SimpleProperty("Flexi Preventive Health Checkup Package", getHealthCheckUpAmountForCoreFormat(flexiAddons.getFpreventiveHealthCheckup().trim())));
		} else {
			
			risksimpleProperty.add(new SimpleProperty("Flexi Preventive Health Checkup", BancsConstant.EMPTY_STR));			
			risksimpleProperty.add(new SimpleProperty("Flexi Preventive Health Checkup Package", BancsConstant.EMPTY_STR));
		}
		
		String portablility = getRiskObject(root).getPortabilityYN();
		
		String getAgeInYears = getfStayFitStatusForPortability(riskInfoReq , portablility);
		
		logger.info("FlexiOptionalCover.addQuestions(), getAgeInYears = ", getAgeInYears);
		
		if(BancsConstant.Y.equalsIgnoreCase(portablility) && StringUtils.isNotBlank(flexiAddons.getFstayFitYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFstayFitYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFstayFitYN())) && StringUtils.isNotBlank(flexiAddons.getFstayFitOption())
				&& (StringUtils.isNotBlank(getAgeInYears) && 18<=Integer.parseInt(getAgeInYears) && 60 >= Integer.parseInt(getAgeInYears))) {
			
			logger.info("FlexiOptionalCover.addQuestions(), portability fstayFitYN = " + flexiAddons.getFstayFitYN() + ", portability fstayFitOption = " + flexiAddons.getFstayFitOption() + ", portability age = " + getAgeInYears);
			
			risksimpleProperty.add(new SimpleProperty("Flexi Stay Fit", BancsConstant.Y));
			risksimpleProperty.add(new SimpleProperty("Flexi Stay Fit Option", getStayFitForCoreFormat(flexiAddons.getFstayFitOption().trim())));
		} else if(StringUtils.isNotBlank(flexiAddons.getFstayFitYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFstayFitYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFstayFitYN())) && StringUtils.isNotBlank(flexiAddons.getFstayFitOption()) 
				&& (StringUtils.isNotBlank(riskInfoReq.getAgeInYears()) && 18<=Integer.parseInt(riskInfoReq.getAgeInYears()) && 60 >= Integer.parseInt(riskInfoReq.getAgeInYears()))) {
			
			logger.info("FlexiOptionalCover.addQuestions(), fstayFitYN = " + flexiAddons.getFstayFitYN() + ", fstayFitOption = " + flexiAddons.getFstayFitOption() + ", age = " + getAgeInYears);
			
			risksimpleProperty.add(new SimpleProperty("Flexi Stay Fit", BancsConstant.Y));
			risksimpleProperty.add(new SimpleProperty("Flexi Stay Fit Option", getStayFitForCoreFormat(flexiAddons.getFstayFitOption().trim())));
		} else {
			
			risksimpleProperty.add(new SimpleProperty("Flexi Stay Fit", BancsConstant.EMPTY_STR));
			risksimpleProperty.add(new SimpleProperty("Flexi Stay Fit Option", BancsConstant.EMPTY_STR));
		}
				
		if( StringUtils.isNotBlank(riskInfoReq.getInsGender()) && "F".equalsIgnoreCase(riskInfoReq.getInsGender()) && (StringUtils.isNotBlank(riskInfoReq.getAgeInYears()) && Integer.parseInt(riskInfoReq.getAgeInYears()) >= 12) 
				&& StringUtils.isNotBlank(flexiAddons.getFmamtaYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFmamtaYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFmamtaYN())) && StringUtils.isNotBlank(flexiAddons.getFmamtaOption())) {
			
			logger.info("FlexiOptionalCover.addQuestions(), gender = " + riskInfoReq.getInsGender() + ", age = " + riskInfoReq.getAgeInYears() + ", fmamtaYN = " + flexiAddons.getFmamtaYN() + ", fmamtaOption = " + flexiAddons.getFmamtaOption());
			
			risksimpleProperty.add(new SimpleProperty("Flexi Mamta", BancsConstant.Y));
			
			risksimpleProperty.add(new SimpleProperty("Flexi Mamta Plan", getPlanForCoreFormat(flexiAddons.getFmamtaOption().trim())));
		} else {
			
			risksimpleProperty.add(new SimpleProperty("Flexi Mamta", BancsConstant.EMPTY_STR));
			
			risksimpleProperty.add(new SimpleProperty("Flexi Mamta Plan", BancsConstant.EMPTY_STR));
		}
		
		if( StringUtils.isNotBlank(riskInfoReq.getInsGender()) && StringUtils.isNotBlank(riskInfoReq.getAgeInYears()) && Integer.parseInt(riskInfoReq.getAgeInYears()) >= 56
				&& StringUtils.isNotBlank(flexiAddons.getFparamSevaYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFparamSevaYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFparamSevaYN())) && StringUtils.isNotBlank(flexiAddons.getFparamSevaOption())) {
			
			logger.info("FlexiOptionalCover.addQuestions(), gender = " + riskInfoReq.getInsGender() + ", age = " + riskInfoReq.getAgeInYears() + ", fparamSevaYN = " + flexiAddons.getFparamSevaYN() + ", fparamSevaOption = " + flexiAddons.getFparamSevaOption());
			
			risksimpleProperty.add(new SimpleProperty("Flexi Param Seva", BancsConstant.Y));
			
			risksimpleProperty.add(new SimpleProperty("Flexi Param Seva Plan", getPlanForCoreFormat(flexiAddons.getFparamSevaOption().trim())));
		} else {
			
			risksimpleProperty.add(new SimpleProperty("Flexi Param Seva", BancsConstant.EMPTY_STR));
			
			risksimpleProperty.add(new SimpleProperty("Flexi Param Seva Plan", BancsConstant.EMPTY_STR));
		}
		
		if (StringUtils.isNotBlank(flexiAddons.getFeConnect()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFeConnect()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFeConnect()))) {
			
			logger.info("FlexiOptionalCover.addQuestions(), feConnect = " + flexiAddons.getFeConnect());
			
			risksimpleProperty.add(new SimpleProperty("Flexi E Connect", BancsConstant.Y));
		} else {
			
			risksimpleProperty.add(new SimpleProperty("Flexi E Connect", BancsConstant.EMPTY_STR));
		}
		
		if(StringUtils.isNotBlank(flexiAddons.getFinClinicConsultationYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFinClinicConsultationYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFinClinicConsultationYN())) && StringUtils.isNotBlank(flexiAddons.getFinClinicConsultationOption())) {
		
			logger.info("FlexiOptionalCover.addQuestions(), finClinicConsultationYN = " + flexiAddons.getFinClinicConsultationYN() + ", finClinicConsultationOption = " + flexiAddons.getFinClinicConsultationOption());
			
			risksimpleProperty.add(new SimpleProperty("Flexi Physical Consultation", BancsConstant.Y));
		
			risksimpleProperty.add(new SimpleProperty("Flexi Physical Consultation Option", flexiAddons.getFinClinicConsultationOption().trim()));
		} else {
			
			risksimpleProperty.add(new SimpleProperty("Flexi Physical Consultation", BancsConstant.EMPTY_STR));
			
			risksimpleProperty.add(new SimpleProperty("Flexi Physical Consultation Option", BancsConstant.EMPTY_STR));
		}
		
//		risksimpleProperty.add(new SimpleProperty("Flexi Physical Consultation", isNotBlank("")));
		
//		risksimpleProperty.add(new SimpleProperty("Flexi Physical Consultation Option", isNotBlank("")));
		
//		risksimpleProperty.add(new SimpleProperty("Flexi Consumables Cover", isNotBlank("")));
		
		if (StringUtils.isNotBlank(flexiAddons.getFgracePeriodCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFgracePeriodCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFgracePeriodCoverYN()))) {
		
			logger.info("FlexiOptionalCover.addQuestions(), fgracePeriodCoverYN = " + flexiAddons.getFgracePeriodCoverYN());
			
			risksimpleProperty.add(new SimpleProperty("Flexi Grace Period Cover", BancsConstant.Y));
		} else {
			
			risksimpleProperty.add(new SimpleProperty("Flexi Grace Period Cover", BancsConstant.EMPTY_STR));
		}
		
		if (StringUtils.isNotBlank(flexiAddons.getFprePostHospitalisationYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFprePostHospitalisationYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFprePostHospitalisationYN())) && StringUtils.isNotBlank(flexiAddons.getFprePostHospitalisation())) {
			
			risksimpleProperty.add(new SimpleProperty("Flexi Pre Post Hospitalisation Modification", BancsConstant.Y));
			
			risksimpleProperty.add(new SimpleProperty("Flexi Pre Post Hospitalisation Modification Option", getPrePostHospitalisationForCoreFormat(flexiAddons.getFprePostHospitalisation())));
		}
		
//		risksimpleProperty.add(new SimpleProperty("Flexi Continuity Restoration", isNotBlank("")));
		
		if (StringUtils.isNotBlank(flexiAddons.getFroomrentModificationYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFroomrentModificationYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFroomrentModificationYN())) && StringUtils.isNotBlank(flexiAddons.getFroomrentModification())) {
		
			logger.info("FlexiOptionalCover.addQuestions(), froomrentModificationYN = " + flexiAddons.getFroomrentModificationYN() + ", roomrentModification = " + flexiAddons.getFroomrentModification());
			
			risksimpleProperty.add(new SimpleProperty("Flexi Room Rent Modification", BancsConstant.Y));
		
			risksimpleProperty.add(new SimpleProperty("Flexi Room Rent Modification Option", getRoomRentForCoreFormat(flexiAddons.getFroomrentModification().trim())));
		} else {
			
			risksimpleProperty.add(new SimpleProperty("Flexi Room Rent Modification", BancsConstant.EMPTY_STR));
			
			risksimpleProperty.add(new SimpleProperty("Flexi Room Rent Modification Option", BancsConstant.EMPTY_STR));
		}
		
//		risksimpleProperty.add(new SimpleProperty("Flexi Value Network", isNotBlank("")));
		
//		risksimpleProperty.add(new SimpleProperty("Flexi Zone Network Copay", isNotBlank("")));
		
//		risksimpleProperty.add(new SimpleProperty("Flexi Voluntary Deductible", isNotBlank("")));
		
//		risksimpleProperty.add(new SimpleProperty("Flexi Voluntary Deductible Option", isNotBlank("")));
		
		if (StringUtils.isNotBlank(flexiAddons.getFlongtermDeductibleCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFlongtermDeductibleCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFlongtermDeductibleCoverYN())) && StringUtils.isNotBlank(flexiAddons.getFlongtermDeductibleCover())) {
		
			logger.info("FlexiOptionalCover.addQuestions(), flongtermDeductibleCoverYN = " + flexiAddons.getFlongtermDeductibleCoverYN() + ", flongtermDeductibleOption = " + flexiAddons.getFlongtermDeductibleCover());
			
			risksimpleProperty.add(new SimpleProperty("Flexi Long Term Deductible", BancsConstant.Y));
		
			risksimpleProperty.add(new SimpleProperty("Flexi Long Term Deductible Option", flexiAddons.getFlongtermDeductibleCover().trim()));
		} else {
			
			risksimpleProperty.add(new SimpleProperty("Flexi Long Term Deductible", BancsConstant.EMPTY_STR));
			
			risksimpleProperty.add(new SimpleProperty("Flexi Long Term Deductible Option", BancsConstant.EMPTY_STR));
		}
		
		if(StringUtils.isNotBlank(flexiAddons.getFvalueNetworkCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFvalueNetworkCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFvalueNetworkCoverYN()))) {
			
			logger.info("FlexiOptionalCover.addQuestions(), fvalueNetworkCoverYN = " + flexiAddons.getFvalueNetworkCoverYN());
			
			risksimpleProperty.add(new SimpleProperty("Flexi Value Network", BancsConstant.Y));
		} else {
			
			risksimpleProperty.add(new SimpleProperty("Flexi Value Network", BancsConstant.EMPTY_STR));
		}
		
//		risksimpleProperty.add(new SimpleProperty("Flexi Voluntary Copay", isNotBlank("")));
		
//		risksimpleProperty.add(new SimpleProperty("Flexi Voluntary Copay Option", isNotBlank("")));
	}
	
	private static String getAmountForCoreFormat(String amountForFrontFormat) {
		
		String rVal;

        switch (amountForFrontFormat) {
        
            case "100000":
            	rVal = "1";
                break;
            case "200000":
            	rVal = "2";
                break;
            case "300000":
            	rVal = "3";
                break;
            case "1000":
            	rVal = "1";
                break;
            case "2000":
            	rVal = "2";
                break;
            default:
            	rVal = BancsConstant.EMPTY_STR;
        }
		
		return rVal;
	}
	
	private static String getHealthCheckUpAmountForCoreFormat(String amountForFrontFormat) {
		
		String rVal;

        switch (amountForFrontFormat.toUpperCase()) {
        
            case "A-1500":
            	rVal = "A";
                break;
            case "B-2500":
            	rVal = "B";
                break;
            case "C-5000":
            	rVal = "C";
                break;
            default:
            	rVal = BancsConstant.EMPTY_STR;
        }
		
		return rVal;
	}
	
	private static String getStayFitForCoreFormat(String stayFitForfrontFormat) {
		
		String rVal;

        switch (stayFitForfrontFormat.toUpperCase()) {
        
            case "THRICE TIMES / WEEK":
            	rVal = "3";
                break;
            case "FOUR TIMES / WEEK":
            	rVal = "4";
                break;
            case "SEVEN TIMES / WEEK": 
            	rVal = "7";
                break;
            default:
            	rVal = BancsConstant.EMPTY_STR;
        }
		
		return rVal;
	}
	
	private static String getPlanForCoreFormat(String planForfrontFormat) {
		
		String rVal;

        switch (planForfrontFormat.toUpperCase()) {
        
            case "OPTIONA":
            	rVal = "A";
                break;
            case "OPTIONB":
            	rVal = "B";
                break;
            case "OPTIONC":
            	rVal = "C";
                break;
            default:
            	rVal = BancsConstant.EMPTY_STR;
        }
		
		return rVal;
	}
	
	private static String getRoomRentForCoreFormat(String roomRentForfrontFormat) {
		
		String rVal;

        switch (roomRentForfrontFormat.toUpperCase()) {
        
            case "MULTI-BED SHARING (3 BED OR MORE) OR GENERAL WARD":
            	rVal = "ARGW";
                break;
            case "1% OF SI MAX UP TO 5000 PER DAY":
            	rVal = "AR1PERCENT";
                break;
            case "MULTI-BED SHARING (3 BED OR MORE) OR GENERAL WARD UPTO 3000 PER DAY":
            	rVal = "ARGW3000";
                break;
            case "SINGLE PVT ROOM":
            	rVal = "ARSPROOM";
                break;
            case "TWIN SHARING ROOM":
            	rVal = "ARTWSR";
                break;
            case "NO":
            	rVal = "N";
                break;
            default:
            	rVal = BancsConstant.EMPTY_STR;
        }
		
		return rVal;
	}
	
	public static String getfStayFitStatusForPortability(RiskInfo riskInfoReq , String propotabilityYN) {
		
		String rVal = BancsConstant.EMPTY_STR;
		
		if(BancsConstant.Y.equalsIgnoreCase(propotabilityYN)){
		
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	        
	        String expiryDate = riskInfoReq.getDetailsOfPrevPolicy().get(0).getPolicyToDate();
	        LocalDate date = LocalDate.parse(expiryDate, formatter);
	        
	        String dateOfBirth = riskInfoReq.getDateOfBirth();
	        		
	        LocalDate dob = LocalDate.parse(dateOfBirth, formatter);
	        rVal = String.valueOf(ChronoUnit.YEARS.between(dob, date));
		}
		return rVal;
	}
	
	public static String getPrePostHospitalisationForCoreFormat(String prePostHospitalisationForfrontFormat) {
		
		String rVal;

        switch (prePostHospitalisationForfrontFormat) {
        
            case "90 & 180 -> 30 & 60":
            	rVal = "30A60";
                break;
            case "90 & 180 -> 60 & 90":
            	rVal = "60A90";
                break;
            case "90 & 180 -> 60 & 180":
            	rVal = "60A180";
                break;
            case "90 & 180 -> No limits & No limits":
            	rVal = "NLANL";
                break;
            default:
            	rVal = BancsConstant.EMPTY_STR;
        }
		
		return rVal;
	}
	
	private static RiskInfo getRiskObject(ClientRequestRoot root) {
		ArrayList<RiskInfo> riskInfoReq = root.getObjPolicyEntryETT().getRiskInfo();
		return riskInfoReq.get(0);
	}

}
