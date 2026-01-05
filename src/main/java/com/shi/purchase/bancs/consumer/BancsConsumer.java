package com.shi.purchase.bancs.consumer;

import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.shi.purchase.bancs.policycreation.GenerateProposalWithIssueQuote;
import com.shi.purchase.bancs.policycreation.GenerateProposalWithPayment;
import com.shi.purchase.bancs.policycreation.GenerateProsal;
import com.shi.purchase.bancs.policycreation.PaymentFirstFlow;
import com.shi.purchase.bancs.policycreation.PolicyIssueQuote;
import com.shi.purchase.bancs.policycreation.ProposalFirstAfterPaymentFlow;

@Component
public class BancsConsumer {

	@Autowired
	GenerateProsal policyCreation;
	@Autowired
	ProposalFirstAfterPaymentFlow proposalfirstFlow;

	@Autowired
	PaymentFirstFlow onlyPaymentFlow;
	@Autowired
	GenerateProposalWithIssueQuote proposalIssquote;
	@Autowired
	PolicyIssueQuote policyIssueQuote;

	@Autowired
	GenerateProposalWithPayment generateProposalWithPayment;
	
	private static final Logger logger = LoggerFactory.getLogger(BancsConsumer.class);

	@KafkaListener(topics = "#{@environment.getProperty('kafka.topic.bancscreateproposal')}", groupId = "#{@environment.getProperty('kafka.bancscreate-proposal-group.id')}", concurrency = "20", containerFactory = "kafkaListenGenerateProposalContainer")
	public void createProposal(String message) {
		logger.info("topic started******");
		logger.info("Topic create prosal createproposal Request--> {}", message);

		try {
			logger.info("Topic create prosal createproposal Request--> {}", message);

			policyCreation.doGenerateProposal(message);

		} catch (Exception e) {
			logger.error("Error in Topic create prosal - > {}", e.getMessage());
			e.printStackTrace();
		}

		logger.info("createproposal Topic create prosal", new Date());
	}

	@KafkaListener(topics = "#{@environment.getProperty('kafka.topic.generateProposalIssueQuote')}", groupId = "#{@environment.getProperty('kafka.createProposal-withIssqueQuoteGroup.id')}", concurrency = "10", containerFactory = "kafkaListenGenerateProposalIssueQuoteContainer")
	public void generateProposalissueQuote(String message) {
		logger.info("paymetwithgenerateProposal topic started******");
		logger.info("paymetwithgenerateProposal topic Request--> {}", message);

		try {
			logger.info("Payment topic paymetwithgenerateProposal Request--> {}", message);

			proposalIssquote.doPolicyCreationWithIssueQuote(message);

		} catch (Exception e) {
			logger.error("paymetwithgenerateProposal topic - > {}", e.getMessage());
			e.printStackTrace();
		}

		logger.info("paymetwithgenerateProposal topic", new Date());
	}

	@KafkaListener(topics = "#{@environment.getProperty('kafka.topic.issueQuote')}", groupId = "#{@environment.getProperty('kafka.bancs-issueQuote-group.id')}", concurrency = "10", containerFactory = "kafkaissueQuoteContainer")
	public void issueQuote(String message) {
		logger.info("policy IssueQuote topic started******");
		logger.info("policyIssueQuote topic Request--> {}", message);

		try {
			logger.info("policyIssueQuote Request--> {}", message);

			policyIssueQuote.doTheIssueQuote(message);

		} catch (Exception e) {
			logger.error("policyIssueQuote {}", e.getMessage());
			e.printStackTrace();
		}

	}

	@KafkaListener(topics = "#{@environment.getProperty('kafka.topic.issuePolicy')}", groupId = "#{@environment.getProperty('kafka.bancs-issuepolicy-group.id')}", concurrency = "10", containerFactory = "kafkaIssuePolicyContainer")
	public void issuePolicy(String message) {
		logger.info("IssuePolicyTopic topic Request--> {}", message);

		try {
			policyIssueQuote.issuePolicy(message);
		} catch (Exception e) {
			logger.error("IssuePolicyTopic  - > {}", e.getMessage());
			e.printStackTrace();
		}

	}

	@KafkaListener(topics = "#{@environment.getProperty('kafka.topic.ProposalFirstFlow')}", groupId = "#{@environment.getProperty('kafka.proposalFirst-Paymet-Flow-Group.id')}", containerFactory = "kafkaListenProposalFirstFlowContainer")
	public void ProposalFirstFlow(String message) {
		logger.info("PROPOSOAL_FIRST_FLOW topic Request--> {}", message);

		try {
			proposalfirstFlow.doProposalFirst(message);
		} catch (Exception e) {
			logger.error("PROPOSOAL_FIRST_FLOW topic - > {}", e.getMessage());
			e.printStackTrace();
		}

	}

	@KafkaListener(topics = "#{@environment.getProperty('kafka.topic.paymentFirstProposal')}", groupId = "#{@environment.getProperty('kafka.Paymet-First-Flow-Group.id')}", containerFactory = "kafkaListenPaymentFirsttFlowContainer")
	public void paymentWithProposal(String message) {
		logger.info("PAYMENT_FIRST topic Request--> {}", message);

		try {
			onlyPaymentFlow.dopaymentFirstFlow(message);
		} catch (Exception e) {
			logger.error("PAYMENT_FIRST topic - > {}", e.getMessage());
			e.printStackTrace();
		}

		logger.info("PAYMENT_FIRST topic", new Date());
	}

	@KafkaListener(topics = "#{@environment.getProperty('kafka.topic.proposalWithPayment')}", groupId = "#{@environment.getProperty('kafka.proposal-With-Payment-Group.id')}", containerFactory = "kafkaListenGenerateProposalWithPaymetContainer")
	public void proposalWithPaymnet(String message) {
		logger.info("PROPOSALWITH_PAYMENT topic Request--> {}", message);
		try {
			generateProposalWithPayment.doProposalWithPayment(message);
		} catch (Exception e) {
			logger.error("PROPOSALWITH_PAYMENT topic - > {}", e.getMessage());
			e.printStackTrace();
		}
		logger.info("PROPOSALWITH_PAYMENT topic", new Date());
	}

}
