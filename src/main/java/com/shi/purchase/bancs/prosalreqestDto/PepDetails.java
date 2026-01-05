package com.shi.purchase.bancs.prosalreqestDto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PepDetails {

    public String pep;
    public String pepRemarks;
    @JsonProperty("PEPName") 
    public String pEPName;
    @JsonProperty("PEPRel") 
    public String pEPRel;
}
