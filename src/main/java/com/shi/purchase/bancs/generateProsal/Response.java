package com.shi.purchase.bancs.generateProsal;

import java.util.ArrayList;

import lombok.Data;
@Data
public class Response {

	public int errorCode;
    public String errorDescription;
    public String proposerCode;
    public String proposalNumber;
    public String status;
    public String proposalSubStatus;
    public String proposalMERStatus;
    public String policyPremium;
    public String netPremiumBeforeDiscount;
    public String netPremiumAfterDiscount;
    public String discountedAmount;
    public String discountPercentage;
    public String gST;
    public String stampDuty;
    public String totalPremiumBeforeDiscount;
    public String totalPremiumAfterDiscount;
    public String netPremiumSingle;
    public String taxAmountSingle;
    public String totalPremiumSingle;
    public String firstInstallmentPremium;
    public String subsequentInstallmentPremium;
    public String cashCollectionAmount;
    public String checkPanUploaded;
    public ArrayList<MemberInfo> memberInfo;
    public ArrayList<DiscountDetail> discountDetails;
    public ArrayList<LoadingDetail> loadingDetails;
    public ArrayList<CoverPremiumDetail> coverPremiumDetails;

	
}
