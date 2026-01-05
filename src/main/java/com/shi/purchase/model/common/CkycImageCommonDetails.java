package com.shi.purchase.model.common;

import java.io.Serializable;
import java.util.List;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class CkycImageCommonDetails  implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private int count;
	private List<CkycCommonImages> images;

}
