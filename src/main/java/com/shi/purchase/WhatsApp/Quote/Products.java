
package com.shi.purchase.WhatsApp.Quote;

import java.util.List;

import lombok.Data;

/**
 * @author suman.raju
 *
 */
@Data
public class Products {
	
	private String sequence;
	private Product product;
	private List<Quotes> quotes;
	private List<String> message;
}
