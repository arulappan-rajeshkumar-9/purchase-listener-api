package com.shi.purchase.model.common;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class RiskETT {

	private HealthInfo hlthInfo;
	private String cumulativeBonus;
	private String volCoPay;
	private String hospitalCashYN;
	private String patientCareYN;
	private String deduction;
	private String riskName;
	private String ageInYears;
	private String ageInMonths;
	private String relationWithProposer;
	private String addDiscount;
	private String gender;
	private String relation;
	private String engageManualLabour;
	private String engageWinterSports;
	private String paReqYN;
	private String addOnCvrSec1YN;
	private String buyBackPedyn;
	private List<PreviousPolicyDetails> detailsOfPrevPolicy=new ArrayList<>();
	private String portabilityYN;
	private String lumpSumSI;
	private String pregnantYN;
	private String sumInsured;
	private PortabilityDetail portabilityDetail;
	private List<Map<String,String>> docList;
	private String insuredName;
	private String insGender;
	private String insRelation;
	private String dateOfBirth;
	private String occupation;
	private String preExstDisease;
	private String height;
	private String weight;
	private String bmi;
	private String plan;
	
	private String ped_yn;
	private String anyOtherPED;
	private Ped ped;
}
