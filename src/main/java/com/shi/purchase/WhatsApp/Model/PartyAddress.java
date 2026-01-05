
package com.shi.purchase.WhatsApp.Model;

import lombok.Data;

@Data
public class PartyAddress {

    public String operationCode;
    public String addressType;
    public String address1;
    public String address2;
    public String address3;
    public String country;
    public String state;
    public String city;
    public String district;
    public String locationId;
    public String pincode;
    public String mobileNo;
    public String eMailId;
	public String geteMailId() {
		return eMailId;
	}
	public void seteMailId(String eMailId) {
		this.eMailId = eMailId;
	}
    
    

}
