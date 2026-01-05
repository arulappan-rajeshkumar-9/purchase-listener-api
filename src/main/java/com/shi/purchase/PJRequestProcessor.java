package com.shi.purchase;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.web.client.RestTemplate;

import com.starhealth.encryption.config.EncryptionProperties;

@SpringBootApplication
@ComponentScan(basePackages = {"com.shi.purchase", "com.starhealth.encryption"})
@EnableConfigurationProperties(EncryptionProperties.class)
public class PJRequestProcessor {
	@Value("${aws.access.key.id}")
	private String accessKey;

	@Value("${aws.secret.access.key}")
	private String secretKey;

	@Value("${aws.access.iam.key.id}")
	private String accessIamKey;

	@Value("${aws.secret.access.iam.key}")
	private String secretIamKey;

	public static void main(String[] args) {
		SpringApplication.run(PJRequestProcessor.class, args);
	}

	@PostConstruct
	public void setSystemProperty() {
		System.setProperty("aws.accessKeyId", accessIamKey);
		System.setProperty("aws.secretKey", secretIamKey);

	}

	@Bean
	public RestTemplate getRestTemplate() {
		return new RestTemplate();
	}

}
