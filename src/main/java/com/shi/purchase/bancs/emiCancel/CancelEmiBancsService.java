package com.shi.purchase.bancs.emiCancel;

import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URI;
import java.util.Base64;
import java.util.Map;
import java.util.Objects;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.emiCancel.dto.BancsUploadDocRes;
import com.shi.purchase.bancs.entity.CancelEmiEntity;
import com.shi.purchase.bancs.uploaddocumentDetails.DocumentData;
import com.shi.purchase.controller.AppConstants;

@Service
public class CancelEmiBancsService {

	private static final Logger log = LoggerFactory.getLogger(CancelEmiBancsService.class);

	@Value("${bancsprops.baseurl}")
	private String baseUrl;

	@Value("${bancsprops.uploadocuments}")
	private String uploadDoc;

	@Value("${bancs.client.id}")
    private String clientId;

    @Value("${bancs.api.key}")
    private String apiKey;
    
    @Value("${spring.profiles.active:}")
   	private String activeProfiles;
	
	@Autowired
	ObjectMapper obj;

	@Autowired
	CancelEmiUtils emiUtils;

	@Autowired
	PdfGenerateService pdfService;

	public CancelEmiEntity uploadGstDoc(CancelEmiEntity ett) {
		log.info("Cancel Emi policy bancs call starts for policy no {}", ett.getPolicyNo());

		try {
			Map<String, String> pdfRes = pdfService.generatePdf(ett);
			String filename = Objects.toString(pdfRes.get("filename"), "");
			String base64 = Objects.toString(pdfRes.get("base64String"), "");

			if (!filename.isEmpty() && !base64.isEmpty()) {
				DocumentData req = emiUtils.prepareBancsUploadDocReq(ett, filename);
				String bancsReq = obj.writeValueAsString(req);

				URI uri = new URI(baseUrl + uploadDoc);

				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.MULTIPART_FORM_DATA);
				if (StringUtils.isNotBlank(activeProfiles) && StringUtils.isNotBlank(clientId) && StringUtils.isNotBlank(apiKey) && !"PROD".equalsIgnoreCase(activeProfiles)) {
					
					log.info("CancelEmiBancsService.uploadGstDoc(), , activeProfile :{} - clientId :{} - apiKey :{} ",activeProfiles.trim(),clientId.trim(),apiKey.trim());
					headers.add("client_Id", clientId.trim());
					headers.add("x_api_key", apiKey.trim());
				}
				MultiValueMap<String, Object> map = new LinkedMultiValueMap<>();
				byte[] fileBytes = Base64.getDecoder().decode(base64);

				try (FileOutputStream fileOutputStream = new FileOutputStream(filename)) {
					fileOutputStream.write(fileBytes);
				}

				map.add("documents", new FileSystemResource(filename));
				map.add("documentDetails", bancsReq);
				log.info("Bancs Req payload = {}", bancsReq);
				ett.setBancsReq(bancsReq);
				ett.setBancsReqDate(emiUtils.getDateTime());
				HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(map, headers);
				RestTemplate restTemplate = new RestTemplate(emiUtils.customClientHttpRequestFactory());
				ResponseEntity<String> res = restTemplate.exchange(uri, HttpMethod.POST, requestEntity, String.class);
				ett.setBancsResDate(emiUtils.getDateTime());

				if (res.getStatusCode().is2xxSuccessful()) {
					BancsUploadDocRes resp = obj.readValue(res.getBody(), BancsUploadDocRes.class);
					log.info("Bancs Res = {}", res.getBody());
					ett.setBancsRes(res.getBody());
					if ("Success".equalsIgnoreCase(resp.getErrorDescription())
							&& "Document uploaded successfully".equalsIgnoreCase(resp.getStatus())) {
						ett.setErrorDesc(AppConstants.GHD_SUCCESS);
						ett.setStatus(AppConstants.STATUS_SUCCESS);
					} else {
						ett.setErrorDesc(AppConstants.GHD_FAILURE);
					}
				} else {
					ett.setBancsRes(res.getBody());
					ett.setErrorDesc(AppConstants.GHD_FAILURE);
				}
			} else {
				ett.setErrorDesc(AppConstants.GHD_FAILURE);
			}
		} catch (IOException e) {
			log.error("IOException occurred while processing the document upload", e);
			ett.setErrorDesc(AppConstants.GHD_FAILURE);
		} catch (Exception e) {
			log.error("An unexpected error occurred", e);
			ett.setErrorDesc(AppConstants.GHD_FAILURE);
		} finally {
			if (AppConstants.STATUS_SUCCESS.equalsIgnoreCase(ett.getStatus())) {
				ett.setEmiRestoreFlag("1");
				log.info("GHD Form uploaded successfully");
			}else {
				ett.setStatus(AppConstants.STATUS_FAILURE);
				log.info("GHD Form uploaded failed");
			}
		}

		return ett;
	}

}
