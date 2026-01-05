package com.shi.purchase.renewal.pojo;

import lombok.Data;

@Data
public class OPIProductRisk {

	private String insuredName;
	private String insGender;
	private String insRelation;
	private String dateOfBirth;
	private String ageInYears;
	private String ageInMonths;
	private String occupation;
	private String sumInsured;
	private String preExstDisease;
	private String height;
	private String weight;
	private String bmi;
	private String portabilityYN;
	private String plan;
	private String proofOfIncome;
}
