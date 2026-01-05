package com.shi.purchase.bancs.policyDetails;

import lombok.Data;

@Data
public class PreviousPolicyDetail{
    private String policyNumber;
    private Object productCode;
    private Object productName;
    private Object policyInceptionDate;
    private Object policyExpiryDate;
    private String sumInsured;
    private String totalPremium;
    private String policyFlag;
}
