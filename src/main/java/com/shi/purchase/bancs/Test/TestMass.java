package com.shi.purchase.bancs.Test;

public class TestMass {
	public static void main(String[] args) {
		String proposalNumbner = "23232323";

		String issueQuoteResponse = "{\r\n" + "    \"serviceTransactionId\": \"b96Q222c\",\r\n"
				+ "    \"businessChannel\": \"D2C\",\r\n" + "    \"userCode\": \"CRM\",\r\n"
				+ "    \"roleCode\": \"UWRITER\",\r\n" + "    \"proposalNumber\": \"" + proposalNumbner + "\"\r\n"
				+ "}";
		System.out.println("data*****" + issueQuoteResponse);
	}
}
