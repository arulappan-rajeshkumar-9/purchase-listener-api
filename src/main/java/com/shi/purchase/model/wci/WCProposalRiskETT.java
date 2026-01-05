package com.shi.purchase.model.wci;

import java.util.List;
import java.util.Map;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;
import javax.xml.bind.annotation.XmlTransient;

import com.shi.purchase.model.PortabilityDetail;
import com.shi.purchase.model.PrevPolicyDetail;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class WCProposalRiskETT {
	
	@XmlElement(name="InsuredName")
	private String insuredName;
	@XmlElement(name="Gender")
	private String insGender;
	@XmlElement(name="Relation")
	private String insRelation;
	@XmlElement(name="DateofBirth")
	private String dateOfBirth;
	@XmlElement(name="AgeinYrs")
	private String ageInYears;
	@XmlElement(name="AgeinMonths")
	private String ageInMonths;
	@XmlElement(name="Occupation")
	private String occupation;
	@XmlElement(name="PreExstDisease")
	private String preExstDisease;
	@XmlElement(name="LumpSumSI")
	private String lumpSumSI;
	@XmlElement(name="PregnantYN")
	private String pregnantYN;
	@XmlElement(name="SumInsured")
	private String sumInsured;
	@XmlElement(name="Height")
	private String height;
	@XmlElement(name="Weight")
	private String weight;
	@XmlElement(name="BMI")
	private String bmi;
	@XmlElement(name="PortabilityYN")
	private String portabilityYN;
	@XmlElement(name="PortabilityDetail")
	private PortabilityDetail portabilityDetail;
	@XmlElementWrapper(name = "DetailsofPrevPolicy")
	@XmlElement(name = "PortPrevPolicyDetail")
	private List<PrevPolicyDetail> detailsOfPrevPolicy;
	@XmlTransient
	List<Map<String,String>> docList;
	
}
