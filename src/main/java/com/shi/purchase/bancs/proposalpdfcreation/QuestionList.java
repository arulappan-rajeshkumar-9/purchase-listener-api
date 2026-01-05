package com.shi.purchase.bancs.proposalpdfcreation;

import java.util.ArrayList;
import java.util.List;

public class QuestionList {

	public static List<DeclarationDetails> getQuestion() {

		List<DeclarationDetails> QuestionList = new ArrayList<>();
		// medicalDecalartions
		String question1 = "Have you or any member of your family proposed to be insured, suffered or are suffering from any\r\n"
				+ "disease/ailment/adverse medical condition of any kind especially Heart/Stroke/Cancer/Renal disorder/Alzheimer's\r\n"
				+ "disease/Parkinsons's disease\r\n";

			

		QuestionList.add(new DeclarationDetails(question1,"No","Medical Declaration:"));

		String question2 = "I / We confirm that the product?s suitability has been explained to the proposer. The information furnished in the\r\n"
				+ "proposal is true to the best of my knowledge and recommend acceptance of the proposal. (Please Enclose\r\n"
				+ "Insurance Agent?s Confidential Report, If Any)\r\n";
				
				
		QuestionList.add(new DeclarationDetails(question2,"YES","Agent Declaration:"));

		String question3 = "I hereby declare, on behalf of all persons proposed to be insured, that the above statements, answers and/or\r\n"
				+ "particulars given by me are true and complete in all respects to the best of my knowledge and that I am authorised\r\n"
				+ "to propose on behalf of these persons. I understand that the information provided by me will form the basis of the\r\n"
				+ "insurance policy, is subject to the Board approved underwriting policy of the insurance company and that the policy\r\n"
				+ "will come into force only after full payment of the premium chargeable. I understand that acceptance of the proposal\r\n"
				+ "is subject to evaluation of the proposal by Company's medical team I further declare that I will notify in writing any\r\n"
				+ "change occurring in the occupation or general health of the person proposed for insurance after the proposal has\r\n"
				+ "been submitted but before communication of the risk acceptance by the company. I declare that I consent to the\r\n"
				+ "company seeking medical information from any doctor or hospital who/which at any time has attended on the person\r\n"
				+ "to be insured or from any past or present employer concerning anything which affects the physical or mental health\r\n"
				+ "of the person to be insured and seeking information from any insurer to whom an application for insurance on the\r\n"
				+ "person to be insured has been made for the purpose of underwriting the proposal and/or claim settlement. I\r\n"
				+ "authorize the company to share information pertaining to my proposal including the medical records of the person to\r\n"
				+ "be insured for the sole purpose of underwriting the proposal and/or claims settlement and with any Governmental\r\n"
				+ "and/or Regulatory authority. I confirm that the payment is made through my card / bank account. I also confirm that\r\n"
				+ "the source of funds for premium paid under this policy is legal. I hereby confirm that the features of the product have\r\n"
				+ "been understood by me. I hereby authorize Star Health and Allied Insurance Company to contact me. It will override\r\n"
				+ "my registry on the NCPR";
		QuestionList.add(new DeclarationDetails( question3,"","Declaration:"));
		String question4 = "Section 41 of the Insurance Act 1938: No person shall allow or offer to allow either directly or indirectly as an\r\n"
				+ "inducement to any person to take out or renew or continue an insurance in respect of any kind of risk relation to\r\n"
				+ "lives or property in India, any rebate of the whole or part of the commission payable or any rebate of the premium\r\n"
				+ "shown on the policy, nor shall any person taking out or renewing or continuing a policy accept any rebate, except\r\n"
				+ "such rebate as may be allowed in accordance with the published prospectuses or tables of the insurer.\r\n"
				+ "Any person making default in complying with the provision of this section shall be liable for a penalty which may\r\n"
				+ "extend to ten lakh rupees.\r\n\n"
				+ "Please note that the Payment to be made only from Proposer?s Card / Bank Account.\r\n\n"
				+ "I also confirm that the source of funds for premium paid under this policy is legal.\n";
		QuestionList.add(new DeclarationDetails(question4,"","Prohibition of rebates:"));
		
		String question5 = "Please note that the policy document for this product will be delivered over email. If you require a physical copy of\r\n"
				+ "the policy document, kindly contact our customer care or consult your advisor. Join us in our efforts to promote a\r\n"
				+ "more sustainable, eco-friendly, and cleaner environment.\r\n\n"
				+ "Authenticated through OTP at 04-01-2024 11:33:48";
		QuestionList.add(new DeclarationDetails(question5,"","Go Green Initiative:"));
		

		return QuestionList;

	}

}
