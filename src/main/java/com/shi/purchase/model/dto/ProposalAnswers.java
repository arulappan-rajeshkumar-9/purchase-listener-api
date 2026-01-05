package com.shi.purchase.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProposalAnswers {

	public String insDob;
	public String insGender;
	public String insRelation;
	public String insName;
	public String insHeight;
	public String insWeight;
	public String insOccupation;
	public String insOccupation_label;
	public String insHaveDisease;
//	public List<String> insSelectDisease = new ArrayList<>();
	public String anyOtherDisease;
	public String insPersonalAccident;
	public String insDoesEngage;
	public String insPhysicalHealth;
	public String insPhysicalHealthSinceWhen;
	public String insIllnesscondition;
	public String insIllnessconditionSinceWhen;
	public String insBirthComplications;
	public String insDiabetesMellitus;
	public String insDiabetesMellitusSinceWhen;
	public String insBPCholestrol;
	public String insBPCholestrolSinceWhen;
	public String insHeartDisease;
	public String insHeartDiseaseSinceWhen;
	public String insStrokeDisease;
	public String insStrokeDiseaseSinceWhen;
	public String insRespiratoryDisease;
	public String insRespiratoryDiseaseSinceWhen;
	public String insinjuryLigaments;
	public String insinjuryLigamentsSinceWhen;
	public String insCancerDisease;
	public String insCancerDiseaseSinceWhen;
	public String insGynecologicalDisease;
	public String insGynecologicalDiseaseSinceWhen;
	public String insFertilityDisease;
	public String insFertilitySinceWhen;
	public String insStomachDisease;
	public String insStomachSinceWhen;
	public String insProstateDisease;
	public String insProstateSinceWhen;
	public String insEyeDisease;
	public String insEyeSinceWhen;
	public String insAnyOtherProblem;
	public String insanyotherProblemSinceWhen;
	public String insMedicalTest;
	public String insmedicineTestDetails;
	public String insPrescribedMedicine;
	public String insPrescribedMedicineSinceWhen;
	public String insmedicinePrescription;
	public String insmedicineDetails;
	public String insdrugDurationDetails;
	public String insNewSurgeryDetails;
	public String insSurgeryDetailsSinceWhen;
	public String insDiseasePaymentDetails;
	public String insDiseasePaymentDetailsSinceWhen;
	public String instobocco;
	public String instoboccoSinceWhen;
	public String inssmoke;
	public String inssmokeSinceWhen;
	public String insalcohol;
	public String insalcoholSinceWhen;
	public String inshivCondition;
	public String inshivConditionDetails;
	
	public String inshealthHistory;
	public String insfemalehealthHistory;
	public String insgoodHealthtext;
	public String sugarCondition;
	public String sugarConditionDetails;
	public String heartCondition;
	public String heartConditionDetails;
	public String brainCondition;
	public String brainConditionDetails;
	public String cancerCondition;
	public String cancerConditionDetails;
	public String respiratoryCondition;
	public String respiratoryConditionDetails;
	public String urinaryCondition;
	public String urinaryConditionDetails;
	public String digestiveCondition;
	public String digestiveConditionDetails;
	public String autoImmuneCondition;
	public String autoImmuneConditionDetails;
	public String tobocco;
	public String toboccoSinceWhen;
	public String smoke;
	public String smokeSinceWhen;
	public String alcohol;
	public String alcoholSinceWhen;
	public String applicationCondition;
	public String applicationConditionDetails;
	public String occupationCondition;
	public String occupationConditionDetails;
	public String investigationCondition;
	public String investigationConditionDetails;
	public String proposerhivCondition;
	public String proposerhivConditionDetails;
	public String familyhivCondition;
	public String familyhivConditionDetails;
	public String pregnantCondition;
	public String pregnantConditionDetails;
	public String pregnancyComplicationCondition;
	public String pregnancyComplicationConditionDetails;
	public String hysterectomyCondition;
	public String hysterectomyConditionDetails;
	
	public String insHaveHealthHistory;
	public String insHealthDetails;
	public String insSurgeryDate;
	
	public String insHealthCondition;
	public String insHealthConditionDetails;
	
	public String travelquestion4; //start date
	public String travelquestion5; //End Date
	public String travelquestion6; //days
	public String grosspremium; // totalpriemum
	public String fullTotalAmount; //total amount
	public String gst; //gst
	
	public String inspassportno;
	public String inspassportexpirydate;
	public String travelquestion7; //Purpose of Visit
	public String travelquestion1;
}
