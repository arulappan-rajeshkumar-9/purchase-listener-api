package com.shi.purchase.bancs.getpolicydetails.data; 
import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data; 
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class InsuredDetail{
    public String riskSerialNumber;
    public String riskCode;
    public String netPremium;
    public String totalPremium;
    public MemberDetails memberDetails;
    public RiskProperty riskProperty;
    public ArrayList<Object> documentDetails;
    public ArrayList<Object> merDetails;
    public ArrayList<CoverDetail> coverDetails;
}
