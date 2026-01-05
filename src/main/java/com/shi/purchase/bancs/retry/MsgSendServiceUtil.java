package com.shi.purchase.bancs.retry;

import java.net.URL;
import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.shi.purchase.aws.s3.AuthenticateS3;
import com.shi.purchase.bancs.proposalpdfcreation.ProposalPDFForm;

import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

@Service
@Slf4j
@Component
public class MsgSendServiceUtil {
	
	private static final Logger logger = LoggerFactory.getLogger(ProposalPDFForm.class);

	@Value("${aws.s3.web.bucket.name}")
	private String webBucketName;

	@Autowired
	private AuthenticateS3 authenticateS3;
	
	private String generateUrl(String fileName) {
		
		logger.info("MsgSendServiceUtil.generateUrl(), fileName:{} - webBucketName:{}",fileName,webBucketName);   
		String url = "";
		try(S3Presigner presigner = S3Presigner.create()) {
			
			GetObjectRequest objectRequest = GetObjectRequest.builder()
					.bucket(webBucketName)
	                .key(fileName)
	                .build();

			// Generate the presigned URL
		    PresignedGetObjectRequest presignedRequest = presigner.presignGetObject(r -> r
		            .getObjectRequest(objectRequest)
		            .signatureDuration(Duration.ofMinutes(10))); // Set expiration time
	
		    // Get the presigned URL
		    url = presignedRequest.url().toString();
	        logger.info("Presigned URL: [{}]", url);
		}	
		
		return url;
	}
	
	public String uploadFileS3(String fileName, MultipartFile file, String docid) {
		
		logger.info("MsgSendServiceUtil.uploadFileS3(), keyName :{} - file:{} - docid:{} - webBucketName:{}",fileName,file,docid,webBucketName);
		try {
			S3Client s3Client = authenticateS3.s3Config();
			String extension = StringUtils.getFilenameExtension(fileName);
			MimeTypeUtil mimeutil = new MimeTypeUtil();
			String contentType = (String) mimeutil.getmimtype().get(extension);
			PutObjectRequest putObjectRequest = PutObjectRequest.builder()
			        .bucket(webBucketName)
			        .key(fileName)
			        .contentType(contentType)
			        .build();
			s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(file.getInputStream(), file.getInputStream().available()));
			URL objectUrl = s3Client.utilities().getUrl(builder -> builder.bucket(webBucketName).key(fileName).build());
			logger.info("MsgSendServiceUtil.uploadFileS3(), File uploaded successful on S3 : filePath : {} - objectUrl : {}", fileName,objectUrl.toString());
			
			
	
		} catch (Exception e) {
			e.printStackTrace();
		}
		return generateUrl(fileName);
	}

}
