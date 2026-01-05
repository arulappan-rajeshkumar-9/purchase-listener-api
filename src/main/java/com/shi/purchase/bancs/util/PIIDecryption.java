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
import com.shi.purchase.bancs.ocr.pojo.AadhaarDetails;
import com.shi.purchase.bancs.ocr.pojo.BaseResponse;
import com.starhealth.encryption.service.FieldEncryptionService;

@Component
public class PIIDecryption {

	private static final Logger logger = LoggerFactory.getLogger(PIIDecryption.class);

	private ObjectMapper mapper = new ObjectMapper();

	@Autowired
	private FieldEncryptionService fieldEncrpt;

	public ObjectNode getPaymentClientRequestDecrptData(String jsonData) throws Exception {

		logger.info("PIIDecryption.getPaymentClientRequestDecrptData(), jsonData :{}", jsonData);

		if (StringUtils.isNotBlank(jsonData)) {

			ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);

			List<String> fieldsToDecrypt = Arrays.asList("address1", "address2", "createdBy", "dateOfBirth", "email",
					"firstName", "lasttName", "mobileNo");

			fieldsToDecrypt.forEach(field -> decryptAndSetField(objectNode, field));

			logger.info("PIIDecryption.getPaymentClientRequestDecrptData(), objectNode :{}", objectNode);

			return objectNode;
		} else {

			return JsonNodeFactory.instance.objectNode();
		}
	}

	public ObjectNode getPartyDetailsCoreRequestDecrptData(String jsonData) throws Exception {

		logger.info("PIIDecryption.getPartyDetailsCoreRequestDecrptData(), jsonData :{}", jsonData);

		if (StringUtils.isNotBlank(jsonData)) {

			ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);

			List<String> fieldsToDecrypt = Arrays.asList("firstName", "middleName", "lastName", "dateOfBirth");

			fieldsToDecrypt.forEach(field -> decryptAndSetField(objectNode, field));

			if (objectNode.has("partyAddress") && objectNode.get("partyAddress").isArray()) {

				ArrayNode arrayNode = (ArrayNode) objectNode.get("partyAddress");

				ArrayNode encryptedArrayNode = JsonNodeFactory.instance.arrayNode();

				List<String> fieldsToEncrypt = Arrays.asList("address1", "address2", "address3", "mobileNo", "eMailId");

				for (JsonNode node : arrayNode) {

					ObjectNode object = (ObjectNode) node;

					fieldsToEncrypt.forEach(field -> decryptAndSetField(object, field));

					encryptedArrayNode.add(object);
				}

				objectNode.set("partyAddress", encryptedArrayNode);
			}

			logger.info("PIIDecryption.getPartyDetailsCoreRequestDecrptData(), objectNode :{}", jsonData);
			return objectNode;
		} else {

			return JsonNodeFactory.instance.objectNode();
		}
	}

	public ObjectNode getGenerateProposalClientRequestDecrptData(String jsonData) throws Exception {
//		logger.info("PIIDecryption.getGenerateProposalClientRequestDecrptData(), jsonData :{}", jsonData);

		if (StringUtils.isBlank(jsonData)) {
			return JsonNodeFactory.instance.objectNode();
		}

		ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);
		ObjectNode objPolicyEntryETT = getObjectNode(objectNode, "objPolicyEntryETT");

		if (objPolicyEntryETT != null) {
			// Decrypt ckycDetails.requestData
			ObjectNode requestData = getObjectNode(objPolicyEntryETT, "ckycDetails", "requestData");
			if (requestData != null) {
				decrptFields(requestData, Arrays.asList("dob"));

				decrptNestedFields(requestData, "currentAddr", Arrays.asList("line1", "line2", "line3"));
				decrptNestedFields(requestData, "fatherOrSpouseDetails",
						Arrays.asList("firstName", "lastName", "middleName"));
				decrptNestedFields(requestData, "insuredDetails", Arrays.asList("firstName", "lastName", "middleName"));
				decrptNestedFields(requestData, "motherDetails", Arrays.asList("firstName", "lastName", "middleName"));
				decrptNestedFields(requestData, "permanentAddr", Arrays.asList("line1", "line2", "line3"));

				setNestedObject(objPolicyEntryETT, "ckycDetails", "requestData", requestData);
			}

			// Decrypt arrays
			decrptArrayFields(objPolicyEntryETT, "physicianDtls",
					Arrays.asList("physicianAddress", "physicianMobile", "physicianName", "physicianPhone"));
			decrptArrayFields(objPolicyEntryETT, "proposerNominee",
					Arrays.asList("appointeeAge", "appointeeDOB", "appointeeName", "nomineeDob", "nomineeName"));
			decrptArrayFields(objPolicyEntryETT, "riskInfo",
					Arrays.asList("dateOfBirth", "insuredName", "proposalAnswers"));
			decryptRiskInfoDetails(objPolicyEntryETT);

			// Decrypt nested object
			decrptNestedFields(objPolicyEntryETT, "proposerBank", Arrays.asList("accountNo", "nameAsPerBank"));

			// Decrypt top-level fields
			decrptFields(objPolicyEntryETT,
					Arrays.asList("aadharCard", "aadharEnrollmentNo", "address1", "address2", "address3", "ckycNumber",
							"dateOfBirth", "firstName", "lastName", "mailId", "mobileNo", "panNo", "resiAddres1",
							"resiAddres2", "resiAddres3"));

			objectNode.set("objPolicyEntryETT", objPolicyEntryETT);
		}

		// Encrypt proposalAnswers
		decrptNestedFields(objectNode, "proposalAnswers",
				Arrays.asList("mother", "customerDob", "firstName", "nomineeDetails", "customerFirstName",
						"aadharcardNumber", "lastName", "father", "customerMiddleName", "accountNo", "customerLastName",
						"email", "address", "panNo", "mobile", "dateOfBirth", "myself", "spouse", "assigneeName",
						"surfirstName", "middleName", "surcustomerFirstName", "resiAddress"));

		logger.info("PIIDecryption.getGenerateProposalClientRequestDecrptData(), objectNode :{}", objectNode);
		return objectNode;
	}

	public ObjectNode getGenerateProposalCoreRequestDecrptData(String jsonData) throws Exception {
		logger.info("PIIDecryption.getGenerateProposalCoreRequestDecrptData(), jsonData :{}", jsonData);

		if (StringUtils.isBlank(jsonData)) {
			return JsonNodeFactory.instance.objectNode();
		}

		ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);

		// Handle proposerDetails
		ObjectNode proposerDetails = getObjectNode(objectNode, "proposerDetails");
		if (proposerDetails != null) {
			decrptFields(proposerDetails, Arrays.asList("firstName", "dateOfBirth"));

			ObjectNode partyProperty = getObjectNode(proposerDetails, "partyProperty");
			if (partyProperty != null) {
				decrptSimpleProperties(partyProperty);
				decrptMultiSetProperties(partyProperty);
				proposerDetails.set("partyProperty", partyProperty);
			}

			decrptArrayFields(proposerDetails, "partyAddress",
					Arrays.asList("address1", "address2", "address3", "mobileNo", "eMailId"));

			objectNode.set("proposerDetails", proposerDetails);
		}

		// Handle policyProperty
		ObjectNode policyProperty = getObjectNode(objectNode, "policyProperty");
		if (policyProperty != null) {
			decrptMultiSetProperties(policyProperty);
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
					decrptFields(memberDetails, Arrays.asList("firstName", "lastName", "dateOfBirth"));

					ObjectNode riskPartyProperty = getObjectNode(memberDetails, "partyProperty");
					if (riskPartyProperty != null) {
						decrptSimpleProperties(riskPartyProperty);
					}
				}

				// Encrypt riskProperty
				ObjectNode riskProperty = getObjectNode(riskDetailNode, "riskProperty");
				if (riskProperty != null) {

					decrptSimpleProperties(riskProperty);
					decrptMultiSetProperties(riskProperty);
				}

				newRiskDetails.add(riskDetailNode);
			}

			objectNode.set("riskDetails", newRiskDetails);
		}

		return objectNode;
	}

	public ObjectNode getGenerateProposalCoreResponseDecrptData(String jsonData) throws Exception {
		logger.info("PIIDecryption.getGenerateProposalCoreResponseDecrptData(), jsonData :{}", jsonData);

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
				decrptFields(memberInfoNode, Arrays.asList("memberName"));
				newMemberInfos.add(memberInfoNode);
			}
			objectNode.set("memberInfo", newMemberInfos);
		}

		return objectNode;
	}

	public ObjectNode getCkycDetailsRequestDecrptData(String jsonData) throws Exception {
		logger.info("PIIDecryption.getCkycDetailsRequestDecrptData(), jsonData :{}", jsonData);

		if (StringUtils.isBlank(jsonData)) {
			return JsonNodeFactory.instance.objectNode();
		}

		ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);

		ObjectNode requestData = getObjectNode(objectNode, "requestData");
		if (requestData != null) {

			decrptFields(requestData, Arrays.asList("dob"));
			decrptNestedFields(requestData, "motherName", Arrays.asList("lName", "fName", "mName"));
			decrptNestedFields(requestData, "currentAddress", Arrays.asList("line1", "line2", "line3"));
			decrptNestedFields(requestData, "fatherOrSpouse", Arrays.asList("lName", "fName", "mName"));
			decrptNestedFields(requestData, "name", Arrays.asList("lName", "fName", "mName"));
			decrptNestedFields(requestData, "permanentAddress", Arrays.asList("line1", "line2", "line3"));
		}

		return objectNode;
	}

	public ObjectNode getCkycOtpRequestDecryptData(String jsonData) throws Exception {
		logger.info("PIIDecryption.getCkycOtpRequestDecryptData(), jsonData :{}", jsonData);

		if (StringUtils.isBlank(jsonData)) {
			return JsonNodeFactory.instance.objectNode();
		}

		ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);

		ObjectNode requestData = getObjectNode(objectNode, "requestData");
		if (requestData != null) {

			decrptFields(requestData, Arrays.asList("dob", "mobileNumber", "ckycNumber"));
		} else {

			List<String> fieldsToDecrypt = Arrays.asList("dob", "panno", "mobileNumber", "ckycnumber");

			fieldsToDecrypt.forEach(field -> decryptAndSetField(objectNode, field));
		}

		return objectNode;
	}
	
	public ObjectNode getCkycResponseDecryptData(String jsonData) throws Exception {		
		logger.info("PIIDecryption.getCkycResponseDecryptData(), jsonData :{}", jsonData);

		if (StringUtils.isBlank(jsonData)) {
			return JsonNodeFactory.instance.objectNode();
		}

		ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);

		ObjectNode requestData = getObjectNode(objectNode, "CKYCDetails");
		if (requestData != null) {
			
			decrptNestedFields(requestData, "accountDetails", Arrays.asList("ckycNumber"));
			decrptNestedFields(requestData, "personalDetails", Arrays.asList("gender", "PANorFORM60", "dob"));
		}
		
		ObjectNode personalDetails = getObjectNode(requestData, "personalDetails", "motherName");
		if (personalDetails != null) {
			
			decrptFields(personalDetails, Arrays.asList("lName", "fName", "mName"));
		}
		
		ObjectNode contactDetails = getObjectNode(requestData, "personalDetails", "contactDetails");
		if (contactDetails != null) {
			
			decrptFields(contactDetails, Arrays.asList("residentTelNumber", "mobile", "email", "officeTelNumber"));
		}
		
		ObjectNode currentAddress = getObjectNode(requestData, "personalDetails", "currentAddress");
		if (currentAddress != null) {
			
			decrptFields(currentAddress, Arrays.asList("line1", "line2", "line3"));
		}
		
		ObjectNode fatherOrSpouse = getObjectNode(requestData, "personalDetails", "fatherOrSpouse");
		if (fatherOrSpouse != null) {
			
			decrptFields(fatherOrSpouse, Arrays.asList("lName", "fName", "mName"));
		}
		
		ObjectNode name = getObjectNode(requestData, "personalDetails", "name");
		if (name != null) {
			
			decrptFields(name, Arrays.asList("lName", "fName", "mName"));
		}
		
		ObjectNode identityAddress = getObjectNode(requestData, "personalDetails", "identityAddress");
		if (identityAddress != null) {
			
			decrptFields(identityAddress, Arrays.asList("line1", "line2", "line3"));
		}

		return objectNode;
	}
	
	public ObjectNode getCkycCoreResponseDecryptData(String jsonData) throws Exception {
		logger.info("PIIDecryption.getCkycCoreResponseDecryptData(), jsonData :{}", jsonData);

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
					
					decrptNestedFields(requestData, "accountDetails", Arrays.asList("ckycNumber"));
					decrptNestedFields(requestData, "personalDetails", Arrays.asList("gender", "PANorFORM60", "dob"));
				}
				
				ObjectNode personalDetails = getObjectNode(requestData, "personalDetails", "motherName");
				if (personalDetails != null) {
					
					decrptFields(personalDetails, Arrays.asList("lName", "fName", "mName"));
				}
				
				ObjectNode contactDetails = getObjectNode(requestData, "personalDetails", "contactDetails");
				if (contactDetails != null) {
					
					decrptFields(contactDetails, Arrays.asList("residentTelNumber", "mobile", "email", "officeTelNumber"));
				}
				
				ObjectNode currentAddress = getObjectNode(requestData, "personalDetails", "currentAddress");
				if (currentAddress != null) {
					
					decrptFields(currentAddress, Arrays.asList("line1", "line2", "line3"));
				}
				
				ObjectNode fatherOrSpouse = getObjectNode(requestData, "personalDetails", "fatherOrSpouse");
				if (fatherOrSpouse != null) {
					
					decrptFields(fatherOrSpouse, Arrays.asList("lName", "fName", "mName"));
				}
				
				ObjectNode name = getObjectNode(requestData, "personalDetails", "name");
				if (name != null) {
					
					decrptFields(name, Arrays.asList("lName", "fName", "mName"));
				}
				
				ObjectNode identityAddress = getObjectNode(requestData, "personalDetails", "identityAddress");
				if (identityAddress != null) {
					
					decrptFields(identityAddress, Arrays.asList("line1", "line2", "line3"));
				}
				
				ObjectNode kycVerification = getObjectNode(requestData, "personalDetails", "kycVerification");
				if (kycVerification != null) {
					
					decrptFields(kycVerification, Arrays.asList("name"));
				}
				
				newResults.add(resultObjectNode);
			}
			
			objectNode.set("results", newResults);
		}

		return objectNode;
	}
	
	public ObjectNode getPaymentHistoryLogDecrptData(String jsonData) throws Exception {

		logger.info("PIIDecryption.getPaymentHistoryLogDecrptData(), jsonData :{}", jsonData);

		if (StringUtils.isBlank(jsonData)) {
			return JsonNodeFactory.instance.objectNode();
		}

		ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);

		ObjectNode requestData = getObjectNode(objectNode, "instantBuyInfo");
		if (requestData != null) {
			decrptFields(requestData, Arrays.asList("lastName", "email", "address2", "address1", "dateOfBirth",
					"mobileNo", "firstName", "createdBy"));
		}

		return objectNode;
	}

	public String getDecrptData(String jsonData) throws Exception {
		logger.info("PIIDecryption.getDecrptData(), jsonData :{}", jsonData);

		if (StringUtils.isBlank(jsonData)) {
			return "";
		}

		return fieldEncrpt.decryptFieldString(jsonData);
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

	private ArrayNode getArrayNode(ObjectNode parent, String fieldName) {
		JsonNode node = parent.get(fieldName);
		return (node != null && node.isArray()) ? (ArrayNode) node : null;
	}

	private void decrptFields(ObjectNode node, List<String> fields) {
		fields.forEach(field -> decryptAndSetField(node, field));
	}

	private void decrptNestedFields(ObjectNode parent, String fieldName, List<String> fields) {
		ObjectNode child = getObjectNode(parent, fieldName);
		if (child != null) {
			decrptFields(child, fields);
			parent.set(fieldName, child);
		}
	}

	private void decrptArrayFields(ObjectNode parent, String arrayField, List<String> fields) {
		ArrayNode array = getArrayNode(parent, arrayField);
		if (array != null) {
			for (JsonNode item : array) {
				if (item.isObject()) {
					decrptFields((ObjectNode) item, fields);
				}
			}
			parent.set(arrayField, array);
		}
	}

	private void decrptSimpleProperties(ObjectNode partyProperty) throws Exception {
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

				attribute.put("paramValue", fieldEncrpt.decryptFieldString(attribute.get("paramValue").asText()));
			}

			updatedProperties.add(attribute);
		}

		partyProperty.set("simpleProperty", updatedProperties);
	}

	private void decrptMultiSetProperties(ObjectNode partyProperty) throws Exception {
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

						propNode.put("paramValue", fieldEncrpt.decryptFieldString(propNode.get("paramValue").asText()));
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

	private void decryptAndSetField(ObjectNode objectNode, String field) {

//		logger.info("PIIDecryption.decryptAndSetField(), objectNode :{} - field :{}", objectNode, field);

		if (objectNode.has(field) && StringUtils.isNotBlank(objectNode.get(field).asText())
				&& "null" != objectNode.get(field).asText()) {

			String fieldName = objectNode.get(field).asText();
//			logger.info("PIIDecryption.decryptAndSetField(), fieldName :{}", fieldName);
			try {

				objectNode.put(field, fieldEncrpt.decryptFieldString(fieldName));
			} catch (Exception e) {

				logger.info("PIIDecryption.decryptAndSetField(), message :{} - strackTrack :{}", e.getMessage(),
						e.getStackTrace());
				e.printStackTrace();
			}

//			logger.info("PIIDecryption.decryptAndSetField(), final objectNode :{}", objectNode);
		}
	}

	private void decryptRiskInfoDetails(ObjectNode objectNode) throws Exception {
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
							fieldEncrpt.decryptFieldString(portabilityDetail.get("panNo").asText()));
				}
				if (portabilityDetail.has("prePolicyNo")
						&& StringUtils.isNotBlank(portabilityDetail.get("prePolicyNo").asText())) {

					portabilityDetail.put("prePolicyNo",
							fieldEncrpt.decryptFieldString(portabilityDetail.get("prePolicyNo").asText()));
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

						policyNode.put("policyNo", fieldEncrpt.decryptFieldString(policyNoNode.asText()));
					}

					updatedPolicies.add(policyNode);
				}

				riskInfoNode.set("detailsOfPrevPolicy", updatedPolicies);
			}

			updatedRiskInfos.add(riskInfoNode);
		}

		objectNode.set("riskInfo", updatedRiskInfos);
	}

	public ObjectNode getUWRequestDecryptData(String jsonData) throws Exception {

		if (StringUtils.isBlank(jsonData)) {

			return JsonNodeFactory.instance.objectNode();
		}

		ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);
		ObjectNode data = getObjectNode(objectNode, "data");
		if (data != null) {
			decrptFields(data, Arrays.asList("ADDRESS", "DOB"));
		}

		return objectNode;
	}

	public ObjectNode decryptUpdateRenewalQuoteDetailReq(String jsonData) throws Exception {

		logger.info("PIIEncryption.getUpdateRenewalQuoteDetailEncrptData(), jsonData :{}", jsonData);

		if (StringUtils.isBlank(jsonData)) {
			return JsonNodeFactory.instance.objectNode();
		}

		ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);
		ObjectNode proposerDetails = getObjectNode(objectNode, "proposerDetails");

		if (null != proposerDetails) {

			decrptFields(proposerDetails, Arrays.asList("firstName", "middleName", "lastName", "dateOfBirth"));

			ObjectNode partyProperty = getObjectNode(proposerDetails, "partyProperty");
			if (partyProperty != null) {
				decrptSimpleProperties(partyProperty);
				decrptMultiSetProperties(partyProperty);
				proposerDetails.set("partyProperty", partyProperty);
			}

			decrptArrayFields(proposerDetails, "partyAddress", Arrays.asList("address1", "address2", "address3",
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
					decrptFields(memberDetails, Arrays.asList("firstName", "lastName", "dateOfBirth"));

					ObjectNode insuredDetailProperty = getObjectNode(memberDetails, "partyProperty");
					if (insuredDetailProperty != null) {
						decrptSimpleProperties(insuredDetailProperty);
					}
				}

				newinsuredDetails.add(insuredDetailNode);
			}

			objectNode.set("insuredDetails", newinsuredDetails);
		}

		ObjectNode renewalQuoteProperty = getObjectNode(objectNode, "renewalQuoteProperty");

		if (null != renewalQuoteProperty) {

			decrptMultiSetProperties(renewalQuoteProperty);

			objectNode.set("renewalQuoteProperty", renewalQuoteProperty);
		}

		return objectNode;
	}

	public ObjectNode decryptUpdateRenewalQuoteDetailsRes(String JsonData) throws Exception {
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
					decrptFields(memberInfoNode, Arrays.asList("memberName"));
					encryptedMemberInfo.add(node);
				}
			}

			updateRenewalQuoteRes.set("memberInfo", encryptedMemberInfo);
		}
		return updateRenewalQuoteRes;
	}

	public ObjectNode decryptRenewalReq(String jsonData) {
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

						decrptFields(orderAnswer, Arrays.asList("customerDOB", "customerEmail", "customerMobile",
								"firstName", "lastName", "addressLine1"));

						objectNode.set("orderAnswer", orderAnswer);
						objectNode.put("isEncrypted", "N");
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return objectNode;
	}

	public ObjectNode decryptRenewalDiscountUpsellReq(String jsonData) throws Exception {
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
					decrptFields(discountData,
							Arrays.asList("Intermediator_Name", "Main_Member_Relationship", "Contact_Name",
									"Branch_Manager_Phone", "Email", "Name", "$zia_owner_assignment",
									"Branch_Manager_Mobile", "Intermediator_Email", "Sales_Manager_Phone",
									"Proposer_Contact_No", "Premia_Division_Name", "Renewal_Location", "Zone", ""));

					ObjectNode owner = getObjectNode(discountData, "Owner");
					decrptFields(owner, Arrays.asList("name", "email"));

					ObjectNode intermediary = getObjectNode(discountData, "Intermediary");
					decrptFields(intermediary, Arrays.asList("name"));

					ObjectNode modified_By = getObjectNode(discountData, "Modified_By");
					decrptFields(modified_By, Arrays.asList("name", "email"));

					ObjectNode created_By = getObjectNode(discountData, "Created_By");
					decrptFields(created_By, Arrays.asList("name", "email"));

					ObjectNode contact = getObjectNode(discountData, "Contact");
					decrptFields(contact, Arrays.asList("name"));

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

	public ObjectNode getPaymentClientRequestDecrptDataPremia(String jsonData) throws Exception {

		logger.info("PIIDecryption.getPaymentClientRequestDecrptData(), jsonData :{}", jsonData);

		if (StringUtils.isNotBlank(jsonData)) {

			ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);

			if (null != objectNode) {

				ObjectNode instantBuyInfo = getObjectNode(objectNode, "instantBuyInfo");

				decrptFields(instantBuyInfo, Arrays.asList("firstName", "lastName", "email", "mobileNo", "dateOfBirth",
						"address1", "address2", "pincode"));

				objectNode.set("instantBuyInfo", instantBuyInfo);

				logger.info("PIIDecryption.getPaymentClientRequestDecrptData(), objectNode :{}", objectNode);
				return objectNode;

			} else {

				return JsonNodeFactory.instance.objectNode();
			}

		} else {

			return JsonNodeFactory.instance.objectNode();
		}
	}

	public ObjectNode getApprovalClientRequestDecryptDataPremia(String jsonData) throws Exception {

		logger.info("PIIDecryption.getApprovalClientRequestDecryptDataPremia(), jsonData :{}", jsonData);

		if (StringUtils.isNotBlank(jsonData)) {

			ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);

			if (null != objectNode) {

				ObjectNode objPolicyApprovalETT = getObjectNode(objectNode, "objPolicyApprovalETT");

				decrptFields(objPolicyApprovalETT, Arrays.asList("createdBy"));

				objectNode.set("objPolicyApprovalETT", objPolicyApprovalETT);

				logger.info("PIIDecryption.getApprovalClientRequestDecryptDataPremia(), objectNode :{}", objectNode);
				return objectNode;

			} else {

				return JsonNodeFactory.instance.objectNode();
			}

		} else {

			return JsonNodeFactory.instance.objectNode();
		}
	}

	public ObjectNode getEmiBancsDecryptRequest(String jsonData) throws Exception {

		logger.info("PIIDecryption.getEmiBancsDecryptRequest(), jsonData :{}", jsonData);

		if (StringUtils.isNotBlank(jsonData)) {

			ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);

			List<String> fieldsToDecrypt = Arrays.asList("customerDOB", "customerMobile", "customerMail");

			fieldsToDecrypt.forEach(field -> decryptAndSetField(objectNode, field));

			logger.info("PIIDecryption.getEmiBancsDecryptRequest(), objectNode :{}", objectNode);

			return objectNode;
		} else {

			return JsonNodeFactory.instance.objectNode();
		}
	}

	public ObjectNode getZohoCallbackRequestDecryptRequest(String jsonData) throws Exception {

		logger.info("PIIDecryption.getZohoCallbackRequestDecryptRequest(), jsonData :{}", jsonData);

		if (StringUtils.isNotBlank(jsonData)) {

			ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);

			ArrayNode dataArrayNode = (ArrayNode) objectNode.get("data");

			ObjectNode dataObjNode = (ObjectNode) dataArrayNode.get(0);

			List<String> fieldsToDecrypt = Arrays.asList("Mobile", "Email", "mobile", "email");

			fieldsToDecrypt.forEach(field -> decryptAndSetField(dataObjNode, field));

			dataArrayNode.set(0, dataObjNode);

			logger.info("PIIDecryption.getZohoCallbackRequestDecryptRequest(), objectNode :{}", objectNode);

			return objectNode;
		} else {

			return JsonNodeFactory.instance.objectNode();
		}
	}

	public ObjectNode getCancelEmiRestoreDataDecryptRequest(String jsonData) throws Exception {

		logger.info("PIIDecryption.getCancelEmiRestoreDataDecryptRequest(), jsonData :{}", jsonData);

		if (StringUtils.isNotBlank(jsonData)) {

			ObjectNode objectNode = (ObjectNode) mapper.readTree(jsonData);

			List<String> fieldsToDecrypt = Arrays.asList("customerDOB", "customerMobile", "customerMail");

			fieldsToDecrypt.forEach(field -> decryptAndSetField(objectNode, field));

			if (objectNode.has("orderAnswer") && objectNode.get("orderAnswer").isObject()) {
				ObjectNode orderAnswerNode = (ObjectNode) objectNode.get("orderAnswer");

				decrptFields(orderAnswerNode, Arrays.asList("addressLine1"));

				if (orderAnswerNode.has("consent") && !orderAnswerNode.get("consent").isEmpty()) {
					ObjectNode consentNode = (ObjectNode) orderAnswerNode.get("consent");
					ObjectNode decryptedConsentNode = JsonNodeFactory.instance.objectNode();

					Iterator<Map.Entry<String, JsonNode>> fields = consentNode.fields();
					while (fields.hasNext()) {
						Map.Entry<String, JsonNode> entry = fields.next();
						String key = entry.getKey();
						JsonNode value = entry.getValue();

						if ("emiConsent".equals(key)) {
							decryptedConsentNode.set(key, value);
						} else {
							try {
								String decryptedKey = fieldEncrpt.decryptFieldString(key);
								decryptedConsentNode.set(decryptedKey, value);
								logger.info("decrypted key: {} -> {}", key, decryptedKey);
							} catch (Exception e) {
								logger.error("Error decrypting consent key {}: {}", key, e.getMessage(), e);
							}
						}
					}
					logger.info("decryptedConsentNode :: {}",decryptedConsentNode);

					orderAnswerNode.set("consent", decryptedConsentNode);
				} else {
					logger.info("else");
				}
				
				objectNode.set("orderAnswer", orderAnswerNode);
			}

			logger.info("PIIDecryption.getCancelEmiRestoreDataDecryptRequest(), objectNode :{}", objectNode);

			return objectNode;
		} else {

			return JsonNodeFactory.instance.objectNode();
		}
	}

	public String decryptOcrData(String response) {
		try {
			if (response.contains("BaseSyncAsyncResponse")) {

				return response;
			} else {
				JSONObject responseObj = new JSONObject(response);
				if (responseObj.has("baseSuccessResponse") && !responseObj.isNull("baseSuccessResponse")) {

					JSONObject baseSuccessResponse = responseObj.getJSONObject("baseSuccessResponse");
					if (baseSuccessResponse.has("responseMessage") && !baseSuccessResponse.isNull("responseMessage")) {

						baseSuccessResponse.put("responseMessage", getDecrptData(response));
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
						.setAadhaarNumber(getDecrptData(baseResponse.getAadhaarDetails().getAadhaarNumber()));
				encryptAadhaarDetails
						.setAddressLine1(getDecrptData(baseResponse.getAadhaarDetails().getAddressLine1()));
				encryptAadhaarDetails
						.setAddressLine2(getDecrptData(baseResponse.getAadhaarDetails().getAddressLine2()));
				encryptAadhaarDetails.setCity(getDecrptData(baseResponse.getAadhaarDetails().getCity()));
				encryptAadhaarDetails.setDob(getDecrptData(baseResponse.getAadhaarDetails().getDob()));
				encryptAadhaarDetails.setGender(getDecrptData(baseResponse.getAadhaarDetails().getGender()));
				encryptAadhaarDetails.setName(getDecrptData(baseResponse.getAadhaarDetails().getName()));
				encryptAadhaarDetails.setPinCode(getDecrptData(baseResponse.getAadhaarDetails().getPinCode()));
				encryptAadhaarDetails.setState(getDecrptData(baseResponse.getAadhaarDetails().getState()));

				baseResponse.setAadhaarDetails(encryptAadhaarDetails);
				res = mapper.writeValueAsString(baseResponse);
			}
		} catch (Exception e) {

			e.printStackTrace();
		}

		return res;
	}
}
