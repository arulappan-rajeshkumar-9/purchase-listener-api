package com.shi.purchase.renewal.pojo;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import lombok.Data;

@XmlRootElement(name = "GetFullPolicyDetails")
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class GetPolicyDetails {
	@XmlElement(name = "PolicyNo")
	public String policyNo;

}
