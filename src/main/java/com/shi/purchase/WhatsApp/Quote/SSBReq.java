/**
 * 
 */
package com.shi.purchase.WhatsApp.Quote;

import lombok.Data;

/**
 * @author suman.raju
 *
 */
@Data
public class SSBReq {
	private String insuranceCoverTableB;
	private String riskGroup;
	private String monthlyIncome;
	private String tTDCoverYN;
	private String hospitialisationCoverYN;
	private String educationGrantCoverYN;
}
