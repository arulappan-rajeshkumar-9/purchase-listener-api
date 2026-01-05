package com.shi.purchase.bancs.apiDto;

import lombok.Data;

@Data
public class PartyAddress {

	public String addressType;
	    public String address1;
	    public String address2;
	    public String address3;
	    public String city;
	    public String district;
	    public String pincode;
	    public String mobileNo;
	    public String eMailId;
	    public String geteMailId() {
			return eMailId;
		}
		public void seteMailId(String eMailId) {
			this.eMailId = eMailId;
		}
		public String operationCode;
	    public String locationId;
}
