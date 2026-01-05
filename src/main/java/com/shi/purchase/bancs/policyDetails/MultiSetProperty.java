package com.shi.purchase.bancs.policyDetails;

import java.util.ArrayList;

import lombok.Data;

@Data
public class MultiSetProperty{
    private String multiSetName;
    private ArrayList<MultiSetDetail> multiSetDetail;
}
