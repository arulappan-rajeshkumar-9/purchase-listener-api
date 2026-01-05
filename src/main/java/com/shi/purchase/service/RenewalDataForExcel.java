package com.shi.purchase.service;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.model.entity.PaymentRequestURLGenerate;
import com.shi.purchase.renewal.pojo.CRMRenewalBaNCSVO;
import com.shi.purchase.repo.PayURLRepo;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class RenewalDataForExcel {
	
	@Autowired
	private PayURLRepo payURLRepo;
	
	private ObjectMapper mapper = new ObjectMapper();


	public void getproposalStatusRenewal(ArrayNode arrayNode, CRMRenewalBaNCSVO crmRenewalBaNCSVO, JsonNode bancsResponse)
	{
		ObjectNode proposalStatus = JsonNodeFactory.instance.objectNode();
		try 
		{
			String leadId = "", proposerNumber = "" , policyNumber = "", branchCode = "", category = "Renewal", workflow = "", journey = "Online", premiumCollected = "",
					premiumReceipted = "", collectionDate = "", policyStatus = "", policyStatus1 = "", policyStatus2 = "", policyStatus3 = "", policyStatus4 = "",
					refund = "", verified = "" , remark = "" ,policyConvertedDate = "" ;
			
			JSONObject obj = new JSONObject(crmRenewalBaNCSVO.getPolicyRenewalReq());
			leadId = checkObj(obj , "leadId");
			proposerNumber = crmRenewalBaNCSVO.getProposalNumber();
			premiumCollected = collectedPremium(crmRenewalBaNCSVO);
			
			if(crmRenewalBaNCSVO.getApiMessage().contains("Underwriter") || crmRenewalBaNCSVO.getApiMessage().contains("NSTP")
					|| crmRenewalBaNCSVO.getApiMessage().contains("MUL") )
			{
				workflow = "NSTP";
			}
			else 
			{
				workflow = "STP";
			}
			
			if(bancsResponse.has("proposalMERStatus") && StringUtils.isNotBlank(bancsResponse.get("proposalMERStatus").asText())) {
				
				String merStatus = bancsResponse.get("proposalMERStatus").asText();
				if(StringUtils.isNotBlank(merStatus) && merStatus.contains("MER"))
				{
					workflow = "NSTP";
				}
					
			}
			
			String receipt = crmRenewalBaNCSVO.getReceiptNumber();
			if(StringUtils.isNotBlank(receipt))
			{
				String rv[] = receipt.split("/");
				branchCode = rv[0];
			}
			else
			{
				PaymentRequestURLGenerate details = payURLRepo.findByAllquoteId(crmRenewalBaNCSVO.getQuoteId());
				branchCode = details.getDivnCode();
			}
			
			if (bancsResponse.has("totalCollectedAmount") && StringUtils.isNotBlank(bancsResponse.get("totalCollectedAmount").asText())) {
				
				premiumReceipted = bancsResponse.get("totalCollectedAmount").asText();
			}
			
			if (bancsResponse.has("collectionDate") && StringUtils.isNotBlank(bancsResponse.get("collectionDate").asText())) {
				
				collectionDate = bancsResponse.get("collectionDate").asText();
			}
			
			if (bancsResponse.has("policyNumber") && StringUtils.isNotBlank(bancsResponse.get("policyNumber").asText()) && bancsResponse.has("policyConvertedDate") && StringUtils.isNotBlank(bancsResponse.get("policyConvertedDate").asText())) {
				
				policyNumber = bancsResponse.get("policyNumber").asText();
				policyConvertedDate = bancsResponse.get("policyConvertedDate").asText();
				
				policyStatus = "Policy Issued";
			}  else {
				
				if (bancsResponse.has("policyStatus") && StringUtils.isNotBlank(bancsResponse.get("policyStatus").asText())) {
					
					if ("REJECTED APPLICATION".equals(bancsResponse.get("policyStatus").asText())) {
						
						policyStatus = "Rejected";
					} else if("DRAFT APPLICATION".equals(bancsResponse.get("policyStatus").asText())) {
						
						policyStatus = "Query";
					}
				} 
				remark = crmRenewalBaNCSVO.getApiMessage();
			}
			
			if (!"Policy Issued".equals(policyStatus)) {
				
				if(bancsResponse.has("policyStatus") && StringUtils.isNotBlank(bancsResponse.get("policyStatus").asText())) {
					
					policyStatus1 = bancsResponse.get("policyStatus").asText();
				}
				
				if(bancsResponse.has("proposalSubStatus") && StringUtils.isNotBlank(bancsResponse.get("proposalSubStatus").asText())) {
					
					policyStatus2 = bancsResponse.get("proposalSubStatus").asText();
				}
				
				if(bancsResponse.has("approvalWorkflowStatus") && StringUtils.isNotBlank(bancsResponse.get("approvalWorkflowStatus").asText())) {
					
					policyStatus3 = bancsResponse.get("approvalWorkflowStatus").asText();
				}
				
				if(bancsResponse.has("approvalWorkflowRemarks") && StringUtils.isNotBlank(bancsResponse.get("approvalWorkflowRemarks").asText())) {
					
					policyStatus4 = bancsResponse.get("approvalWorkflowRemarks").asText();
				}
				
				if (bancsResponse.has("policyNumber") && StringUtils.isBlank(bancsResponse.get("policyNumber").asText()) && bancsResponse.has("policyConvertedDate") && StringUtils.isBlank(bancsResponse.get("policyConvertedDate").asText())) {
					
					policyStatus = "Policy Not Issued";
				}
			}
			
			proposalStatus.put("leadId", leadId);
			
			proposalStatus.put("proposalNumber", proposerNumber);
			
			proposalStatus.put("policyNumber", policyNumber);
			
			proposalStatus.put("policyConvertedDate", policyConvertedDate);
			
			proposalStatus.put("branchCode", branchCode);
			
			proposalStatus.put("category", category);
			
			proposalStatus.put("workflow", workflow);
			
			proposalStatus.put("journey", journey);
			
			proposalStatus.put("premiumCollected", premiumCollected);
			
			proposalStatus.put("premiumReceipted", premiumReceipted);
			
			proposalStatus.put("collectionDate", collectionDate);
			
			proposalStatus.put("policyStatus", policyStatus);
			
			proposalStatus.put("policyStatus1", policyStatus1);
			
			proposalStatus.put("policyStatus2", policyStatus2);
			
			proposalStatus.put("policyStatus3", policyStatus3);
			
			proposalStatus.put("policyStatus4", policyStatus4);
			
			proposalStatus.put("refund", refund);
			
			proposalStatus.put("verified", verified);
			
			proposalStatus.put("remark", remark);
			
			arrayNode.add(proposalStatus);

		}
		catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public void getproposalStatusRenewalPa(ArrayNode arrayNode, GenerateProposalEntity generateProposal) throws Exception {

		ObjectNode proposalStatus = JsonNodeFactory.instance.objectNode();
		
		String leadId = generateProposal.getLeadId(), proposerNumber = (StringUtils.isNotBlank(generateProposal.getProposalNumber()) ? generateProposal.getProposalNumber() : ""), policyNumber = "", branchCode = "", category = "Renewal PA", workflow = "", journey = "Online", premiumCollected = "",
				premiumReceipted = "", collectionDate = "", policyStatus = "", policyStatus1 = "", policyStatus2 = "", policyStatus3 = "", policyStatus4 = "",
				refund = "", verified = "" , remark = "" ,policyConvertedDate = "" ;
		
		if (StringUtils.isNotBlank(generateProposal.getDivnCode())) {
			
			branchCode = generateProposal.getDivnCode();
		}
		
		ClientRequestRoot clientobject = mapper.readValue(generateProposal.getClientRequest(), ClientRequestRoot.class);
		
		if(generateProposal.getSourceSystem().equalsIgnoreCase("STAR_RENEWAL"))
		{
			premiumCollected = clientobject.getObjPolicyEntryETT().getTotalPremium();
		}
		remark = generateProposal.getProposalErrorDesc();
		
		proposalStatus.put("leadId", leadId);
		
		proposalStatus.put("proposalNumber", proposerNumber);
		
		proposalStatus.put("policyNumber", policyNumber);
		
		proposalStatus.put("policyConvertedDate", policyConvertedDate);
		
		proposalStatus.put("branchCode", branchCode);
		
		proposalStatus.put("category", category);
		
		proposalStatus.put("workflow", workflow);
		
		proposalStatus.put("journey", journey);
		
		proposalStatus.put("premiumCollected", premiumCollected);
		
		proposalStatus.put("premiumReceipted", premiumReceipted);
		
		proposalStatus.put("collectionDate", collectionDate);
		
		proposalStatus.put("policyStatus", policyStatus);
		
		proposalStatus.put("policyStatus1", policyStatus1);
		
		proposalStatus.put("policyStatus2", policyStatus2);
		
		proposalStatus.put("policyStatus3", policyStatus3);
		
		proposalStatus.put("policyStatus4", policyStatus4);
		
		proposalStatus.put("refund", refund);
		
		proposalStatus.put("verified", verified);
		
		proposalStatus.put("remark", remark);
		
		arrayNode.add(proposalStatus);
	}
	
	public String collectedPremium(CRMRenewalBaNCSVO crmRenewalBaNCSVO)
	{
		String amount = "";
		
		double receiptAmount = 0.0; 
		double addOnAmount = 0.0;
		double calculatePremium = 0.0;
		try
		{
			String getRenewalReq = crmRenewalBaNCSVO.getPolicyRenewalReq();
			JSONObject obj = new JSONObject(getRenewalReq);
			
			receiptAmount  = Double.parseDouble(obj.getString("receiptAmt"));
			log.info("Online Receipt Amount {} ", receiptAmount);

			String addOnYN = obj.getString("addOnProductYN");
			if(!addOnYN.isEmpty() && addOnYN.equalsIgnoreCase("Y"))
			{
				JSONArray addOnObject = new JSONArray(obj.getJSONArray("addOnProduct"));
				addOnAmount = Double.parseDouble(addOnObject.getJSONObject(0).getString("selectedPremium"));
				log.info("AddOn Amount {} ", addOnAmount);
			}
		
			calculatePremium = receiptAmount - addOnAmount;
			amount = String.valueOf(calculatePremium);
			
		} catch (Exception e) 
		{
			e.printStackTrace();
		}
		
		return amount;
	}
	
	public String checkObj(JSONObject obj , String req)
	{
		String response = "";
		try {
			if(!obj.isEmpty() && obj.has(req) && !obj.isNull(req) ) {
				Object reqObj = obj.get(req);
				if(reqObj instanceof String) {
					response = obj.getString(req);
				}
				else if(reqObj instanceof Long)
				{
					response = String.valueOf(obj.getLong(req));
				}
				else if(reqObj instanceof Integer)
				{
					response = String.valueOf(obj.getInt(req));
				}
			}
		}
		catch (Exception e) {
			e.printStackTrace();
		}
		return response;
	}
	
	public String getLeadId(CRMRenewalBaNCSVO crmRenewalBaNCSVO)
	{
		String leadId = "";
		
		try
		{
			String getRenewalReq = crmRenewalBaNCSVO.getPolicyRenewalReq();
			JSONObject obj = new JSONObject(getRenewalReq);
			
			String addOnYN = obj.getString("addOnProductYN");
			if(!addOnYN.isEmpty() && addOnYN.equalsIgnoreCase("Y"))
			{
				JSONArray addOnObject = new JSONArray(obj.getJSONArray("addOnProduct"));
				leadId = checkObj(addOnObject.getJSONObject(0) , "leadId");
				log.info("AddOn Amount {} ", leadId);
			}
		
			
		} catch (Exception e) 
		{
			e.printStackTrace();
		}
		
		return leadId;
	}
}
