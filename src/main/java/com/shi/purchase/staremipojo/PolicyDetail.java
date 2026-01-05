package com.shi.purchase.staremipojo;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import lombok.Data;

@XmlRootElement(name = "GetFullPolicyDetails")
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class PolicyDetail {
	@XmlElement(name = "PolicyNo")
	public String policyNo;

}
