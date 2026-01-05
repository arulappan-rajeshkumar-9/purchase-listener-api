package com.shi.purchase.bancs.policyDetails;

import java.util.ArrayList;

import com.shi.purchase.bancs.getpolicydetails.data.PolicyPaymentInformation;

import lombok.Data;

@Data
public class PolicyDetails{
    private String policyNumber;
    private String quotationNumber;
    private String productCode;
    private String productName;
    private String policyInceptionDate;
    private String policyExpiryDate;
    private String policyDurationunit;
    private String policyDuration;
    private String paymentFrequency;
    private String netPremium;
    private String gst;
    private String stampDuty;
    private String totalPremium;
    private String policyStatus;
    private String renewalFlag;
    private PolicyProperty policyProperty;
    private ProposerDetails proposerDetails;
    private ArrayList<PolicyRelation> policyRelation;
    private ArrayList<PolicyPaymentInformation> policyPaymentInformation;
    private ArrayList<Object> endorsementDetails;
    private ArrayList<PreviousPolicyDetail> previousPolicyDetails;
    private ArrayList<Object> workItemDetails;
    private ArrayList<Object> teleVerificationDetails;
    private ArrayList<Object> dispatchDetails;
    private ArrayList<DocumentDetail> documentDetails;
    private OfficeDetails officeDetails;
    private ArrayList<InsuredDetail> insuredDetails;
    private ArrayList<RenewedPolicyInformation> renewedPolicyInformation;
    private Object policySubStatus;
    private String intermediaryEmail;
    private String intermediaryMobile;
    private String sourceChannel;
    private String policyLapsed;
}
