package com.shi.purchase.bancs.prosalreqestDto;

import java.util.ArrayList;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.shi.purchase.bancs.apiDto.SimpleProperty;
import com.shi.purchase.constant.BancsConstant;
import com.shi.purchase.constant.MedicaQuestionsConstants;

public class MedicalQuestions {
	private static final Logger logger = LoggerFactory.getLogger(MedicalQuestions.class);

	public static void addQuestions(ArrayList<SimpleProperty> risksimpleProperty, RiskInfo riskInfo) {

		// diabetics Types

		if (StringUtils.isNotBlank(riskInfo.getEyeDisease())
				&& BancsConstant.YES.equalsIgnoreCase(riskInfo.getEyeDisease())) {
			risksimpleProperty.add(new SimpleProperty(BancsConstant.EYE_QUESTION, BancsConstant.Y));
		}

		if (StringUtils.isNotBlank(riskInfo.getKidneyDisease())
				&& BancsConstant.YES.equalsIgnoreCase(riskInfo.getKidneyDisease())) {
			risksimpleProperty

					.add(new SimpleProperty(BancsConstant.kindeyProblems, BancsConstant.Y));
		}

		if (StringUtils.isNotBlank(riskInfo.getNonHealingWound())
				&& BancsConstant.YES.equalsIgnoreCase(riskInfo.getNonHealingWound())) {
			risksimpleProperty.add(new SimpleProperty(BancsConstant.NON_HELLING_WOUNG, BancsConstant.Y));
		}
		if (StringUtils.isNotBlank(riskInfo.getDiabeticsDuration())) {
			risksimpleProperty.add(new SimpleProperty(BancsConstant.Diabetics_HOW_LONG,
					riskInfo.getDiabeticsDuration().replace("-", "TO").concat("Y")));
		}

		if (StringUtils.isNotBlank(riskInfo.getInsulin())
				&& BancsConstant.YES.equalsIgnoreCase(riskInfo.getInsulin())) {
			risksimpleProperty.add(new SimpleProperty(BancsConstant.Insulin, BancsConstant.Y));
		}
		if (StringUtils.isNotBlank(riskInfo.getInsulinYear())) {
			risksimpleProperty.add(new SimpleProperty(BancsConstant.Insulin_YEAR, riskInfo.getInsulinYear()));
		}

		if (StringUtils.isNotBlank(riskInfo.getHBA1c())) {
			risksimpleProperty.add(new SimpleProperty(BancsConstant.HBA1C, riskInfo.getHBA1c()));
		}

		if (StringUtils.isNotBlank(riskInfo.getFastingBloodSugar())) {
			risksimpleProperty
					.add(new SimpleProperty(BancsConstant.FASTING_BLOOD_SUGAR, riskInfo.getFastingBloodSugar()));
		}
		if (StringUtils.isNotBlank(riskInfo.getSerumCreatine())) {
			risksimpleProperty.add(new SimpleProperty(BancsConstant.Serum_Creatinine, riskInfo.getSerumCreatine()));
		}

	}

	public static void addQuestionsCrticalIlliness(ArrayList<SimpleProperty> risksimpleProperty, RiskInfo riskInfo) {

		// diabetics Types

		if (StringUtils.isNotBlank(riskInfo.getPhysicalAndMentalDisease())) {
			risksimpleProperty.add(new SimpleProperty(MedicaQuestionsConstants.physicalAndMentalDisease,
					riskInfo.getPhysicalAndMentalDisease()));
		}

		if (StringUtils.isNotBlank(riskInfo.getSufferingFromDiabetes())) {
			risksimpleProperty

					.add(new SimpleProperty(MedicaQuestionsConstants.sufferingFromDiabetes,
							riskInfo.getSufferingFromDiabetes()));
		}

		if (StringUtils.isNotBlank(riskInfo.getPreExistingConditions())) {
			risksimpleProperty.add(new SimpleProperty(MedicaQuestionsConstants.preExistingConditions,
					riskInfo.getPreExistingConditions()));
		}
		if (StringUtils.isNotBlank(riskInfo.getPreExistingBrain())) {
			risksimpleProperty
					.add(new SimpleProperty(MedicaQuestionsConstants.preExistingBrain, riskInfo.getPreExistingBrain()));
		}

		if (StringUtils.isNotBlank(riskInfo.getSufferedOrSufferingFromCancer())) {
			risksimpleProperty.add(new SimpleProperty(MedicaQuestionsConstants.sufferedOrSufferingFromCancer,
					riskInfo.getSufferedOrSufferingFromCancer()));
		}
		if (StringUtils.isNotBlank(riskInfo.getGetSufferedRespiratoryConditions())) {
			risksimpleProperty.add(new SimpleProperty(MedicaQuestionsConstants.sufferedRespiratoryConditions,
					riskInfo.getGetSufferedRespiratoryConditions()));
		}

		if (StringUtils.isNotBlank(riskInfo.getSufferedFromUrinaryConditions())) {
			risksimpleProperty.add(new SimpleProperty(MedicaQuestionsConstants.sufferedFromUrinaryConditions,
					riskInfo.getSufferedFromUrinaryConditions()));
		}

		if (StringUtils.isNotBlank(riskInfo.getSufferedDigestiveConditions())) {
			risksimpleProperty.add(new SimpleProperty(MedicaQuestionsConstants.sufferedDigestiveConditions,
					riskInfo.getSufferedDigestiveConditions()));
		}

		if (StringUtils.isNotBlank(riskInfo.getSufferedAutoimmuneDisease())) {
			risksimpleProperty.add(new SimpleProperty(MedicaQuestionsConstants.sufferedAutoimmuneDisease,
					riskInfo.getSufferedAutoimmuneDisease()));
		}
		if (StringUtils.isNotBlank(riskInfo.getProposedForInsurancechewTobacco())) {
			risksimpleProperty.add(new SimpleProperty(MedicaQuestionsConstants.proposedForInsurancechewTobacco,
					riskInfo.getProposedForInsurancechewTobacco()));
		}

		if (StringUtils.isNotBlank(riskInfo.getProposedForInsuranceSmoke())) {
			risksimpleProperty.add(new SimpleProperty(MedicaQuestionsConstants.proposedForInsuranceSmoke,
					riskInfo.getProposedForInsuranceSmoke()));
		}

		if (StringUtils.isNotBlank(riskInfo.getProposedForInsuranceConsumeAlcohol())) {
			risksimpleProperty.add(new SimpleProperty(MedicaQuestionsConstants.proposedForInsuranceConsumeAlcohol,
					riskInfo.getProposedForInsuranceConsumeAlcohol()));
		}

		if (StringUtils.isNotBlank(riskInfo.getSpecialTerms())) {
			risksimpleProperty
					.add(new SimpleProperty(MedicaQuestionsConstants.specialTerms, riskInfo.getSpecialTerms()));
		}
		if (StringUtils.isNotBlank(riskInfo.getProposedForTakePartInAnyhobbies())) {
			risksimpleProperty.add(new SimpleProperty(MedicaQuestionsConstants.proposedForTakePartInAnyhobbies,
					riskInfo.getProposedForTakePartInAnyhobbies()));
		}

		if (StringUtils.isNotBlank(riskInfo.getTestedPositiveForHIV())) {
			risksimpleProperty.add(new SimpleProperty(MedicaQuestionsConstants.testedPositiveForHIV,
					riskInfo.getTestedPositiveForHIV()));
		}
		if (StringUtils.isNotBlank(riskInfo.getFamilyMembersSuffering())) {
			risksimpleProperty.add(new SimpleProperty(MedicaQuestionsConstants.familyMembersSuffering,
					riskInfo.getFamilyMembersSuffering()));
		}
		if (StringUtils.isNotBlank(riskInfo.getPresentlyPregnant())) {
			risksimpleProperty.add(
					new SimpleProperty(MedicaQuestionsConstants.presentlyPregnant, riskInfo.getPresentlyPregnant()));
		}
		if (StringUtils.isNotBlank(riskInfo.getComplicationDuringPregnancy())) {
			risksimpleProperty.add(new SimpleProperty(MedicaQuestionsConstants.complicationDuringPregnancy,
					riskInfo.getComplicationDuringPregnancy()));
		}

		if (StringUtils.isNotBlank(riskInfo.getUndergoneHysterectomy())) {
			risksimpleProperty.add(new SimpleProperty(MedicaQuestionsConstants.undergoneHysterectomy,
					riskInfo.getUndergoneHysterectomy()));
		}

	}
}
