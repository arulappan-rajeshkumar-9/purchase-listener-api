package com.shi.purchase.model.dto;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.shi.purchase.model.common.Ped;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OMPProposalRiskETT {
	
	private String insuredName;

	private String insGender;

	private String insRelation;

	private String dateOfBirth;

	private String purposeofTravel;

	private String dateOfDeparture;

	private String days;

	private String dateOfArrival;

	private String plan;

	private String tripIncludeUSACanada;

	private String passportNo;

	private String passportDateOfExpiry;

	private String assigneeName;

	private String assigneeRelation;

	private String medicalReportYN;

	private String place1;

	private String place2;

	private String place3;

	private String place4;

	private String place5;

	private String visaType;

	private String mobileNo;

	private String abroadMobile;

	private String pedCodes;

	private String height;

	private String weight;

	private String bmi;

	List<Map<String,String>> docList;
	
	private String ped_yn;
	
	private String anyOtherPED;
	
	private Ped ped;
	
	private String occupation;
	
	private String preExstDisease;
	
	@JsonProperty("proposalAnswers")
    public String proposalAnswers;
}
