package com.shi.purchase.renewal.pojo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class PolicyDetails {
	@JsonProperty("PolSysID")
	public String newPolSysID;
	@JsonProperty("ProductCode")
	public String productCode;
	@JsonProperty("SchemeType")
	public String scheme;
	@JsonProperty("Plan")
	public String ssPlan;
	@JsonProperty("DeductiableAmt")
	public String ssDeductibles;
	@JsonProperty("PolicySumInsured")
	public String floaterSI;
	@JsonProperty("PolType")
	public String polType;
	@JsonProperty("InstallmentYN")
	public String installmentYN;
	@JsonProperty("InstallMethod")
	public String installmentMethod;
	@JsonProperty("PolicyTerm")
	public String period;
	@JsonProperty("PolicyStartDate")
	public String polFmDt;
	@JsonProperty("PolicyEndDate")
	public String polToDt;
	@JsonProperty("AgentCode")
	public String intermediaryCode;
	@JsonProperty("SMCode")
	public String ffCode;
	@JsonProperty("ProposerCode")
	public String customerCode;
	@JsonProperty("RenewalPolicyNo")
	public String renewalPolicyNo;
	@JsonProperty("AddOnCvrSec1YN")
	public String addOnCvrSec1YN;
}
