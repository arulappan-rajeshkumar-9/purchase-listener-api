package com.shi.purchase.model;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class MCIHlthInfo {

	@XmlElement(name="ChkProposalRefusedYN")
    private String chkProposalRefusedYN;
	@XmlElement(name="ProposalrefusedDtls")
    private String proposalrefusedDtls; 
	@XmlElement(name="ChkDiabetesMellitus")
    private String chkDiabetesMellitus;
	@XmlElement(name="ChkAntiDiabeticDrugs")
    private String chkAntiDiabeticDrugs;
	@XmlElement(name="DiabetesDrugsDose")
    private String diabetesDrugsDose;
	@XmlElement(name="FastPPSugarBPReading")
    private String fastPPSugarBPReading;
	@XmlElement(name="ChkHighBPHeartDisease")
    private String chkHighBPHeartDisease;
	@XmlElement(name="BPReading")
    private String bpReading;
	@XmlElement(name="AntiHyperTensiveDrugs")
    private String antiHyperTensiveDrugs;
	@XmlElement(name="EssentialSecondary")
    private String essentialSecondary;
	@XmlElement(name="ChkHyperTensionComplications")
    private String chkHyperTensionComplications;
	@XmlElement(name="InvestigationFindings")
    private String investigationFindings;
	@XmlElement(name="ChkChestPainCoronary")
    private String chkChestPainCoronary;
	@XmlElement(name="DateDiagnosisChest")
    private String dateDiagnosisChest; 
	@XmlElement(name="DoseOfDrugs")
    private String doseOfDrugs;
	@XmlElement(name="FindingsWithDate")
    private String findingsWithDate;
	@XmlElement(name="DateOfHospitalizationName")
    private String dateOfHospitalizationName; 
	@XmlElement(name="RegularWorkDoneOrRestrictions")
	private String regularWorkDoneOrRestrictions;
	@XmlElement(name="AdvisedSpclTrmentDtls")
	private String advisedSpclTrmentDtls;
	@XmlElement(name="ChkStrokeEpilepsy")
	private String chkStrokeEpilepsy;
	@XmlElement(name="ChkTBAsthma")
	 private String chkTBAsthma;
	@XmlElement(name="ChkBoneDisease")
	private String chkBoneDisease;
	@XmlElement(name="ChkCancerYN")
	private String chkCancerYN;
	@XmlElement(name="ChkGynaechologicalDisOrder")
	private String chkGynaechologicalDisOrder;
	@XmlElement(name="ChkDiseaseStomachLiver")
	private String chkDiseaseStomachLiver;
	@XmlElement(name="ChkKidneyDisease")
	private String chkKidneyDisease;
	@XmlElement(name="ChkUrinaryBladder")
	private String chkUrinaryBladder;
	@XmlElement(name="ChkFistulaHerniaPilesVaricose")
	private String chkFistulaHerniaPilesVaricose;
	@XmlElement(name="ChkCataract")
	private String chkCataract;
	@XmlElement(name="ChkTonsilitis")
	private String chkTonsilitis;
	@XmlElement(name="ChkDentalProblems")
	private String chkDentalProblems;
	@XmlElement(name="ChkSpinalDisOrder")
	private String chkSpinalDisOrder;
	@XmlElement(name="ChkPsychiatricDisease")
	private String chkPsychiatricDisease;
	@XmlElement(name="ChkNarcotics")
	private String chkNarcotics;
	@XmlElement(name="AnyOtherIllnessDisease")
	private String anyOtherIllnessDisease;
	@XmlElement(name="ChkCoverDeclined")
	private String chkCoverDeclined;
	@XmlElement(name="ChkECGXRayBloodTest")
	private String chkEcgxrayBloodTest;
	@XmlElement(name="ChkmedicationPrescribedin12Mths")
	private String chkmedicationPrescribedin12mths;
	@XmlElement(name="AdvSurgeryForWtNotDone")
	private String advSurgeryForWtNotDone;
	@XmlElement(name="RcvngPmtforIllness")
	private String rcvngPmtforIllness;
	@XmlElement(name="ChgeWeightMoreThanFivekgs")
	private String chgeWeightMoreThanFivekgs;
	@XmlElement(name="TrmtIPOPSurgery")
	private String trmtIpopsurgery;
	@XmlElement(name="TrmntforPhysicalImpairment")
	private String trmntforPhysicalImpairment;
	


}
