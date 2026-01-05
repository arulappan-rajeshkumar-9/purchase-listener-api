package com.shi.purchase.model.common;

import java.util.List;
import java.util.Map;

import com.shi.purchase.model.HlthInfo;
import com.shi.purchase.model.PortabilityDetail;

public class RiskInfo {
	 public String insuredName;
	    public String insGender;
	    public String insRelation;
	    public String dateOfBirth;
	    public int ageinYears;
	    public int ageinMonths;
	    public String occupation;
	    public String engageManualLabour;
	    public String engageWinterSports;
	    public String preExstDisease;
	    public double height;
	    public int weight;
	    public Object bmi;
	    public int paReqYN;
	    public String portabilityYN;
	    public PortabilityDetail portabilityDetail;
	    public String detailsOfPrevPolicy;
	    public HlthInfo hlthInfo;
	    public String buyBackPedyn;
	    public List<Map<String,String>> docList;
}
