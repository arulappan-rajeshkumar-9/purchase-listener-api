package com.shi.purchase.model.sghi;


import java.util.List;
import java.util.Map;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlTransient;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class SGHIProposalBenefitDependents {
	
	@XmlTransient
	private String insuredName;
	@XmlTransient
	private String insGender;
	@XmlTransient
	private String insRelation;
	@XmlTransient
	private String dateOfBirth;
	@XmlTransient
	private String ageInYears;
	@XmlTransient
	private String ageInMonths;
	@XmlTransient
	private String occupation;
	@XmlTransient
	private String preExstDisease;
	@XmlTransient
	private String planBYN;
	@XmlTransient
	private String planEYN;
	@XmlTransient
	private String planFYN;
	@XmlTransient
	private String height;
	@XmlTransient
	private String weight;
	@XmlTransient
	private String bmi;
	@XmlTransient
	private String portabilityYN;
	@XmlTransient
	List<Map<String,String>> docList;
	
	
}
