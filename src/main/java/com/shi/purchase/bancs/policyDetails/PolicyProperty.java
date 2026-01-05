package com.shi.purchase.bancs.policyDetails;

import java.util.ArrayList;

import lombok.Data;

@Data
public class PolicyProperty{
    private ArrayList<SimpleProperty> simpleProperty;
    private ArrayList<MultiSetProperty> multiSetProperty;
}
