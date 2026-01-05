package com.shi.purchase.bancs.prosalreqestDto;

import java.util.LinkedHashMap;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class RiskInfo {

	public String addDiscount;
	public String addDiscnt;
	public String addOnCvrSec1YN;
	public String ageInMonths;
	public String ageInYears;
	public String bmi;
	public String buyBackPedyn;
	public String cumulativeBonus;
	public String dateOfBirth;
	public String deduction;
	public PortabilityDetail portabilityDetail;
	public String diabeticType;
	@JsonProperty("docList")
	private List<LinkedHashMap<String, String>> docList;

	@JsonAnyGetter
	public List<LinkedHashMap<String, String>> getDocList() {
		return docList;
	}

	@JsonSetter
	public List<LinkedHashMap<String, String>> setDocList() {
		return docList;
	}

	// public ArrayList<DocList> docList;

	public String engageManualLabour;
	public String engageWinterSports;
	public String gender;
	public String height;
	public HlthInfo hlthInfo;
	public String hospitalCashYN;
	public String insGender;
	public String insRelation;
	public String insuredName;
	public String lumpSumSI;
	public String occupation;
	public int paReqYN;
	public String patientCareYN;
	public String plan;

	public String portabilityYN;
	public String preExstDisease;
	public String pregnantYN;
	public String relation;
	public String relationWithProposer;
	public String riskName;
	public String sumInsured;
	public String volCoPay;
	public String weight;
	public String medicalReportYN;
	public Object travelillness;
	public String travelphysicalDefect;
	public Object travelTreatmentHospitalized;
	public Object travelmedication;
	public String travelaccident;
	public String purposeofTravel;
	public String dateOfDeparture;
	public String days;
	public String dateOfArrival;
	public String tripIncludeUSACanada;
	public String passportNo;
	public String passportDateOfExpiry;
	public String assigneeName;
	public String assigneeRelation;
	public String specialConditions;
	public String visaType;
	public String place1;
	public String place2;
	public String place3;
	public String place4;
	public String place5;
	public String reducePEDWPeriod;
	public String table1CoverSI;
	public String table2CoverSI;
	public String table3CoverSI;
	public Object convalescenceYN;
	public Object medicalExtension;
	public Object winterSportsYN;
	// public String preExistingDisability;
	public String disabilityReason;
	public String majorDisability;
	public Object familyYN;
	public Object proofOfIncome;
	public Object monthlyIncome;
	public Object incomeDocument;
	public String policyTypePertains;
	public String riskGroup;
	public String paAddonMember;
	public String pregnantDeliveryDate;
	public String medicalTestDate;
	public String ptcaYN;
	public String ptcaDate;
	public String ptcaRemark;
	public String cabgYN;
	public String cabgDate;
	public String cabgRemark;
	public String asdYN;
	public String vsdYN;
	public String pdaYN;
	public String rfaYN;
	public String caYN;
	public String iknowCustomerYN;
	public String eyeDisease;
	public String kidneyDisease;
	public String nonHealingWound;
	public String diabeticsDuration;
	public String insulin;
	public String insulinYear;
	public String fastingBloodSugar;
	public String serumCreatine;
	public String hBA1c;

	public String physicalAndMentalDisease;
	public String sufferingFromDiabetes;
	public String preExistingConditions;
	public String preExistingBrain;
	public String sufferedOrSufferingFromCancer;
	public String getSufferedRespiratoryConditions;
	public String sufferedFromUrinaryConditions;
	public String sufferedDigestiveConditions;
	public String sufferedAutoimmuneDisease;
	public String proposedForInsurancechewTobacco;
	public String proposedForInsuranceSmoke;
	public String proposedForInsuranceConsumeAlcohol;
	public String specialTerms;
	public String proposedForTakePartInAnyhobbies;
	public String undergAnyHospitalization;
	public String testedPositiveForHIV;
	public String familyMembersSuffering;
	public String presentlyPregnant;
	public String complicationDuringPregnancy;
	public String undergoneHysterectomy;

	public String arrivalPlace;
	public String departurePlace;

	List<DetailsOfPrevPolicy> detailsOfPrevPolicy;

	// superStar product Start

	public String quickShield;
	public String paCoverOpted;
	public String paSumInsured;
	public String reductionPedWaitPeriod;

	
	// public String freezeAge;

	public String bmiDiagnosis;
	public String bmiSurgeries;
	public String bmiLossOrReductionWght;
	public String bmiDisease;
	public String diabetesQuestions;
	public String diabetesdisease;
	public String durationDiabetes;
	public String typeOfDiabetes;
	public String precentageHbA1C;
	public String hypertensionQuestions;
	public String hypertensionDiseas;
	public String durationHypertension;
	public String asthmaQuestions;
	public String durationAsthma;
	public String asthmaCardiacFailure;
	public String asthmaUndergoneFbv1;
	public String asthmaComplications;
	public String asthmaSymptoms;
	public String asthmaDrugs;
	public String hyperlipidaemiaQuestions;
	public String cholesterolHyperlipidaemiaLevel;
	public String hyperlipidaemiaDiagnosis;
	public String detectionHyperlipidaemia;
	public String numberMedicines;

	public String cardiacInterventionQuestions;
	public String eCHO2d;
	public String dateOfCardiacIntervention;
	public String cardiacDiagnosis;
	public String cardiacConsultation;
	public String cardiacDischargeSummaryReport;
	public String angioplastyPTCA;
	public String coronaryCABG;
	public String coronaryCAG;
	public String bmiQuestions;
	public String admittedIllnessInjury;
	public String complicationsBirth;
	public String complicationsBirthDetails;
	public String undergoneMedicalTest;
	public String prescribedAnyMedicines;
	public String nameIllnessPrescribed;
	public String detailsOfDurgs;
	public String periodOfDurgs;
	public String anySurgeryTreatment;

	public String paymentForAnyDisability;
	public String paymentForAnyDetails;

	public String chewTobacco;
	public String chewTobaccoDate;
	public String smoke;
	public String smokeDate;
	public String consumeAlcohol;
	public String consumeAlcoholStartedDate;
	public String isHiv;
	public String isHivCount;
	public String diabetesFindAge;
	public String hypertensionFindAge;
	public String anySurgeryTreatmentDetails;
	public String treatmentDetails;

	public String intervertebraliDisc;
	public String nephroAndUrolithi;
	public String osteoarthritis;
	public String trhyroidDisorders;
	public String uterineDisorders;
    public String strokeEpilepsy;
    public String strokeEpilepsyDate;
    public String tuberculosisInfections;
    public String tuberculosisInfectionsDate;
    public String diseaseOfBones;
    public String diseaseOfBonesDate;
    public String cancerPreCancerous;
    public String cancerPreCancerousDate;
    public String gynecologicalDisorder;
    public String gynecologicalDisorderDate;
    public String treatmentForSubFertility;
    public String treatmentForSubFertilityDetails;
    public String diseaseOfStomach;
    public String diseaseOfStomachDate;
    public String diseaseOfProstrate;
    public String diseaseOfProstrateDate;
    public String eyeAndENTDisease;
    public String eyeAndENTDiseaseDate;
    public String anyOtherProblem;
    public String admittedIllnessInjuryDetails;
    public String modernTreatmentOpted;
    @JsonProperty("proposalAnswers")
    public String proposalAnswers;
    public String annualIncome;
    public String fQuickShield;
}
