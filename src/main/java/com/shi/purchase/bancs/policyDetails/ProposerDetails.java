package com.shi.purchase.bancs.policyDetails;

import java.util.ArrayList;

import lombok.Data;

@Data
public class ProposerDetails{
    private String typeOfParty;
    private String partyCode;
    private String title;
    private String firstName;
    private String middleName;
    private String lastName;
    private String gender;
    private String dateOfBirth;
    private Object occupation;
    private Object businessName;
    private Object registrationNo;
    private Object registrationDate;
    private Object typeOfOrganization;
    private String nationality;
    private String partyStatus;
    private String partyStartDate;
    private Object partyEndDate;
    private String partyLastModificationDate;
    private String parentPartyCode;
    private ArrayList<PartyAddress> partyAddress;
    private ArrayList<PartyRelation> partyRelation;
    private ArrayList<Object> documentDetail;
    private PartyProperty partyProperty;
}
