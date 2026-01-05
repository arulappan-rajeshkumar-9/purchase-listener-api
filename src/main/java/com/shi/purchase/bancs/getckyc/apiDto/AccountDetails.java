package com.shi.purchase.bancs.getckyc.apiDto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AccountDetails {
    public String ckycNumber;
    public String constType;
    public String accountType;
    public String ckycRefId;
}
