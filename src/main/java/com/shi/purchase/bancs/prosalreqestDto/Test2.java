/*
 * package com.shi.purchase.bancs.prosalreqestDto;
 * 
 * import java.io.File; import java.io.IOException; import java.util.ArrayList;
 * 
 * import org.json.JSONArray; import org.json.JSONObject;
 * 
 * import com.fasterxml.jackson.core.JsonProcessingException; import
 * com.fasterxml.jackson.databind.ObjectMapper; import
 * com.shi.purchase.bancs.apiDto.PartyAddress; import
 * com.shi.purchase.bancs.apiDto.PartyProperty; import
 * com.shi.purchase.bancs.apiDto.PolicyGenerationRoot; import
 * com.shi.purchase.bancs.apiDto.PolicyProperty; import
 * com.shi.purchase.bancs.apiDto.PolicyRelation; import
 * com.shi.purchase.bancs.apiDto.ProposerDetails; import
 * com.shi.purchase.bancs.apiDto.SimpleProperty;
 * 
 * public class Test2 {
 * 
 * public static void main(String[] args) { getGenerateProsalData(); }
 * 
 * public static PolicyGenerationRoot getGenerateProsalData() { ObjectMapper
 * objectMapper = new ObjectMapper(); String json = ""; PolicyGenerationRoot obj
 * = new PolicyGenerationRoot(); try {
 * 
 * ClientRequestRoot root = objectMapper.readValue(new File(
 * "D:\\creation\\purchase-listener\\purchase-journey-listener\\src\\main\\java\\com\\shi\\purchase\\bancs\\prosalreqestDto\\testJson.json"
 * ), ClientRequestRoot.class);
 * 
 * System.out.println("roooot****"+root); getss(root);
 * obj.setProductCode("HFHOSTD6");
 * 
 * obj.setPaymentMode("C");
 * 
 * obj.setPolicyInceptionDate(root.objPolicyEntryETT.getPolFmDt());
 * obj.setPolicyExpiryDate(root.objPolicyEntryETT.getPolToDt());
 * obj.setPolicyDurationunit("G");
 * obj.setPolicyDuration(root.getObjPolicyEntryETT().getPeriod().split(" ")[0]);
 * ///--- obj.setPaymentFrequency(ProsalUtil.getPaymentMode(root));
 * 
 * // proposerDetails ProposerDetails proposerdata = new ProposerDetails(); //
 * proposerdata.setPartyCode("PI0000064356");
 * proposerdata.setStakeCode("POLICY-HOL"); proposerdata.setTypeOfParty("I");
 * proposerdata.setGender(root.getObjPolicyEntryETT().getGender());
 * proposerdata.setTitle(ProsalUtil.getTitle(root));
 * proposerdata.setFirstName(root.getObjPolicyEntryETT().getFirstName());
 * proposerdata.setLastName(root.getObjPolicyEntryETT().getFirstName());
 * proposerdata.setDateOfBirth(root.getObjPolicyEntryETT().getDateOfBirth());
 * proposerdata.setOccupation(root.getObjPolicyEntryETT().getProposerOccupation(
 * )); //proposerdata.setNationality("13");
 * 
 * // partyProperty
 * 
 * // partyProperty ->simpleProperty ArrayList<SimpleProperty>
 * simpleProrpertyData = PartyPropertySimpleData.getdata(root); PartyProperty
 * propertydata = new PartyProperty();
 * propertydata.setSimpleProperty(simpleProrpertyData);
 * 
 * // partyProperty ->simpleProperty->multiSetProperty
 * propertydata.setMultiSetProperty(MultiSetPropertyData.getData(root));
 * 
 * // proposedetails.setPartyProperty(propertydata);
 * 
 * // party Address ArrayList<PartyAddress> PartyarrayList = new ArrayList<>();
 * PartyAddress address = new PartyAddress();
 * 
 * address.setAddressType("Permanent");
 * address.setAddress1(root.getObjPolicyEntryETT().getAddress1());
 * address.setAddress2(root.getObjPolicyEntryETT().getAddress2());
 * address.setAddress3(root.getObjPolicyEntryETT().getAddress3());
 * address.setCity(root.getObjPolicyEntryETT().getCity());
 * address.setDistrict(root.getObjPolicyEntryETT().getDistrict());
 * address.setPincode(root.getObjPolicyEntryETT().getPincode());
 * address.setMobileNo(root.getObjPolicyEntryETT().getMobileNo());
 * System.out.println("sssss" + root.getObjPolicyEntryETT().getMailId()); String
 * ss = root.getObjPolicyEntryETT().getMailId(); address.seteMailId(ss);
 * address.setPincode(root.getObjPolicyEntryETT().getPincode());
 * address.setOperationCode("ADD"); address.setLocationId("LD60011299");
 * PartyarrayList.add(address);
 * 
 * address = new PartyAddress(); address.setAddressType("Office Address");
 * address.setAddress1(root.getObjPolicyEntryETT().getResiAddres1());
 * address.setAddress2(root.getObjPolicyEntryETT().getResiAddres2());
 * address.setAddress3(root.getObjPolicyEntryETT().getResiAddres3());
 * address.setCity(root.getObjPolicyEntryETT().getResiCity());
 * address.setDistrict(root.getObjPolicyEntryETT().getResiDistrict());
 * address.setPincode(root.getObjPolicyEntryETT().getResiPinCode());
 * address.setMobileNo(""); address.seteMailId("");
 * address.setPincode(root.getObjPolicyEntryETT().getPincode());
 * address.setOperationCode("ADD"); address.setLocationId("LD60011299"); ///need
 * to call api PartyarrayList.add(address);
 * 
 * proposerdata.setPartyProperty(propertydata);
 * proposerdata.setPartyAddress(PartyarrayList);
 * 
 * obj.setProposerDetails(proposerdata);
 * 
 * // proposerDetails End
 * 
 * 
 * // policyProperty
 * 
 * // partyProperty ->simpleProperty PolicyProperty policyProperty = new
 * PolicyProperty(); ArrayList<SimpleProperty> simpleProrpertyData =
 * simplePropertyData.getdata(root);
 * policyProperty.setSimpleProperty(simpleProrpertyData); // partyProperty
 * ->simpleProperty->multiSetProperty
 * policyProperty.setMultiSetProperty(MultiSetPropertyData.getData(root));
 * sm.setPolicyProperty(policyProperty); // policyProperty End
 * 
 * // policyRelations --start PolicyProperty policyProperty = new
 * PolicyProperty();
 * policyProperty.setSimpleProperty(policyPropertySimplePropertyData.getData(
 * root)); policyProperty
 * .setMultiSetProperty(policyPropertyMultiSetProperty.getData(root,
 * "Nominee Detail", "1", "ADD")); obj.setPolicyProperty(policyProperty);
 * 
 * ArrayList<PolicyRelation> policyRelation = new ArrayList<>();
 * policyRelation.add(new PolicyRelation("ADD", "BRANCH", "111113", "3"));
 * //divnCode policyRelation.add(new PolicyRelation("ADD", "BROKER",
 * "LC0000000343", "100")); //intMdryCode policyRelation.add(new
 * PolicyRelation("ADD", "SO", "SO111113", "0")); //ffCode
 * obj.setPolicyRelations(policyRelation);
 * 
 * // policyRelations --End
 * 
 * obj.setRiskDetails(riskDetailData.getRiskDetails(root));
 * 
 * obj.setServiceTransactionId(root.getQuoteId());
 * obj.setBusinessChannel("CRM"); obj.setUserCode("CRM");
 * obj.setRoleCode("UWRITER");
 * 
 * json = objectMapper.writeValueAsString(obj);
 * 
 * System.out.println(json);
 * 
 * 
 * // String // url=
 * "https://bancsuat.starhealth.in:8543/IIMS/rest/webservice/underwrite/generateProposal";
 * // HttpConnection.getResponsefrmApi(url, json);
 * 
 * } catch (IOException e) { e.printStackTrace(); } return obj; }
 * 
 * public static String getss(ClientRequestRoot root ) {
 * 
 * 
 * ObjPolicyEntryETT ss = root.getObjPolicyEntryETT();
 * System.out.println("length of object"+ss); ObjectMapper om =new
 * ObjectMapper(); String json; try { json = om.writeValueAsString(ss);
 * System.out.println("json data***"+json);
 * 
 * JSONObject riskObject = new JSONObject(json); JSONArray riskArray =
 * riskObject.getJSONArray("riskInfo");
 * 
 * 
 * for (int i = 0; i < riskArray.length(); i++) {
 * 
 * 
 * 
 * 
 * JSONArray jsonValue = riskArray.getJSONObject(i).getJSONArray("docList");
 * System.out.println("doc size***" + jsonValue.length()); for (int j = 0; j <
 * jsonValue.length(); j++) { System.out.println("\n\njson value***" +
 * jsonValue.getJSONObject(j)); } }
 * 
 * 
 * } catch (JsonProcessingException e) { // TODO Auto-generated catch block
 * e.printStackTrace(); } return "ss"; }
 * 
 * }
 */