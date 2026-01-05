package com.shi.purchase.bancs.getpolicydetails.data;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GetPolicyResponse{
    public int errorCode;
    public String errorDescription;
    public PolicyDetails policyDetails;
}
