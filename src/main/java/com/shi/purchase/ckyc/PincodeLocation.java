package com.shi.purchase.ckyc;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class PincodeLocation {

	private String stateCode;
	private String nameoftheState;
	private String cityCode;
	private String nameoftheCityorTown;
	private String districtCode;
	private String lgdDistrictCode;
	private String census2011DistrictCode;
	private String nameoftheDistrict;
	private String subDistrictCode;
	private String pinName;
	private String cityTownClassificaiton;
	private String tierClassificationCode;
	private String locationCode;
	private String locationName;

}
