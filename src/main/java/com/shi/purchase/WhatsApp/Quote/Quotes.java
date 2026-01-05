
package com.shi.purchase.WhatsApp.Quote;

import java.util.List;

import com.shi.purchase.WhatsApp.Quote.QuoteDefaultRiderResponse;

import lombok.Data;

/**
 * @author suman.raju
 *
 */
@Data
public class Quotes {
	
	private String quoteId;
	private String productCode;
	private String productName;
	private String insuranceCover;
	private String period;
	private String plan;
	private String option1;
	private String schemeCode;
	private Integer onlineDiscountPerc;
	private String upfrontDiscountYN;
	private String upfrontDiscountPerc;
	private String includingUSACanada;
	private String features;
	private Integer premiumAmount;
	private Integer addpremiumAmount;
	private Integer premiumTax;
	private Integer totalAmount;
	private String message;
	private Integer hlflyPremAmntFirstPrem;
	private Integer hlflyPremAmntFirstTax;
	private Integer hlflyPremAmntFirstTotal;
	private Integer hlflyPremAmntOthersPrem;
	private Integer hlflyPremAmntOthersTax;
	private Integer hlflyPremAmntOthersTotal;
	private Integer qtrlyPremAmntFirstPrem;
	private Integer qtrlyPremAmntFirstTax;
	private Integer qtrlyPremAmntFirstTotal;
	private Integer qtrlyPremAmntOthersPrem;
	private Integer qtrlyPremAmntOthersTax;
	private Integer qtrlyPremAmntOthersTotal;
	private Integer mnthlyPremAmntFirstPrem;
	private Integer mnthlyPremAmntFirstTax;
	private Integer mnthlyPremAmntFirstTotal;
	private Integer mnthlyPremAmntOthersPrem;
	private Integer mnthlyPremAmntOthersTax;
	private Integer mnthlyPremAmntOthersTotal;
	private Integer totalRuralDiscountAmt;
	private Integer totalOnlineDiscountAmt;
	private Integer totalUpfrontDiscountAmt;
	private Integer totalAddDiscnt;
	private Integer buyBackPrem;
	private Integer hospitalCashPrem;
	private Integer patientCarePrem;
	private Integer addOnCvrSec1Prem;
	private Integer addOnCvrSec2Prem;
	private Integer saving2Year;
	private Integer saving3Year;
	private String reqPayload;
	private String heigherInsuranceCover;
	private String isCustomized;
	private List<Products> addOns;
	private Long insuranceCoverTableA;
	private Long insuranceCoverTableB;
	private Long insuranceCoverTableC;
	private String shpAddOnsYN;
	private String shpAddOnsKey;
	private Integer outPatientBenfit;
	private String duration;
	
	private Integer superStarBonus;
	private Integer quickShield;
	private Integer consumablesCover;
	private Integer futureShield;
	private Integer reductionOfSpecificDiseaseWaitingPeriod;
	private Integer reductionOfPEDWaitingPeriod;
	private Integer limitlessCare;
	private Integer smartNetworkDiscount;
	private Integer voluntaryDeductible;
	private Integer voluntaryCoPayment;
//	private Integer roomRentModificationGeneralWard;
//	private Integer roomRentModificationSharedRoom;
//	private Integer roomRentModificationPrivateACRoom;
	private Integer roomRentModification;
	private Integer modernTreatments;
	private Integer durableMedicalEquipment;
	private Integer wellnessDiscount;
	private Integer nRIDiscount;
	private Integer maternityExpenses;
	private Integer womenCare;
	private Integer highEndDiagnostics;
	private Integer annualHealthCheckUp;
	private Integer internationalSecondOpinion;
	private Integer compassionateVisit;
	private Integer hospitalCash;
	private Integer pACoverOption;
	private Integer healthQuestionnaireDiscount;
	private Integer cIBILDiscount;
	private Integer earlyRenewalDiscount;
	private Integer longTermDiscount;
	private Integer OnlineDiscount;
//	private Integer toatlLoading;
//	private Integer toatlDiscount;
	public QuoteDefaultRiderResponse defaultRider;
	private String zone;
}
