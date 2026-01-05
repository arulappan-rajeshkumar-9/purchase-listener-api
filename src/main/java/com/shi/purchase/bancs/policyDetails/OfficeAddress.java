package com.shi.purchase.bancs.policyDetails;

import java.util.ArrayList;

import lombok.Data;

@Data
public class OfficeAddress{
    private String addressType;
    private String address1;
    private String address2;
    private String address3;
    private String country;
    private String state;
    private String city;
    private String district;
    private String pincode;
    private String mobileNo;
    private String eMailId;
    private String stdCode;
    private String phoneNo;
    private String fax;
    private String alternateEmailId;
    private ArrayList<AddressProperty> addressProperty;
}
