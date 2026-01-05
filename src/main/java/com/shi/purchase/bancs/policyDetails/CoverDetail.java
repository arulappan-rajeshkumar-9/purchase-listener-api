package com.shi.purchase.bancs.policyDetails;

import lombok.Data;

@Data
public class CoverDetail{
    private String coverCode;
    private String coverName;
    private String netPremium;
    private String totalPremium;
    private CoverProperty coverProperty;
}
