package com.shi.purchase.bancs.util;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shi.purchase.bancs.apiDto.PolicyGenerationRoot;
import com.shi.purchase.bancs.entity.ProsalHistoryEntity;
import com.shi.purchase.bancs.policycreation.GenerateProsal;
import com.shi.purchase.bancs.repo.ProsalHistoryRepo;
import com.shi.purchase.controller.KafkaProducer;
import com.shi.purchase.renewal.service.BancsProposalForm;

@Component
public class AddonProduct {
	private static final Logger logger = LoggerFactory.getLogger(GenerateProsal.class);

	private KafkaProducer kafkaProducer;
	@Autowired
	CreateJsonAddonProdduct addonProductList;
	@Autowired
	BancsProposalForm proposalPDF;
	@Autowired
	ProsalHistoryRepo prosalHistoryRepo;
	
	@Autowired	
	private PIIEncryption piiEncryption;

	public AddonProduct(KafkaProducer kafkaProducer) {
		this.kafkaProducer = kafkaProducer;
	}

	public void sendAddonProductkafa(String proposalRequest, String member, String scrollNumber,
			PolicyGenerationRoot policReqObj) {

		logger.info("entering the add on products");

		ArrayList<String> addonRequestList = addonProductList.getAddOnrequest(proposalRequest, member, scrollNumber,
				policReqObj);

		for (String addonJson : addonRequestList) {
			try {
				logger.info("pdf generation request payload ==>{}", addonJson);

				JSONObject jsonAddOnObjs = new JSONObject(addonJson);

				JSONObject objPolicyEntryETT = jsonAddOnObjs.getJSONObject("objPolicyEntryETT");
				String productCode = objPolicyEntryETT.optString("baseProductcode", "");

				logger.info("AddonProduct.sendAddonProductkafa(), productCode :{}", productCode);

				if (!("HSSSSTD1HCSHIND1".equals(productCode) || "HSSSSTD1OUTPIND1".equals(productCode))) {

					JSONArray documents = objPolicyEntryETT.getJSONArray("riskInfo").getJSONObject(0)
							.getJSONArray("docList");
					JSONObject proposalFrom = new JSONObject();
					documents.clear();
					documents.put(proposalFrom);
				}

				logger.info("AddonProduct.sendAddonProductkafa(), addon clientRequest :{} ==>{}\n\n\n\n\n\n\n\n",
						jsonAddOnObjs);

				bancsPolicyCreation(jsonAddOnObjs.toString());
			}

			catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}

	public Set<String> bancsPolicyCreation(String request) throws JsonMappingException, JsonProcessingException {
		Set<String> response = new HashSet<>();
		try {
			String clientRequest = getEncryptData(request);
			ProsalHistoryEntity data = new ProsalHistoryEntity();
			data.setClientRequest(clientRequest);
			data.setCreatedDate(LocalDateTime.now());
			data.setUpdateDate(new java.sql.Date(new java.util.Date().getTime()));
			
			JSONObject parntEtt = new JSONObject(request);
			ObjectMapper mapper = new ObjectMapper();
			JsonNode node = mapper.readTree(request);

			data.setProductCode(parntEtt.get("productCode").toString());
			data.setProductType("");
			data.setQuoteId(parntEtt.get("quoteId").toString());
			data.setLeadId(Integer.toString(node.get("leadId").asInt()));
			data.setSourceSystem(parntEtt.get("sourceSystem").toString());
			JSONObject jsonObjs = new JSONObject(request);
			JSONObject policyETT = jsonObjs.getJSONObject("objPolicyEntryETT");
			String partyMemberCode = policyETT.get("partyMemberCode").toString();
			String Scrollnumber = policyETT.get("scrollNumber").toString();
			data.setScrollNumber(Scrollnumber);
			data.setProposeCode(partyMemberCode);
			// data.setProposerCode(apiresponse.getProposerCode());
			data.setRetryCount("1");
			Long ID = prosalHistoryRepo.save(data).getId();
			logger.info("create prosal id***" + ID);

			response = kafkaProducer.getPolicy(String.valueOf(ID));

		} catch (InterruptedException e) {

			logger.error("Bancs Issuepolicy Process Error: {}", e.getMessage());
			e.printStackTrace();
		}
		return response;
	}
	
	private String getEncryptData(String clientRequest) {
		
		logger.info("AddonProduct.getEncryptData(), clientRequest :{}",clientRequest);
		
		try {
			
			ObjectNode objectNode = piiEncryption.getGenerateProposalClientRequestEncrptData(clientRequest);
			return objectNode.toString();
		} catch (Exception ex) {
			logger.error("AddonProduct.getEncryptData(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return clientRequest;
		}
	}
}
