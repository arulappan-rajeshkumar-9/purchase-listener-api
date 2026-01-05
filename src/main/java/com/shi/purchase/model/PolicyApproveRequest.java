/**
 * 
 */
package com.shi.purchase.model;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlTransient;

import lombok.Data;

/**
 * @author nandhini.karunanithi
 *
 */
@XmlRootElement(name = "PolicyApproveRequest")
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class PolicyApproveRequest {
	
	@XmlTransient
	private String productCode;
	@XmlTransient
	private String productType;
	@XmlTransient
	private String callBackUrl;
	@XmlTransient
	private String quoteId;
	@XmlTransient
	private String leadId;
	@XmlTransient
	private String sourceSystem;
	@XmlTransient
	private String discountRate;
	@XmlTransient
	private String divisionCode;
	private PolicyApprovalETT objPolicyApprovalETT;

	
}
