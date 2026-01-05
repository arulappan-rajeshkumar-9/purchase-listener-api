package com.shi.purchase.bancs.superstar;

import java.util.ArrayList;

import org.apache.commons.lang.StringUtils;

import com.shi.purchase.bancs.apiDto.SimpleProperty;
import com.shi.purchase.bancs.prosalreqestDto.RiskInfo;
import com.shi.purchase.constant.BancsConstant;

public class SuperStarMedicalQuestions {

	public static void getTheBMIQuestions(ArrayList<SimpleProperty> risksimpleProperty, RiskInfo riskInfo) {
		try {

			risksimpleProperty.add(new SimpleProperty("BMI questionnaire", isNotBlank(riskInfo.getBmiQuestions())));

			risksimpleProperty.add(new SimpleProperty(
					"Have you Been Diagnosed to Have, Hypertension, Hyperlipidaemia, Diabetes, advised for any surgery",
					isNotBlank(riskInfo.getBmiDisease())));

			// get the diabetesQuestions

			risksimpleProperty.add(new SimpleProperty("Have you diagnosed with Diabetes",
					isNotBlank(riskInfo.getDiabetesQuestions())));

			risksimpleProperty.add(new SimpleProperty(
					"Diagnosis or treatment or hospitalization related to Retina, Heart, Brain or Neuro,  Kidney  related diagnosis  and  complications related to  Diabetes or Chronic non healing ulcers",
					isNotBlank(riskInfo.getDiabetesdisease())));

			risksimpleProperty
					.add(new SimpleProperty("Duration of Diabetes", isNotBlank(riskInfo.getDurationDiabetes())));

			risksimpleProperty.add(new SimpleProperty("Type of Diabetes", isNotBlank(riskInfo.getTypeOfDiabetes())));

			risksimpleProperty.add(new SimpleProperty("HbA1C", isNotBlank(riskInfo.getPrecentageHbA1C())));

			risksimpleProperty.add(new SimpleProperty(
					"Was your age between 30 to 65 years when you were first diagnosed with Diabetes?",
					isNotBlank(riskInfo.getDiabetesFindAge())));

			// hyepertesion
			risksimpleProperty.add(new SimpleProperty("Have you diagnosed with Hypertension",
					isNotBlank(riskInfo.getHypertensionQuestions())));

			risksimpleProperty.add(new SimpleProperty(
					"Diagnosis/treatment/ Hospitalization related to Retina, Heart, Brain or Neuro,  Kidney related  conditions and complications related to Hypertension",
					isNotBlank(riskInfo.getHypertensionDiseas())));

			risksimpleProperty.add(
					new SimpleProperty("Duration of Hypertension", isNotBlank(riskInfo.getDurationHypertension())));

			risksimpleProperty.add(
					new SimpleProperty("Have you diagnosed with Asthma", isNotBlank(riskInfo.getAsthmaQuestions())));

			risksimpleProperty.add(new SimpleProperty("Duration of Asthma", isNotBlank(riskInfo.getDurationAsthma())));

			risksimpleProperty.add(new SimpleProperty(
					"Was your age between 30 to 65 years when you were first diagnosed with Hypertension?",
					isNotBlank(riskInfo.getHypertensionFindAge())));

			risksimpleProperty
					.add(new SimpleProperty("Have you ever been diagnosed to have respiratory or cardiac failure",
							isNotBlank(riskInfo.getAsthmaCardiacFailure())));

			risksimpleProperty.add(
					new SimpleProperty("Have you undergone pulmonary function test, in last one year. Value FEV1/FVC",
							isNotBlank(riskInfo.getAsthmaUndergoneFbv1())));

			risksimpleProperty.add(new SimpleProperty("Hospitalization for complications related to Asthma",
					isNotBlank(riskInfo.getAsthmaComplications())));

			risksimpleProperty.add(new SimpleProperty("Symptoms", isNotBlank(riskInfo.getAsthmaSymptoms())));

			risksimpleProperty.add(new SimpleProperty("Under Oral Steroids or Immune modulatory drugs",
					isNotBlank(riskInfo.getAsthmaDrugs())));

			risksimpleProperty.add(new SimpleProperty("Have you diagnosed with Hyperlipidaemia",
					isNotBlank(riskInfo.getHyperlipidaemiaQuestions())));

			risksimpleProperty.add(
					new SimpleProperty("Cholesterol level", isNotBlank(riskInfo.getCholesterolHyperlipidaemiaLevel())));

			risksimpleProperty.add(new SimpleProperty(
					"Diagnosis/treatment/ Hospitalization related to Retina, Heart, Brain or Neuro, Kidney related conditions",
					isNotBlank(riskInfo.getHyperlipidaemiaDiagnosis())));

			risksimpleProperty.add(new SimpleProperty("Duration since detection of Hyperlipidaemia",
					isNotBlank(riskInfo.getDetectionHyperlipidaemia())));

			String numberOfMedicines = "";
			if ("2".equals(riskInfo.getNumberMedicines())) {
				numberOfMedicines = "2";
			} else {
				numberOfMedicines = "M2";
			}

			risksimpleProperty
					.add(new SimpleProperty("Number of oral medicines components", isNotBlank(numberOfMedicines)));

			// Cardic

			risksimpleProperty.add(new SimpleProperty("Have you diagnosed with Cardiac Intervention",
					isNotBlank(riskInfo.getCardiacInterventionQuestions())));

			risksimpleProperty.add(new SimpleProperty("2d-ECHO", isNotBlank(riskInfo.getECHO2d())));

			risksimpleProperty.add(new SimpleProperty("Date of Cardiac Intervention",
					isNotBlank(riskInfo.getDateOfCardiacIntervention())));

			risksimpleProperty.add(new SimpleProperty(
					"Any Diagnosis/treatment/ Hospitalization related to Retina, Brain or Neuro, Kidney related conditions.",
					isNotBlank(riskInfo.getCardiacDiagnosis())));

			risksimpleProperty
					.add(new SimpleProperty("Update Treatment details", isNotBlank(riskInfo.getTreatmentDetails())));

//			risksimpleProperty.add(new SimpleProperty("Cardiac Consultation with in 6 months",
//					isNotBlank(riskInfo.getCardiacConsultation())));

//			risksimpleProperty.add(new SimpleProperty("Cardiac Discharge Summary",
//					isNotBlank(riskInfo.getCardiacDischargeSummaryReport())));

			risksimpleProperty.add(new SimpleProperty("Have  you undergone PTCA (Angioplasty)",
					isNotBlank(riskInfo.getAngioplastyPTCA())));

			risksimpleProperty
					.add(new SimpleProperty("Have you undergone CABG (Coronary Artery Bypass Grafting) Surgery",
							isNotBlank(riskInfo.getCoronaryCABG())));

			risksimpleProperty.add(new SimpleProperty("Have you undergone CAG (Coronary Angiography)",
					isNotBlank(riskInfo.getCoronaryCAG())));

			// other medical Question

			risksimpleProperty.add(new SimpleProperty(
					"Stroke, epilepsy, fainting attack, chronic head ache, Parkinsons disease, Alzheimers disease",
					isNotBlank(riskInfo.getStrokeEpilepsy())));

			risksimpleProperty.add(new SimpleProperty("Stroke Disease Date of Inception",
					isNotBlank(riskInfo.getTuberculosisInfections())));

			risksimpleProperty.add(new SimpleProperty("Tuberculosis other respiratory infections",
					isNotBlank(riskInfo.getTuberculosisInfections())));

			risksimpleProperty.add(new SimpleProperty("Tuberculosis Disease Date of Inception",
					isNotBlank(riskInfo.getTuberculosisInfectionsDate())));

			risksimpleProperty.add(
					new SimpleProperty("Disease of bones/joints, slipped disc, spinal disorder, injury to ligaments",
							isNotBlank(riskInfo.getDiseaseOfBones())));
			risksimpleProperty.add(new SimpleProperty("Bones/joints Disease Date of Inception",
					isNotBlank(riskInfo.getDiseaseOfBonesDate())));

			risksimpleProperty.add(
					new SimpleProperty("Cancer, pre cancerous lesions", isNotBlank(riskInfo.getCancerPreCancerous())));

			risksimpleProperty.add(new SimpleProperty("Cancer Disease Date of Inception",
					isNotBlank(riskInfo.getCancerPreCancerousDate())));

			risksimpleProperty.add(new SimpleProperty(
					"Gynecological disorder such as DUB, fibroid uterus, ovarian cyst- or have undergone caesarian / hysterectomy",
					isNotBlank(riskInfo.getGynecologicalDisorder())));

			risksimpleProperty.add(new SimpleProperty("Gynecological disease Date of Inception",
					isNotBlank(riskInfo.getGynecologicalDisorderDate())));

			risksimpleProperty.add(
					new SimpleProperty("Treatment for sub fertility or has been advised for? (answer if applicable)",
							isNotBlank(riskInfo.getTreatmentForSubFertility())));

			risksimpleProperty.add(new SimpleProperty("Sub Fertility Treatment Details",
					isNotBlank(riskInfo.getTreatmentForSubFertilityDetails())));

			risksimpleProperty.add(new SimpleProperty(
					"Disease of stomach, intestine , liver, gall bladder/pancreas, kidney, urinary bladder, urinary tract diseases",
					isNotBlank(riskInfo.getDiseaseOfStomach())));

			risksimpleProperty.add(new SimpleProperty("Stomach disease Date of Inception",
					isNotBlank(riskInfo.getDiseaseOfStomachDate())));

			risksimpleProperty.add(new SimpleProperty("Disease of prostrate / fistula / piles / genital disease",
					isNotBlank(riskInfo.getDiseaseOfProstrate())));

			risksimpleProperty.add(new SimpleProperty("Prostrate disease Date of Inception",
					isNotBlank(riskInfo.getDiseaseOfProstrateDate())));

			risksimpleProperty.add(new SimpleProperty("Cataract and other diseases of the eye and ENT disease",
					isNotBlank(riskInfo.getEyeAndENTDisease())));
 
			risksimpleProperty.add(new SimpleProperty("Eye/ENT disease Date of Inception",
					isNotBlank(riskInfo.getEyeAndENTDiseaseDate())));

			risksimpleProperty.add(new SimpleProperty("Any other problem If Yes - please specify",
					isNotBlank(riskInfo.getAnyOtherProblem())));
			
			String otherDisease=riskInfo.getEyeAndENTDisease();
			if(StringUtils.isNotBlank(otherDisease) && ("Y".equals(otherDisease) || "N".equals(otherDisease) )) {
			risksimpleProperty.add(new SimpleProperty("Other Diseases",
					"Y"));
			}
			risksimpleProperty.add(new SimpleProperty(
					"Has the person proposed for insurance consulted / diagnosed / taken treatment / been admitted for any illness/injury",
					isNotBlank(riskInfo.getAdmittedIllnessInjury())));
			risksimpleProperty.add(new SimpleProperty("Illness / Injury Details",
					isNotBlank(riskInfo.getAdmittedIllnessInjuryDetails())));

			risksimpleProperty.add(new SimpleProperty(
					"Does the person proposed for insurance have any complications during /following birth",
					isNotBlank(riskInfo.getComplicationsBirth())));

			if (StringUtils.isNotBlank(riskInfo.getComplicationsBirth())
					&& BancsConstant.Y.equals(riskInfo.getComplicationsBirth())) {
				risksimpleProperty.add(new SimpleProperty("Birth Complications Details",
						isNotBlank(riskInfo.getComplicationsBirthDetails())));
			}

			risksimpleProperty
					.add(new SimpleProperty("Has the person proposed for insurance undergone any medical test?",
							isNotBlank(riskInfo.getUndergoneMedicalTest())));

			risksimpleProperty.add(new SimpleProperty("Has the person proposed for insurance pescribed any medicines?",
					isNotBlank(riskInfo.getPrescribedAnyMedicines())));

			risksimpleProperty.add(new SimpleProperty("Name the illness for which medicines have been prescribed",
					isNotBlank(riskInfo.getNameIllnessPrescribed())));

			risksimpleProperty.add(new SimpleProperty("Details of medicines and drugs prescribed",
					isNotBlank(riskInfo.getDetailsOfDurgs())));

			risksimpleProperty.add(new SimpleProperty("Period for which these drugs where taken",
					isNotBlank(riskInfo.getPeriodOfDurgs())));

			risksimpleProperty.add(
					new SimpleProperty("Has the person proposed for insurance been advised for any surgery/treatment?",
							isNotBlank(riskInfo.getAnySurgeryTreatment())));

			risksimpleProperty.add(new SimpleProperty("Surgery/Treatment Details",
					isNotBlank(riskInfo.getAnySurgeryTreatmentDetails())));

			risksimpleProperty.add(new SimpleProperty(
					"Has the person proposed for insurance received/receiving any payment for any disability/injury/illness/diseases",
					isNotBlank(riskInfo.getPaymentForAnyDisability())));

			risksimpleProperty.add(new SimpleProperty("Disability/illness/injury  Details",
					isNotBlank(riskInfo.getPaymentForAnyDetails())));

			risksimpleProperty.add(new SimpleProperty("Does the person proposed for insurance chew Tobacco",
					isNotBlank(riskInfo.getChewTobacco())));

			risksimpleProperty.add(new SimpleProperty("Does the person proposed for insurance chew Tobacco",
					isNotBlank(riskInfo.getChewTobacco())));

			risksimpleProperty.add(
					new SimpleProperty("Tobacco Consumption Start Date", isNotBlank(riskInfo.getChewTobaccoDate())));

			risksimpleProperty.add(new SimpleProperty("Does the person proposed for insurance smoke",
					isNotBlank(riskInfo.getSmoke())));

			risksimpleProperty
					.add(new SimpleProperty("Smoke Consumption Start Date", isNotBlank(riskInfo.getSmokeDate())));

			risksimpleProperty.add(new SimpleProperty("Does the person proposed for insurance consume alcohol",
					isNotBlank(riskInfo.getConsumeAlcohol())));

			risksimpleProperty.add(new SimpleProperty("Alcohol Consumption Start Date",
					isNotBlank(riskInfo.getConsumeAlcoholStartedDate())));

			risksimpleProperty.add(new SimpleProperty("Has the person proposed for insurance positive for HIV",
					isNotBlank(riskInfo.getIsHiv())));

			risksimpleProperty
					.add(new SimpleProperty("Mention HIV Disease CD4 Count", isNotBlank(riskInfo.getIsHivCount())));

		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public static String isNotBlank(String str) {

		if (StringUtils.isNotBlank(str)) {
			return str;
		} else {
			return "";
		}
	}

}
