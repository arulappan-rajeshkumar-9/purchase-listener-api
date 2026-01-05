package com.shi.purchase.bancs.policyDetails;

import java.util.ArrayList;

import lombok.Data;

@Data
public class MultiSetDetail{
    private String sequenceNo;
    private ArrayList<Property> property;
}
