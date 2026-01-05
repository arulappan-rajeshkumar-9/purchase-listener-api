package com.shi.purchase.bancs.getpolicydetails.data;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CoverDetail{
    public String coverCode;
    public String coverName;
    public String netPremium;
    public String totalPremium;
    public CoverProperty coverProperty;
}
