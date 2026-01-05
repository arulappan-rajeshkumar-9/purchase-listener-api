package com.shi.purchase.model.common;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class CkycImages {
	
	@XmlElement(name="DocCode")
	private String docCode;
	@XmlElement(name="DocId")
	private String docId;

}
