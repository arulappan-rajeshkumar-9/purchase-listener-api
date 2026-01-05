package com.shi.purchase.bancs.getpolicydetails.data;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PolicyRelation{
    public String stakeCode;
    public String partyCode;
    public String partyName;
    public String partySharePercentage;
}
