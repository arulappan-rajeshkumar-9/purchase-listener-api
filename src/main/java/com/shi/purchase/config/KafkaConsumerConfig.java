package com.shi.purchase.config;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;

@Configuration
public class KafkaConsumerConfig {
	@Value(value = "${spring.kafka.bootstrap-servers}")
	private String bootstrapAddress;

	@Value(value = "${spring.kafka.consumer.group-id}")
	private String groupId;
	
	@Value(value = "${spring.kafka.consumer.properties.max.poll.interval.ms}")
	private String maxPollInterval;
	
	@Value(value = "${spring.kafka.consumer.properties.max.poll.records}")
	private String maxPollRecord;
	
	@Value(value = "${spring.kafka.consumer.properties.session.timeout.ms}")
	private String kafkaSessionTimeout;
	
	@Value(value = "${spring.kafka.consumer.properties.heartbeat.interval.ms}")
	private String kafkaHeartBeatTimeout;

	@Value("${aws.access.key.id}")
	private String accessIamKey;

	@Value("${aws.secret.access.iam.key}")
	private String secretIamKey;

	@Value("${shi.purchase.env}")
	private String currentEnv;



	@Bean
	public ConsumerFactory<String, Object> docConsumerFactory() {

		Map<String, Object> props = new HashMap<>();
		props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapAddress);
		props.put(ConsumerConfig.GROUP_ID_CONFIG, UUID.randomUUID());
		props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
		props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
		props.put(JsonDeserializer.TRUSTED_PACKAGES, "*");
		return new DefaultKafkaConsumerFactory<>(props);
	}

	@Bean
	public ConcurrentKafkaListenerContainerFactory<String, Object> docKafkaListenerContainerFactory() {
		ConcurrentKafkaListenerContainerFactory<String, Object> factory = new ConcurrentKafkaListenerContainerFactory<>();
		factory.setConsumerFactory(docConsumerFactory());
		return factory;
	}

	public ConsumerFactory<String, String> purchaseConsumerFactory() {
		Map<String, Object> props = new HashMap<>();
		props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapAddress);
		props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
		props.put(JsonDeserializer.TRUSTED_PACKAGES, "*");
		props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
		props.put(ConsumerConfig.MAX_POLL_INTERVAL_MS_CONFIG, maxPollInterval);
		props.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, maxPollRecord);
		props.put(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG, kafkaSessionTimeout);
		props.put(ConsumerConfig.HEARTBEAT_INTERVAL_MS_CONFIG, kafkaHeartBeatTimeout);

		return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), new StringDeserializer());
	}

	@Bean
	public ConcurrentKafkaListenerContainerFactory<String, String> purchaseKafkaListenerContainerFactory() {
		ConcurrentKafkaListenerContainerFactory<String, String> factory = new ConcurrentKafkaListenerContainerFactory<>();
		factory.setConsumerFactory(purchaseConsumerFactory());
		factory.setCommonErrorHandler(new GlobalErrorHandler());
		return factory;
	}
}
