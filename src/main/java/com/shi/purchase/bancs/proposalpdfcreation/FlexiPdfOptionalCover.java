package com.shi.purchase.bancs.proposalpdfcreation;

import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.apiDto.SimpleProperty;
import com.shi.purchase.bancs.flexi.FlexiOptionalCover;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.prosalreqestDto.FlexiAddons;
import com.shi.purchase.bancs.prosalreqestDto.RiskInfo;
import com.shi.purchase.constant.BancsConstant;

public class FlexiPdfOptionalCover {
	
	private static final Logger logger = LoggerFactory.getLogger(FlexiPdfOptionalCover.class);
	
	private static ObjectMapper mapper = new ObjectMapper();
	
	public static void getFlexiPdfOptionalCover(PDFUtil pdfUtil, List<Datasss> nomineDetails, RiskInfo riskInfoReq, ClientRequestRoot clientobject) throws Exception {
		
		String propotabilityYN = clientobject.getObjPolicyEntryETT().getPortabilityYN();
		
		FlexiAddons flexiAddons = mapper.readValue(clientobject.getFlexiAddons(), FlexiAddons.class);
		
		if(StringUtils.isNotBlank(flexiAddons.getFlimitLoyaltyBonusCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFlimitLoyaltyBonusCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFlimitLoyaltyBonusCoverYN()))) {
			
			logger.info("FlexiPdfOptionalCover.getFlexiPdfOptionalCover(), flimitLoyaltyBonusCoverYN = " + flexiAddons.getFlimitLoyaltyBonusCoverYN());
			
			pdfUtil.setOptionData(nomineDetails, "Limitless Loyalty Bonus (Star Flexi)", "Yes");
		} else {
			
			pdfUtil.setOptionData(nomineDetails, "Limitless Loyalty Bonus (Star Flexi)", "No");
		}
		
//		pdfUtil.setOptionData(nomineDetails, "Flexi Limitless Care", "");
		
		if(StringUtils.isNotBlank(flexiAddons.getFsumInsuredMultiplierCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFsumInsuredMultiplierCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFsumInsuredMultiplierCoverYN()))) {
			
			logger.info("FlexiPdfOptionalCover.getFlexiPdfOptionalCover(), fsumInsuredMultiplierCoverYN = " + flexiAddons.getFsumInsuredMultiplierCoverYN());
			
			pdfUtil.setOptionData(nomineDetails, "Sum Insured Multiplier (Star Flexi)", "Yes");
		} else {
			
			pdfUtil.setOptionData(nomineDetails, "Sum Insured Multiplier (Star Flexi)", "No");
		}
		
		if(StringUtils.isNotBlank(flexiAddons.getFpremiumReturnCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFpremiumReturnCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFpremiumReturnCoverYN()))) {
			
			logger.info("FlexiPdfOptionalCover.getFlexiPdfOptionalCover(), fpremiumReturnCoverYN = " + flexiAddons.getFpremiumReturnCoverYN());
			
			pdfUtil.setOptionData(nomineDetails, "Premium Return (Star Flexi)", "Yes");
		} else {
			
			pdfUtil.setOptionData(nomineDetails, "Premium Return (Star Flexi)", "No");
		}
		
		
		if(StringUtils.isNotBlank(flexiAddons.getFhealthBoosterCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFhealthBoosterCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFhealthBoosterCoverYN()))) {
			
			logger.info("FlexiPdfOptionalCover.getFlexiPdfOptionalCover(), fhealthBoosterCoverYN = " + flexiAddons.getFhealthBoosterCoverYN());
			
			pdfUtil.setOptionData(nomineDetails, "Health Booster (Star Flexi)", "Yes");
		} else {
			
			pdfUtil.setOptionData(nomineDetails, "Health Booster (Star Flexi)", "No");
		}
		
//		pdfUtil.setOptionData(nomineDetails, "Flexi Global Cover", "");
		
//		pdfUtil.setOptionData(nomineDetails, "Flexi Global Cover Sum Insured", "");
		
//		pdfUtil.setOptionData(nomineDetails, "Flexi Global Cover Voluntary Copay", "");
		
//		pdfUtil.setOptionData(nomineDetails, "Flexi Durable Medical Equiment Cover", "");
		
		if(StringUtils.isNotBlank(flexiAddons.getFdurableMedicalEquipmentYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFdurableMedicalEquipmentYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFdurableMedicalEquipmentYN())) && StringUtils.isNotBlank(flexiAddons.getFdurableMedicalEquipment())) {
			
			logger.info("FlexiPdfOptionalCover.getFlexiPdfOptionalCover(), fdurableMedicalEquipmentYN = " + flexiAddons.getFdurableMedicalEquipmentYN() + ", fdurableMedicalEquipment = " + flexiAddons.getFdurableMedicalEquipment());
			
			pdfUtil.setOptionData(nomineDetails, "Durable Medical Equiment Cover (Star Flexi)", "Yes");
			
			pdfUtil.setOptionData(nomineDetails, "Durable Medical Equiment Sum Insured (Star Flexi)", flexiAddons.getFdurableMedicalEquipment());
		} else {
			
			pdfUtil.setOptionData(nomineDetails, "Durable Medical Equiment Cover (Star Flexi)", "No");
		}		
		
		if(StringUtils.isNotBlank(flexiAddons.getFnursingatHomeYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFnursingatHomeYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFnursingatHomeYN())) && StringUtils.isNotBlank(flexiAddons.getFnursingatHomePremium())) {
			
			logger.info("FlexiPdfOptionalCover.getFlexiPdfOptionalCover(), fnursingatHomeYN = " + flexiAddons.getFnursingatHomeYN() + ", fnursingatHomePremium = " + flexiAddons.getFnursingatHomePremium());
			
			pdfUtil.setOptionData(nomineDetails, "Nursing At Home (Star Flexi)", "Yes");
			
			pdfUtil.setOptionData(nomineDetails, "Nursing At Home Per Day Limit (Star Flexi)", ("Rs."+flexiAddons.getFnursingatHomePremium()));
		} else {
			
			pdfUtil.setOptionData(nomineDetails, "Nursing At Home (Star Flexi)", "No");
		}	
		
		
		if(StringUtils.isNotBlank(flexiAddons.getFpreventiveHealthCheckupYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFpreventiveHealthCheckupYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFpreventiveHealthCheckupYN())) && StringUtils.isNotBlank(flexiAddons.getFpreventiveHealthCheckup())
				&& StringUtils.isNotBlank(riskInfoReq.getAgeInYears()) && Integer.parseInt(riskInfoReq.getAgeInYears()) >= 18) {
		
			logger.info("FlexiPdfOptionalCover.getFlexiPdfOptionalCover(), fpreventiveHealthCheckupYN = " + flexiAddons.getFpreventiveHealthCheckupYN() + ", fpreventiveHealthCheckup = " + flexiAddons.getFpreventiveHealthCheckup() + ", age = " + riskInfoReq.getAgeInYears());
			
			pdfUtil.setOptionData(nomineDetails, "Preventive Health Checkup (Star Flexi)", "Yes");
			
			pdfUtil.setOptionData(nomineDetails, "Preventive Health Checkup Package (Star Flexi)", getPackageNameFromUiFormat(flexiAddons.getFpreventiveHealthCheckup()));
		} else {
			
			pdfUtil.setOptionData(nomineDetails, "Preventive Health Checkup (Star Flexi)", "No");
		}
		
		String getAgeInYears = FlexiOptionalCover.getfStayFitStatusForPortability(riskInfoReq , propotabilityYN);
		
		if(StringUtils.isNotBlank(flexiAddons.getFstayFitYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFstayFitYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFstayFitYN())) && StringUtils.isNotBlank(flexiAddons.getFstayFitOption())
				&& ((!BancsConstant.Y.equalsIgnoreCase(propotabilityYN) && StringUtils.isNotBlank(riskInfoReq.getAgeInYears()) && 18 <= Integer.parseInt(riskInfoReq.getAgeInYears()) && 60 >= Integer.parseInt(riskInfoReq.getAgeInYears()))
						|| BancsConstant.Y.equalsIgnoreCase(propotabilityYN) && StringUtils.isNotBlank(getAgeInYears) && 18 <= Integer.parseInt(getAgeInYears) && 60 >= Integer.parseInt(getAgeInYears))) {
			
			logger.info("FlexiPdfOptionalCover.getFlexiPdfOptionalCover(), fstayFitYN = " + flexiAddons.getFstayFitYN() + ", fstayFitOption = " + flexiAddons.getFstayFitOption() + ", age = " + riskInfoReq.getAgeInYears());			
			
			pdfUtil.setOptionData(nomineDetails, "Stay Fit (Star Flexi)", "Yes");
			
			pdfUtil.setOptionData(nomineDetails, "Stay Fit Option (Star Flexi)", flexiAddons.getFstayFitOption());
		} else {
			
			pdfUtil.setOptionData(nomineDetails, "Stay Fit (Star Flexi)", "No");
		}	
		
		if( StringUtils.isNotBlank(riskInfoReq.getInsGender()) && "F".equalsIgnoreCase(riskInfoReq.getInsGender()) && StringUtils.isNotBlank(riskInfoReq.getAgeInYears()) && Integer.parseInt(riskInfoReq.getAgeInYears()) >= 12 
				&& StringUtils.isNotBlank(flexiAddons.getFmamtaYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFmamtaYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFmamtaYN())) && StringUtils.isNotBlank(flexiAddons.getFmamtaOption())) {
			
			logger.info("FlexiPdfOptionalCover.getFlexiPdfOptionalCover(), gender = " + riskInfoReq.getInsGender() + ", age = " + riskInfoReq.getAgeInYears() + ", fmamtaYN = " + flexiAddons.getFmamtaYN() + ", fmamtaOption = " + flexiAddons.getFmamtaOption());
						
			pdfUtil.setOptionData(nomineDetails, "Mamta-Women Wellness Care (Star Flexi)", "Yes");
			
			pdfUtil.setOptionData(nomineDetails, "Mamta Plan (Star Flexi)", flexiAddons.getFmamtaOption());
		} else {
			
			pdfUtil.setOptionData(nomineDetails, "Mamta-Women Wellness Care (Star Flexi)", "No");
		}
		
		if( StringUtils.isNotBlank(riskInfoReq.getInsGender()) && StringUtils.isNotBlank(riskInfoReq.getAgeInYears()) && Integer.parseInt(riskInfoReq.getAgeInYears()) >= 56
				&& StringUtils.isNotBlank(flexiAddons.getFparamSevaYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFparamSevaYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFparamSevaYN())) && StringUtils.isNotBlank(flexiAddons.getFparamSevaOption())) {
			
			logger.info("FlexiOptionalCover.addQuestions(), gender = " + riskInfoReq.getInsGender() + ", age = " + riskInfoReq.getAgeInYears() + ", fparamSevaYN = " + flexiAddons.getFparamSevaYN() + ", fparamSevaOption = " + flexiAddons.getFparamSevaOption());
			
			pdfUtil.setOptionData(nomineDetails, "Param Seva-Senior Citizen Wellness Care (Star Flexi)", "Yes");
			
			pdfUtil.setOptionData(nomineDetails, "Param Seva Plan (Star Flexi)", flexiAddons.getFparamSevaOption());
		} else {
			
			pdfUtil.setOptionData(nomineDetails, "Param Seva-Senior Citizen Wellness Care (Star Flexi)", "No");
		}		
		
		if (StringUtils.isNotBlank(flexiAddons.getFeConnect())) {
			
			logger.info("FlexiPdfOptionalCover.getFlexiPdfOptionalCover(), feConnect = " + flexiAddons.getFeConnect());
			
			pdfUtil.setOptionData(nomineDetails, "E Connect (Star Flexi)", "Yes");
		} else {
			
			pdfUtil.setOptionData(nomineDetails, "E Connect (Star Flexi)", "No");
		}
		
		if(StringUtils.isNotBlank(flexiAddons.getFinClinicConsultationYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFinClinicConsultationYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFinClinicConsultationYN())) && StringUtils.isNotBlank(flexiAddons.getFinClinicConsultationOption().trim())) {
			
			logger.info("FlexiPdfOptionalCover.getFlexiPdfOptionalCover(), finClinicConsultationYN = " + flexiAddons.getFinClinicConsultationYN() + ", finClinicConsultationOption = " + flexiAddons.getFinClinicConsultationOption());
		
			pdfUtil.setOptionData(nomineDetails, "In-clinic consultation (Star Flexi)", "Yes");
			
			pdfUtil.setOptionData(nomineDetails, "In-clinic consultation Option (Star Flexi)", flexiAddons.getFinClinicConsultationOption().trim());
		} else {
			
			pdfUtil.setOptionData(nomineDetails, "In-clinic consultation (Star Flexi)", "No");
		}
		
//		pdfUtil.setOptionData(nomineDetails, "Flexi Physical Consultation", "");
		
//		pdfUtil.setOptionData(nomineDetails, "Flexi Physical Consultation Option", "");
		
//		pdfUtil.setOptionData(nomineDetails, "Flexi Consumables Cover", "");
		
		if (StringUtils.isNotBlank(flexiAddons.getFgracePeriodCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFgracePeriodCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFgracePeriodCoverYN()))) {
			
			logger.info("FlexiPdfOptionalCover.getFlexiPdfOptionalCover(), fgracePeriodCoverYN = " + flexiAddons.getFgracePeriodCoverYN());
			
			pdfUtil.setOptionData(nomineDetails, "Grace Period Cover (Star Flexi)", "Yes");
		} else {
			
			pdfUtil.setOptionData(nomineDetails, "Grace Period Cover (Star Flexi)", "No");
		}	
		
		if (StringUtils.isNotBlank(flexiAddons.getFprePostHospitalisationYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFprePostHospitalisationYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFprePostHospitalisationYN())) && StringUtils.isNotBlank(flexiAddons.getFprePostHospitalisation())) {
			
			pdfUtil.setOptionData(nomineDetails, "Flexi Pre Post Hospitalisation Modification", "Yes");
			
			pdfUtil.setOptionData(nomineDetails, "Flexi Pre Post Hospitalisation Modification Option", FlexiOptionalCover.getPrePostHospitalisationForCoreFormat(flexiAddons.getFprePostHospitalisation()));
		}
		
//		pdfUtil.setOptionData(nomineDetails, "Flexi Continuity Restoration", "");
		
		if (StringUtils.isNotBlank(flexiAddons.getFroomrentModificationYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFroomrentModificationYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFroomrentModificationYN())) && StringUtils.isNotBlank(flexiAddons.getFroomrentModification())) {
			
			logger.info("FlexiPdfOptionalCover.getFlexiPdfOptionalCover(), froomrentModificationYN = " + flexiAddons.getFroomrentModificationYN() + ", roomrentModification = " + flexiAddons.getFroomrentModification());
			
			pdfUtil.setOptionData(nomineDetails, "Room Rent Modification (Star Flexi)", "Yes");
			
			pdfUtil.setOptionData(nomineDetails, "Room Rent Modification Option (Star Flexi)", getRoomRentFromUiFormat(flexiAddons.getFroomrentModification()));
		} else {
			
			pdfUtil.setOptionData(nomineDetails, "Room Rent Modification (Star Flexi)", "No");
		}
		
//		pdfUtil.setOptionData(nomineDetails, "Flexi Value Network", "");
		
//		pdfUtil.setOptionData(nomineDetails, "Flexi Zone Network Copay", "");
		
//		pdfUtil.setOptionData(nomineDetails, "Flexi Voluntary Deductible", "");
		
//		pdfUtil.setOptionData(nomineDetails, "Flexi Voluntary Deductible Option", "");
		
		if (StringUtils.isNotBlank(flexiAddons.getFlongtermDeductibleCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFlongtermDeductibleCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFlongtermDeductibleCoverYN())) && StringUtils.isNotBlank(flexiAddons.getFlongtermDeductibleCover())) {
			
			logger.info("FlexiPdfOptionalCover.getFlexiPdfOptionalCover(), flongtermDeductibleCoverYN = " + flexiAddons.getFlongtermDeductibleCoverYN() + ", flongtermDeductibleOption = " + flexiAddons.getFlongtermDeductibleCover());
					
			pdfUtil.setOptionData(nomineDetails, "Long Term Deductible (Star Flexi)", "Yes");
			
			pdfUtil.setOptionData(nomineDetails, "Long Term Deductible Option (Star Flexi)", ("Rs."+flexiAddons.getFlongtermDeductibleCover()));
		} else {
			
			pdfUtil.setOptionData(nomineDetails, "Long Term Deductible (Star Flexi)", "No");
		}
		
		if(StringUtils.isNotBlank(flexiAddons.getFvalueNetworkCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFvalueNetworkCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFvalueNetworkCoverYN()))) {
			
			logger.info("FlexiPdfOptionalCover.getFlexiPdfOptionalCover(), fvalueNetworkCoverYN = " + flexiAddons.getFvalueNetworkCoverYN());
			
			pdfUtil.setOptionData(nomineDetails, "Value Network (Star Flexi)", "Yes");
		} else {
			
			pdfUtil.setOptionData(nomineDetails, "Value Network (Star Flexi)", "No");
		}
		
//		pdfUtil.setOptionData(nomineDetails, "Flexi Voluntary Copay", "");
		
//		pdfUtil.setOptionData(nomineDetails, "Flexi Voluntary Copay Option", "");
	
	}
	
	private static String getPackageNameFromUiFormat(String packageNameForUiFormat) {
		
		String rVal;

        switch (packageNameForUiFormat.toUpperCase()) {
        
            case "A-1500":
            	rVal = "Package A";
                break;
            case "B-2500":
            	rVal = "Package B";
                break;
            case "C-5000":
            	rVal = "Package C";
                break;
            default:
            	rVal = BancsConstant.EMPTY_STR;
        }
		
		return rVal;
	}
	
	private static String getRoomRentFromUiFormat(String roomRentNameForUiFormat) {
		
		String rVal;

        switch (roomRentNameForUiFormat.toUpperCase()) {
        
            case "MULTI-BED SHARING (3 BED OR MORE) OR GENERAL WARD":
            	rVal = "Multi-Bed Sharing (3 bed or more) OR General Ward";
                break;
            case "1% OF SI MAX UP TO 5000 PER DAY":
            	rVal = "1% of SI max up to Rs.5,000 per day";
                break;
            case "MULTI-BED SHARING (3 BED OR MORE) OR GENERAL WARD UPTO 3000 PER DAY":
            	rVal = "Multi-Bed Sharing (3 bed or more) OR General Ward upto Rs.3,000 per day";
                break;
            case "SINGLE PVT ROOM":
            	rVal = "Single Private AC Room";
                break;
            case "TWIN SHARING ROOM":
            	rVal = "Twin Sharing Room";
                break;
            case "NO":
            	rVal = "N";
                break;
            default:
            	rVal = BancsConstant.EMPTY_STR;
        }
		
		return rVal;
	}
}
