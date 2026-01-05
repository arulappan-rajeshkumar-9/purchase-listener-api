
package com.shi.purchase.WhatsApp.Model;

import java.util.List;

import lombok.Data;

@Data
public class CreatePartyRequestPayload {

    public String serviceTransactionId;
    public String businessChannel;
    public String userCode;
    public String roleCode;
    public String stakeCode;
    public String typeOfParty;
    public String title;
    public String firstName;
    public String middleName;
    public String lastName;
    public String gender;
    public String dateOfBirth;
    public PartyProperty partyProperty;
    public List<PartyAddress> partyAddress;

}
