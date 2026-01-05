package com.shi.purchase.model.common;

import java.io.Serializable;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class CkycImageDetails  implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	@XmlElement(name="Count")
	private int count;
	@XmlElementWrapper(name="Images")
	@XmlElement(name="Image")
	private List<CkycImages> images;

}
