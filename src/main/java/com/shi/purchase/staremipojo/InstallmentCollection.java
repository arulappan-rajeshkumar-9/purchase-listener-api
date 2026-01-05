package com.shi.purchase.staremipojo;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

import lombok.Data;

@XmlRootElement(name  = "InstallmentCollection")
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class InstallmentCollection {

	public InstallmentCollectionDetails oInstallmentColnRequest;
	@XmlTransient
	public String productCode;
	@XmlTransient
	public String mobileNo;
	@XmlTransient
	public String mailId;
	@XmlTransient
	public String orderId;

}
