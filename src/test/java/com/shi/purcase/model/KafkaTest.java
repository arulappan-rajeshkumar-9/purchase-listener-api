package com.shi.purcase.model;

import java.util.HashMap;
import java.util.Map;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.Test;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.utils.KafkaTestUtils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.consumer.PurchaseConsumer;

import junit.framework.Assert;


//@EmbeddedKafka
//@SpringBootTest(properties = "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}")
//@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class KafkaTest {
	/*private BlockingQueue<ConsumerRecord<String, String>> records;

    private KafkaMessageListenerContainer<String, String> container;

    @Autowired
    private EmbeddedKafkaBroker embeddedKafkaBroker;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeAll
    void setUp() {
        DefaultKafkaConsumerFactory<String, String> consumerFactory = new DefaultKafkaConsumerFactory<>(getConsumerProperties());
        ContainerProperties containerProperties = new ContainerProperties("proposal");
        container = new KafkaMessageListenerContainer<>(consumerFactory, containerProperties);
        records = new LinkedBlockingQueue<>();
        container.setupMessageListener((MessageListener<String, String>) records::add);
        container.start();
        ContainerTestUtils.waitForAssignment(container, embeddedKafkaBroker.getPartitionsPerTopic());
    }

    private Map<String, Object> getConsumerProperties() {
    	Map<String, Object> hm = new HashMap<String, Object>();
    	
        hm.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, embeddedKafkaBroker.getBrokersAsString());
        hm.put(ConsumerConfig.GROUP_ID_CONFIG, "consumer");
        hm.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "true");
        hm.put(ConsumerConfig.AUTO_COMMIT_INTERVAL_MS_CONFIG, "10");
        hm.put(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG, "60000");
        hm.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        hm.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        hm.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        return hm;
    }

    @AfterAll
    void tearDown() {
        container.stop();
    }*/
	
	private final String TOPIC_NAME = "com.madadipouya.kafka.user";

    private Producer<String, String> producer;

    @Autowired
    private EmbeddedKafkaBroker embeddedKafkaBroker;

    @Autowired
    private ObjectMapper objectMapper;

    @SpyBean
    private PurchaseConsumer userKafkaConsumer;


    @Captor
    ArgumentCaptor<String> topicArgumentCaptor;

    @Captor
    ArgumentCaptor<Integer> partitionArgumentCaptor;

    @Captor
    ArgumentCaptor<Long> offsetArgumentCaptor;

    @BeforeAll
    void setUp() {
    	System.out.println("b4");
        Map<String, Object> configs = new HashMap<>(KafkaTestUtils.producerProps(embeddedKafkaBroker));
        producer = new DefaultKafkaProducerFactory<>(configs, new StringSerializer(), new StringSerializer()).createProducer();
    }
    
    @Test
    public void verifyPublish() {
    	System.out.println("Test");
    	ProducerRecord<String, String> rec = new ProducerRecord<String, String>("proposal", "Test");
    	producer.send(rec);
    	Assert.assertTrue(true);
    }
    @AfterAll
    void shutdown() {
        producer.close();
    }
    
    private Map<String, Object> getConsumerProperties() {
    	Map<String, Object> hm = new HashMap<String, Object>();
    	
        hm.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, embeddedKafkaBroker.getBrokersAsString());
        hm.put(ConsumerConfig.GROUP_ID_CONFIG, "consumer");
        hm.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, "true");
        hm.put(ConsumerConfig.AUTO_COMMIT_INTERVAL_MS_CONFIG, "10");
        hm.put(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG, "60000");
        hm.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        hm.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        hm.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        return hm;
    }
}
