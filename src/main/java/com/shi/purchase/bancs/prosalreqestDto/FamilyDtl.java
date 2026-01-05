package com.shi.purchase.bancs.prosalreqestDto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FamilyDtl {

    public String ageWhenDied;
    public String ageinYrs;
    public String causeOfDeath;
    public String familyMember;
    public String healthStatus;
}
