package com.shi.purchase.model.common;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(name="CaptureCkycDetails")
@Data
public class CkycDetails {

	public CkycData requestData;
	
	

}
