package com.shi.purchase.bancs.prosalreqestDto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DetailsOfPrevPolicy {

	public String claimAmount;
	public String cumBonus;
	public String insurerName;
	public String natureOfIllness;
	public String noOfClaims;
	public String noOfYears;
	public String policyFormDate;
	public String policyNo;
	public String policyToDate;
	public String policyType;
	public String productName;
	public String sumInsured;
	public String uwritingYear;
	
	public String getClaimAmount() {
		return claimAmount;
	}
	public void setClaimAmount(String claimAmount) {
		this.claimAmount = claimAmount;
	}
	public String getCumBonus() {
		return cumBonus;
	}
	public void setCumBonus(String cumBonus) {
		this.cumBonus = cumBonus;
	}
	public String getInsurerName() {
		return insurerName;
	}
	public void setInsurerName(String insurerName) {
		this.insurerName = insurerName;
	}
	public String getNatureOfIllness() {
		return natureOfIllness;
	}
	public void setNatureOfIllness(String natureOfIllness) {
		this.natureOfIllness = natureOfIllness;
	}
	public String getNoOfClaims() {
		return noOfClaims;
	}
	public void setNoOfClaims(String noOfClaims) {
		this.noOfClaims = noOfClaims;
	}
	public String getNoOfYears() {
		return noOfYears;
	}
	public void setNoOfYears(String noOfYears) {
		this.noOfYears = noOfYears;
	}
	public String getPolicyFormDate() {
		return policyFormDate;
	}
	public void setPolicyFormDate(String policyFormDate) {
		this.policyFormDate = policyFormDate;
	}
	public String getPolicyNo() {
		return policyNo;
	}
	public void setPolicyNo(String policyNo) {
		this.policyNo = policyNo;
	}
	public String getPolicyToDate() {
		return policyToDate;
	}
	public void setPolicyToDate(String policyToDate) {
		this.policyToDate = policyToDate;
	}
	public String getPolicyType() {
		return policyType;
	}
	public void setPolicyType(String policyType) {
		this.policyType = policyType;
	}
	public String getProductName() {
		return productName;
	}
	public void setProductName(String productName) {
		this.productName = productName;
	}
	public String getSumInsured() {
		return sumInsured;
	}
	public void setSumInsured(String sumInsured) {
		this.sumInsured = sumInsured;
	}
	public String getUwritingYear() {
		return uwritingYear;
	}
	public void setUwritingYear(String uwritingYear) {
		this.uwritingYear = uwritingYear;
	}
}
