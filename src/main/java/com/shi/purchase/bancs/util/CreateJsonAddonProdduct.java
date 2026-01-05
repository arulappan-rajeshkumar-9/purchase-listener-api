package com.shi.purchase.bancs.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.apiDto.PolicyGenerationRoot;
import com.shi.purchase.bancs.entity.ProductMasterList;
import com.shi.purchase.bancs.entity.ProsalHistoryEntity;
import com.shi.purchase.bancs.prosalreqestDto.AddonRawQuote;
import com.shi.purchase.bancs.prosalreqestDto.CommonObjects;
import com.shi.purchase.bancs.prosalreqestDto.GenerateProsalData;
import com.shi.purchase.bancs.prosalreqestDto.ProductCodeUtil;
import com.shi.purchase.bancs.prosalreqestDto.ProposalAnswers;
import com.shi.purchase.bancs.prosalreqestDto.ReqPayload;
import com.shi.purchase.bancs.prosalreqestDto.RiskInfo;
import com.shi.purchase.constant.BancsConstant;

@Component
public class CreateJsonAddonProdduct {

	@Autowired
	GenerateProsalData generateProsalData;
	@Autowired
	ProductCodeUtil productCodeUtil;

	@Value("${PA.Individual}")
	private String paIndividual;
	@Value("${OP.Floater}")
	private String opFloater;
	@Autowired
	ObjectMapper om;

	@Autowired
	ProposalUtil ProsalUtil;
	
	@Autowired
	private CommonObjects commonObj;

	private static final Logger logger = LoggerFactory.getLogger(CreateJsonAddonProdduct.class);

	public ArrayList<String> getAddOnrequest(String proposalRequest, String partyCode, String scrollNumber,
			PolicyGenerationRoot policReqObj) {

		// ObjectMapper om = new ObjectMapper();
		ArrayList<String> addonProducList = new ArrayList<>();
		try {

//			ClientRequestRoot clientobject = null;
//			try {
//
//				clientobject = om.readValue(proposalRequest, ClientRequestRoot.class);
//			} catch (Exception e) {
//				// TODO Auto-generated catch block
//				e.printStackTrace();
//			}
//			
//			ArrayList<RiskInfo> riskInfo=clientobject.getObjPolicyEntryETT().getRiskInfo();
//			for (RiskInfo riskInfoReq : riskInfo) {
//				String isPaAddYes=riskInfoReq.getPaAddonMember();
//				if(StringUtils.isEmpty(isPaAddYes) && BancsConstant.Y.equals(isPaAddYes)) {
//					
//				}
//			}

			JSONObject jsonObjs = new JSONObject(proposalRequest);
			JSONObject policyETT = jsonObjs.getJSONObject("objPolicyEntryETT");
			String baseProduct1 =  (jsonObjs.has("productCode") && StringUtils.isNotBlank(jsonObjs.getString("productCode"))) ? jsonObjs.getString("productCode") : BancsConstant.EMPTY_STR;
			JSONArray addOnProduct = policyETT.getJSONArray("addOnProduct");  
			String baseLeadId = productCodeUtil.getData().getProductId();
			for (int i = 0; i < addOnProduct.length(); i++) {
				JSONObject jsonAddOnObjs = new JSONObject(proposalRequest);
				JSONObject policyAddOnETT = jsonAddOnObjs.getJSONObject("objPolicyEntryETT");
				JSONObject list = addOnProduct.getJSONObject(i);
				jsonAddOnObjs.put("productCode", list.get("productId").toString());
				jsonAddOnObjs.put("baseProductCode", baseProduct1);

				jsonAddOnObjs.put("productType", list.get("productType").toString());
				jsonAddOnObjs.put("leadId", list.get("leadId").toString());

				policyAddOnETT.put("leadId1", jsonObjs.get("leadId").toString());
				policyAddOnETT.put("sumInsured", list.get("insuranceCover").toString());
				policyAddOnETT.put("plan", list.get("plan").toString());
				policyAddOnETT.put("period", list.get("period").toString());
				policyAddOnETT.put("days", list.get("days").toString());
				policyAddOnETT.put("polToDt",
						policyToPeriod(list.get("period").toString(), policyAddOnETT.get("polFmDt").toString()));
				policyAddOnETT.put("partyMemberCode", partyCode);
				policyAddOnETT.put("scrollNumber", scrollNumber);
				policyAddOnETT.put("panNo", policyAddOnETT.get("panNo").toString());
				policyAddOnETT.put("aadharEnrollmentNo", policyAddOnETT.get("aadharEnrollmentNo").toString());
				ProductMasterList baseProduct = productCodeUtil.getProductDetails(list.get("productId").toString());
				policyAddOnETT.put("totalPremium", list.get("totalPremium").toString());
				policyAddOnETT.put("totalGst", list.get("totalGst").toString());
				policyAddOnETT.put("totalAmount", list.get("totalAmount").toString());

				// productCodeUtil.getProductDetails(list.get("productId").toString());

				// logger.info("addon first Product Lead
				// id**"+productCodeUtil.getData().getProductId());
				String addonProductId = baseProduct.getProductId();
				policyAddOnETT.put("baseProductcode", baseLeadId + addonProductId);
				policyAddOnETT.put("isAddonProduct2", BancsConstant.YES);
				// productCodeUtil.setData(baseProduct);
				logger.info("addon second Product Lead id**" + productCodeUtil.getData().getProductId());

				policyAddOnETT.put("addOnProductYN", BancsConstant.N);
				
				if(BancsConstant.SUPERSTARPRODUCT.equals(baseProduct1) && BancsConstant.HCIMIND1.equals(addonProductId)) {
					
					String paProposeOccupation = policReqObj.getProposerDetails().getOccupation();
					logger.info("PA proposer occupation ****" + paProposeOccupation);
					policyAddOnETT.put("proposerOccupation", paProposeOccupation);
					JSONArray riskInfoDetails = addOnCriticalIllness(policyAddOnETT.toString(), list);
					policyAddOnETT.put("sumInsured", list.get("insuranceCoverTableB").toString());
					policyAddOnETT.put("riskInfo", riskInfoDetails);
					policyAddOnETT.put("scheme", "1A");	
					
//					policyAddOnETT.put("installmentYN", BancsConstant.N);	
					policyAddOnETT.put("baseProductcode", baseProduct1 + addonProductId);
					commonObj.setAddonBaseProductId(baseProduct1 + addonProductId);	
					String periodStr = policyAddOnETT.getString("period");					
					if(StringUtils.isNotBlank(periodStr)) {
						
					   int period =	Integer.parseInt(periodStr.split(" ")[0]);
					   if(period > 3) {
						   
						   policyAddOnETT.put("period", "3 Year");
					   }
					}
				} else if(BancsConstant.SUPERSTARPRODUCT.equals(baseProduct1) && BancsConstant.HCSHIND1.equals(addonProductId)) {
					
					String paProposeOccupation = policReqObj.getProposerDetails().getOccupation();
					logger.info("PA proposer occupation ****" + paProposeOccupation);
					policyAddOnETT.put("proposerOccupation", paProposeOccupation);
					JSONArray riskInfoDetails = addOnHospitalCash(policyAddOnETT.toString());
					logger.info("CreateJsonAddonProdduct.getAddOnrequest(), riskInfoDetails Size :{}",riskInfoDetails.length());
					if(!riskInfoDetails.isEmpty() && riskInfoDetails.length() > 1) {
						
						jsonAddOnObjs.put("productType", BancsConstant.FLOATER);
					} else {
						
						jsonAddOnObjs.put("productType", BancsConstant.INDIVIDUAL);
					}
					policyAddOnETT.put("plan", "BASIC");
					policyAddOnETT.put("riskInfo", riskInfoDetails);					
					policyAddOnETT.put("installmentYN", BancsConstant.N);	
					policyAddOnETT.put("period", "1 Year");
					policyAddOnETT.put("baseProductcode", baseProduct1 + addonProductId);
					commonObj.setAddonBaseProductId(baseProduct1 + addonProductId);						
				} else if(BancsConstant.SUPERSTARPRODUCT.equals(baseProduct1) && BancsConstant.OUTPIND1.equals(addonProductId)) {
					
					String paProposeOccupation = policReqObj.getProposerDetails().getOccupation();
					logger.info("CreateJsonAddonProdduct.getAddOnrequest(), paProposeOccupation :{} - addonProductId :{}",paProposeOccupation,addonProductId);
					policyAddOnETT.put("proposerOccupation", paProposeOccupation);
					JSONArray arrayList = policyAddOnETT.getJSONArray("riskInfo");
					ArrayList<Object> healthArray = new ArrayList<>();
					for (int j = 0; j < arrayList.length(); j++) {
						if (arrayList.getJSONObject(j) != null && arrayList.getJSONObject(j).get("insRelation").equals("REL_03")) {
							arrayList.remove(j);
						} else {
							JSONObject listArray = arrayList.getJSONObject(j);
							
							logger.info("CreateJsonAddonProdduct.getAddOnrequest(), listArray :{}", listArray);
							
							healthArray.add(listArray);
						}
					}
					if(!healthArray.isEmpty() && healthArray.size() > 1) {
						
						jsonAddOnObjs.put("productType", BancsConstant.FLOATER);
					} else {
						
						jsonAddOnObjs.put("productType", BancsConstant.INDIVIDUAL);
					}
					arrayList.clear();
					policyAddOnETT.put("riskInfo", healthArray);
					policyAddOnETT.put("installmentYN", BancsConstant.N);	
					policyAddOnETT.put("sumInsured", list.get("insuranceCover").toString());
					policyAddOnETT.put("period", "1 Year");
					policyAddOnETT.put("baseProductcode", baseProduct1 + addonProductId);
					commonObj.setAddonBaseProductId(baseProduct1 + addonProductId);						
				} else if (list.get("productType").toString().equalsIgnoreCase("INDIVIDUAL")
						&& !list.get("productId").toString().equalsIgnoreCase(paIndividual)) {
					JSONArray arrayList = policyAddOnETT.getJSONArray("riskInfo");
					JSONObject findDocs = arrayList.getJSONObject(0);
					JSONArray docList = findDocs.getJSONArray("docList");
					String indexDoc = "";
					for (int k = 0; k < docList.length(); k++) {
						if (docList.getJSONObject(k).has("Proposal_Form")) {
							indexDoc = docList.getJSONObject(k).get("Proposal_Form").toString();
						} else {
							logger.info("This not a Proposal form");
						}
					}
					String insuredDob = "";
					int index = 0;
					for (int j = 0; j < arrayList.length(); j++) {
						JSONObject listArray = arrayList.getJSONObject(j);
						if (insuredDob.equals("")) {
							insuredDob = listArray.get("dateOfBirth").toString();
							index = 0;
						} else {
							if (listArray.get("insRelation").toString().equalsIgnoreCase("REL_01")
									|| listArray.get("insRelation").toString().equalsIgnoreCase("REL_02")
									|| listArray.get("insRelation").toString().equalsIgnoreCase("REL_04")
									|| listArray.get("insRelation").toString().equalsIgnoreCase("REL_05")) {
								insuredDob = compareInsuredDob(insuredDob, listArray.get("dateOfBirth").toString());
								index = j;
							}
						}
					}
					JSONObject insuredPerson = arrayList.getJSONObject(index);
					if (!insuredPerson.getString("insRelation").equals("REL_01")) {
						JSONArray documents = insuredPerson.getJSONArray("docList");
						JSONObject proposalFrom = new JSONObject();
						proposalFrom.put("Proposal_Form", indexDoc);
						documents.clear();
						documents.put(proposalFrom);
					}
					arrayList.clear();
					insuredPerson.put("sumInsured", list.get("insuranceCover").toString());
					arrayList.put(insuredPerson);
					policyAddOnETT.put("scheme", "1A");
					
				} else if (list.get("productType").toString().equalsIgnoreCase("INDIVIDUAL")
						&& list.get("productId").toString().equalsIgnoreCase(paIndividual)) {
					logger.info("Enter the Addon product *****");
//					PolicyGenerationRoot coreeRequest = om.readValue(coreRequest, PolicyGenerationRoot.class);
					String paProposeOccupation = policReqObj.getProposerDetails().getOccupation();
					logger.info("PA proposer occupation ****" + paProposeOccupation);
					policyAddOnETT.put("proposerOccupation", paProposeOccupation);
					JSONArray paProducts = paAddOnProduct(list.toString(), policyAddOnETT.toString(), policReqObj,
							proposalRequest);
					policyAddOnETT.put("sumInsured", list.get("insuranceCoverTableB").toString());
					policyAddOnETT.put("riskInfo", paProducts);
					policyAddOnETT.put("scheme", "1A");

//					JSONArray arrayList = policyAddOnETT.getJSONArray("riskInfo");
//					for (int j = 0; j < arrayList.length(); j++) {
//						String insOccupation = ProsalUtil.getOccupationCode(
//								arrayList.getJSONObject(i).get("occupation").toString(), BancsConstant.COMMON,
//								occMessageCod);
//
//						arrayList.getJSONObject(i).put("occupation", insOccupation);
//					}

				} else if (list.get("productId").toString().equalsIgnoreCase(opFloater)
						&& list.get("productType").toString().equalsIgnoreCase("FLOATER")) {
					JSONArray arrayList = policyAddOnETT.getJSONArray("riskInfo");
					ArrayList<Object> healthArray = new ArrayList<>();
					for (int j = 0; j < arrayList.length(); j++) {
						if (arrayList.getJSONObject(j) != null
								&& arrayList.getJSONObject(j).get("insRelation").equals("REL_03")) {
							arrayList.remove(j);
						} else {
							healthArray.add(arrayList.getJSONObject(j));
						}
					}
					arrayList.clear();
					policyAddOnETT.put("riskInfo", healthArray);
					policyAddOnETT.put("scheme",
							String.valueOf(Integer.parseInt(jsonAddOnObjs.get("adultCount").toString())
									+ Integer.parseInt(jsonAddOnObjs.get("parentCount").toString())) + "A");
					jsonAddOnObjs.put("childCount", 0);

				}
				logger.info("addon json *** is ***\n\n\n\n" + jsonAddOnObjs.toString());
				logger.info("\n\n\n\n");

				saveTheProposalHistoryLogs(jsonAddOnObjs.toString());

				addonProducList.add(jsonAddOnObjs.toString());
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return addonProducList;
	}

	public String policyToPeriod(String year, String polFDate) throws ParseException {
		String policyEndDate = "";
		if (year.equalsIgnoreCase("1 Year")) {
			SimpleDateFormat inputDateFormat = new SimpleDateFormat("dd/MM/yyyy");
			Date date = inputDateFormat.parse(polFDate);
			Calendar c = Calendar.getInstance();
			c.setTime(date);
			c.add(Calendar.YEAR, 1);
			c.add(Calendar.DAY_OF_MONTH, -1);
			policyEndDate = inputDateFormat.format(c.getTime());
		}
		return policyEndDate;
	}

	public JSONArray paAddOnProduct(String request, String baseEtt, PolicyGenerationRoot coreeRequest,
			String proposalRequest) {
		JSONObject findPA = new JSONObject(request);
		JSONObject response = new JSONObject(baseEtt);
		JSONArray arrayList = response.getJSONArray("riskInfo");
		int index = 0;
		HashMap<String, String> hm = new HashMap<>();
		for (int i = 0; i < arrayList.length(); i++) {
			JSONObject listArray = arrayList.getJSONObject(i);
			if (listArray.get("paAddonMember").equals("Y")) {
				index = i;
				String insuredName = listArray.get("insuredName").toString();
				String insoccupation = coreeRequest.getRiskDetails().stream()
						.filter(s -> s.getMemberDetails().getFirstName().equals(insuredName)).findAny()
						.map(s -> s.getMemberDetails().getOccupation()).get();
				// String occMessageCod = BancsConstant.OCCUINSLVEL;
//				String insOccupation = ProsalUtil.getOccupationCode(
//						arrayList.getJSONObject(i).get("occupation").toString(), BancsConstant.COMMON, occMessageCod);

				hm.put(insuredName, insoccupation);

				logger.info("PA addon product occupation code*****" + insoccupation);
				arrayList.getJSONObject(i).put("occupation", insoccupation);
				// arrayList.getJSONObject(i).put("BaseOccupation", insoccupation);
			}
		}

		JSONObject findDocs = arrayList.getJSONObject(0);
		JSONArray docList = findDocs.getJSONArray("docList");
		String indexDoc = "";
		for (int k = 0; k < docList.length(); k++) {
			if (docList.getJSONObject(k).has("Proposal_Form")) {
				indexDoc = docList.getJSONObject(k).get("Proposal_Form").toString();
			} else {
				logger.info("This not a Proposal form");
			}
		}
		JSONObject insuredPerson = arrayList.getJSONObject(index);
		logger.info("Ins Relation *****" + insuredPerson.getString("insRelation"));

		JSONArray documents = insuredPerson.getJSONArray("docList");
		JSONObject proposalFrom = new JSONObject();
		proposalFrom.put("Proposal_Form", indexDoc);
		documents.clear();
		logger.info("Ins Relation doc *****" + findPA.get("incomeDoc").toString());
		if (!"".equals(findPA.get("incomeDoc")) && !findPA.get("incomeDoc").toString().equalsIgnoreCase("null")) {
			JSONObject incomeProof = new JSONObject();
			logger.info("Ins Relation doc *****if");
			incomeProof.put("Income_Proof", findPA.get("incomeDoc").toString());
			documents.put(incomeProof);

		}

		documents.put(proposalFrom);

		insuredPerson.put("riskGroup", findPA.get("riskGroup").toString());
		insuredPerson.put("table1CoverSI", (findPA.get("insuranceCoverTableA").toString().equalsIgnoreCase("null")) ? ""
				: findPA.get("insuranceCoverTableA").toString());
		insuredPerson.put("table2CoverSI", (findPA.get("insuranceCoverTableB").toString().equalsIgnoreCase("null")) ? ""
				: findPA.get("insuranceCoverTableB").toString());
		insuredPerson.put("table3CoverSI", (findPA.get("insuranceCoverTableC").toString().equalsIgnoreCase("null")) ? ""
				: findPA.get("insuranceCoverTableC").toString());
		insuredPerson.put("convalescenceYN",
				(findPA.get("homeConvalescenceCover").toString().equalsIgnoreCase("null")) ? ""
						: findPA.get("homeConvalescenceCover").toString());
		insuredPerson.put("medicalExtension",
				(findPA.get("medicalExpensesExtensionCover").toString().equalsIgnoreCase("null")) ? ""
						: findPA.get("medicalExpensesExtensionCover").toString());
		insuredPerson.put("hospitalCashYN", (findPA.get("hospitalCashCover").toString().equalsIgnoreCase("null")) ? ""
				: findPA.get("hospitalCashCover").toString());
		insuredPerson.put("winterSportsYN", "");
		insuredPerson.put("cumBonus", "");
		insuredPerson.put("majorDisability", "");
		insuredPerson.put("familyYN", "");
		arrayList.clear();
		arrayList.put(insuredPerson);
		return arrayList;
	}

	public String compareInsuredDob(String insuredDob1, String insuredDob2) {
		if (insuredDob1.compareTo(insuredDob2) > 0) {
			return insuredDob1;
		} else {
			return insuredDob2;
		}
	}

	public Map<String, String> getoccupationPAmap() {
		Map<String, String> occupationPAmap = new HashMap<String, String>();
		occupationPAmap.put("OCC1", "OCCUP1");
		occupationPAmap.put("OCC2", "OCCUP16");
		occupationPAmap.put("OCC3", "OCCUP16");
		occupationPAmap.put("OCC4", "OCCUP16");
		occupationPAmap.put("OCC5", "OCCUP2");
		occupationPAmap.put("OCC6", "OCCUP2");
		occupationPAmap.put("OCC7", "OCCUP2");
		occupationPAmap.put("OCC8", "OCCUP9");
		occupationPAmap.put("OCC9", "OCCUP8");
		occupationPAmap.put("OCC10", "OCCUP3");
		occupationPAmap.put("OCC11", "OCCUP4");
		occupationPAmap.put("OCC12", "OCCUP12");
		occupationPAmap.put("OCC13", "OCCUP2");
		occupationPAmap.put("OCC14", "OCCUP19");
		occupationPAmap.put("OCC15", "OCCUP2");
		occupationPAmap.put("OCC16", "OCCUP10");
		occupationPAmap.put("OCC17", "OCCUP11");
		return occupationPAmap;
	}

	public void saveTheProposalHistoryLogs(String request) {
		try {
			ProsalHistoryEntity data = new ProsalHistoryEntity();

			data.setClientRequest(request);
			data.setCreatedDate(LocalDateTime.now());
			data.setUpdateDate(new java.sql.Date(new java.util.Date().getTime()));
			JSONObject parntEtt = new JSONObject(request);
			ObjectMapper mapper = new ObjectMapper();
			JsonNode node = mapper.readTree(request);
			// JSONObject childEtt = parntEtt.getJSONObject("objPolicyApprovalETT");
			data.setProductCode(parntEtt.get("productCode").toString());
			data.setProductType("");
			data.setQuoteId(parntEtt.get("quoteId").toString());
			data.setLeadId(Integer.toString(node.get("leadId").asInt()));
			data.setSourceSystem(parntEtt.get("sourceSystem").toString());
			// data.setProposerCode(apiresponse.getProposerCode());
			data.setRetryCount("1");
			//prosalHistoryRepo.save(data);
		} catch (Exception e) {
			e.printStackTrace();
		}

	}
	
	public JSONArray addOnCriticalIllness(String baseEtt, JSONObject list) throws Exception {
		
		logger.info("CreateJsonAddonProdduct.addOnCriticalIllness(), baseEtt :{} - list :{}",baseEtt,list);
		
		JSONArray jsonArray = new JSONArray();
		
		JSONObject response = new JSONObject(baseEtt);
		JSONArray arrayList = response.getJSONArray("riskInfo");
		for (int i = 0; i < arrayList.length(); i++) {
			
			JSONObject listArray = arrayList.getJSONObject(i);
			
			logger.info("CreateJsonAddonProdduct.addOnCriticalIllness(), listArray :{}", listArray);
			
			String addonRawQuote = list.optString("addonRawQuote", "");
			if(StringUtils.isNotBlank(addonRawQuote)) {
				
				AddonRawQuote addOnRawQuote = om.readValue(addonRawQuote, AddonRawQuote.class);
				
				if(Objects.nonNull(addOnRawQuote) && StringUtils.isNotBlank(addOnRawQuote.getReqPayload())) {
					
					ReqPayload reqPayload = om.readValue(addOnRawQuote.getReqPayload(), ReqPayload.class);
					listArray.put("sumInsured", reqPayload.getAddonCriIllnessSumInsured());
				}						
			}
			
			RiskInfo riskInfo = om.readValue(listArray.toString(), RiskInfo.class);
			if(Objects.nonNull(riskInfo) && StringUtils.isNotBlank(riskInfo.getProposalAnswers())) {
				
				ProposalAnswers proposalAnswer = om.readValue(riskInfo.getProposalAnswers(), ProposalAnswers.class);
				if(StringUtils.isNotBlank(proposalAnswer.getInsgoodHealthtext())) {
					
					listArray.put("preExstDisease", proposalAnswer.getInsgoodHealthtext());
				}
			}
			
			jsonArray.put(listArray);
		}
		logger.info("CreateJsonAddonProdduct.addOnCriticalIllness(), jsonArray :{}",jsonArray);
		return arrayList;
	}
	
	public JSONArray addOnHospitalCash(String baseEtt) throws Exception {
		
		logger.info("CreateJsonAddonProdduct.addOnHospitalCash(), baseEtt :{}", baseEtt);
		
		JSONArray jsonArray = new JSONArray();
		
		JSONObject response = new JSONObject(baseEtt);
		JSONArray arrayList = response.getJSONArray("riskInfo");
		for (int i = 0; i < arrayList.length(); i++) {
			
			JSONObject listArray = arrayList.getJSONObject(i);
			
			logger.info("CreateJsonAddonProdduct.addOnHospitalCash(), listArray :{}", listArray);

			listArray.put("sumInsured", "1000");
			listArray.put("days", "30");
			
			jsonArray.put(listArray);
		}
		logger.info("CreateJsonAddonProdduct.addOnHospitalCash(), jsonArray :{}",jsonArray);
		return arrayList;
	}
}