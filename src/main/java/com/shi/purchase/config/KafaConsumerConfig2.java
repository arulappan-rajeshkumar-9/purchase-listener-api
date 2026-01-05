/*
 * package com.shi.purchase.config;
 * 
 * import java.util.HashMap; import java.util.Map;
 * 
 * import org.apache.kafka.clients.consumer.ConsumerConfig; import
 * org.apache.kafka.common.serialization.StringDeserializer; import
 * org.springframework.beans.factory.annotation.Value; import
 * org.springframework.context.annotation.Bean; import
 * org.springframework.context.annotation.Configuration; import
 * org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
 * import org.springframework.kafka.core.ConsumerFactory; import
 * org.springframework.kafka.core.DefaultKafkaConsumerFactory;
 * 
 * @Configuration public class KafaConsumerConfig2 {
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
 * @Bean public ConsumerFactory<String, String> consumerFactory1() { Map<String,
 * Object> configProps = new HashMap<>();
 * configProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
 * configProps.put(ConsumerConfig.GROUP_ID_CONFIG, "createPolicy");
 * configProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
 * StringDeserializer.class);
 * configProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
 * StringDeserializer.class); return new
 * DefaultKafkaConsumerFactory<>(configProps); }
 * 
 * @Bean public ConcurrentKafkaListenerContainerFactory<String, String>
 * kafkaListenerContainerFactory1() {
 * ConcurrentKafkaListenerContainerFactory<String, String> factory = new
 * ConcurrentKafkaListenerContainerFactory<>();
 * factory.setConsumerFactory(consumerFactory1()); factory.setConcurrency(1);
 * return factory; } }
 */