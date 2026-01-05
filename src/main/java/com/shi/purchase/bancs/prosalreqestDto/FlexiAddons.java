package com.shi.purchase.bancs.prosalreqestDto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FlexiAddons {
	
	public String fcoPayment;
	public String fvoluntaryDeductible;
	public String flexiGracePeriodCoverYN;
	public String fconsumablesCoverYN;
	public String ffutureShieldYN;
	public String fmaternityExpensesOption;
	public String fmaternityExpensesSubLimit;
	public String fgracePeriodCoverYN;
	public String flimitlesscareCoverYN;
	public String flimitLoyaltyBonusCoverYN;
	public String fvalueNetworkCoverYN;
	public String fsumInsuredMultiplierCoverYN;
	public String fzoneNetworkBenefitCoverYN;
	public String fpremiumReturnCoverYN;
	public String fhealthBoosterCoverYN;
	public String fprePostHospitalisationYN;
	public String fprePostHospitalisation;
	public String froomrentModificationYN;
	public String froomrentModification;
	public String fpreventiveHealthCheckupYN;
	public String fpreventiveHealthCheckup;
	public String fdurableMedicalEquipmentYN;
	public String fdurableMedicalEquipment;
	public String fglobalCoverYN;
	public String fglobalCover;
	public String fglobalCoverCopay;
	public String feConnect;
	public String fmamtaYN;
	public String fmamtaOption;
	public String fnursingatHomeYN;
	public String fnursingatHomePremium;
	public String foutpatientTreatmentYN;
	public String foutpatientTreatmentCover;
	public String fparamSevaYN;
	public String fparamSevaOption;
	public String finClinicConsultationYN;
	public String finClinicConsultationOption;
	public String fstayFitYN;
	public String fstayFitOption;
	public String fpremiumReturnYN;
	public String fhealthBoosterYN;
	public String flongtermDeductibleCoverYN;
	public String flongtermDeductibleCover;
	public String fcoPaymentYN;
	public String fvoluntaryDeductibleYN;
	public String fmaternityExpensesYN;
}
