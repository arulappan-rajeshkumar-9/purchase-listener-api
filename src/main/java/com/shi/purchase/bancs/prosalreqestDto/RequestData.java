package com.shi.purchase.bancs.prosalreqestDto;

import lombok.Data;

@Data
public class RequestData {

	 //  public String amlDetails;
	 public AmlDetails amlDetails;
	    public String appId;
	    public String ckycId;
	   // public String currentAddr;
	    public String dob;
	   // public String fatherOrSpouseDetails;
	    public String gender;
	    public InsuredDetails insuredDetails;
	    //public String imageDetails;
	    public ImageDetails imageDetails;
	 //   public String insuredDetails;
	    public String maritalStatus;
	  // apublic String motherDetails;
	    public String partyId;
	 //   public String permanentAddr;
	    public String propNumber;
	    public String residentialStatus;
	    public String sameAsPermAddr;
	    public MotherDetails motherDetails;
	    public PermanentAddr permanentAddr;
	    public CurrentAddr currentAddr;
	    public FatherOrSpouseDetails fatherOrSpouseDetails;
	
}
