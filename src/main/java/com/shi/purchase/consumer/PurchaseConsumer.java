package com.shi.purchase.consumer;

import java.util.Date;

import org.json.JSONException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import com.shi.purchase.bancs.renewaladdon.RenewalAddOnGenerateProposal;
import com.shi.purchase.bancs.service.PurchaseJourneyBancsService;
import com.shi.purchase.controller.AppConstants;
import com.shi.purchase.renewal.service.RenewalService;
import com.shi.purchase.service.PurchaseJourneyService;
import com.shi.purchase.service.WhatsAppService;

@ConfigurationProperties(prefix = "shi.purchase")
@Service
public class PurchaseConsumer {

	private static final Logger logger = LoggerFactory.getLogger(PurchaseConsumer.class);
	@Autowired
	public PurchaseJourneyService purchaseService;
	
	@Autowired
	public PurchaseJourneyBancsService purchaseBancsService;

	@Autowired
	RenewalService renewalSrc;

	@Autowired
	WhatsAppService whatsAppSer;
	
	@Autowired
	public RenewalAddOnGenerateProposal	renewalAddonService;

	@KafkaListener(topics = "#{@environment.getProperty('kafka.topic.payment')}", groupId = "#{@environment.getProperty('kafka.group.id')}", containerFactory = "purchaseKafkaListenerContainerFactory")
	public void consumePayment(@Payload String message) {
		logger.info("Topic Received Payment Request--> {}", message);

		try {
			purchaseService.receivePaymentMessage(message);

		} catch (Exception e) {
			logger.error("Error in Listener consumePayment - > {}", e.getMessage());
			e.printStackTrace();
		}

		logger.info("Payment Kafka Listener Ends {}", new Date());
	}

	@KafkaListener(topics = "#{@environment.getProperty('kafka.topic.proposal')}", groupId = "#{@environment.getProperty('kafka.group.id')}", containerFactory = "purchaseKafkaListenerContainerFactory")
	public void consumeProposal(@Payload String message, @Header(KafkaHeaders.RECEIVED_PARTITION_ID) int partition,
			@Header(KafkaHeaders.OFFSET) int offset) {
		logger.info("Topic Message Received for Proposal Kafka Listener Starts {} with partition {} with offset {}",
				new Date(), partition, offset);
		long startTime = System.currentTimeMillis();
		try {
			purchaseService.receiveProposalMessage(message);
		} catch (JSONException e) {
			logger.error("Error in consumeProposal Listener - >{}", e.getMessage());
			e.printStackTrace();
		}
		long endTime = System.currentTimeMillis();
		float sec = (endTime - startTime) / 1000F;
		logger.info("ProposalTopic Ends in seconds :: {} ", sec);

		logger.info("Proposal Kafka Listener Endssssss {}", new Date());

	}

	@KafkaListener(topics = "#{@environment.getProperty('kafka.topic.policyApprove')}", groupId = "#{@environment.getProperty('kafka.group.id')}", containerFactory = "purchaseKafkaListenerContainerFactory")
	public void consumeApproval(String message) {
		logger.info("Topic Received Approval Message -> {}", message);
		try {

			purchaseService.receiveApprovalMessage(message);
		} catch (NumberFormatException | JSONException e) {
			logger.error("Error in Listener consumeApproval - > {}", e.getMessage());
			e.printStackTrace();
		}

		logger.info("Approval Kafka Listener Ends {}", new Date());
	}

	@KafkaListener(topics = "#{@environment.getProperty('kafka.topic.renewal')}", groupId = "#{@environment.getProperty('kafka.group.id')}", containerFactory = "purchaseKafkaListenerContainerFactory")
	public void renewalPolicy(String message) {
		logger.info("Topic Received Renewal Policy Request--> {}", message);
		try {
			renewalAddonService.doGenerateProposalForRenewalAddOn(message);
		} catch (Exception e) {
			logger.error("Error in Listener renewalPolicy - > {}", e.getMessage());
			e.printStackTrace();
		}

		logger.info(" Renewal Policy Kafka Listener Ends {}", new Date());
	}
	
	@KafkaListener(topics = "#{@environment.getProperty('kafka.topic.paymentBancs')}", groupId = "#{@environment.getProperty('kafka.group.id')}", containerFactory = "purchaseKafkaListenerContainerFactory")
	public void consumePaymentBancs(String message) {
		logger.info("Topic Received Bancs Payment Request--> {}", message);
		try {
			purchaseBancsService.receivePaymentMessage(message);
		} catch (Exception e) {
			logger.error("Error in Listener consumePaymentBancs - > {}", e.getMessage());
			e.printStackTrace();
		}

		logger.info(" Bancs Payment Kafka Listener Ends {}", new Date());
	}

	@DltHandler
	public void listenDLT(String message, @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
			@Header(KafkaHeaders.OFFSET) long offset) {
		String[] msg = message.split(AppConstants.SEGGREGATION_VALUE);
		logger.info(
				"Topic Message Received for Proposal Kafka Listener Starts=> {} Proposal Request Id=> {} :: topic=> {} :: offset {}",
				new Date(), msg[1], topic, offset);

	}

}