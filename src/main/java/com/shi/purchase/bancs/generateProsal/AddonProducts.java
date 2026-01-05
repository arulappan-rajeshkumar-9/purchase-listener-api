/*
 * package com.shi.purchase.bancs.generateProsal;
 * 
 * import java.text.ParseException; import java.text.SimpleDateFormat; import
 * java.util.ArrayList; import java.util.Calendar; import java.util.Date; import
 * java.util.concurrent.FutureTask;
 * 
 * import org.json.JSONArray; import org.json.JSONObject; import
 * org.slf4j.Logger; import org.slf4j.LoggerFactory; import
 * org.springframework.beans.factory.annotation.Autowired; import
 * org.springframework.beans.factory.annotation.Value; import
 * org.springframework.stereotype.Component;
 * 
 * import com.shi.purchase.bancs.entity.ProsalHistory; import
 * com.shi.purchase.bancs.prosalreqestDto.GenerateProsalData; import
 * com.shi.purchase.bancs.repo.ProsalHistoryRepo; import
 * com.shi.purchase.bancs.uploaddocumentDetails.DocumentDetailService; import
 * com.shi.purchase.bancs.uploaddocumentDetails.DocumentThreadApi; import
 * com.shi.purchase.bancs.util.ResponseObj;
 * 
 * @Component public class AddonProducts {
 * 
 * @Autowired GenerateProsalData generateProsalData;
 * 
 * @Value("${PA.Individual}") private String paIndividual;
 * 
 * @Value("${OP.Floater}") private String opFloater;
 * 
 * @Autowired GenerateProposal generateprosal;
 * 
 * @Autowired ProsalHistoryRepo prosalHistoryRepo;
 * 
 * @Autowired DocumentDetailService documentService; private static final Logger
 * logger = LoggerFactory.getLogger(AddonProducts.class);
 * 
 * public String getAddOnrequest(String proposalRequest, String LeadId,
 * ResponseObj policyobj2) { // ObjectMapper om = new ObjectMapper(); try {
 * 
 * JSONObject jsonObjs = new JSONObject(proposalRequest); JSONObject policyETT =
 * jsonObjs.getJSONObject("objPolicyEntryETT"); String addOnProductYN =
 * policyETT.getString("addOnProductYN"); JSONArray addOnProduct =
 * policyETT.getJSONArray("addOnProduct");
 * 
 * 
 * if (addOnProductYN != null && addOnProductYN.equalsIgnoreCase("Y") &&
 * !addOnProduct.isEmpty()) {
 * 
 * for (int i = 0; i < addOnProduct.length(); i++) { JSONObject jsonAddOnObjs =
 * new JSONObject(proposalRequest); JSONObject policyAddOnETT =
 * jsonAddOnObjs.getJSONObject("objPolicyEntryETT"); JSONObject list =
 * addOnProduct.getJSONObject(i); jsonAddOnObjs.put("productCode",
 * list.get("productId").toString()); jsonAddOnObjs.put("productType",
 * list.get("productType").toString()); jsonAddOnObjs.put("leadId",
 * list.get("leadId").toString()); policyAddOnETT.put("leadId1",
 * jsonObjs.get("leadId").toString()); policyAddOnETT.put("sumInsured",
 * list.get("insuranceCover").toString()); policyAddOnETT.put("plan",
 * list.get("plan").toString()); policyAddOnETT.put("period",
 * list.get("period").toString()); policyAddOnETT.put("days",
 * list.get("days").toString()); policyAddOnETT.put("polToDt",
 * policyToPeriod(list.get("period").toString(),
 * policyAddOnETT.get("polFmDt").toString())); if
 * (list.get("productType").toString().equalsIgnoreCase("INDIVIDUAL") &&
 * !list.get("productId").toString().equalsIgnoreCase(paIndividual)) { JSONArray
 * arrayList = policyAddOnETT.getJSONArray("riskInfo"); JSONObject findDocs =
 * arrayList.getJSONObject(0); JSONArray docList =
 * findDocs.getJSONArray("docList"); String indexDoc = ""; for (int k = 0; k <
 * docList.length(); k++) { if (docList.getJSONObject(k).has("Proposal_Form")) {
 * indexDoc = docList.getJSONObject(k).get("Proposal_Form").toString(); } else {
 * logger.info("This not a Proposal form"); } } String insuredDob = ""; int
 * index = 0; for (int j = 0; j < arrayList.length(); j++) { JSONObject
 * listArray = arrayList.getJSONObject(j); if (insuredDob.equals("")) {
 * insuredDob = listArray.get("dateOfBirth").toString(); index = 0; } else { if
 * (listArray.get("insRelation").toString().equalsIgnoreCase("REL_01") ||
 * listArray.get("insRelation").toString().equalsIgnoreCase("REL_02") ||
 * listArray.get("insRelation").toString().equalsIgnoreCase("REL_04") ||
 * listArray.get("insRelation").toString().equalsIgnoreCase("REL_05")) {
 * insuredDob = compareInsuredDob(insuredDob,
 * listArray.get("dateOfBirth").toString()); index = j; } } } JSONObject
 * insuredPerson = arrayList.getJSONObject(index); if
 * (!insuredPerson.getString("insRelation").equals("REL_01")) { JSONArray
 * documents = insuredPerson.getJSONArray("docList"); JSONObject proposalFrom =
 * new JSONObject(); proposalFrom.put("Proposal_Form", indexDoc);
 * documents.clear(); documents.put(proposalFrom); } arrayList.clear();
 * insuredPerson.put("sumInsured", list.get("insuranceCover").toString());
 * arrayList.put(insuredPerson); policyAddOnETT.put("scheme", "1A"); } else if
 * (list.get("productType").toString().equalsIgnoreCase("INDIVIDUAL") &&
 * list.get("productId").toString().equalsIgnoreCase(paIndividual)) { JSONArray
 * paProducts = paAddOnProduct(list.toString(), policyAddOnETT.toString());
 * policyAddOnETT.put("sumInsured",
 * list.get("insuranceCoverTableB").toString()); policyAddOnETT.put("riskInfo",
 * paProducts); policyAddOnETT.put("scheme", "1A"); } else if
 * (list.get("productId").toString().equalsIgnoreCase(opFloater) &&
 * list.get("productType").toString().equalsIgnoreCase("FLOATER")) { JSONArray
 * arrayList = policyAddOnETT.getJSONArray("riskInfo"); ArrayList<Object>
 * healthArray = new ArrayList<>(); for (int j = 0; j < arrayList.length(); j++)
 * { if (arrayList.getJSONObject(j) != null &&
 * arrayList.getJSONObject(j).get("insRelation").equals("REL_03")) {
 * arrayList.remove(j); } else { healthArray.add(arrayList.getJSONObject(j)); }
 * } arrayList.clear(); policyAddOnETT.put("riskInfo", healthArray);
 * policyAddOnETT.put("scheme",
 * String.valueOf(Integer.parseInt(jsonAddOnObjs.get("adultCount").toString()) +
 * Integer.parseInt(jsonAddOnObjs.get("parentCount").toString())) + "A");
 * jsonAddOnObjs.put("childCount", 0);
 * 
 * } logger.info("addon json *** is ***\n\n\n\n" + jsonAddOnObjs.toString());
 * logger.info("\n\n\n\n"); ProsalHistory ss = new ProsalHistory();
 * ss.setClientRequest(jsonAddOnObjs.toString()); Long id =
 * prosalHistoryRepo.save(ss).getId(); ProsalHistory ProsalHistory =
 * prosalHistoryRepo.findById(id).get(); ResponseObj policyobj =
 * generateprosal.creatPolicy(String.valueOf(id), ProsalHistory,
 * LeadId,policyobj2.getProposalMemberCode()); FutureTask<ResponseObj>
 * futureTask1 = new FutureTask<>( new DocumentThreadApi(policyobj,
 * documentService)); DocumentThreadApi.documetUploadCall(futureTask1); } }
 * 
 * } catch (Exception e) { e.printStackTrace(); } return ""; }
 * 
 * public String policyToPeriod(String year, String polFDate) throws
 * ParseException { String policyEndDate = ""; if
 * (year.equalsIgnoreCase("1 Year")) { SimpleDateFormat inputDateFormat = new
 * SimpleDateFormat("dd/MM/yyyy"); Date date = inputDateFormat.parse(polFDate);
 * Calendar c = Calendar.getInstance(); c.setTime(date); c.add(Calendar.YEAR,
 * 1); c.add(Calendar.DAY_OF_MONTH, -1); policyEndDate =
 * inputDateFormat.format(c.getTime()); } return policyEndDate; }
 * 
 * public JSONArray paAddOnProduct(String request, String baseEtt) { JSONObject
 * findPA = new JSONObject(request); JSONObject response = new
 * JSONObject(baseEtt); JSONArray arrayList = response.getJSONArray("riskInfo");
 * int index = 0; for (int i = 0; i < arrayList.length(); i++) { JSONObject
 * listArray = arrayList.getJSONObject(i); if
 * (listArray.get("paAddonMember").equals("Y")) { index = i; } } JSONObject
 * findDocs = arrayList.getJSONObject(0); JSONArray docList =
 * findDocs.getJSONArray("docList"); String indexDoc = ""; for (int k = 0; k <
 * docList.length(); k++) { if (docList.getJSONObject(k).has("Proposal_Form")) {
 * indexDoc = docList.getJSONObject(k).get("Proposal_Form").toString(); } else {
 * logger.info("This not a Proposal form"); } } JSONObject insuredPerson =
 * arrayList.getJSONObject(index); if
 * (!insuredPerson.getString("insRelation").equals("REL_01")) { JSONArray
 * documents = insuredPerson.getJSONArray("docList"); JSONObject proposalFrom =
 * new JSONObject(); proposalFrom.put("Proposal_Form", indexDoc);
 * documents.clear(); if (!"".equals(findPA.get("incomeDoc")) &&
 * !findPA.get("incomeDoc").toString().equalsIgnoreCase("null")) { JSONObject
 * incomeProof = new JSONObject(); incomeProof.put("Income_Proof",
 * findPA.get("incomeDoc").toString()); documents.put(incomeProof); }
 * documents.put(proposalFrom); } insuredPerson.put("riskGroup",
 * findPA.get("riskGroup").toString()); insuredPerson.put("table1CoverSI",
 * (findPA.get("insuranceCoverTableA").toString().equalsIgnoreCase("null")) ? ""
 * : findPA.get("insuranceCoverTableA").toString());
 * insuredPerson.put("table2CoverSI",
 * (findPA.get("insuranceCoverTableB").toString().equalsIgnoreCase("null")) ? ""
 * : findPA.get("insuranceCoverTableB").toString());
 * insuredPerson.put("table3CoverSI",
 * (findPA.get("insuranceCoverTableC").toString().equalsIgnoreCase("null")) ? ""
 * : findPA.get("insuranceCoverTableC").toString());
 * insuredPerson.put("convalescenceYN",
 * (findPA.get("homeConvalescenceCover").toString().equalsIgnoreCase("null")) ?
 * "" : findPA.get("homeConvalescenceCover").toString());
 * insuredPerson.put("medicalExtension",
 * (findPA.get("medicalExpensesExtensionCover").toString().equalsIgnoreCase(
 * "null")) ? "" : findPA.get("medicalExpensesExtensionCover").toString());
 * insuredPerson.put("hospitalCashYN",
 * (findPA.get("hospitalCashCover").toString().equalsIgnoreCase("null")) ? "" :
 * findPA.get("hospitalCashCover").toString());
 * insuredPerson.put("winterSportsYN", ""); insuredPerson.put("cumBonus", "");
 * insuredPerson.put("majorDisability", ""); insuredPerson.put("familyYN", "");
 * arrayList.clear(); arrayList.put(insuredPerson); return arrayList; }
 * 
 * public String compareInsuredDob(String insuredDob1, String insuredDob2) { if
 * (insuredDob1.compareTo(insuredDob2) > 0) { return insuredDob1; } else {
 * return insuredDob2; } }
 * 
 * }
 */