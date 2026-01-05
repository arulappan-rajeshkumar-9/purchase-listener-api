package com.shi.purchase.bancs.getpolicydetails.data; 
import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data; 
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OfficeDetails{
    public String officeCode;
    public ArrayList<OfficeAddress> officeAddress;
}
