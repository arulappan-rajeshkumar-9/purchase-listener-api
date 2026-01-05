package com.shi.purchase.bancs.getpolicydetails.data; 
import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data; 
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MultiSetDetail{
    public String sequenceNo;
    public ArrayList<Property> property;
}
