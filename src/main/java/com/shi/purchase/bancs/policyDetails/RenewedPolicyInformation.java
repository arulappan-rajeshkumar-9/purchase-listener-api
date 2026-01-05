package com.shi.purchase.bancs.policyDetails;

import lombok.Data;

@Data
public class RenewedPolicyInformation{
    private String productCode;
    private String productName;
    private String proposalNumber;
    private String policyNumber;
    private String proposalInceptionDate;
    private String proposalExpiryDate;
    private String policyFlag;
    private String policyStatus;
}
