package com.shi.purchase.model;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class MCSHlthInfo {

	@XmlElement(name="ChkProposalRefused")
    private String chkProposalRefused;
	@XmlElement(name="ChkDiabetesMellitus")
    private String chkDiabetesMellitus;
	@XmlElement(name="ChkHighBPHeartDisease")
    private String chkHighBPHeartDisease;
	
	@XmlElement(name="ChkStrokeEpilepsy")
	private String chkStrokeEpilepsy;
	@XmlElement(name="ChkTBAsthma")
	 private String chkTBAsthma;
	
	@XmlElement(name="ChkKidneyDisease")
	private String chkKidneyDisease;
	
	@XmlElement(name="ChkTonsilitis")
	private String chkTonsilitis;
	@XmlElement(name="ChkDentalProblems")
	private String chkDentalProblems;
	
}
