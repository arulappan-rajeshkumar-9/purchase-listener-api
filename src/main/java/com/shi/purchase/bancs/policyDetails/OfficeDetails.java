package com.shi.purchase.bancs.policyDetails;

import java.util.ArrayList;

import lombok.Data;

@Data
public class OfficeDetails{
    private String officeCode;
    private ArrayList<OfficeAddress> officeAddress;
}
