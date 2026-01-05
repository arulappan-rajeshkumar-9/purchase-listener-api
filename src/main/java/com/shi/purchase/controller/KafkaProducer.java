package com.shi.purchase.controller;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaProducerException;
import org.springframework.kafka.core.KafkaSendCallback;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.util.concurrent.ListenableFuture;

import com.shi.purchase.model.entity.DocumentHistory;

@Service
public class KafkaProducer {

	private static final Logger logger = LoggerFactory.getLogger(KafkaProducer.class);
	private static final String STATUS = "AsynchronousProducer call completed";
	private static final String MSG_DELIVERED = "Your message was delivered with following offset";
	@Autowired
	private KafkaTemplate<String, String> kafkaTemplate;

	@Autowired
	private KafkaTemplate<String, Object> docKafkaTemplate;
	
	@Value("${kafka.topic.policyApprove}")
	private String APPROVE_TOPIC_NAME;
	
	@Value("${kafka.topic.policyApproveVendor}")
	private String VENDOR_APPROVE_TOPIC_NAME;

	@Value("${kafka.topic.proposal}")
	private String PROPOSAL_TOPIC_NAME;

	@Value("${kafka.topic.payment}")
	private String PAYMENT_TOPIC_NAME;

	@Value("${kafka.topic.test-purchase}")
	private String TEST_TOPIC_NAME;

	@Value("${kafka.topic.paymentBancs}")
	private String PAYMENT_BANCS_TOPIC_NAME;

	@Value("${kafka.topic.renewal}")
	private String RENEWAL_TOPIC_NAME;

	@Value("${kafka.topic.bancscreateproposal}")
	private String POLICY_TOPIC_CREATE_PROPSOAL;

	@Value("${kafka.topic.generateProposalIssueQuote}")
	private String POLICY_TOPIC_CREATE_PROPSOAL_WITH_ISSQUE_QUOTE;

	@Value("${kafka.topic.ProposalFirstFlow}")
	private String PROPOSOAL_FIRST_FLOW;

	@Value("${kafka.topic.paymentFirstProposal}")
	private String PAYMENT_FIRST;
	
	@Value("${kafka.topic.uploadDoc}")
	private String DOCUMENT_TOPIC_NAME;
	
	@Value("${kafka.topic.whatsApp}")
	private String WHATS_APP_SHARE;

	@Value("${kafka.topic.issueQuote}")
	private String IssueQuoteTopic;

	@Value("${kafka.topic.issuePolicy}")
	private String IssuePolicyTopic;
	
	public Set<String> sendTest(String message) throws InterruptedException {
		logger.info("Posting Test Message to Queue--> {}", new Date());
		logger.info("Message sent -> {}", message);
		ProducerRecord<String, String> producerRecord = new ProducerRecord<>(TEST_TOPIC_NAME, message);

		final Set<String> testValues = new HashSet<>(1);

		ListenableFuture<SendResult<String, String>> future = kafkaTemplate.send(producerRecord);
		TimeUnit.SECONDS.sleep(1);
		logger.info(STATUS);
		future.addCallback(new KafkaSendCallback<String, String>() {

			@Override
			public void onFailure(KafkaProducerException ex) {
				logger.warn("Message could not be delivered. {}", ex.getMessage());
				testValues.add(ex.getMessage());

			}

			@Override
			public void onSuccess(SendResult<String, String> result) {
				logger.info("Your message was delivered with following offset: {}",
						result.getRecordMetadata().offset());
				testValues.add("Details Received Successfully");
				logger.info("Queue Response- >{}", testValues);

			}

		});
		logger.info("Ends Posting to Queue-- >{}", new Date());
		return testValues;
	}

	public Set<String> sendMessage(String message) {
		logger.info("Posting to Approval Queue ->{}", new Date());
		logger.info("Approval Message sent ->{}", message);

		ProducerRecord<String, String> approveRecord = new ProducerRecord<>(APPROVE_TOPIC_NAME, message);
		final Set<String> approveValues = new HashSet<>(1);
		ListenableFuture<SendResult<String, String>> future = kafkaTemplate.send(approveRecord);

		logger.info(STATUS);
		future.addCallback(new KafkaSendCallback<String, String>() {

			@Override
			public void onFailure(KafkaProducerException ex) {
				logger.warn("Approval Message could not be delivered.{} ", ex.getMessage());
				approveValues.add(ex.getMessage());

			}

			@Override
			public void onSuccess(SendResult<String, String> result) {
				logger.info(MSG_DELIVERED + "{}", result.getRecordMetadata().offset());
				approveValues.add("Approved Data Received Successfully");
				logger.info("Approve Queue Response - >{}", approveValues);

			}

		});
		logger.info("Ends Posting to Queue-->{}", new Date());
		return approveValues;
	}

	public Set<String> sendVendorMessage(String message) {
		logger.info("Posting to Vendor Approval Queue ->{}", new Date());
		logger.info("Vendor Approval Message sent ->{}", message);

		ProducerRecord<String, String> approveRecord = new ProducerRecord<>(VENDOR_APPROVE_TOPIC_NAME,
				message);
		final Set<String> approveValues = new HashSet<>(1);
		ListenableFuture<SendResult<String, String>> future = kafkaTemplate.send(approveRecord);

		logger.info(STATUS);
		future.addCallback(new KafkaSendCallback<String, String>() {

			@Override
			public void onFailure(KafkaProducerException ex) {
				logger.warn("Vendor Approval Message could not be delivered.{} ", ex.getMessage());
				approveValues.add(ex.getMessage());

			}

			@Override
			public void onSuccess(SendResult<String, String> result) {
				logger.info(MSG_DELIVERED + "{}", result.getRecordMetadata().offset());
				approveValues.add("Vendor Approved Data Received Successfully");
				logger.info("Vendor Approve Queue Response - >{}", approveValues);

			}

		});

		logger.info("Ends Posting to Vendor Queue-->{}", new Date());
		return approveValues;
	}

	public Set<String> sendProposalMessage(String message) throws InterruptedException {
		logger.info("Posting to Proposal Queue--> {}", new Date());
		logger.info("Proposal Message sent -> {}", message);
		ProducerRecord<String, String> producerRecord = new ProducerRecord<>(PROPOSAL_TOPIC_NAME, message);

		final Set<String> values = new HashSet<>(1);

		ListenableFuture<SendResult<String, String>> future = kafkaTemplate.send(producerRecord);
		TimeUnit.SECONDS.sleep(1);

		logger.info(STATUS);
		future.addCallback(new KafkaSendCallback<String, String>() {

			@Override
			public void onFailure(KafkaProducerException ex) {
				logger.warn("Message could not be delivered. {}", ex.getMessage());
				values.add(ex.getMessage());

			}

			@Override
			public void onSuccess(SendResult<String, String> result) {
				logger.info(MSG_DELIVERED + "{}", result.getRecordMetadata().offset());
				values.add("Proposal Received Successfully");
				logger.info("Proposal Queue Response -> {}", values);

			}

		});
		logger.info("Ends Posting to Queue--> {}", new Date());

		return values;
	}

	public Set<String> sendPayment(String message) throws InterruptedException {
		logger.info("Posting to Queue--> {}", new Date());
		logger.info("Message sent -> {}", message);
		ProducerRecord<String, String> producerRecord = new ProducerRecord<>(PAYMENT_TOPIC_NAME, message);

		final Set<String> paymentValues = new HashSet<>(1);

		ListenableFuture<SendResult<String, String>> future = kafkaTemplate.send(producerRecord);
		TimeUnit.SECONDS.sleep(1);
		logger.info(STATUS);
		future.addCallback(new KafkaSendCallback<String, String>() {

			@Override
			public void onFailure(KafkaProducerException ex) {
				logger.warn("Message could not be delivered. {}", ex.getMessage());
				paymentValues.add(ex.getMessage());

			}

			@Override
			public void onSuccess(SendResult<String, String> result) {
				logger.info("Your message was delivered with following offset: {}",
						result.getRecordMetadata().offset());
				paymentValues.add("Payment Details Received Successfully");
				logger.info("Payment Queue Response- >{}", paymentValues);

			}

		});
		logger.info("Ends Posting to Queue-- >{}", new Date());
		return paymentValues;
	}

	public Set<String> sendDoc(DocumentHistory docHist) throws InterruptedException {
		logger.info("Message sent -> {}", docHist);
		logger.info("Posting to Queue---> {}", new Date());
		ProducerRecord<String, Object> producerRecord = new ProducerRecord<>(DOCUMENT_TOPIC_NAME, docHist);

		final Set<String> docValues = new HashSet<>(1);
		ListenableFuture<SendResult<String, Object>> future = docKafkaTemplate.send(producerRecord);
		TimeUnit.SECONDS.sleep(1);
		logger.info(STATUS);
		future.addCallback(new KafkaSendCallback<String, Object>() {

			@Override
			public void onFailure(KafkaProducerException ex) {
				logger.warn("Message could not be delivered.{} ", ex.getMessage());
				docValues.add(ex.getMessage());

			}

			@Override
			public void onSuccess(SendResult<String, Object> result) {
				logger.info("Your message was delivered with following offset: {}",
						result.getRecordMetadata().offset());
				docValues.add("Document Details Received Successfully");
				logger.info("Document Queue Response  {}", docValues);

			}

		});
		logger.info("Ends Posting to Queue  {}", new Date());

		return docValues;
	}

	public Set<String> sendWhatsApp(String message) {
		logger.info("Posting to whatsApp Queue ->{}", new Date());
		logger.info("whatsApp Message sent ->{}", message);

		ProducerRecord<String, String> whatsAppRecord = new ProducerRecord<>(WHATS_APP_SHARE, message);
		final Set<String> whatsAppValues = new HashSet<>(1);
		ListenableFuture<SendResult<String, String>> future = kafkaTemplate.send(whatsAppRecord);

		logger.info(STATUS);
		future.addCallback(new KafkaSendCallback<String, String>() {

			@Override
			public void onFailure(KafkaProducerException ex) {
				logger.warn("whatsApp Message could not be delivered.{} ", ex.getMessage());
				whatsAppValues.add(ex.getMessage());
			}

			@Override
			public void onSuccess(SendResult<String, String> result) {
				logger.info(MSG_DELIVERED + "{}", result.getRecordMetadata().offset());
				whatsAppValues.add("whatsApp Data Received Successfully");
				logger.info("whatsApp Queue Response - >{}", whatsAppValues);
			}
		});
		logger.info("Ends Posting to whatsApp Queue-->{}", new Date());
		return whatsAppValues;
	}

	public Set<String> getPolicy(String message) throws InterruptedException {
		logger.info("Posting Issue Policy Message to Queue--> {}", new Date());
		logger.info("Issue Policy Data Message sent -> {}", message);
		ProducerRecord<String, String> producerRecord = new ProducerRecord<>(POLICY_TOPIC_CREATE_PROPSOAL,
				message);

		final Set<String> testValues = new HashSet<>(1);

		ListenableFuture<SendResult<String, String>> future = kafkaTemplate.send(producerRecord);
		TimeUnit.SECONDS.sleep(1);
		logger.info(STATUS);
		future.addCallback(new KafkaSendCallback<String, String>() {

			@Override
			public void onFailure(KafkaProducerException ex) {
				logger.warn("Issue Policy Message could not be delivered. {}", ex.getMessage());
				testValues.add(ex.getMessage());

			}

			@Override
			public void onSuccess(SendResult<String, String> result) {
				logger.info(MSG_DELIVERED + "{}", result.getRecordMetadata().offset());
				testValues.add("Issue Policy Data Received Successfully");
				logger.info("Issue Policy Queue Response- >{}", testValues);

			}

		});
		logger.info("Ends Posting to Queue-- >{}", new Date());
		return testValues;
	}

	public Set<String> doTheissueQuote(String message) throws InterruptedException {
		logger.info("Posting Issue Policy Message to Queue--> {}", new Date());
		logger.info("Issue Policy Data Message sent -> {}", message);
		ProducerRecord<String, String> producerRecord = new ProducerRecord<>(IssueQuoteTopic, message);

		final Set<String> testValues = new HashSet<>(1);

		ListenableFuture<SendResult<String, String>> future = kafkaTemplate.send(producerRecord);
		TimeUnit.SECONDS.sleep(1);
		logger.info(STATUS);
		future.addCallback(new KafkaSendCallback<String, String>() {

			@Override
			public void onFailure(KafkaProducerException ex) {
				logger.warn("Issue Policy Message could not be delivered. {}", ex.getMessage());
				testValues.add(ex.getMessage());

			}

			@Override
			public void onSuccess(SendResult<String, String> result) {
				logger.info(MSG_DELIVERED + "{}", result.getRecordMetadata().offset());
				testValues.add("Issue Policy Data Received Successfully");
				logger.info("Issue Policy Queue Response- >{}", testValues);

			}

		});
		logger.info("Ends Posting to Queue-- >{}", new Date());
		return testValues;
	}

	public Set<String> doPolicyIssue(String message) throws InterruptedException {
		logger.info("Posting Issue Policy Message to doPolicyIssue -->{} Queue--> {}", new Date());
		logger.info("doPolicyIssue -->{}", message);
		ProducerRecord<String, String> producerRecord = new ProducerRecord<>(IssuePolicyTopic, message);

		final Set<String> testValues = new HashSet<>(1);

		ListenableFuture<SendResult<String, String>> future = kafkaTemplate.send(producerRecord);
		TimeUnit.SECONDS.sleep(1);
		logger.info(STATUS);
		future.addCallback(new KafkaSendCallback<String, String>() {

			@Override
			public void onFailure(KafkaProducerException ex) {
				logger.warn("Issue Policy Message could not be delivered. {}", ex.getMessage());
				testValues.add(ex.getMessage());

			}

			@Override
			public void onSuccess(SendResult<String, String> result) {
				logger.info(MSG_DELIVERED + "{}", result.getRecordMetadata().offset());
				testValues.add("Issue Policy Data Received Successfully");
				logger.info("Issue Policy Queue Response- >{}", testValues);

			}

		});
		logger.info("Ends Posting to Queue-- >{}", new Date());
		return testValues;
	}

}