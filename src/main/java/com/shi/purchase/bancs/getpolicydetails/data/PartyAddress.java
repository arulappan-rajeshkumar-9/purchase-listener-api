package com.shi.purchase.bancs.getpolicydetails.data; 
import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data; 
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PartyAddress{
    public String addressType;
    public String address1;
    public String address2;
    public String address3;
    public String country;
    public String state;
    public String city;
    public String district;
    public String pincode;
    public String mobileNo;
    public String eMailId;
    public String stateCode;
    public String phoneNo;
    public String fax;
    public String alternateEmailId;
    public ArrayList<AddressProperty> addressProperty;
}
