package com.shi.purchase.bancs.util;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shi.purchase.bancs.emiCancel.dto.OrderAnswer;
import com.shi.purchase.bancs.ocr.pojo.AadhaarDetails;
import com.shi.purchase.bancs.ocr.pojo.BaseResponse;
import com.starhealth.encryption.service.FieldEncryptionService;

@Component
public class PIIEncryption {

	private static final Logger logger = LoggerFactory.getLogger(PIIEncryption.class);

	private ObjectMapper mapper = new ObjectMapper();

	@Autowired
	private FieldEncryptionService fieldEncrpt;

	public ObjectNode getPaymentClientRequestEncrptData(String jsonData) throws Exception {

		logger.info("PIIEncryption.getPaymentClientRequestEncrptData(), jsonData :{}", jsonData);

		if (StringUtils.isNotBlank(jsonData)) {

			ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);

			List<String> fieldsToDecrypt = Arrays.asList("address1", "address2", "createdBy", "dateOfBirth", "email",
					"firstName", "lasttName", "mobileNo");

			fieldsToDecrypt.forEach(field -> encryptAndSetField(objectNode, field));

			logger.info("PIIEncryption.getPaymentClientRequestEncrptData(), objectNode :{}", objectNode);
			return objectNode;
		} else {

			return JsonNodeFactory.instance.objectNode();
		}
	}

	public ObjectNode getPartyDetailsCoreRequestEncrptData(String jsonData) throws Exception {

		logger.info("PIIEncryption.getPartyDetailsCoreRequestEncrptData(), jsonData :{}", jsonData);

		if (StringUtils.isNotBlank(jsonData)) {

			ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);

			List<String> fieldsToDecrypt = Arrays.asList("firstName", "middleName", "lastName", "dateOfBirth");

			fieldsToDecrypt.forEach(field -> encryptAndSetField(objectNode, field));

			if (objectNode.has("partyAddress") && objectNode.get("partyAddress").isArray()) {

				ArrayNode arrayNode = (ArrayNode) objectNode.get("partyAddress");

				ArrayNode encryptedArrayNode = JsonNodeFactory.instance.arrayNode();

				List<String> fieldsToEncrypt = Arrays.asList("address1", "address2", "address3", "mobileNo", "eMailId");

				for (JsonNode node : arrayNode) {

					ObjectNode object = (ObjectNode) node;

					fieldsToEncrypt.forEach(field -> encryptAndSetField(object, field));

					encryptedArrayNode.add(object);
				}

				objectNode.set("partyAddress", encryptedArrayNode);
			}

			logger.info("PIIEncryption.getPartyDetailsCoreRequestEncrptData(), objectNode :{}", jsonData);
			return objectNode;
		} else {

			return JsonNodeFactory.instance.objectNode();
		}
	}

	public ObjectNode getGenerateProposalClientRequestEncrptData(String jsonData) throws Exception {
//		logger.info("PIIEncryption.getGenerateProposalClientRequestEncrptData(), jsonData :{}", jsonData);

		if (StringUtils.isBlank(jsonData)) {
			return JsonNodeFactory.instance.objectNode();
		}

		ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);
		ObjectNode objPolicyEntryETT = getObjectNode(objectNode, "objPolicyEntryETT");

		if (objPolicyEntryETT != null) {
			// Encrypt ckycDetails.requestData
			ObjectNode requestData = getObjectNode(objPolicyEntryETT, "ckycDetails", "requestData");
			if (requestData != null) {
				encryptFields(requestData, Arrays.asList("dob"));

				encryptNestedFields(requestData, "currentAddr", Arrays.asList("line1", "line2", "line3"));
				encryptNestedFields(requestData, "fatherOrSpouseDetails",
						Arrays.asList("firstName", "lastName", "middleName"));
				encryptNestedFields(requestData, "insuredDetails",
						Arrays.asList("firstName", "lastName", "middleName"));
				encryptNestedFields(requestData, "motherDetails", Arrays.asList("firstName", "lastName", "middleName"));
				encryptNestedFields(requestData, "permanentAddr", Arrays.asList("line1", "line2", "line3"));

				setNestedObject(objPolicyEntryETT, "ckycDetails", "requestData", requestData);
			}

			// Encrypt arrays
			encryptArrayFields(objPolicyEntryETT, "physicianDtls",
					Arrays.asList("physicianAddress", "physicianMobile", "physicianName", "physicianPhone"));
			encryptArrayFields(objPolicyEntryETT, "proposerNominee",
					Arrays.asList("appointeeAge", "appointeeDOB", "appointeeName", "nomineeDob", "nomineeName"));
			encryptArrayFields(objPolicyEntryETT, "riskInfo",
					Arrays.asList("dateOfBirth", "insuredName", "proposalAnswers"));
			encryptRiskInfoDetails(objPolicyEntryETT);

			// Encrypt nested object
			encryptNestedFields(objPolicyEntryETT, "proposerBank", Arrays.asList("accountNo", "nameAsPerBank"));

			// Encrypt top-level fields
			encryptFields(objPolicyEntryETT,
					Arrays.asList("aadharCard", "aadharEnrollmentNo", "address1", "address2", "address3", "ckycNumber",
							"dateOfBirth", "firstName", "lastName", "mailId", "mobileNo", "panNo", "resiAddres1",
							"resiAddres2", "resiAddres3"));

			objectNode.set("objPolicyEntryETT", objPolicyEntryETT);
		}

		// Encrypt proposalAnswers
		encryptNestedFields(objectNode, "proposalAnswers",
				Arrays.asList("mother", "customerDob", "firstName", "nomineeDetails", "customerFirstName",
						"aadharcardNumber", "lastName", "father", "customerMiddleName", "accountNo", "customerLastName",
						"email", "address", "panNo", "mobile", "dateOfBirth", "myself", "spouse", "assigneeName",
						"surfirstName", "middleName", "surcustomerFirstName", "resiAddress"));

		return objectNode;
	}

	public ObjectNode getGenerateProposalCoreRequestEncrptData(String jsonData) throws Exception {
		logger.info("PIIEncryption.getGenerateProposalCoreRequestEncrptData(), jsonData :{}", jsonData);

		if (StringUtils.isBlank(jsonData)) {
			return JsonNodeFactory.instance.objectNode();
		}

		ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);

		// Handle proposerDetails
		ObjectNode proposerDetails = getObjectNode(objectNode, "proposerDetails");
		if (proposerDetails != null) {
			encryptFields(proposerDetails, Arrays.asList("firstName", "dateOfBirth"));

			ObjectNode partyProperty = getObjectNode(proposerDetails, "partyProperty");
			if (partyProperty != null) {
				encryptSimpleProperties(partyProperty);
				encryptMultiSetProperties(partyProperty);
				proposerDetails.set("partyProperty", partyProperty);
			}

			encryptArrayFields(proposerDetails, "partyAddress",
					Arrays.asList("address1", "address2", "address3", "mobileNo", "eMailId"));

			objectNode.set("proposerDetails", proposerDetails);
		}

		// Handle policyProperty
		ObjectNode policyProperty = getObjectNode(objectNode, "policyProperty");
		if (policyProperty != null) {
			encryptMultiSetProperties(policyProperty);
		}

		// Handle riskDetails
		ArrayNode riskDetails = getArrayNode(objectNode, "riskDetails");
		if (riskDetails != null) {

			ArrayNode newRiskDetails = JsonNodeFactory.instance.arrayNode();

			for (JsonNode riskDetail : riskDetails) {
				if (!riskDetail.isObject())
					continue;

				ObjectNode riskDetailNode = (ObjectNode) riskDetail;

				// Encrypt memberDetails
				ObjectNode memberDetails = getObjectNode(riskDetailNode, "memberDetails");
				if (memberDetails != null) {
					encryptFields(memberDetails, Arrays.asList("firstName", "lastName", "dateOfBirth"));

					ObjectNode riskPartyProperty = getObjectNode(memberDetails, "partyProperty");
					if (riskPartyProperty != null) {
						encryptSimpleProperties(riskPartyProperty);
					}
				}

				// Encrypt riskProperty
				ObjectNode riskProperty = getObjectNode(riskDetailNode, "riskProperty");
				if (riskProperty != null) {

					encryptSimpleProperties(riskProperty);
					encryptMultiSetProperties(riskProperty);
				}

				newRiskDetails.add(riskDetailNode);
			}

			objectNode.set("riskDetails", newRiskDetails);
		}

		return objectNode;
	}

	public ObjectNode getGenerateProposalCoreResponseEncrptData(String jsonData) throws Exception {
		logger.info("PIIEncryption.getGenerateProposalCoreResponseEncrptData(), jsonData :{}", jsonData);

		if (StringUtils.isBlank(jsonData)) {
			return JsonNodeFactory.instance.objectNode();
		}

		ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);

		ArrayNode memberInfos = getArrayNode(objectNode, "memberInfo");
		if (memberInfos != null) {

			ArrayNode newMemberInfos = JsonNodeFactory.instance.arrayNode();

			for (JsonNode memberInfo : memberInfos) {
				if (!memberInfo.isObject())
					continue;

				ObjectNode memberInfoNode = (ObjectNode) memberInfo;
				encryptFields(memberInfoNode, Arrays.asList("memberName"));
				newMemberInfos.add(memberInfoNode);
			}
			objectNode.set("memberInfo", newMemberInfos);
		}

		return objectNode;
	}

	public ObjectNode getCkycDetailsRequestEncrptData(String jsonData) throws Exception {
		logger.info("PIIEncryption.getCkycDetailsRequestEncrptData(), jsonData :{}", jsonData);

		if (StringUtils.isBlank(jsonData)) {
			return JsonNodeFactory.instance.objectNode();
		}

		ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);

		ObjectNode requestData = getObjectNode(objectNode, "requestData");
		if (requestData != null) {
			encryptFields(requestData, Arrays.asList("dob", "PAN"));
			encryptNestedFields(requestData, "motherName", Arrays.asList("lName", "fName", "mName"));
			encryptNestedFields(requestData, "currentAddress", Arrays.asList("line1", "line2", "line3"));
			encryptNestedFields(requestData, "fatherOrSpouse", Arrays.asList("lName", "fName", "mName"));
			encryptNestedFields(requestData, "name", Arrays.asList("lName", "fName", "mName"));
			encryptNestedFields(requestData, "permanentAddress", Arrays.asList("line1", "line2", "line3"));
		}

		return objectNode;
	}

	public ObjectNode getCkycOtpRequestEncrptData(String jsonData) throws Exception {
		logger.info("PIIEncryption.getCkycOtpRequestEncrptData(), jsonData :{}", jsonData);

		if (StringUtils.isBlank(jsonData)) {
			return JsonNodeFactory.instance.objectNode();
		}

		ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);

		ObjectNode requestData = getObjectNode(objectNode, "requestData");
		if (requestData != null) {

			encryptFields(requestData, Arrays.asList("dob", "mobileNumber", "ckycNumber"));
		} else {

			List<String> fieldsToEncrypt = Arrays.asList("dob", "panno", "mobileNumber", "ckycnumber");

			fieldsToEncrypt.forEach(field -> encryptAndSetField(objectNode, field));
		}

		return objectNode;
	}
	
	public ObjectNode getCkycResponseEncrptData(String jsonData) throws Exception {
		logger.info("PIIEncryption.getCkycResponseEncrptData(), jsonData :{}", jsonData);

		if (StringUtils.isBlank(jsonData)) {
			return JsonNodeFactory.instance.objectNode();
		}

		ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);

		ObjectNode requestData = getObjectNode(objectNode, "CKYCDetails");
		if (requestData != null) {
			
			encryptNestedFields(requestData, "accountDetails", Arrays.asList("ckycNumber"));
			encryptNestedFields(requestData, "personalDetails", Arrays.asList("gender", "PANorFORM60", "dob"));
		}
		
		ObjectNode personalDetails = getObjectNode(requestData, "personalDetails", "motherName");
		if (personalDetails != null) {
			
			encryptFields(personalDetails, Arrays.asList("lName", "fName", "mName"));
		}
		
		ObjectNode contactDetails = getObjectNode(requestData, "personalDetails", "contactDetails");
		if (contactDetails != null) {
			
			encryptFields(contactDetails, Arrays.asList("residentTelNumber", "mobile", "email", "officeTelNumber"));
		}
		
		ObjectNode currentAddress = getObjectNode(requestData, "personalDetails", "currentAddress");
		if (currentAddress != null) {
			
			encryptFields(currentAddress, Arrays.asList("line1", "line2", "line3"));
		}
		
		ObjectNode fatherOrSpouse = getObjectNode(requestData, "personalDetails", "fatherOrSpouse");
		if (fatherOrSpouse != null) {
			
			encryptFields(fatherOrSpouse, Arrays.asList("lName", "fName", "mName"));
		}
		
		ObjectNode name = getObjectNode(requestData, "personalDetails", "name");
		if (name != null) {
			
			encryptFields(name, Arrays.asList("lName", "fName", "mName"));
		}
		
		ObjectNode identityAddress = getObjectNode(requestData, "personalDetails", "identityAddress");
		if (identityAddress != null) {
			
			encryptFields(identityAddress, Arrays.asList("line1", "line2", "line3"));
		}

		return objectNode;
	}
	
	public ObjectNode getCkycCoreResponseEncrptData(String jsonData) throws Exception {
		logger.info("PIIEncryption.getCkycCoreResponseEncrptData(), jsonData :{}", jsonData);

		if (StringUtils.isBlank(jsonData)) {
			return JsonNodeFactory.instance.objectNode();
		}

		ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);
		
		ArrayNode results = getArrayNode(objectNode, "results");
		
		if (results != null && results.isArray() && !results.isEmpty()) {
			
			ArrayNode newResults = JsonNodeFactory.instance.arrayNode();
			
			for (JsonNode result : results) {
				if (!result.isObject())
					continue;
				
				ObjectNode resultObjectNode = (ObjectNode) result;
				ObjectNode requestData = getObjectNode(resultObjectNode, "responseData");
				if (requestData != null) {
					
					encryptNestedFields(requestData, "accountDetails", Arrays.asList("ckycNumber"));
					encryptNestedFields(requestData, "personalDetails", Arrays.asList("gender", "PANorFORM60", "dob"));
				}
				
				ObjectNode personalDetails = getObjectNode(requestData, "personalDetails", "motherName");
				if (personalDetails != null) {
					
					encryptFields(personalDetails, Arrays.asList("lName", "fName", "mName"));
				}
				
				ObjectNode contactDetails = getObjectNode(requestData, "personalDetails", "contactDetails");
				if (contactDetails != null) {
					
					encryptFields(contactDetails, Arrays.asList("residentTelNumber", "mobile", "email", "officeTelNumber"));
				}
				
				ObjectNode currentAddress = getObjectNode(requestData, "personalDetails", "currentAddress");
				if (currentAddress != null) {
					
					encryptFields(currentAddress, Arrays.asList("line1", "line2", "line3"));
				}
				
				ObjectNode fatherOrSpouse = getObjectNode(requestData, "personalDetails", "fatherOrSpouse");
				if (fatherOrSpouse != null) {
					
					encryptFields(fatherOrSpouse, Arrays.asList("lName", "fName", "mName"));
				}
				
				ObjectNode name = getObjectNode(requestData, "personalDetails", "name");
				if (name != null) {
					
					encryptFields(name, Arrays.asList("lName", "fName", "mName"));
				}
				
				ObjectNode identityAddress = getObjectNode(requestData, "personalDetails", "identityAddress");
				if (identityAddress != null) {
					
					encryptFields(identityAddress, Arrays.asList("line1", "line2", "line3"));
				}
				
				ObjectNode kycVerification = getObjectNode(requestData, "personalDetails", "kycVerification");
				if (kycVerification != null) {
					
					encryptFields(kycVerification, Arrays.asList("name"));
				}
				
				newResults.add(resultObjectNode);
			}
			
			objectNode.set("results", newResults);
		}

		return objectNode;
	}

	public ObjectNode getPaymentHistoryLogEncrptData(String jsonData) throws Exception {
		logger.info("PIIEncryption.getPaymentHistoryLogEncrptData(), jsonData :{}", jsonData);

		if (StringUtils.isBlank(jsonData)) {
			return JsonNodeFactory.instance.objectNode();
		}

		ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);

		ObjectNode requestData = getObjectNode(objectNode, "instantBuyInfo");
		if (requestData != null) {
			encryptFields(requestData, Arrays.asList("lastName", "email", "address2", "address1", "dateOfBirth",
					"mobileNo", "firstName", "createdBy"));
		}

		return objectNode;
	}

	public String getEncrptData(String jsonData) throws Exception {
		logger.info("PIIEncryption.getEncrptData(), jsonData :{}", jsonData);

		if (StringUtils.isBlank(jsonData)) {

			return "";
		}

		return fieldEncrpt.encryptFieldStringAsBase64(jsonData);
	}

	private void encryptSimpleProperties(ObjectNode partyProperty) throws Exception {
		ArrayNode simpleProperty = getArrayNode(partyProperty, "simpleProperty");
		if (simpleProperty == null)
			return;

		ArrayNode updatedProperties = JsonNodeFactory.instance.arrayNode();

		for (JsonNode node : simpleProperty) {
			if (!node.isObject())
				continue;

			ObjectNode attribute = (ObjectNode) node;
			String paramName = attribute.has("paramName") ? attribute.get("paramName").asText() : "";
			String paramValue = attribute.has("paramValue") ? attribute.get("paramValue").asText() : "";

			if (StringUtils.isNotBlank(paramName) && StringUtils.isNotBlank(paramValue)
					&& (paramName.contains("AADHAAR Number") || "PAN".equals(paramName)
							|| "Passport number".equals(paramName) || "Assignee Names".equals(paramName))) {

				attribute.put("paramValue", fieldEncrpt.encryptFieldStringAsBase64(paramValue));
			}

			updatedProperties.add(attribute);
		}

		partyProperty.set("simpleProperty", updatedProperties);
	}

	private void encryptMultiSetProperties(ObjectNode partyProperty) throws Exception {
		ArrayNode multiSetProperty = getArrayNode(partyProperty, "multiSetProperty");
		if (multiSetProperty == null)
			return;

		ArrayNode newMultiSetProperty = JsonNodeFactory.instance.arrayNode();

		for (JsonNode multiSet : multiSetProperty) {
			if (!multiSet.isObject())
				continue;

			ObjectNode multiSetObjectNode = (ObjectNode) multiSet;
			ArrayNode multiSetDetails = getArrayNode(multiSetObjectNode, "multiSetDetail");
			if (multiSetDetails == null)
				continue;

			ArrayNode newMultiSetDetail = JsonNodeFactory.instance.arrayNode();

			for (JsonNode detail : multiSetDetails) {
				if (!detail.isObject())
					continue;

				ObjectNode detailNode = (ObjectNode) detail;
				ArrayNode properties = getArrayNode(detailNode, "property");
				if (properties == null)
					continue;

				ArrayNode newProperties = JsonNodeFactory.instance.arrayNode();

				for (JsonNode property : properties) {
					if (!property.isObject())
						continue;

					ObjectNode propNode = (ObjectNode) property;
					String paramName = propNode.has("paramName") ? propNode.get("paramName").asText() : "";
					String paramValue = propNode.has("paramValue") ? propNode.get("paramValue").asText() : "";

					if (("Bank Account Number".equals(paramName) || "Name as per Bank AC".equals(paramName)
							|| "Date of Birth".equals(paramName) || "Appointee Name".equals(paramName)
							|| "Policy Number".equals(paramName) || "Nominee Name".equals(paramName)
							|| "IFSC Code".equals(paramName) || "MICR Code".equals(paramName)
							|| "Bank Name".equals(paramName) || "Name of the Bank".equals(paramName)
							|| "Branch Name".equals(paramName) || "Drawee Bank Code".equals(paramName)
							|| "Nominee Name".equals(paramName) || "Relationship with Proposer".equals(paramName)
							|| "Date of Birth".equals(paramName) || "Appointee Name".equals(paramName)
							|| "Appointee relationship".equals(paramName)
							|| "Aadhaar No of the nominee".equals(paramName) || "Nominee IFSC Code".equals(paramName)
							|| "Bank Account Number".equals(paramName)
							|| "Nominee Name as per Bank Account".equals(paramName))
							&& StringUtils.isNotBlank(paramValue)) {

						propNode.put("paramValue", fieldEncrpt.encryptFieldStringAsBase64(paramValue));
					}

					newProperties.add(propNode);
				}

				detailNode.set("property", newProperties);
				newMultiSetDetail.add(detailNode);
			}

			multiSetObjectNode.set("multiSetDetail", newMultiSetDetail);
			newMultiSetProperty.add(multiSetObjectNode);
		}

		partyProperty.set("multiSetProperty", newMultiSetProperty);
	}

	private ObjectNode getObjectNode(ObjectNode parent, String fieldName) {
		JsonNode node = parent.get(fieldName);
		return (node != null && node.isObject()) ? (ObjectNode) node : null;
	}

	private ObjectNode getObjectNode(ObjectNode parent, String outerField, String innerField) {
		ObjectNode outer = getObjectNode(parent, outerField);
		return outer != null ? getObjectNode(outer, innerField) : null;
	}

	private void setNestedObject(ObjectNode parent, String outerField, String innerField, ObjectNode value) {
		ObjectNode outer = getObjectNode(parent, outerField);
		if (outer != null) {
			outer.set(innerField, value);
			parent.set(outerField, outer);
		}
	}

	private void encryptFields(ObjectNode node, List<String> fields) {
		fields.forEach(field -> encryptAndSetField(node, field));
	}

	private void encryptNestedFields(ObjectNode parent, String fieldName, List<String> fields) {
		ObjectNode child = getObjectNode(parent, fieldName);
		if (child != null) {
			encryptFields(child, fields);
			parent.set(fieldName, child);
		}
	}

	private ArrayNode getArrayNode(ObjectNode parent, String fieldName) {
		JsonNode node = parent.get(fieldName);
		return (node != null && node.isArray()) ? (ArrayNode) node : null;
	}

	private void encryptArrayFields(ObjectNode parent, String arrayField, List<String> fields) {
		ArrayNode array = getArrayNode(parent, arrayField);
		if (array != null) {
			for (JsonNode item : array) {
				if (item.isObject()) {
					encryptFields((ObjectNode) item, fields);
				}
			}
			parent.set(arrayField, array);
		}
	}

	private void encryptAndSetField(ObjectNode object, String field) {

//		logger.info("PIIEncryption.encryptAndSetField(), object :{} - field :{}", object, field);

		if (object.has(field) && StringUtils.isNotBlank(object.get(field).asText())
				&& "null" != object.get(field).asText()) {

			String fieldName = object.get(field).asText();
//			logger.info("PIIEncryption.encryptAndSetField(), fieldName :{}", fieldName);
			try {

				object.put(field, fieldEncrpt.encryptFieldStringAsBase64(fieldName));
			} catch (Exception e) {

				logger.info("PIIEncryption.encryptAndSetField(), message :{} - strackTrack :{}", e.getMessage(),
						e.getStackTrace());
				e.printStackTrace();
			}
//			logger.info("PIIEncryption.encryptAndSetField(), final object :{}", object);
		}
	}

	private void encryptRiskInfoDetails(ObjectNode objectNode) throws Exception {
		ArrayNode riskInfos = getArrayNode(objectNode, "riskInfo");
		if (riskInfos == null)
			return;

		ArrayNode updatedRiskInfos = JsonNodeFactory.instance.arrayNode();

		for (JsonNode riskInfo : riskInfos) {
			if (!riskInfo.isObject())
				continue;

			ObjectNode riskInfoNode = (ObjectNode) riskInfo;

			if (riskInfoNode.has("portabilityDetail") && !riskInfoNode.get("portabilityDetail").isEmpty()) {
				ObjectNode portabilityDetail = (ObjectNode) riskInfoNode.get("portabilityDetail");
				if (portabilityDetail.has("panNo") && StringUtils.isNotBlank(portabilityDetail.get("panNo").asText())) {

					portabilityDetail.put("panNo",
							fieldEncrpt.encryptFieldStringAsBase64(portabilityDetail.get("panNo").asText()));
				}
				if (portabilityDetail.has("prePolicyNo")
						&& StringUtils.isNotBlank(portabilityDetail.get("prePolicyNo").asText())) {

					portabilityDetail.put("prePolicyNo",
							fieldEncrpt.encryptFieldStringAsBase64(portabilityDetail.get("prePolicyNo").asText()));
				}
			}

			ArrayNode prevPolicies = getArrayNode(riskInfoNode, "detailsOfPrevPolicy");

			if (prevPolicies != null) {
				ArrayNode updatedPolicies = JsonNodeFactory.instance.arrayNode();

				for (JsonNode policy : prevPolicies) {
					if (!policy.isObject())
						continue;

					ObjectNode policyNode = (ObjectNode) policy;
					JsonNode policyNoNode = policyNode.get("policyNo");

					if (policyNoNode != null && StringUtils.isNotBlank(policyNoNode.asText())) {

						policyNode.put("policyNo", fieldEncrpt.encryptFieldStringAsBase64(policyNoNode.asText()));
					}

					updatedPolicies.add(policyNode);
				}

				riskInfoNode.set("detailsOfPrevPolicy", updatedPolicies);
			}

			updatedRiskInfos.add(riskInfoNode);
		}

		objectNode.set("riskInfo", updatedRiskInfos);
	}

	public ObjectNode getUWRequestEncrptData(String jsonData) throws Exception {

		if (StringUtils.isBlank(jsonData)) {

			return JsonNodeFactory.instance.objectNode();
		}

		ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);
		ObjectNode data = getObjectNode(objectNode, "data");
		if (data != null) {
			encryptFields(data, Arrays.asList("ADDRESS", "DOB"));
		}

		return objectNode;
	}

	public ObjectNode encryptUpdateRenewalQuoteDetailReq(String jsonData) throws Exception {

		logger.info("PIIEncryption.getUpdateRenewalQuoteDetailEncrptData(), jsonData :{}", jsonData);

		if (StringUtils.isBlank(jsonData)) {
			return JsonNodeFactory.instance.objectNode();
		}

		ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);
		ObjectNode proposerDetails = getObjectNode(objectNode, "proposerDetails");

		if (null != proposerDetails) {

			encryptFields(proposerDetails, Arrays.asList("firstName", "middleName", "lastName", "dateOfBirth"));

			ObjectNode partyProperty = getObjectNode(proposerDetails, "partyProperty");
			if (partyProperty != null) {
				encryptSimpleProperties(partyProperty);
				encryptMultiSetProperties(partyProperty);
				proposerDetails.set("partyProperty", partyProperty);
			}

			encryptArrayFields(proposerDetails, "partyAddress", Arrays.asList("address1", "address2", "address3",
					"mobileNo", "eMailId", "phoneNo", "alternateEmailId"));

			objectNode.set("proposerDetails", proposerDetails);
		}

		ArrayNode insuredDetails = getArrayNode(objectNode, "insuredDetails");
		if (insuredDetails != null) {

			ArrayNode newinsuredDetails = JsonNodeFactory.instance.arrayNode();

			for (JsonNode insuredDetail : insuredDetails) {
				if (!insuredDetail.isObject())
					continue;

				ObjectNode insuredDetailNode = (ObjectNode) insuredDetail;

				ObjectNode memberDetails = getObjectNode(insuredDetailNode, "memberDetails");
				if (memberDetails != null) {
					encryptFields(memberDetails, Arrays.asList("firstName", "lastName", "dateOfBirth"));

					ObjectNode insuredDetailProperty = getObjectNode(memberDetails, "partyProperty");
					if (insuredDetailProperty != null) {
						encryptSimpleProperties(insuredDetailProperty);
					}
				}

				newinsuredDetails.add(insuredDetailNode);
			}

			objectNode.set("insuredDetails", newinsuredDetails);
		}

		ObjectNode renewalQuoteProperty = getObjectNode(objectNode, "renewalQuoteProperty");

		if (null != renewalQuoteProperty) {

			encryptMultiSetProperties(renewalQuoteProperty);

			objectNode.set("renewalQuoteProperty", renewalQuoteProperty);
		}

		return objectNode;
	}

	public ObjectNode encryptUpdateRenewalQuoteDetailsRes(String JsonData) throws Exception {
		if (StringUtils.isBlank(JsonData)) {

			return JsonNodeFactory.instance.objectNode();
		}

		ObjectNode updateRenewalQuoteRes = (ObjectNode) mapper.readTree(JsonData);
		if (null != updateRenewalQuoteRes) {
			ArrayNode memberInfo = getArrayNode(updateRenewalQuoteRes, "memberInfo");
			ArrayNode encryptedMemberInfo = JsonNodeFactory.instance.arrayNode();

			if (!memberInfo.isEmpty() && null != memberInfo) {

				for (JsonNode node : memberInfo) {

					ObjectNode memberInfoNode = (ObjectNode) node;
					encryptFields(memberInfoNode, Arrays.asList("memberName"));
					encryptedMemberInfo.add(node);
				}
			}

			updateRenewalQuoteRes.set("memberInfo", encryptedMemberInfo);
		}
		return updateRenewalQuoteRes;
	}

	public ObjectNode encryptRenewalReq(String jsonData) {
		if (StringUtils.isBlank(jsonData)) {
			return JsonNodeFactory.instance.objectNode();
		}

		ObjectNode objectNode = JsonNodeFactory.instance.objectNode();

		try {
			objectNode = (ObjectNode) mapper.readTree(jsonData);

			if (null != objectNode) {

				String sourceSystem = null;
				if (objectNode.has("sourceSystem")) {

					sourceSystem = objectNode.get("sourceSystem").asText();
				}

				if (StringUtils.isNotBlank(sourceSystem) && objectNode.has("orderAnswer")) {

					ObjectNode orderAnswer = getObjectNode(objectNode, "orderAnswer");

					if (null != orderAnswer) {

						encryptFields(orderAnswer, Arrays.asList("customerDOB", "customerEmail", "customerMobile",
								"firstName", "lastName", "addressLine1"));

						objectNode.set("orderAnswer", orderAnswer);
						objectNode.put("isEncrypted", "Y");
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return objectNode;
	}

	public ObjectNode encryptRenewalDiscountUpsellReq(String jsonData) throws Exception {
		if (StringUtils.isBlank(jsonData)) {

			return JsonNodeFactory.instance.objectNode();
		}

		ObjectNode data = (ObjectNode) mapper.readTree(jsonData);

		if (null != data) {

			ArrayNode arrayData = getArrayNode(data, "data");

			ArrayNode encryptedArrayData = JsonNodeFactory.instance.arrayNode();

			if (!arrayData.isEmpty() && null != arrayData) {

				for (JsonNode node : arrayData) {

					ObjectNode discountData = (ObjectNode) node;
					encryptFields(discountData,
							Arrays.asList("Intermediator_Name", "Main_Member_Relationship", "Contact_Name",
									"Branch_Manager_Phone", "Email", "Name", "$zia_owner_assignment",
									"Branch_Manager_Mobile", "Intermediator_Email", "Sales_Manager_Phone",
									"Proposer_Contact_No", "Premia_Division_Name", "Renewal_Location", "Zone", ""));

					ObjectNode owner = getObjectNode(discountData, "Owner");
					encryptFields(owner, Arrays.asList("name", "email"));

					ObjectNode intermediary = getObjectNode(discountData, "Intermediary");
					encryptFields(intermediary, Arrays.asList("name"));

					ObjectNode modified_By = getObjectNode(discountData, "Modified_By");
					encryptFields(modified_By, Arrays.asList("name", "email"));

					ObjectNode created_By = getObjectNode(discountData, "Created_By");
					encryptFields(created_By, Arrays.asList("name", "email"));

					ObjectNode contact = getObjectNode(discountData, "Contact");
					encryptFields(contact, Arrays.asList("name"));

					discountData.set("Contact", contact);
					discountData.set("Created_By", created_By);
					discountData.set("Modified_By", modified_By);
					discountData.set("Intermediary", intermediary);

					encryptedArrayData.add(discountData);
				}
			}

			data.set("data", encryptedArrayData);
		}

		return data;
	}

	public ObjectNode getPaymentClientRequestEncrptDataPremia(String jsonData) throws Exception {

		logger.info("PIIEncryption.getPaymentClientRequestEncrptData(), jsonData :{}", jsonData);

		if (StringUtils.isNotBlank(jsonData)) {

			ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);

			if (null != objectNode) {

				ObjectNode instantBuyInfo = getObjectNode(objectNode, "instantBuyInfo");

				encryptFields(instantBuyInfo, Arrays.asList("firstName", "lastName", "email", "mobileNo", "dateOfBirth",
						"address1", "address2", "pincode"));

				objectNode.set("instantBuyInfo", instantBuyInfo);

				logger.info("PIIEncryption.getPaymentClientRequestEncrptData(), objectNode :{}", objectNode);
				return objectNode;

			} else {

				return JsonNodeFactory.instance.objectNode();
			}

		} else {

			return JsonNodeFactory.instance.objectNode();
		}
	}

	public ObjectNode getApprovalClientRequestEncrptDataPremia(String jsonData) throws Exception {

		logger.info("PIIEncryption.getApprovalClientRequestEncrptDataPremia(), jsonData :{}", jsonData);

		if (StringUtils.isNotBlank(jsonData)) {

			ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);

			if (null != objectNode) {

				ObjectNode objPolicyApprovalETT = getObjectNode(objectNode, "objPolicyApprovalETT");

				encryptFields(objPolicyApprovalETT, Arrays.asList("createdBy"));

				objectNode.set("objPolicyApprovalETT", objPolicyApprovalETT);

				logger.info("PIIEncryption.getApprovalClientRequestEncrptDataPremia(), objectNode :{}", objectNode);
				return objectNode;

			} else {

				return JsonNodeFactory.instance.objectNode();
			}

		} else {

			return JsonNodeFactory.instance.objectNode();
		}
	}

	public ObjectNode getEmiBancsEncryptRequest(String jsonData) throws Exception {

		logger.info("PIIEncryption.getEmiBancsRequest(), jsonData :{}", jsonData);

		if (StringUtils.isNotBlank(jsonData)) {

			ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);

			List<String> fieldsToEncrypt = Arrays.asList("customerDOB", "customerMobile", "customerMail");

			fieldsToEncrypt.forEach(field -> encryptAndSetField(objectNode, field));

			logger.info("PIIEncryption.getEmiBancsRequest(), objectNode :{}", objectNode);
			return objectNode;
		} else {

			return JsonNodeFactory.instance.objectNode();
		}
	}

	public ObjectNode getCancelEmiRestoreDataEncryptRequest(String jsonData) throws Exception {
		logger.info("PIIEncryption.getCancelEmiRestoreRequest(), jsonData :{}", jsonData);

		if (StringUtils.isNotBlank(jsonData)) {
			ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);

			List<String> fieldsToEncrypt = Arrays.asList("customerDOB", "customerMobile", "customerMail");
			fieldsToEncrypt.forEach(field -> encryptAndSetField(objectNode, field));

			if (objectNode.has("orderAnswer") && objectNode.get("orderAnswer").isObject()) {
				ObjectNode orderAnswerNode = (ObjectNode) objectNode.get("orderAnswer");

				encryptFields(orderAnswerNode, Arrays.asList("addressLine1"));

				if (orderAnswerNode.has("consent") && !orderAnswerNode.get("consent").isEmpty()) {
					ObjectNode consentNode = (ObjectNode) orderAnswerNode.get("consent");
					ObjectNode encryptedConsentNode = JsonNodeFactory.instance.objectNode();

					Iterator<Map.Entry<String, JsonNode>> fields = consentNode.fields();
					while (fields.hasNext()) {
						Map.Entry<String, JsonNode> entry = fields.next();
						String key = entry.getKey();
						JsonNode value = entry.getValue();

						if ("emiConsent".equals(key)) {
							encryptedConsentNode.set(key, value);
						} else {
							try {
								String encryptedKey = fieldEncrpt.encryptFieldStringAsBase64(key);
								encryptedConsentNode.set(encryptedKey, value);
								logger.info("Encrypted key: {} -> {}", key, encryptedKey);
							} catch (Exception e) {
								logger.error("Error encrypting consent key {}: {}", key, e.getMessage(), e);
							}
						}
					}
					logger.info("encryptedConsentNode :: {}",encryptedConsentNode);

					orderAnswerNode.set("consent", encryptedConsentNode);
				} else {
					logger.info("else");
				}
				objectNode.set("orderAnswer", orderAnswerNode);
			}

			logger.info("PIIEncryption.getCancelEmiRestoreRequest(), objectNode :{}", objectNode);
			return objectNode;
		} else {
			return JsonNodeFactory.instance.objectNode();
		}
	}

	public ObjectNode getZohoCallbackEncryptRequest(String jsonData) throws Exception {

		logger.info("PIIEncryption.getZohoCallbackEncryptRequest(), jsonData :{}", jsonData);

		if (StringUtils.isNotBlank(jsonData)) {

			ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);

			ArrayNode dataArrayNode = (ArrayNode) objectNode.get("data");

			ObjectNode dataObjNode = (ObjectNode) dataArrayNode.get(0);

			List<String> fieldsToEncrypt = Arrays.asList("Mobile", "Email", "mobile", "email");

			fieldsToEncrypt.forEach(field -> encryptAndSetField(dataObjNode, field));

			dataArrayNode.set(0, dataObjNode);

			logger.info("PIIEncryption.getZohoCallbackEncryptRequest(), objectNode :{}", objectNode);

			return objectNode;
		} else {

			return JsonNodeFactory.instance.objectNode();
		}
	}

	public String encryptOcrData(String response) {
		try {
			if (response.contains("BaseSyncAsyncResponse")) {

				return response;
			} else {
				JSONObject responseObj = new JSONObject(response);
				if (responseObj.has("baseSuccessResponse") && !responseObj.isNull("baseSuccessResponse")) {

					JSONObject baseSuccessResponse = responseObj.getJSONObject("baseSuccessResponse");
					if (baseSuccessResponse.has("responseMessage") && !baseSuccessResponse.isNull("responseMessage")) {

						baseSuccessResponse.put("responseMessage", getEncrptData(response));
					}
					return responseObj.toString();
				}
			}
		} catch (Exception e) {

			e.printStackTrace();
		}

		return response;
	}

	public String encryptOcrCallBackResponse(String uiCallBackResponse) {
		String res = uiCallBackResponse;

		AadhaarDetails encryptAadhaarDetails = new AadhaarDetails();
		try {

			BaseResponse baseResponse = mapper.readValue(uiCallBackResponse, BaseResponse.class);

			if (null != baseResponse && null != baseResponse.getAadhaarDetails()
					&& baseResponse.getStatusCode().equals("200")) {
				encryptAadhaarDetails
						.setAadhaarNumber(getEncrptData(baseResponse.getAadhaarDetails().getAadhaarNumber()));
				encryptAadhaarDetails
						.setAddressLine1(getEncrptData(baseResponse.getAadhaarDetails().getAddressLine1()));
				encryptAadhaarDetails
						.setAddressLine2(getEncrptData(baseResponse.getAadhaarDetails().getAddressLine2()));
				encryptAadhaarDetails.setCity(getEncrptData(baseResponse.getAadhaarDetails().getCity()));
				encryptAadhaarDetails.setDob(getEncrptData(baseResponse.getAadhaarDetails().getDob()));
				encryptAadhaarDetails.setGender(getEncrptData(baseResponse.getAadhaarDetails().getGender()));
				encryptAadhaarDetails.setName(getEncrptData(baseResponse.getAadhaarDetails().getName()));
				encryptAadhaarDetails.setPinCode(getEncrptData(baseResponse.getAadhaarDetails().getPinCode()));
				encryptAadhaarDetails.setState(getEncrptData(baseResponse.getAadhaarDetails().getState()));

				baseResponse.setAadhaarDetails(encryptAadhaarDetails);
				res = mapper.writeValueAsString(baseResponse);
			}
		} catch (Exception e) {

			e.printStackTrace();
		}

		return res;
	}

	@Autowired
	ObjectMapper obj;
}