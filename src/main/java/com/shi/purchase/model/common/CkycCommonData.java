package com.shi.purchase.model.common;

import lombok.Data;
@Data
public class CkycCommonData {
	private String propNumber;
	private String partyId;
	private String ckycId;
	private String appId;
	private String maritalStatus;
	private String residentialStatus;
	private String gender;
	private String dob;
	private CkycInsuredCommonDetails insuredDetails;
	private CkycFatherOrSpouseCommonDetails fatherOrSpouseDetails;
	private CkycAddressCommonDetails permanentAddr;
	private CkycAddressCommonDetails currentAddr;
	private String sameAsPermAddr;
	private CkycImageCommonDetails imageDetails;
	
	

}
