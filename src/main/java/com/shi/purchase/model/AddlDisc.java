/**
 * 
 */
package com.shi.purchase.model;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import lombok.Data;

/**
 * @author nandhini.karunanithi
 *
 */
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class AddlDisc {
	
	@XmlElement(name="DiscountCode")
	private String discountCode;
	@XmlElement(name="DiscountRate")
	private String discountRate;

	
	

}
