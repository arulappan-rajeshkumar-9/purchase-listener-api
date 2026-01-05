package com.shi.purchase.renewal.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.shi.purchase.ckyc.PincodeLocation;
import com.shi.purchase.model.entity.RenewalHistory;
import com.shi.purchase.renewal.pojo.OPIProductRisk;
import com.shi.purchase.renewal.pojo.PAIProductRisk;
import com.shi.purchase.utility.PurchaseUtility;

@Component
public class ProposalGenerate {
	private static final Logger logger = LoggerFactory.getLogger(ProposalGenerate.class);
	@Autowired
	PurchaseUtility purchaseUtility;

	@Autowired
	ProposalForm proposalPDF;

	@Autowired
	CKYCTopUp ckycPdfCreate;

	boolean process(JSONObject json) {
		try {
			new JSONArray(json.getJSONArray("PolicyInsuredDetail"));
		} catch (Exception e) {
			return false;
		}
		return true;
	}

	private static boolean processNominee(JSONObject json) {
		try {
			new JSONArray(json.getJSONArray("PolicyProposerNomineeDetail"));
		} catch (Exception e) {
			return false;
		}
		return true;
	}

	public JSONObject setProposalData(RenewalHistory renewal, JSONObject request, JSONObject addOnRequest, String baseProductCode) {
		logger.info("AddOn proposal request generate Start");
		JSONObject proposalEtt = new JSONObject();
		try {
			proposalEtt.put("callBackUrl", renewal.getCallBackUrl());
			proposalEtt.put("quoteId", renewal.getQuoteId());
			proposalEtt.put("sourceSystem", renewal.getSourceSystem());
			proposalEtt.put("baseProductCode", baseProductCode);
			proposalEtt.put("parentCount", "0");
			proposalEtt.put("adultCount", "1");
			proposalEtt.put("childCount", "0");
			JSONObject objectEtt = new JSONObject();
			objectEtt.put("address1", request.get("ProposerAddress1").toString());
			objectEtt.put("address2", request.get("ProposerAddress2").toString());
			objectEtt.put("addOnProductYN", "N");
			objectEtt.put("baseProductYN", "Y");
			objectEtt.put("leadId1", renewal.getLeadId());
			JSONArray addOnProduct = new JSONArray();
			objectEtt.put("addOnProduct", addOnProduct);
			objectEtt.put("custCatg", "AA");
			objectEtt.put("custType", "Individual");
			objectEtt.put("aadharCard", "");
			objectEtt.put("dateOfBirth", request.get("ProposerDOB").toString());
			objectEtt.put("divnCode", request.get("OfficeCode").toString());
			objectEtt.put("ffCode", request.get("SMCode").toString());
			objectEtt.put("firstName", request.get("ProposerName").toString());
			objectEtt.put("gender", request.get("ProposerGender").toString());
			objectEtt.put("gstIdYN", "N");
			objectEtt.put("installMethod", "");
			objectEtt.put("installmentYN", "N");
			objectEtt.put("intMdryCode", request.get("AgentCode").toString());
			objectEtt.put("mailId", request.get("ProposerEmail").toString());
			objectEtt.put("mobileNo", request.get("ProposerMobileNo").toString());
			objectEtt.put("panNo", request.get("ProposerPanNo").toString());
			objectEtt.put("panReqYN", request.get("ProposerPanNo").toString() != null ? "Y" : "N");
			objectEtt.put("aadharYN", "N");
			objectEtt.put("period", "1 Year");
			PincodeLocation addressDetails = null;
			if (request.has("Pincode") && request.get("Pincode") != null) {
				addressDetails = purchaseUtility.enquirePincode(request.get("Pincode").toString());
			}
			objectEtt.put("city", request.get("City").toString() != null ? request.get("City").toString()
					: addressDetails.getNameoftheCityorTown());
			objectEtt.put("state", addressDetails.getStateCode());
			objectEtt.put("subDistrict",
					request.get("SubDistrict").toString() != null ? request.get("SubDistrict").toString()
							: addressDetails.getSubDistrictCode());
			objectEtt.put("district", request.get("District").toString() != null ? request.get("District").toString()
					: addressDetails.getNameoftheDistrict());
			objectEtt.put("pincode", request.get("Pincode").toString());
			LocalDate now = LocalDate.now();
			LocalDate oneYearAfter = now.plusYears(1);
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/YYYY");
			objectEtt.put("polFmDt", formatter.format(now).toString());
			objectEtt.put("polToDt", formatter.format(oneYearAfter.minusDays(1)).toString());
			objectEtt.put("proposerAnnualIncome", "300000");
			objectEtt.put("proposerOccupation", "OCC13");
			objectEtt.put("resiAddres1", objectEtt.get("address1").toString());
			objectEtt.put("resiAddres2", objectEtt.get("address2").toString());
			objectEtt.put("resiCity", objectEtt.get("city").toString());
			objectEtt.put("resiDistrict", objectEtt.get("district").toString());
			objectEtt.put("resiPinCode", request.get("Pincode").toString());
			objectEtt.put("resiRuralUrban", "1");
			objectEtt.put("resiState", objectEtt.get("state").toString());
			objectEtt.put("resiSubDistrict", objectEtt.get("subDistrict").toString());
			objectEtt.put("ruralUrban", "1");
			objectEtt.put("scheme", "1A");
			objectEtt.put("plan", "");
			objectEtt.put("sumInsured", "");
				if(request.has("ProposerNomineeDetails")) {
					JSONObject NomineeArrays = request.getJSONObject("ProposerNomineeDetails");
					boolean isObjectNominee = processNominee(NomineeArrays);
					if (isObjectNominee == false) {
						JSONObject NomineeArray = NomineeArrays.getJSONObject("PolicyProposerNomineeDetail");
						ArrayList<Object> NomineeListArray = new ArrayList<>();
						JSONObject list = new JSONObject();
						list.put("nomineeRelationship", NomineeArray.get("NomineeRelationship").toString());
						list.put("nomineePercentage", NomineeArray.get("NomineePercentage").toString());
						list.put("nomineeName", NomineeArray.get("NomineeName").toString());
						list.put("nomineeDob", NomineeArray.get("NomineeDOB").toString());
						list.put("nomineeAge", NomineeArray.get("NomineeAge").toString());
						list.put("appointeeRelationship", NomineeArray.get("AppointeeRelationship").toString());
						list.put("appointeeName", NomineeArray.get("AppointeeName").toString());
						list.put("appointeeDOB", NomineeArray.get("AppointeeDOB").toString());
						list.put("appointeeAge", NomineeArray.get("AppointeeAge").toString());
						NomineeListArray.add(list);
						objectEtt.put("proposerNominee", NomineeListArray);
					} else {
						JSONArray NomineeArray = NomineeArrays.getJSONArray("PolicyProposerNomineeDetail");
						ArrayList<Object> NomineeListArray = new ArrayList<>();
						for (int i = 0; i < NomineeArray.length(); i++) {
							JSONObject findlist = NomineeArray.getJSONObject(i);
							JSONObject list = new JSONObject();
							list.put("nomineeRelationship", findlist.get("NomineeRelationship").toString());
							list.put("nomineePercentage", findlist.get("NomineePercentage").toString());
							list.put("nomineeName", findlist.get("NomineeName").toString());
							list.put("nomineeDob", findlist.get("NomineeDOB").toString());
							list.put("nomineeAge", findlist.get("NomineeAge").toString());
							list.put("appointeeRelationship", findlist.get("AppointeeRelationship").toString());
							list.put("appointeeName", findlist.get("AppointeeName").toString());
							list.put("appointeeDOB", findlist.get("AppointeeDOB").toString());
							list.put("appointeeAge", findlist.get("AppointeeAge").toString());
							NomineeListArray.add(list);
						}
						objectEtt.put("proposerNominee", NomineeListArray);
					}
				}else {
					ArrayList<Object> NomineeListArray = new ArrayList<>();
					JSONObject list = new JSONObject();
					list.put("nomineeRelationship", "");
					list.put("nomineePercentage", "");
					list.put("nomineeName", "");
					list.put("nomineeDob", "");
					list.put("nomineeAge", "");
					list.put("appointeeRelationship", "");
					list.put("appointeeName", "");
					list.put("appointeeDOB", "");
					list.put("appointeeAge", "");
					NomineeListArray.add(list);
					objectEtt.put("proposerNominee", NomineeListArray);
				}
			JSONObject insuredDetailss = request.getJSONObject("InsuredDetails");
			boolean isObject = process(insuredDetailss);
			if (isObject == true) {
				JSONArray insuredDetails = insuredDetailss.getJSONArray("PolicyInsuredDetail");
				ArrayList<Object> insuredListArray = new ArrayList<>();
				for (int i = 0; i < insuredDetails.length(); i++) {
					PAIProductRisk paiProduct = new PAIProductRisk();
					OPIProductRisk opiProduct = new OPIProductRisk();
					if (insuredDetails.getJSONObject(i).get("Relation") != null
							&& insuredDetails.getJSONObject(i).get("Relation").equals(addOnRequest.get("relation"))) {
						if (addOnRequest.get("productId").toString().equals("ACC-PRD-015")) {
							paiProduct.setAgeInYears(insuredDetails.getJSONObject(i).get("Age").toString());
							paiProduct.setDateOfBirth(addOnRequest.get("dob").toString());
							paiProduct.setHeight(insuredDetails.getJSONObject(i).get("Height").toString());
							paiProduct.setInsGender(insuredDetails.getJSONObject(i).get("Gender").toString());
							paiProduct.setInsRelation(addOnRequest.get("relation").toString());
							paiProduct.setInsuredName(insuredDetails.getJSONObject(i).get("InsuredName").toString());
							paiProduct.setOccupation("OCC1");
							paiProduct.setWeight(insuredDetails.getJSONObject(i).get("Weight").toString());
							paiProduct.setTable1CoverSI("");
							paiProduct.setTable2CoverSI(addOnRequest.get("insuranceCoverTableB").toString() != null
									? addOnRequest.get("insuranceCoverTableB").toString()
									: "");
							paiProduct.setRiskGroup(addOnRequest.get("riskGroup").toString() != null
									? addOnRequest.get("riskGroup").toString()
									: "");
							paiProduct.setTable3CoverSI("");
							paiProduct.setPreExstDisease("NONE");
							paiProduct
									.setMedicalExtension(addOnRequest.get("medicalExpensesExtensionCover").toString());
							paiProduct.setIncomeDocument(addOnRequest.get("incomeDoc").toString());
							paiProduct.setPortabilityYN("N");
							paiProduct.setWinterSportsYN("");
							paiProduct.setFamilyYN("");
							paiProduct.setCumBonus("");
							paiProduct.setMajorDisability("");
							paiProduct.setHospitalCashYN("");
							paiProduct.setConvalescenceYN("");
							paiProduct.setHospitalCashYN("");
							paiProduct.setProofOfIncome("");
							objectEtt.put("sumInsured", addOnRequest.get("insuranceCoverTableB").toString());
							proposalEtt.put("productCode", addOnRequest.get("productId").toString());
							proposalEtt.put("productType", addOnRequest.get("productType").toString());
							proposalEtt.put("leadId", addOnRequest.get("leadId").toString());

						} else {
							opiProduct.setAgeInYears(insuredDetails.getJSONObject(i).get("Age").toString());
							opiProduct.setDateOfBirth(addOnRequest.get("dob").toString());
							opiProduct.setHeight(insuredDetails.getJSONObject(i).get("Height").toString());
							opiProduct.setInsGender(insuredDetails.getJSONObject(i).get("Gender").toString());
							opiProduct.setInsRelation(addOnRequest.get("relation").toString());
							opiProduct.setInsuredName(insuredDetails.getJSONObject(i).get("InsuredName").toString());
							opiProduct.setOccupation("OCC1");
							opiProduct.setWeight(insuredDetails.getJSONObject(i).get("Weight").toString());
							opiProduct.setPortabilityYN("N");
							opiProduct.setPreExstDisease("NONE");
							opiProduct.setSumInsured(addOnRequest.get("insuranceCover").toString());
							opiProduct.setPlan(addOnRequest.get("plan").toString());
							opiProduct.setProofOfIncome("");
							objectEtt.put("plan", addOnRequest.get("plan").toString());
							objectEtt.put("sumInsured", addOnRequest.get("insuranceCover").toString());
							proposalEtt.put("productCode", addOnRequest.get("productId").toString());
							proposalEtt.put("productType", addOnRequest.get("productType").toString());
							proposalEtt.put("leadId", addOnRequest.get("leadId").toString());
							
						}
						if (proposalEtt.getString("productCode").equals("ACC-PRD-015")) {
							insuredListArray.add(paiProduct);
						} else {
							insuredListArray.add(opiProduct);
						}
						break;
					}
				}
				objectEtt.put("riskInfo", insuredListArray);
			} else {
				JSONObject insuredDetails = insuredDetailss.getJSONObject("PolicyInsuredDetail");
				PAIProductRisk paiProduct = new PAIProductRisk();
				OPIProductRisk opiProduct = new OPIProductRisk();
				ArrayList<Object> insuredListArray = new ArrayList<>();
				if (insuredDetails.get("Relation") != null
						&& insuredDetails.get("Relation").equals(addOnRequest.get("relation"))) {
					if (addOnRequest.get("productId").toString().equals("ACC-PRD-015")) {
						paiProduct.setAgeInYears(insuredDetails.get("Age").toString());
						paiProduct.setDateOfBirth(addOnRequest.get("dob").toString());
						paiProduct.setHeight(insuredDetails.get("Height").toString());
						paiProduct.setInsGender(insuredDetails.get("Gender").toString());
						paiProduct.setInsRelation(addOnRequest.get("relation").toString());
						paiProduct.setInsuredName(insuredDetails.get("InsuredName").toString());
						paiProduct.setOccupation("OCC1");
						paiProduct.setWeight(insuredDetails.get("Weight").toString());
						paiProduct.setTable1CoverSI("");
						paiProduct.setPreExstDisease("NONE");
						paiProduct.setWinterSportsYN("");
						paiProduct.setFamilyYN("");
						paiProduct.setCumBonus("");
						paiProduct.setMajorDisability("");
						paiProduct.setHospitalCashYN("");
						paiProduct.setConvalescenceYN("");
						paiProduct.setHospitalCashYN("");
						paiProduct.setRiskGroup(addOnRequest.get("riskGroup").toString() != null
								? addOnRequest.get("riskGroup").toString()
								: "");
						paiProduct.setTable2CoverSI(addOnRequest.get("insuranceCoverTableB").toString() != null
								? addOnRequest.get("insuranceCoverTableB").toString()
								: "");
						paiProduct.setTable3CoverSI("");
						paiProduct.setPortabilityYN("N");
						paiProduct.setMedicalExtension(addOnRequest.get("medicalExpensesExtensionCover").toString());
						paiProduct.setIncomeDocument(addOnRequest.get("incomeDoc").toString());
						paiProduct.setProofOfIncome("");
						objectEtt.put("sumInsured", addOnRequest.get("insuranceCoverTableB").toString());
						proposalEtt.put("productCode", addOnRequest.get("productId").toString());
						proposalEtt.put("productType", addOnRequest.get("productType").toString());
						proposalEtt.put("leadId", addOnRequest.get("leadId").toString());
					} else {
						opiProduct.setAgeInYears(insuredDetails.get("Age").toString());
						opiProduct.setDateOfBirth(addOnRequest.get("dob").toString());
						opiProduct.setHeight(insuredDetails.get("Height").toString());
						opiProduct.setInsGender(insuredDetails.get("Gender").toString());
						opiProduct.setInsRelation(addOnRequest.get("relation").toString());
						opiProduct.setInsuredName(insuredDetails.get("InsuredName").toString());
						opiProduct.setOccupation("OCC1");
						opiProduct.setWeight(insuredDetails.get("Weight").toString());
						opiProduct.setPortabilityYN("N");
						opiProduct.setPreExstDisease("NONE");
						opiProduct.setPlan(addOnRequest.get("plan").toString());
						opiProduct.setSumInsured(addOnRequest.get("insuranceCover").toString());
						opiProduct.setProofOfIncome("");
						objectEtt.put("sumInsured", addOnRequest.get("insuranceCover").toString());
						objectEtt.put("plan", addOnRequest.get("plan").toString());
						proposalEtt.put("productCode", addOnRequest.get("productId").toString());
						proposalEtt.put("productType", addOnRequest.get("productType").toString());
						proposalEtt.put("leadId", addOnRequest.get("leadId").toString());
					}
				}
				if (proposalEtt.getString("productCode").equals("ACC-PRD-015")) {
					insuredListArray.add(paiProduct);
				} else {
					insuredListArray.add(opiProduct);
				}
				objectEtt.put("riskInfo", insuredListArray);
			}
			JSONObject proposerBank = new JSONObject();
			if (request.has("BankDetails")) {
				JSONObject bankDetails = request.getJSONObject("BankDetails");
				Object policyBankDetail = bankDetails.get("PolicyBankDetail");
				if(policyBankDetail instanceof JSONObject) {
					proposerBank.put("accountNo", bankDetails.getJSONObject("PolicyBankDetail").get("AccountNo"));
					proposerBank.put("accountType", bankDetails.getJSONObject("PolicyBankDetail").get("AccountType"));
					proposerBank.put("bankBranchName", bankDetails.getJSONObject("PolicyBankDetail").get("BranchName"));
					proposerBank.put("bankName", bankDetails.getJSONObject("PolicyBankDetail").get("BankName"));
					proposerBank.put("ifscCode", bankDetails.getJSONObject("PolicyBankDetail").get("IFSCCode"));
					proposerBank.put("nameAsPerBank", bankDetails.getJSONObject("PolicyBankDetail").get("NameAsPerBank"));
					objectEtt.put("proposerBank", proposerBank);
				}else {
					JSONArray policyBankDetailArray = bankDetails.getJSONArray("PolicyBankDetail");
					proposerBank.put("accountNo", policyBankDetailArray.getJSONObject(0).get("AccountNo"));
					proposerBank.put("accountType", policyBankDetailArray.getJSONObject(0).get("AccountType"));
					proposerBank.put("bankBranchName", policyBankDetailArray.getJSONObject(0).get("BranchName"));
					proposerBank.put("bankName", policyBankDetailArray.getJSONObject(0).get("BankName"));
					proposerBank.put("ifscCode", policyBankDetailArray.getJSONObject(0).get("IFSCCode"));
					proposerBank.put("nameAsPerBank", policyBankDetailArray.getJSONObject(0).get("NameAsPerBank"));
					objectEtt.put("proposerBank", proposerBank);
				}
			} else {
				proposerBank.put("accountNo", "");
				proposerBank.put("accountType", "");
				proposerBank.put("bankBranchName", "");
				proposerBank.put("bankName", "");
				proposerBank.put("ifscCode", "");
				proposerBank.put("nameAsPerBank", "");
				objectEtt.put("proposerBank", proposerBank);
			}
			proposalEtt.put("objPolicyEntryETT", objectEtt);
			String proposalFrom = proposalPDF.export(proposalEtt);
			JSONArray documents = new JSONArray();
			JSONObject proposalFroms = new JSONObject();
			proposalFroms.put("Proposal_Form", proposalFrom);
			documents.put(proposalFroms);
			JSONArray doc = objectEtt.getJSONArray("riskInfo");
			JSONObject docList = doc.getJSONObject(0);
			docList.put("docList", documents);
			if (StringUtils.isNotBlank(proposalEtt.getJSONObject("objPolicyEntryETT").get("panNo").toString())
					&& StringUtils.isNotBlank(proposalEtt.getJSONObject("objPolicyEntryETT").get("dateOfBirth").toString())) {
				String[] dateOfBirth = proposalEtt.getJSONObject("objPolicyEntryETT").getString("dateOfBirth")
						.split("/");
				String dob = dateOfBirth[0] + "-" + dateOfBirth[1] + "-" + dateOfBirth[2];
				JSONObject ckycResponse = proposalPDF
						.enquireCkyc(proposalEtt.getJSONObject("objPolicyEntryETT").get("panNo").toString(), dob);
				if (ckycResponse != null && ckycResponse.getString("status").equalsIgnoreCase("success")) {
					JSONObject ckycDetails = new JSONObject();
					proposalEtt.getJSONObject("objPolicyEntryETT").put("ckycDetails", ckycDetails);
					proposalEtt.getJSONObject("objPolicyEntryETT").put("ckycYN", "Y");
					proposalEtt.getJSONObject("objPolicyEntryETT").put("ckycNumber",
							ckycResponse.getString("ckycNumber"));
				} else {
					JSONObject ckyc = addOnProduct(proposalEtt.toString());
					if (ckyc.getString("status").equals("success")) {
						ckyc.remove("status");
						proposalEtt.getJSONObject("objPolicyEntryETT").put("ckycDetails", ckyc);
						proposalEtt.getJSONObject("objPolicyEntryETT").put("ckycYN", "N");
						proposalEtt.getJSONObject("objPolicyEntryETT").put("ckycNumber", "");
					} else {
						JSONObject ckycDetails = new JSONObject();
						proposalEtt.getJSONObject("objPolicyEntryETT").put("ckycDetails", ckycDetails);
						proposalEtt.getJSONObject("objPolicyEntryETT").put("ckycYN", "Y");
						proposalEtt.getJSONObject("objPolicyEntryETT").put("ckycNumber", "0000000000000");
					}
				}
			} else {
				JSONObject ckyc = addOnProduct(proposalEtt.toString());
				if (ckyc.getString("status").equals("success")) {
					ckyc.remove("status");
					proposalEtt.getJSONObject("objPolicyEntryETT").put("ckycDetails", ckyc);
					proposalEtt.getJSONObject("objPolicyEntryETT").put("ckycYN", "N");
					proposalEtt.getJSONObject("objPolicyEntryETT").put("ckycNumber", "");
				} else {
					JSONObject ckycDetails = new JSONObject();
					proposalEtt.getJSONObject("objPolicyEntryETT").put("ckycDetails", ckycDetails);
					proposalEtt.getJSONObject("objPolicyEntryETT").put("ckycYN", "Y");
					proposalEtt.getJSONObject("objPolicyEntryETT").put("ckycNumber", "0000000000000");
				}
			}
			proposalEtt.put("status", "success");
		} catch (Exception e) {
			proposalEtt.put("status", "failure");
			e.printStackTrace();
			logger.error("AddOn proposal request generate Error! ->{}", e.getMessage());
		}
		logger.info("AddOn proposal request generate End");
		return proposalEtt;
	}

	public JSONObject addOnProduct(String requests) {
		logger.info("AddOn product CKYC details request generate Start");
		JSONObject requestData = new JSONObject();
		JSONObject requestDatas = new JSONObject();
		try {
			JSONObject request = new JSONObject(requests);
			requestData.put("dob", request.getJSONObject("objPolicyEntryETT").get("dateOfBirth"));
			requestData.put("gender", "M");
			requestData.put("maritalStatus", "Single");
			requestData.put("residentialStatus", "Resident");
			requestData.put("sameAsPermAddr", "Y");
			requestData.put("appId", "");
			requestData.put("ckycId", "");
			requestData.put("partyId", "");
			requestData.put("propNumber", "");
			JSONObject address = new JSONObject();
			address.put("country", "IN");
			address.put("district", request.getJSONObject("objPolicyEntryETT").get("district"));
			address.put("line1", request.getJSONObject("objPolicyEntryETT").get("address1"));
			address.put("line2", request.getJSONObject("objPolicyEntryETT").get("address2"));
			address.put("line3", "");
			address.put("pincode", request.getJSONObject("objPolicyEntryETT").get("pincode"));
			address.put("state", request.getJSONObject("objPolicyEntryETT").get("state"));
			address.put("vtc", request.getJSONObject("objPolicyEntryETT").get("city"));
			JSONObject motherDetails = new JSONObject();
			motherDetails.put("firstName", "");
			motherDetails.put("lastName", "");
			motherDetails.put("middleName", "");
			motherDetails.put("prefix", "");
			JSONObject insuredDetails = new JSONObject();
			JSONObject insured = (JSONObject) request.getJSONObject("objPolicyEntryETT").getJSONArray("riskInfo")
					.get(0);
			insuredDetails.put("firstName", insured.get("insuredName"));
			insuredDetails.put("lastName", ".");
			insuredDetails.put("middleName", "");
			if (insured.get("insGender") != null && insured.get("insGender").toString().contains("M")) {
				insuredDetails.put("prefix", "mr");
			} else {
				insuredDetails.put("prefix", "mrs");
			}
			JSONObject fatherOrSpouseDetails = new JSONObject();
			fatherOrSpouseDetails.put("fatherOrSpouse", "1");
			fatherOrSpouseDetails.put("firstName", request.getJSONObject("objPolicyEntryETT").get("firstName"));
			fatherOrSpouseDetails.put("lastName", ".");
			fatherOrSpouseDetails.put("middleName", "");
			fatherOrSpouseDetails.put("prefix", "mr");
			JSONObject pepDetails = new JSONObject();
			pepDetails.put("pep", "N");
			pepDetails.put("pepRemarks", "");
			JSONObject amlDetails = new JSONObject();
			amlDetails.put("incomeSource", "salariedperson");
			amlDetails.put("occupation", "OCC13");
			amlDetails.put("pepDetails", pepDetails);
			requestData.put("permanentAddr", address);
			requestData.put("currentAddr", address);
			requestData.put("motherDetails", motherDetails);
			requestData.put("insuredDetails", insuredDetails);
			requestData.put("fatherOrSpouseDetails", fatherOrSpouseDetails);
			requestData.put("amlDetails", amlDetails);
			JSONObject imageDetails = new JSONObject();
			JSONArray image = new JSONArray();
			imageDetails.put("count", "3");
			if (request.getJSONObject("objPolicyEntryETT").get("panNo") != null) {
				JSONObject panResponse = proposalPDF
						.enquireCkyc(request.getJSONObject("objPolicyEntryETT").get("panNo").toString(), "Y");
				if (panResponse != null && panResponse.get("status").equals("success")) {
					String ckyFile = proposalPDF.filemerge(panResponse.getString("photo"),
							panResponse.getString("imageType"), request.get("leadId").toString());
					JSONObject image1 = new JSONObject();
					image1.put("docCode", "105");
					image1.put("docId", ckyFile);
					JSONObject image2 = new JSONObject();
					image2.put("docCode", "125");
					image2.put("docId", ckyFile);
					image.put(image1);
					image.put(image2);
					imageDetails.put("images", image);
				} else {
					JSONObject image1 = new JSONObject();
					image1.put("docCode", "105");
					JSONObject ckycPdf = ckycPdfCreate.export(request);
					JSONObject image2 = new JSONObject();
					if (ckycPdf.get("status").equals("success")) {
						image1.put("docId", ckycPdf.get("fileName"));
						image2.put("docId", ckycPdf.get("fileName"));
					} else {
						image1.put("docId", "");
						image2.put("docId", "");
					}
					image2.put("docCode", "125");
					image.put(image1);
					image.put(image2);
					imageDetails.put("images", image);
				}
			}
			requestData.put("imageDetails", imageDetails);
			requestDatas.put("requestData", requestData);
			requestDatas.put("status", "success");
		} catch (Exception e) {
			requestDatas.put("status", "failure");
			logger.error("AddOn product CKYC details request generate error! ->", e.getMessage());
		}
		logger.info("AddOn product CKYC details request generate End");
		return requestDatas;
	}
}
