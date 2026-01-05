package com.shi.purchase.model;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class HlthInfo {

	@XmlElement(name="PractitionerAddressDtls")
	private String practitionerAddressDtls;
	@XmlElement(name="ChkProposalRefused")
    private String chkProposalRefused;
	@XmlElement(name="ProposalRefused")
    private String proposalRefused; 
	@XmlElement(name="ChkClaimRejectByPrevInsurer")
    private String chkClaimRejectByPrevInsurer;
	@XmlElement(name="ClaimRejectByPrevInsurer")
    private String claimRejectByPrevInsurer;
	@XmlElement(name="ChkInsuredSufferedIllness")
    private String chkInsuredSufferedIllness;
	@XmlElement(name="InsuredSufferedIllness")
    private String insuredSufferedIllness;
	@XmlElement(name="ChkProposedInsuranceLast3yrs")
    private String chkProposedInsuranceLast3yrs;
	@XmlElement(name="ProposedInsuranceLast3yrs")
    private String proposedInsuranceLast3yrs;
	@XmlElement(name="ChkLiabilityDisabilityDeclined")
    private String chkLiabilityDisabilityDeclined;
	@XmlElement(name="LiabilityDisabilityDeclined")
    private String liabilityDisabilityDeclined;
	@XmlElement(name="ChkAdvisedSurgeryNotdone")
    private String chkAdvisedSurgeryNotdone;
	@XmlElement(name="AdvisedSurgeryNotdone")
    private String advisedSurgeryNotdone;
	@XmlElement(name="ChkReceivingPayment")
    private String chkReceivingPayment;
	@XmlElement(name="ReceivingPayment")
    private String receivingPayment; 
	@XmlElement(name="ChkMedicalTreatment")
    private String chkMedicalTreatment;
	@XmlElement(name="ChkTreatmentInOutPatient")
    private String chkTreatmentInOutPatient;
	@XmlElement(name="TreatmentInOutPatient")
    private String treatmentInOutPatient; 
}
