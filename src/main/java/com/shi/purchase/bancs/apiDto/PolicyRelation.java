package com.shi.purchase.bancs.apiDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PolicyRelation {

    public String operationCode;
    public String stakeCode;
    public String partyCode;
    public String partyShare;
}
