package com.shi.purchase.bancs.ocr;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Component;

import com.shi.purchase.bancs.ocr.pojo.AadhaarDetails;
import com.shi.purchase.bancs.ocr.pojo.BaseResponse;
import com.shi.purchase.bancs.ocr.pojo.DigitalizedData;
import com.shi.purchase.bancs.ocr.pojo.DocRes;
import com.shi.purchase.bancs.ocr.pojo.Documents;
import com.shi.purchase.bancs.ocr.pojo.ResponseMessage;
import com.shi.purchase.bancs.ocr.pojo.UIDocumentReq;

import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.utils.StringUtils;

@Component
@Slf4j
public class OcrUtils {

	public BaseResponse finalResponse(List<DocRes> doclist, UIDocumentReq req) {
		BaseResponse baseResponse = new BaseResponse();
		List<String> docIdList = new ArrayList<>();
		List<String> aadhaarNoList = new ArrayList<>();
		ArrayList<String> errorList = new ArrayList<>();

		try {
			for (DocRes doc : doclist) {
				if (StringUtils.isNotBlank(doc.getDmsId())) {
					docIdList.add(doc.getDmsId());

					if ("105".equals(req.getDocId()) && doc.getAadhaarDetails() != null) {
						String aadhaarNum = doc.getAadhaarDetails().getAadhaarNumber();
						if (StringUtils.isNotBlank(aadhaarNum)) {
							aadhaarNoList.add(aadhaarNum.replace(" ", "").trim());
						}
					}
				} else {
					// Capture error from failed document
					baseResponse.setStatusCode(doc.getStatusCode());
					baseResponse.setStatusDesc(doc.getStatusDesc());
					errorList = doc.getError() != null ? doc.getError() : new ArrayList<>();
					break;
				}
			}

			// Aadhaar-specific validation (DocId = 105)
			if ("105".equals(req.getDocId()) && docIdList.size() == 2) {
				if (aadhaarNoList.size() < 2) {
					return buildErrorResponse(baseResponse, "750", "Aadhaar card details are missing...",
							"The Aadhaar card number is missing. Kindly share a clear copy of both the front and back sides of the Aadhaar card, ensuring the Aadhaar number is visible.");
				}

				if (!aadhaarNoList.get(0).equals(aadhaarNoList.get(1))) {
					return buildErrorResponse(baseResponse, "750",
							"There is a mismatch between the front and back Aadhaar numbers",
							"There is a mismatch between the front and back Aadhaar numbers");
				}

				AadhaarDetails aadhaarDetails = combiningAadhaarDetails(doclist);

				if (aadhaarDetails != null && StringUtils.isNotBlank(aadhaarDetails.getAadhaarNumber())
						&& StringUtils.isNotBlank(aadhaarDetails.getGender())) {

					baseResponse.setDmsId(docIdList);
					baseResponse.setAadhaarDetails(aadhaarDetails);
					baseResponse.setStatusCode("200");
					baseResponse.setStatusDesc("Success");
					errorList = getEmptyFields(aadhaarDetails);

				} else {
					errorList = getEmptyFields(aadhaarDetails);
					errorList.add("Kindly Upload Proper Documents with Complete Aadhaar Details!!!");

					baseResponse.setDmsId(docIdList);
					baseResponse.setAadhaarDetails(aadhaarDetails);
					baseResponse.setStatusCode("765");
					baseResponse.setStatusDesc("Kindly Upload Proper Documents with Complete Aadhaar Details!!!");
				}

			} else if (!"105".equals(req.getDocId()) && docIdList.size() == 1) {
				// Non-Aadhaar documents
				baseResponse.setDmsId(docIdList);
				baseResponse.setAadhaarDetails(null);
				baseResponse.setStatusCode("200");
				baseResponse.setStatusDesc("Success");
			}

			baseResponse.setError(errorList);

		} catch (Exception e) {
			log.error("Error in OCR finalResponse processing :: {} :: {} ", e.getMessage(), e.getStackTrace());
			baseResponse.setStatusCode("999");
			baseResponse.setStatusDesc("Unexpected error occurred");
			baseResponse.setError(
					(ArrayList<String>) Collections.singletonList("Unexpected error occurred: " + e.getMessage()));
		}

		return baseResponse;
	}

	private BaseResponse buildErrorResponse(BaseResponse response, String statusCode, String statusDesc,
			String errorMsg) {
		response.setStatusCode(statusCode);
		response.setStatusDesc(statusDesc);
		response.setError((ArrayList<String>) Collections.singletonList(errorMsg));
		return response;
	}

	public AadhaarDetails combiningAadhaarDetails(List<DocRes> doclist) {
		AadhaarDetails documents = new AadhaarDetails();

		try {
			for (DocRes doc : doclist) {
				AadhaarDetails aadhaar = doc.getAadhaarDetails();
				if (aadhaar == null) {
					continue;
				}

				// Fill missing fields only if blank
				setIfBlank(documents::getAadhaarNumber, documents::setAadhaarNumber, aadhaar.getAadhaarNumber());
				setIfBlank(documents::getPinCode, documents::setPinCode, aadhaar.getPinCode());
				setIfBlank(documents::getState, documents::setState, aadhaar.getState());
				setIfBlank(documents::getAddressLine2, documents::setAddressLine2, aadhaar.getAddressLine2());
				setIfBlank(documents::getGender, documents::setGender, aadhaar.getGender());
				setIfBlank(documents::getCity, documents::setCity, aadhaar.getCity());
				setIfBlank(documents::getDob, documents::setDob, aadhaar.getDob());
				setIfBlank(documents::getAddressLine1, documents::setAddressLine1, aadhaar.getAddressLine1());
				setIfBlank(documents::getName, documents::setName, aadhaar.getName());
			}

		} catch (Exception e) {
			log.error("Error while combining OCR Aadhaar details:: {} :: {}", e.getMessage(), e.getStackTrace());
		}

		log.info("Combined Aadhaar documents: {}", documents);
		return documents;
	}

	private void setIfBlank(Supplier<String> getter, Consumer<String> setter, String newValue) {
		if (StringUtils.isBlank(getter.get()) && StringUtils.isNotBlank(newValue)) {
			setter.accept(newValue.trim());
		}
	}

	public Map<String, String> fetchSupportedDocList(String docDetails) {
		if (docDetails == null || docDetails.trim().isEmpty()) {
			return Collections.emptyMap();
		}

		return Arrays.stream(docDetails.split(",")).map(String::trim).map(entry -> entry.split(":", 2))
				.filter(parts -> parts.length == 2 && !parts[0].isEmpty() && !parts[1].isEmpty())
				.collect(Collectors.toMap(parts -> parts[0].trim(), parts -> parts[1].trim(),
						(existing, replacement) -> replacement // handle duplicate keys
				));
	}

	public String createUniqueuploadId() {

		int randomNumber = ThreadLocalRandom.current().nextInt(1, 100);

		String uniqueId = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));

		return uniqueId + String.valueOf(randomNumber);
	}

	public HttpComponentsClientHttpRequestFactory setconnectionTimeOut() {
		HttpComponentsClientHttpRequestFactory httpRequestFactory = null;
		try {
			httpRequestFactory = new HttpComponentsClientHttpRequestFactory();
			httpRequestFactory.setConnectionRequestTimeout(30000);
			httpRequestFactory.setConnectTimeout(30000);
			httpRequestFactory.setReadTimeout(60000);

		} catch (Exception e) {
			e.printStackTrace();
		}
		return httpRequestFactory;
	}

	public ArrayList<String> getEmptyFields(AadhaarDetails aadhaarDetails) {
		if (aadhaarDetails == null) {
			return (ArrayList<String>) Collections.singletonList("Aadhaar details are missing");
		}

		ArrayList<String> errorList = new ArrayList<>();

		checkBlankField(aadhaarDetails.getAadhaarNumber(), "'Aadhaar Number' is missing", errorList);
		checkBlankField(aadhaarDetails.getGender(), "'Gender' is missing", errorList);
		checkBlankField(aadhaarDetails.getState(), "'State' is missing", errorList);
		checkBlankField(aadhaarDetails.getName(), "'Name' is missing", errorList);
		checkBlankField(aadhaarDetails.getPinCode(), "'Pincode' is missing", errorList);
		checkBlankField(aadhaarDetails.getAddressLine1(), "'Address' is missing", errorList);
		checkBlankField(aadhaarDetails.getCity(), "'City' is missing", errorList);
		checkBlankField(aadhaarDetails.getDob(), "'Date of Birth' is missing", errorList);

		return errorList;
	}

	private void checkBlankField(String value, String errorMessage, List<String> errorList) {
		if (StringUtils.isBlank(value)) {
			errorList.add(errorMessage);
		}
	}

	public AadhaarDetails getAadhaarDetails(ResponseMessage message) {
		AadhaarDetails documents = new AadhaarDetails();

		try {
			List<DigitalizedData> digitalizedData = message.getDigitalizedData();
			if (digitalizedData != null && !digitalizedData.isEmpty()) {
				List<Documents> docDetails = digitalizedData.get(0).getDocuments();

				if (docDetails != null) {
					for (Documents doc : docDetails) {
						if (doc == null)
							continue;

						setIfBlank(documents::getAadhaarNumber, documents::setAadhaarNumber, doc.getAadhaarNumber());
						setIfBlank(documents::getAddressLine1, documents::setAddressLine1, doc.getAddressLine1());
						setIfBlank(documents::getAddressLine2, documents::setAddressLine2, doc.getAddressLine2());
						setIfBlank(documents::getCity, documents::setCity, doc.getCity());
						setIfBlank(documents::getDob, documents::setDob, doc.getDob());
						setIfBlank(documents::getGender, documents::setGender, doc.getGender());
						setIfBlank(documents::getName, documents::setName, doc.getName());
						setIfBlank(documents::getPinCode, documents::setPinCode, doc.getPinCode());
						setIfBlank(documents::getState, documents::setState, doc.getState());
					}
				}
			}
		} catch (Exception e) {
			log.error("Error while extracting OCR Aadhaar details :: {} :: {}", e.getMessage(), e.getStackTrace());
		}

		log.info("Extracted Aadhaar documents: {}", documents);
		return documents;
	}

	public ArrayList<String> getEmptyFields01(AadhaarDetails aadhaarDetails) {
		ArrayList<String> errorList = new ArrayList<>();

		if (null != aadhaarDetails) {
			if (StringUtils.isBlank(aadhaarDetails.getAadhaarNumber())) {
				errorList.add("'Aadhaar Number' is missing");
			}
			if (StringUtils.isBlank(aadhaarDetails.getGender())) {
				errorList.add("'Gender' is missing");
			}
			if (StringUtils.isBlank(aadhaarDetails.getState())) {
				errorList.add("'State' is missing");
			}
			if (StringUtils.isBlank(aadhaarDetails.getName())) {
				errorList.add("'Name' is missing");
			}
			if (StringUtils.isBlank(aadhaarDetails.getPinCode())) {
				errorList.add("'Pincode' is missing");
			}
			if (StringUtils.isBlank(aadhaarDetails.getAddressLine1())) {
				errorList.add("'Address' is missing");
			}
			if (StringUtils.isBlank(aadhaarDetails.getCity())) {
				errorList.add("'City' is missing");
			}
			if (StringUtils.isBlank(aadhaarDetails.getDob())) {
				errorList.add("'Date of Birth' is missing");
			}
		}
		return errorList;
	}
}
