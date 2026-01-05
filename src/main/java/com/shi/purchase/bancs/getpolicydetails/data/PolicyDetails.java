package com.shi.purchase.bancs.getpolicydetails.data; 
import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data; 
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PolicyDetails{
    public String policyNumber;
    public String quotationNumber;
    public String productCode;
    public String productName;
    public String policyInceptionDate;
    public String policyExpiryDate;
    public String policyDurationunit;
    public String policyDuration;
    public String paymentFrequency;
    public String netPremium;
    public String gst;
    public String stampDuty;
    public String totalPremium;
    public String policyStatus;
    public String renewalFlag;
    public PolicyProperty policyProperty;
    public ProposerDetails proposerDetails;
    public ArrayList<PolicyRelation> policyRelation;
    public ArrayList<PolicyPaymentInformation> policyPaymentInformation;
    public ArrayList<Object> endorsementDetails;
    public ArrayList<Object> previousPolicyDetails;
    public ArrayList<WorkItemDetail> workItemDetails;
    public ArrayList<Object> teleVerificationDetails;
    public ArrayList<Object> dispatchDetails;
    public ArrayList<Object> documentDetails;
    public OfficeDetails officeDetails;
    public ArrayList<InsuredDetail> insuredDetails;
    public ArrayList<Object> renewedPolicyInformation;
    public String policySubStatus;
    public String intermediaryEmail;
    public String intermediaryMobile;
    public String sourceChannel;
    public String policyLapsed;
    public String renewed;
    public String splitRenewalFlag;
    public Object parentProposalNumber;
    public Object splittedProposalNumber;
    public Object parentProposalNumberRenewed;
    public Object splittedProposalNumberRenewed;
    @JsonProperty("EMIPolicy") 
    public String eMIPolicy;
}
