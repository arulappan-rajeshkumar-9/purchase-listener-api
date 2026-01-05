package com.shi.purchase.aws.s3;

import java.nio.file.Paths;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.auth.credentials.WebIdentityTokenFileCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

@Configuration
public class AuthenticateS3 {
	
	private static final Logger logger = LoggerFactory.getLogger(AuthenticateS3.class);
	
	@Value("${aws.access.key.id}")
    private String accessKey;

    @Value("${aws.secret.access.key}")
    private String secretKey;
    
    @Value("${aws.access.posp.key.id}")
    private String pospAccessKey;

    @Value("${aws.secret.posp.access.key}")
    private String pospSecretKey;

    @Value("${aws.s3.region}")
    private String region;
    
    @Value("${starhealth.encryption.awsRoleArn}")
    private String arn;

    @Value("${starhealth.encryption.awsTokenFile}")
    private String webtoken;
    
    @Value("${aws.s3.sessionName}")
    private String sessionName;
    
    @Value("${shi.purchase.env}")
	private String currentEnv;
    
    @Bean
    @Primary
    public S3Client s3Config() {
    	
    	if(StringUtils.isNotBlank(currentEnv) && "DEV".equalsIgnoreCase(currentEnv)) {
    	
	    	logger.info("AuthenticateS3.s3Config(), accessKey,secretKey,region = {},{},{}",accessKey,secretKey,region);
	    	
	    	AwsBasicCredentials awsCredentials = AwsBasicCredentials.create(accessKey, secretKey);
	    	return S3Client.builder()
	    	.region(Region.of(region))
	    	.credentialsProvider(StaticCredentialsProvider.create(awsCredentials))
	    	.build();
    	} else {
    		
    		logger.info("AuthenticateS3.s3Config(), arn,webtoken,region = {},{},{}",arn,webtoken,region);
    		
    		return S3Client.builder()
                    .region(Region.of(region))
                    .credentialsProvider(WebIdentityTokenFileCredentialsProvider.builder()
                            .roleArn(arn)
                            .roleSessionName(sessionName)
                            .webIdentityTokenFile(Paths.get(webtoken))
                            .build())
                    .build();
    	}
    }
    
    @Bean
	public S3Client s3PospConfig() {
    	
    	if(StringUtils.isNotBlank(currentEnv) && "DEV".equalsIgnoreCase(currentEnv)) {
    	
	    	logger.info("AuthenticateS3.s3PospConfig(), accessKey,secretKey,region = {},{},{}",accessKey,secretKey,region);
	    	
	    	AwsBasicCredentials awsCredentials = AwsBasicCredentials.create(pospAccessKey, pospSecretKey);
	    	return S3Client.builder()
	    	.region(Region.of(region))
	    	.credentialsProvider(StaticCredentialsProvider.create(awsCredentials))
	    	.build();
    	} else {
    		
    		logger.info("AuthenticateS3.s3PospConfig(), arn,webtoken,region = {},{},{}",arn,webtoken,region);
    		
    		return S3Client.builder()
                    .region(Region.of(region))
                    .credentialsProvider(WebIdentityTokenFileCredentialsProvider.builder()
                            .roleArn(arn)
                            .roleSessionName(sessionName)
                            .webIdentityTokenFile(Paths.get(webtoken))
                            .build())
                    .build();
    	}
    }

}