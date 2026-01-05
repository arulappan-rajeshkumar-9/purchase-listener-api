package com.shi.purchase.renewal.pojo;

import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class UpdateProposalRenewal {
	@XmlElement(name = "NewPolSysID")
	public String PolSysID;
	@XmlElement(name = "Scheme")
	public String SchemeType;
	@XmlElement(name = "SS_Plan")
	public String Plan;
	@XmlElement(name = "SS_Deductibles")
	public String DeductiableAmt;
	@XmlElement(name = "FloaterSI")
	public String PolicySumInsured;
	@XmlElement(name = "Pol_Type")
	public String polType;
	@XmlElement(name = "InstallmentYN")
	public String InstallmentYN;
	@XmlElement(name = "InstallMethod")
	public String InstallMethod;
	@XmlElement(name = "Period")
	public String PolicyTerm;
	@XmlElement(name = "PolFmDt")
	public String polFmDt;
	@XmlElement(name = "PolToDt")
	public String polToDt;
	@XmlElement(name = "AddOnCvrSec1YN")
	public String addOnCvrSec1YN;
	@XmlElementWrapper(name = "UpdateInsuredList")
	@XmlElement(name = "UpdateInsured")
	public List<UpdateInsured> updateInsured;
}
