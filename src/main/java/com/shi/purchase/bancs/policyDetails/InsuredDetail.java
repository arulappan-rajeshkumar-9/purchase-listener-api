package com.shi.purchase.bancs.policyDetails;

import java.util.ArrayList;

import lombok.Data;


@Data
public class InsuredDetail{
    private String riskSerialNumber;
    private String riskCode;
    private String netPremium;
    private String totalPremium;
    private MemberDetails memberDetails;
    private RiskProperty riskProperty;
    private ArrayList<Object> documentDetails;
    private ArrayList<Object> merDetails;
    private ArrayList<CoverDetail> coverDetails;
}
