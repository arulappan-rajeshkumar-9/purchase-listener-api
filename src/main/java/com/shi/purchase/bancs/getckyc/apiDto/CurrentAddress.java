package com.shi.purchase.bancs.getckyc.apiDto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CurrentAddress {
    public String line1;
    public String line2;
    public String line3;
    public String vtc;
    public String district;
    public String state;
    public String country;
    public String pin;
    public String poa;
}
