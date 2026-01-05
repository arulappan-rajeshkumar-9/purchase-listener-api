/*
 * package com.shi.purchase.bancs.consumerconfig;
 * 
 * import java.util.HashMap; import java.util.Map;
 * 
 * import org.apache.kafka.clients.CommonClientConfigs; import
 * org.apache.kafka.clients.consumer.ConsumerConfig; import
 * org.apache.kafka.common.config.SaslConfigs; import
 * org.apache.kafka.common.serialization.StringDeserializer; import
 * org.springframework.beans.factory.annotation.Value; import
 * org.springframework.context.annotation.Bean; import
 * org.springframework.context.annotation.Configuration; import
 * org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
 * import org.springframework.kafka.core.ConsumerFactory; import
 * org.springframework.kafka.core.DefaultKafkaConsumerFactory; import
 * org.springframework.kafka.support.serializer.JsonDeserializer;
 * 
 * @Configuration public class KafakaRetryConfig {
 * 
 * @Value(value = "${spring.kafka.bootstrap-servers}") private String
 * bootstrapAddress;
 * 
 * @Value("${aws.access.key.id}") private String accessIamKey;
 * 
 * @Value("${aws.secret.access.iam.key}") private String secretIamKey;
 * 
 * @Value("${shi.purchase.env}") private String currentEnv;
 * 
 * @Bean public ConsumerFactory<String, String> consumerFactory4() { Map<String,
 * Object> props = new HashMap<>();
 * props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapAddress);
 * props.put(ConsumerConfig.GROUP_ID_CONFIG, "retry-group");
 * props.put(JsonDeserializer.TRUSTED_PACKAGES, "*");
 * props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest"); if
 * (currentEnv.equalsIgnoreCase("prd")) { props.put(SaslConfigs.SASL_MECHANISM,
 * "AWS_MSK_IAM"); props.put(SaslConfigs.SASL_CLIENT_CALLBACK_HANDLER_CLASS,
 * "software.amazon.msk.auth.iam.IAMClientCallbackHandler");
 * props.put(SaslConfigs.SASL_JAAS_CONFIG,
 * "software.amazon.msk.auth.iam.IAMLoginModule required username='" +
 * accessIamKey + "' password='" + secretIamKey + "';");
 * props.put(CommonClientConfigs.SECURITY_PROTOCOL_CONFIG, "SASL_SSL"); } return
 * new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), new
 * StringDeserializer()); }
 * 
 * @Bean public ConcurrentKafkaListenerContainerFactory<String, String>
 * kafkaListenSkipPaymentContainer() {
 * ConcurrentKafkaListenerContainerFactory<String, String> factory = new
 * ConcurrentKafkaListenerContainerFactory<>();
 * factory.setConsumerFactory(consumerFactory4()); factory.setConcurrency(10);
 * return factory; }
 * 
 * 
 * }
 */