package com.shi.purchase.bancs.proposalpdfcreation;

public class DeclarationDetails {
	String decval;
	String decans;
	String dectitle;
public String getDectitle() {
	return dectitle;
}
public void setDectitle(String dectitle) {
	this.dectitle = dectitle;
}
public String getDecval() {
	return decval;
}
public void setDecval(String decval) {
	this.decval = decval;
}
public String getDecans() {
	return decans;
}
public void setDecans(String decans) {
	this.decans = decans;
}

public DeclarationDetails(String decval, String decans, String dectitle) {
	super();
	this.decval = decval;
	this.decans = decans;
	this.dectitle = dectitle;
}

}
