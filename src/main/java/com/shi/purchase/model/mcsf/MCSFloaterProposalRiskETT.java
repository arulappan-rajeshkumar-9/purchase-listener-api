package com.shi.purchase.model.mcsf;

import java.util.List;
import java.util.Map;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;
import javax.xml.bind.annotation.XmlTransient;

import com.shi.purchase.model.HlthInfo;
import com.shi.purchase.model.PortabilityDetail;
import com.shi.purchase.model.PrevPolicyDetail;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class MCSFloaterProposalRiskETT {
	
	@XmlElement(name="InsuredName")
	private String insuredName;
	@XmlElement(name="InsGender")
	private String insGender;
	@XmlElement(name="InsRelation")
	private String insRelation;
	@XmlElement(name="DateofBirth")
	private String dateOfBirth;
	@XmlElement(name="AgeinYears")
	private String ageInYears;
	@XmlElement(name="AgeinMonths")
	private String ageInMonths;
	@XmlElement(name="Occupation")
	private String occupation;
	@XmlElement(name="PreExstDisease")
	private String preExstDisease;
	@XmlElement(name="Height")
	private String height;
	@XmlElement(name="Weight")
	private String weight;
	@XmlElement(name="BMI")
	private String bmi;
	@XmlElement(name="PortabilityYN")
	private String portabilityYN;
	@XmlElement(name="HlthInfo")
	private HlthInfo hlthInfo;
	@XmlElement(name="AddDiscnt")
	private String addDiscnt;
	@XmlElementWrapper(name = "DetailsofPrevPolicy")
	@XmlElement(name = "PortPrevPolicyDetail")
	private List<PrevPolicyDetail> detailsOfPrevPolicy;
	@XmlElement(name="PortabilityDetail")
	private PortabilityDetail portabilityDetail;
	@XmlTransient
	List<Map<String,String>> docList;

	
}
