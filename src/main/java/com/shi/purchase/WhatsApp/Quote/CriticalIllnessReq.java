/**
 * 
 */
package com.shi.purchase.WhatsApp.Quote;

import org.springframework.stereotype.Component;

import lombok.Data;

/**
 * @author suman.raju
 *
 */
@Component
@Data
public class CriticalIllnessReq {
	private String insuranceCover;
	private String adultDOB;
}
