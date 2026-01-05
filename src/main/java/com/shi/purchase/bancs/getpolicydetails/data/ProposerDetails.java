package com.shi.purchase.bancs.getpolicydetails.data; 
import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data; 
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProposerDetails{
    public String typeOfParty;
    public String partyCode;
    public String title;
    public String firstName;
    public Object middleName;
    public Object lastName;
    public String gender;
    public String dateOfBirth;
    public String occupation;
    public Object businessName;
    public Object registrationNo;
    public Object registrationDate;
    public Object typeOfOrganization;
    public String nationality;
    public String partyStatus;
    public String partyStartDate;
    public Object partyEndDate;
    public String partyLastModificationDate;
    public Object parentPartyCode;
    public ArrayList<PartyAddress> partyAddress;
    public ArrayList<PartyRelation> partyRelation;
    public ArrayList<Object> documentDetail;
    public PartyProperty partyProperty;
}
