package com.shi.purchase.bancs.prosalreqestDto;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.apiDto.MemberDetails;
import com.shi.purchase.bancs.apiDto.MultiSetDetail;
import com.shi.purchase.bancs.apiDto.MultiSetProperty;
import com.shi.purchase.bancs.apiDto.PartyProperty;
import com.shi.purchase.bancs.apiDto.Property;
import com.shi.purchase.bancs.apiDto.RiskCoverDetail;
import com.shi.purchase.bancs.apiDto.RiskDetail;
import com.shi.purchase.bancs.apiDto.RiskProperty;
import com.shi.purchase.bancs.apiDto.SimpleProperty;
import com.shi.purchase.bancs.flexi.CommonQuestions;
import com.shi.purchase.bancs.flexi.FlexiOptionalCover;
import com.shi.purchase.bancs.superstar.SuperStarMedicalQuestions;
import com.shi.purchase.bancs.superstar.SuperStarOptionalCover;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.constant.BancsConstant;

@Component
public class riskDetailData {

	private static final Logger logger = LoggerFactory.getLogger(riskDetailData.class);

	@Autowired
	ProposalUtil ProsalUtil;
	@Autowired
	GetFileList docFileListUtil;
	@Autowired
	CommonObjects commonObj;

	public ArrayList<RiskDetail> getRiskDetails(ClientRequestRoot root, String productCode) {
		ArrayList<RiskDetail> riskDetailsList = new ArrayList<>();
		ArrayList<RiskCoverDetail> riskCoverdetailList = new ArrayList<>();
		try {
			ObjectMapper om = new ObjectMapper();
			ArrayList<RiskInfo> riskListReqdetails = root.getObjPolicyEntryETT().getRiskInfo();
			ArrayList<RiskInfo> riskListReq = new ArrayList<>();

			// setting REL_01 frist
			Optional<RiskInfo> RiskSelfObj = riskListReqdetails.stream()
					.filter(r -> r.getInsRelation().equals("REL_01") || r.getInsRelation().equals("S")).findAny();
			if (RiskSelfObj.isPresent()) {
				riskListReq.add(RiskSelfObj.get());
				riskListReq.addAll(riskListReqdetails.stream().filter(r -> !r.getInsRelation().equals("REL_01"))
						.filter(s -> !s.getInsRelation().equals("S")).collect(Collectors.toList()));
			} else {
				riskListReq = riskListReqdetails;
			}

			int i = 1;
			for (RiskInfo riskInfoReq : riskListReq) {

				RiskDetail riskDetails = new RiskDetail();
				riskDetails.setRiskSerialNumber(Integer.toString(i));

				riskDetails.setRiskCode(BancsConstant.MEMBER);
				MemberDetails riskMemberDetails = new MemberDetails();
				PartyProperty partyProtery = new PartyProperty();
				ArrayList<SimpleProperty> simpleProperty = new ArrayList<>();
				String relation = ProsalUtil.getRelation(riskInfoReq.getInsRelation(), riskInfoReq.getInsGender());
				logger.info("relation is = {}", relation);
				riskMemberDetails.setStakeCode(ProsalUtil.ispolicyHloder(relation));
				riskMemberDetails.setTypeOfParty("I");
				riskMemberDetails.setGender(ProsalUtil.getGender(riskInfoReq.getInsGender()));
				riskMemberDetails.setTitle(ProsalUtil.getTitle(riskInfoReq.getInsGender()));
				riskMemberDetails.setFirstName(riskInfoReq.getInsuredName());
				riskMemberDetails.setLastName("");
				riskMemberDetails.setDateOfBirth(riskInfoReq.getDateOfBirth());
				String occMessageCod = BancsConstant.OCCUINSLVEL;
				if (StringUtils.isNotBlank(root.getObjPolicyEntryETT().getIsAddonProduct2())
						&& BancsConstant.YES.equals(root.getObjPolicyEntryETT().getIsAddonProduct2())) {
//					String strproducCode = ProsalUtil.getCommonMessage(BancsConstant.ADDONPRODCUT_INS,
//							BancsConstant.COMMON);
//					if (StringUtils.isNotBlank(strproducCode)) {
//						List<String> allowedProductCodes = Arrays.asList(strproducCode.split(","));
//						if (allowedProductCodes.contains(productCode)) {
//							occMessageCod = BancsConstant.OCCINSADDON + productCode;
//						}
//					}

					riskMemberDetails.setOccupation(riskInfoReq.getOccupation());
				} else if (root.getIsRenewalAddOn() != null && root.getIsRenewalAddOn().equalsIgnoreCase("Y")) {
					String occ = root.getObjPolicyEntryETT().getProposerOccupation();
					if (StringUtils.isNotBlank(occ)) {
						riskMemberDetails.setOccupation(root.getObjPolicyEntryETT().getProposerOccupation());
					} else {
						riskMemberDetails.setOccupation("020");
					}
				} else {
					String insOccupation = ProsalUtil.getOccupationCode(riskInfoReq.getOccupation(), productCode,
							occMessageCod);
					logger.info("Occupation insureLevel Code*****" + occMessageCod);
					if (StringUtils.isNotBlank(insOccupation)) {
						riskMemberDetails.setOccupation(insOccupation);
					}
				}

				simpleProperty.add(new SimpleProperty(BancsConstant.PARTY_TYPE, ""));
				simpleProperty.add(new SimpleProperty(BancsConstant.POLICY_HOL_TYPE, BancsConstant.CUSTOMER));
				simpleProperty.add(new SimpleProperty(BancsConstant.TYPE_OF_MEMBER, BancsConstant.CUSTOMER));

				String annualIncome1 = root.getObjPolicyEntryETT().getProposerAnnualIncome();
				if (StringUtils.isEmpty(annualIncome1)) {
					simpleProperty.add(new SimpleProperty(BancsConstant.ANNUAL_INCOME, ""));
				} else {
					simpleProperty.add(new SimpleProperty(BancsConstant.ANNUAL_INCOME, annualIncome1));

				}
				simpleProperty.add(new SimpleProperty(BancsConstant.PARTY_CLASSFICATION, BancsConstant.GC));
				simpleProperty.add(new SimpleProperty(BancsConstant.SUB_POLICY_HOL, BancsConstant.IND));

				simpleProperty.add(new SimpleProperty(BancsConstant.ZONE, root.getObjPolicyEntryETT().pincode));
				simpleProperty.add(new SimpleProperty(BancsConstant.PHYSICALLY_CHALLENGED, BancsConstant.NO));
				simpleProperty.add(new SimpleProperty(BancsConstant.AADHAAR_NO, ProsalUtil.getAdharNo(root)));
				simpleProperty.add(new SimpleProperty(BancsConstant.SUB_CAT_OF_MEM, BancsConstant.Individual));
				simpleProperty.add(new SimpleProperty(BancsConstant.PARTY_SUB_CAT, BancsConstant.GOVT));
				// simpleProperty.add(new SimpleProperty("eIA Credit Required", ""));
				// simpleProperty.add(new SimpleProperty("eIA Available", ""));
				// simpleProperty.add(new SimpleProperty("eIA Required", ""));
				// simpleProperty.add(new SimpleProperty("eIA Number", ""));
				// simpleProperty.add(new SimpleProperty("eIA when linked", ""));
				// simpleProperty.add(new SimpleProperty("ePOlicy Required", ""));
				// simpleProperty.add(new SimpleProperty("eIA Status", ""));
				// simpleProperty.add(new SimpleProperty("Insurance Repository Code", ""));
				partyProtery.setSimpleProperty(simpleProperty);
				riskMemberDetails.setPartyProperty(partyProtery);
				riskDetails.setMemberDetails(riskMemberDetails);

				String PEDYESNO = BancsConstant.Y;
				boolean isPed = true;
				String ped = riskInfoReq.getPreExstDisease();
				logger.info("PED = {}", ped);
				if (StringUtils.isNotBlank(ped)) {
					if (ped.equals("NONE")) {
						isPed = false;
						PEDYESNO = BancsConstant.N;
					}
				}
				RiskProperty riskProperty = new RiskProperty();
				ArrayList<SimpleProperty> riskSimpleProperty = new ArrayList<>();
				ArrayList<MultiSetProperty> multiSetProperty = new ArrayList<>();
				if (BancsConstant.HDIAIND4.equals(productCode) || BancsConstant.HDIAFLT4.equals(productCode)) {
					/*
					 * if (BancsConstant.PLAN_A.equals(plan)) { plan= BancsConstant.PLANA; } if
					 * (BancsConstant.PLAN_B.equals(plan)) { plan= BancsConstant.PLANB; }
					 * riskSimpleProperty.add(new SimpleProperty(BancsConstant.PLAN, plan));
					 */
					riskSimpleProperty
							.add(new SimpleProperty(BancsConstant.Diabetes_Type, riskInfoReq.getDiabeticType()));

				}
				if (BancsConstant.HCIMIND1.equals(productCode)) {
					riskSimpleProperty
							.add(new SimpleProperty(BancsConstant.MEMBER_SUM_INSURED, riskInfoReq.getSumInsured()));
				}

				if (root.getProductType().equals(BancsConstant.INDIVIDUAL)) {
					// riskSimpleProperty.add(new SimpleProperty(BancsConstant.SUM_INSURED,
					// riskInfoReq.getSumInsured()));
					if (BancsConstant.SUPERSTARPRODUCT.equals(productCode)
							&& "Unlimited".equals(riskInfoReq.getSumInsured())) {
						riskSimpleProperty.add(new SimpleProperty(BancsConstant.MEMBER_SUM_INSURED, "9999999999"));
					} else if("HSSSSTD1OUTPIND1".equals(root.getObjPolicyEntryETT().getBaseProductcode())) {
						
						riskSimpleProperty
						.add(new SimpleProperty(BancsConstant.MEMBER_SUM_INSURED, root.getObjPolicyEntryETT().getSumInsured()));
					} else {
						riskSimpleProperty
								.add(new SimpleProperty(BancsConstant.MEMBER_SUM_INSURED, riskInfoReq.getSumInsured()));
					}

					if (StringUtils.isNotBlank(root.getObjPolicyEntryETT().getAddOnCvrSec1YN())) {
						riskSimpleProperty.add(new SimpleProperty(BancsConstant.EXTRA_PRODUCT_SECTION_I,
								root.getObjPolicyEntryETT().getAddOnCvrSec1YN()));
					} else {
						riskSimpleProperty
								.add(new SimpleProperty(BancsConstant.EXTRA_PRODUCT_SECTION_I, BancsConstant.N));
					}
					if (StringUtils.isNotBlank(riskInfoReq.getDeduction())) {

						riskSimpleProperty
								.add(new SimpleProperty(BancsConstant.EXTRA_PRODUCT_SECTION_II, BancsConstant.Y));
						riskSimpleProperty.add(new SimpleProperty(BancsConstant.EXTRA_PRODUCT_DEDUCTIBLE_AMOUN,
								riskInfoReq.getDeduction()));
						riskSimpleProperty
								.add(new SimpleProperty(BancsConstant.WHETHER_DEDUCTIBLE_OPTED, BancsConstant.Y));
					} else {
						riskSimpleProperty
								.add(new SimpleProperty(BancsConstant.WHETHER_DEDUCTIBLE_OPTED, BancsConstant.N));
					}
					riskSimpleProperty
							.add(new SimpleProperty(BancsConstant.DEDUCTIBLE_AMOUNT_INDI, riskInfoReq.getDeduction()));

					String group = "";
					if (!StringUtils.isEmpty(riskInfoReq.getRiskGroup())) {
						if (BancsConstant.RG1.equals(riskInfoReq.getRiskGroup())) {
							group = BancsConstant.GROUPI;
						}
						if (BancsConstant.RG2.equals(riskInfoReq.getRiskGroup())) {
							group = BancsConstant.GROUPII;
						}
						if (BancsConstant.RG3.equals(riskInfoReq.getRiskGroup())) {
							group = BancsConstant.GROUPIII;
						}
					}
					riskSimpleProperty.add(new SimpleProperty(BancsConstant.GROUPINSURED, group));

					String plan = "";
					if (!StringUtils.isEmpty(root.getObjPolicyEntryETT().getPlan())
							&& !"null".equals(root.getObjPolicyEntryETT().getPlan())) {
						plan = root.objPolicyEntryETT.getPlan();
						if (BancsConstant.HDIAIND4.equals(productCode) || BancsConstant.HDIAFLT4.equals(productCode)) {
							/*
							 * if (BancsConstant.PLAN_A.equals(plan)) { plan= BancsConstant.PLANA; } if
							 * (BancsConstant.PLAN_B.equals(plan)) { plan= BancsConstant.PLANB; }
							 * riskSimpleProperty.add(new SimpleProperty(BancsConstant.PLAN, plan));
							 */
							// riskSimpleProperty.add(new SimpleProperty(BancsConstant.Diabetes_Type,
							// "TYPE2"));

						}
					}
					if (StringUtils.isNotEmpty(productCode)) {
						plan = plan.replace("PLATINUM", "PLATINAM");
					}
					riskSimpleProperty.add(new SimpleProperty(BancsConstant.MEMBER_PLAN, plan));

					// Super Surplus Individual
					if (BancsConstant.HSSPIND4.equals(productCode)
							&& StringUtils.isNotBlank(riskInfoReq.getDeduction())) {
						riskSimpleProperty.add(
								new SimpleProperty(BancsConstant.DEFINED_LIMIT_DEDUCTIBLE, riskInfoReq.getDeduction()));
					}
					if (BancsConstant.SUPERSTARPRODUCT.equals(productCode)
							&& "Unlimited".equals(riskInfoReq.getSumInsured())) {
						riskSimpleProperty.add(new SimpleProperty(BancsConstant.SUM_INSURED, "9999999999"));
					} else {
						riskSimpleProperty
								.add(new SimpleProperty(BancsConstant.SUM_INSURED, riskInfoReq.getSumInsured()));
					}

					// hospital Cash
					if (BancsConstant.HCSHIND1.equals(productCode)) {
						riskSimpleProperty.add(new SimpleProperty(BancsConstant.NO_OF_DAYS, riskInfoReq.getDays()));
						riskSimpleProperty
								.add(new SimpleProperty(BancsConstant.LIMIT_DAILY_CASH, riskInfoReq.getSumInsured()));

					}

				}
				// Floater setting
				if (!root.getProductType().equals(BancsConstant.INDIVIDUAL)
						&& (BancsConstant.YNGSTAR1.equals(productCode) || BancsConstant.YNGSTAR3.equals(productCode))) {
					String plan = "";
					if (!StringUtils.isEmpty(root.getObjPolicyEntryETT().getPlan())
							&& !"null".equals(root.getObjPolicyEntryETT().getPlan())) {
						plan = root.objPolicyEntryETT.getPlan();
					}

					riskSimpleProperty.add(new SimpleProperty(BancsConstant.MEMBER_PLAN, plan));
					riskSimpleProperty.add(new SimpleProperty(BancsConstant.MEMBER_LEVEL_PLAN, plan));
				}

				if (StringUtils.isNotEmpty(riskInfoReq.getTable1CoverSI())) {
					riskSimpleProperty
							.add(new SimpleProperty(BancsConstant.SUM_INSURED_TABLE_A, riskInfoReq.getTable1CoverSI()));
				} else {
					riskSimpleProperty.add(new SimpleProperty(BancsConstant.SUM_INSURED_TABLE_A, "0"));
				}
				if (StringUtils.isNotEmpty(riskInfoReq.getTable2CoverSI())) {
					riskSimpleProperty
							.add(new SimpleProperty(BancsConstant.SUM_INSURED_TABLE_B, riskInfoReq.getTable2CoverSI()));
				} else {
					riskSimpleProperty.add(new SimpleProperty(BancsConstant.SUM_INSURED_TABLE_B, "0"));
				}
				if (StringUtils.isNotEmpty(riskInfoReq.getTable3CoverSI())) {
					riskSimpleProperty
							.add(new SimpleProperty(BancsConstant.SUM_INSURED_TABLE_C, riskInfoReq.getTable3CoverSI()));
				} else {
					riskSimpleProperty.add(new SimpleProperty(BancsConstant.SUM_INSURED_TABLE_C, "0"));
				}

				riskSimpleProperty.add(new SimpleProperty(BancsConstant.EARNING_STATUS, BancsConstant.EARNING)); //
				String annualIncome = root.getObjPolicyEntryETT().getProposerAnnualIncome();
				if (StringUtils.isNotBlank(annualIncome) && !"0".equals(annualIncome)) {
					riskSimpleProperty.add(new SimpleProperty(BancsConstant.MONTHLY_INCOME,
							ProsalUtil.getMonthlyIncome(annualIncome)));
				} else {
					riskSimpleProperty.add(new SimpleProperty(BancsConstant.MONTHLY_INCOME, ""));
				}
				riskSimpleProperty.add(
						new SimpleProperty(BancsConstant.HEIGHT, ProsalUtil.heightMeterToCm(riskInfoReq.getHeight())));
				riskSimpleProperty.add(new SimpleProperty(BancsConstant.WEIGHT, riskInfoReq.getWeight()));
				riskSimpleProperty.add(new SimpleProperty(BancsConstant.RELATION_WITH_PROPSER, relation));
				String portisYN = riskInfoReq.getPortabilityYN();
				Boolean isport = false;
				if (StringUtils.isNotBlank(portisYN) && BancsConstant.Y.equals(portisYN)) {
					riskSimpleProperty.add(new SimpleProperty(BancsConstant.PROTABLITY, BancsConstant.YES));
					isport = true;
					if(BancsConstant.SUPERSTARPRODUCT.equals(productCode) && Objects.nonNull(riskInfoReq.getPortabilityDetail()) && StringUtils.isNotBlank(riskInfoReq.getPortabilityDetail().getFirstRiskInceptionDate())) {
						
						riskSimpleProperty.add(new SimpleProperty("First Risk Inception Date", riskInfoReq.getPortabilityDetail().getFirstRiskInceptionDate()));
					}
				} else {
					riskSimpleProperty.add(new SimpleProperty(BancsConstant.PROTABLITY, BancsConstant.NO));
				}
				riskSimpleProperty.add(new SimpleProperty(BancsConstant.COPAY_PRECENTAGE,
						ProsalUtil.isCoPayCustomer(riskInfoReq.getAgeInYears())));
				riskSimpleProperty.add(new SimpleProperty(BancsConstant.DEPENCY_PROPSER, BancsConstant.Y));

				/*
				 * if (StringUtils.isNotBlank(riskInfoReq.getMajorDisability()) &&
				 * BancsConstant.YES.equalsIgnoreCase(riskInfoReq.getMajorDisability())) {
				 * riskSimpleProperty.add(new
				 * SimpleProperty(BancsConstant.PRE_EXISTING_DISABLITY, BancsConstant.YES)); }
				 * else { riskSimpleProperty.add(new
				 * SimpleProperty(BancsConstant.PRE_EXISTING_DISABLITY, BancsConstant.NO)); }
				 */
				riskSimpleProperty.add(new SimpleProperty(BancsConstant.PASSPORT_NUMBER, riskInfoReq.getPassportNo()));
				riskSimpleProperty.add(
						new SimpleProperty(BancsConstant.PASSORT_EXPIRY_DATE, riskInfoReq.getPassportDateOfExpiry()));
				riskSimpleProperty.add(new SimpleProperty(BancsConstant.PLACE_TRAVEL, riskInfoReq.getPlace1()));
				riskSimpleProperty.add(new SimpleProperty(BancsConstant.VISA_TYPE, riskInfoReq.getVisaType()));
				riskSimpleProperty.add(new SimpleProperty(BancsConstant.ASSIGINE_NAME, riskInfoReq.getAssigneeName()));
				riskSimpleProperty.add(new SimpleProperty(BancsConstant.ASSIGINE_RELATIONSHIP,
						ProsalUtil.getAPPORelation(riskInfoReq.getAssigneeRelation(), "")));
				riskSimpleProperty
						.add(new SimpleProperty(BancsConstant.PURPOSE_VISIT, riskInfoReq.getPurposeofTravel()));
				riskSimpleProperty.add(new SimpleProperty(BancsConstant.CURR_TYP, BancsConstant.INR));
				riskSimpleProperty.add(new SimpleProperty(BancsConstant.TRIP_DAYS, riskInfoReq.getDays()));
				riskSimpleProperty.add(new SimpleProperty(BancsConstant.TRIP_BEYOND_180_DAYS, ""));
				if (riskInfoReq.getPaReqYN() == 0) {
					riskSimpleProperty.add(new SimpleProperty(BancsConstant.PA_COVERGE_OPTED, ""));
				} else if (riskInfoReq.getPaReqYN() == 1) {
					riskSimpleProperty.add(new SimpleProperty(BancsConstant.PA_COVERGE_OPTED, BancsConstant.Y));
				}

				String pedName = ProsalUtil.diseaseName(riskInfoReq.getPreExstDisease(), isPed, productCode,
						riskInfoReq);

				if (BancsConstant.SUPERSTARPRODUCT.equals(productCode)) {

					ArrayList<String> diseaseList = ProsalUtil.getOtherDisease(riskInfoReq);
					logger.info("product list ******" + diseaseList);
					if (diseaseList != null && diseaseList.size() >= 1) {
						riskSimpleProperty
								.add(new SimpleProperty(BancsConstant.PED_Declared_Proposal, BancsConstant.Y));
						riskSimpleProperty.add(new SimpleProperty(BancsConstant.PED_PROPOSAL, diseaseList.toString()));
					} else {
						riskSimpleProperty
								.add(new SimpleProperty(BancsConstant.PED_Declared_Proposal, BancsConstant.N));
						riskSimpleProperty.add(new SimpleProperty(BancsConstant.PED_PROPOSAL, ""));

					}
				} else {
					riskSimpleProperty.add(new SimpleProperty(BancsConstant.PED_PROPOSAL, pedName));
				}
				String disabilityDetails = riskInfoReq.getDisabilityReason();
				// String disabilityDetails =
				// ProsalUtil.diseaseType(riskInfoReq.getPreExstDisease(), 3);
				if (BancsConstant.AACCFLT1.equals(productCode) && StringUtils.isNotBlank(disabilityDetails)) {

					riskSimpleProperty.add(new SimpleProperty(BancsConstant.PRE_EXISTING_DISABLITY, BancsConstant.YES));
					riskSimpleProperty
							.add(new SimpleProperty(BancsConstant.PRE_EXISTING_DISABILITY_DETAILS, disabilityDetails));

				} else {
					riskSimpleProperty.add(new SimpleProperty(BancsConstant.PRE_EXISTING_DISABLITY, BancsConstant.NO));
				}

				// ArrayList<String> diseaseList = ProsalUtil.getOtherDisease(riskInfoReq);
				if (!BancsConstant.SUPERSTARPRODUCT.equals(productCode)) {
					// ArrayList<String> diseaseList = ProsalUtil.getOtherDisease(riskInfoReq);
					// logger.info("ped sizw ****"+diseaseList);
//					if (diseaseList != null && diseaseList.size() != 0) {
//						riskSimpleProperty
//								.add(new SimpleProperty(BancsConstant.PED_Declared_Proposal, BancsConstant.Y));
//					}
//				
					riskSimpleProperty.add(new SimpleProperty(BancsConstant.PED_Declared_Proposal, PEDYESNO));
				}
				if (StringUtils.isNotBlank(root.getObjPolicyEntryETT().getIknowTheMember())
						&& BancsConstant.Y.equals(root.getObjPolicyEntryETT().getIknowTheMember())) {
					riskSimpleProperty.add(new SimpleProperty(BancsConstant.I_KNOW_MEMBER, BancsConstant.YES));
				} else {
					riskSimpleProperty.add(new SimpleProperty(BancsConstant.I_KNOW_MEMBER, BancsConstant.YES));
				}
				// womens care..
				if (BancsConstant.HWCISTD1.equals(productCode)) {
					if (!StringUtils.isEmpty(riskInfoReq.getPregnantYN())) {
						if (BancsConstant.N.equals(riskInfoReq.getPregnantYN())) {
							riskSimpleProperty.add(new SimpleProperty(BancsConstant.IS_PERSON_PREGNANT, ""));
						}
						if (BancsConstant.Y.equals(riskInfoReq.getPregnantYN())) {
							riskSimpleProperty.add(new SimpleProperty(BancsConstant.IS_PERSON_PREGNANT, "Y"));
							riskSimpleProperty.add(new SimpleProperty(BancsConstant.PREGNANT_DATE_DETAILS,
									riskInfoReq.getPregnantDeliveryDate()));
						}
					} else {
						riskSimpleProperty.add(new SimpleProperty(BancsConstant.IS_PERSON_PREGNANT, ""));
						riskSimpleProperty.add(new SimpleProperty(BancsConstant.PREGNANT_DATE_DETAILS, ""));
					}

				}

				// seniorcitizen
				if (BancsConstant.HSCRIND3.equals(productCode) || BancsConstant.HSCRIND5.equals(productCode)) {
					if (!StringUtils.isEmpty(riskInfoReq.getMedicalReportYN())
							&& BancsConstant.Y.equals(riskInfoReq.getMedicalReportYN())) {
						riskSimpleProperty
								.add(new SimpleProperty(BancsConstant.SENIOR_CITIZEN_TEST_REPORT, BancsConstant.YES));
						riskSimpleProperty.add(
								new SimpleProperty(BancsConstant.SENIOR_TEST_DATE, riskInfoReq.getMedicalTestDate()));
					}
				}

				// RisksimpleProperty.add(new SimpleProperty("I Know the Member", "N"));
				// RisksimpleProperty.add(new SimpleProperty("Lump Sum Cover opted", "N"));
				if (StringUtils.equalsIgnoreCase(riskInfoReq.getHospitalCashYN(), BancsConstant.Y)) {
					riskSimpleProperty.add(new SimpleProperty(BancsConstant.HOSPITAL_CASH_COVERED, BancsConstant.Y));
				}
				if (StringUtils.equalsIgnoreCase(riskInfoReq.getPatientCareYN(), BancsConstant.Y)) {
					riskSimpleProperty.add(new SimpleProperty(BancsConstant.PATIENT_CARE_COVERED, BancsConstant.Y));
				}
				// Lump Sum Cover opted for Cancer
				if (BancsConstant.HWCISTD1.equals(productCode) && !StringUtils.isEmpty(riskInfoReq.getLumpSumSI())) {
					riskSimpleProperty.add(new SimpleProperty(BancsConstant.LUMP_CANCER, BancsConstant.Y));
					riskSimpleProperty
							.add(new SimpleProperty(BancsConstant.LUMP_CANCER_SUM_INSURED, riskInfoReq.getLumpSumSI()));
				}

				if(Objects.nonNull(root) && Objects.nonNull(root.getObjPolicyEntryETT()) && "true".equals(root.getObjPolicyEntryETT().getIsAssistedBy()) && BancsConstant.SUPERSTARPRODUCT.equals(productCode) && !BancsConstant.Y.equals(riskInfoReq.getPortabilityYN())
						&& StringUtils.isNotBlank(root.getObjPolicyEntryETT().getGstDiscount()) && "healthQuestionnaireDiscount".equals(root.getObjPolicyEntryETT().getGstDiscount())) {
					
					FHOUpforntQuestion.addNewQuestions(riskSimpleProperty, riskInfoReq);
				} else if (BancsConstant.HFHOSTD6.equals(productCode) || BancsConstant.SUPERSTARPRODUCT.equals(productCode)) {
					logger.info("adding into FHO Qustions");
					FHOUpforntQuestion.addQuestions(riskSimpleProperty, riskInfoReq);
				}
				if (BancsConstant.SUPERSTARPRODUCT.equals(productCode)) {
					logger.info("adding the super Questions ****");
					SuperStarOptionalCover.addQuestions(riskSimpleProperty, riskInfoReq, root);
					SuperStarMedicalQuestions.getTheBMIQuestions(riskSimpleProperty, riskInfoReq);
				}
				
				if(BancsConstant.SUPERSTARPRODUCT.equals(productCode) && StringUtils.isNotBlank(root.getFlexiAddons())) {
					
					CommonQuestions.addCommonQuestion(riskSimpleProperty, riskInfoReq, root);
					FlexiOptionalCover.addQuestions(riskSimpleProperty, riskInfoReq, root);
				}

				//

				if (BancsConstant.HDIAIND4.equals(productCode) || BancsConstant.HDIAFLT4.equals(productCode)) {
					MedicalQuestions.addQuestions(riskSimpleProperty, riskInfoReq);
				}
				if (BancsConstant.HSHPSTD1.equals(productCode)) {

					riskCoverdetailList = SmartHealthProDetails.getTheSmartHealthPro(riskSimpleProperty, riskInfoReq,
							root);
					FHOUpforntQuestion.addQuestions(riskSimpleProperty, riskInfoReq);
				} else {
					riskSimpleProperty
							.add(new SimpleProperty(BancsConstant.Buy_Back_PED, riskInfoReq.getBuyBackPedyn()));
				}
				if (BancsConstant.HCIMIND1.equals(productCode)) {
					MedicalQuestions.addQuestionsCrticalIlliness(riskSimpleProperty, riskInfoReq);
					riskSimpleProperty.add(new SimpleProperty(BancsConstant.YEARLY_INCOME,
							root.getObjPolicyEntryETT().getProposerAnnualIncome()));

				}

				riskProperty.setSimpleProperty(riskSimpleProperty);
				MultiSetProperty riskMultiSetProperty = new MultiSetProperty();
				riskMultiSetProperty.setMultiSetName(BancsConstant.DISEASE_DEC);

				if (isPed && !BancsConstant.SUPERSTARPRODUCT.equals(productCode)) {
					String disease1 = ProsalUtil.diseaseName(riskInfoReq.getPreExstDisease(), isPed);
					List<String> diseaseList = Arrays.asList(disease1.split(","));
					logger.info("auto approval inside ped decalred***" + diseaseList);
					int j = 1;
					MultiSetDetail multisetdetail;
					ArrayList<Property> mulsetListProp = new ArrayList<>();
					ArrayList<MultiSetDetail> multiSetDetail = new ArrayList<>();
					for (String disease : diseaseList) {
						if (StringUtils.isNotBlank(disease)) {
							multisetdetail = new MultiSetDetail();
							mulsetListProp = new ArrayList<>();
							multisetdetail.setSequenceNo(Integer.toString(j++));
							multisetdetail.setOperationCode(BancsConstant.OPERTAION_CODE_ADD);
							mulsetListProp.add(new Property(BancsConstant.DISEASE_SOURCE, "04"));
							mulsetListProp.add(new Property(BancsConstant.DISEASES, disease));
							mulsetListProp.add(new Property(BancsConstant.Details, ""));
							multisetdetail.setProperty(mulsetListProp);
							multiSetDetail.add(multisetdetail);
						}
					}
					multiSetProperty.add(riskMultiSetProperty);
					riskMultiSetProperty.setMultiSetDetail(multiSetDetail);
					riskProperty.setMultiSetProperty(multiSetProperty);
				} else {
					riskProperty.setMultiSetProperty(null);
				}
				if (BancsConstant.SUPERSTARPRODUCT.equals(productCode)) {
					riskMultiSetProperty.setMultiSetName(BancsConstant.PED_Details);
					// String disease1 = ProsalUtil.diseaseName(riskInfoReq.getPreExstDisease(),
					// isPed);

					// List<String> diseaseList = Arrays.asList(disease1.split(","));
					ArrayList<String> diseaseList = ProsalUtil.getOtherDisease(riskInfoReq);

					logger.info("super Star Product inside ped***" + diseaseList);
					int j = 1;
					MultiSetDetail multisetdetail;
					ArrayList<Property> mulsetListProp = new ArrayList<>();
					ArrayList<MultiSetDetail> multiSetDetail = new ArrayList<>();
					for (String disease : diseaseList) {
						if (StringUtils.isNotBlank(disease)) {
							multisetdetail = new MultiSetDetail();
							mulsetListProp = new ArrayList<>();
							multisetdetail.setSequenceNo(Integer.toString(j++));
							multisetdetail.setOperationCode(BancsConstant.OPERTAION_CODE_ADD);
							mulsetListProp.add(new Property(BancsConstant.PED_Source, "PED"));
							mulsetListProp.add(new Property("PED Group Code", disease));
							multisetdetail.setProperty(mulsetListProp);
							multiSetDetail.add(multisetdetail);
						}
					}
					multiSetProperty.add(riskMultiSetProperty);
					riskMultiSetProperty.setMultiSetDetail(multiSetDetail);
					riskProperty.setMultiSetProperty(multiSetProperty);

				}

				if (BancsConstant.HCRCIND3.equals(productCode)) {
					// producer details
					riskMultiSetProperty.setMultiSetName(BancsConstant.PROCE_DETAILS);
					ArrayList<String> proceList = ProsalUtil.getCardicProcedureList(riskInfoReq);
					if (!proceList.isEmpty()) {
						int j = 1;
						MultiSetDetail multisetdetail;
						ArrayList<Property> mulsetListProp = new ArrayList<>();
						ArrayList<MultiSetDetail> multiSetDetail = new ArrayList<>();
						for (String procedureName : proceList) {

							multisetdetail = new MultiSetDetail();
							mulsetListProp = new ArrayList<>();
							multisetdetail.setSequenceNo(Integer.toString(j++));
							multisetdetail.setOperationCode(BancsConstant.OPERTAION_CODE_ADD);
							mulsetListProp.add(new Property(BancsConstant.PROCE_UNDERGONE, procedureName));
							if (procedureName.equals(BancsConstant.PTCA)) {
								mulsetListProp.add(new Property(BancsConstant.PROCE_DATE, riskInfoReq.getPtcaDate()));
							}
							if (procedureName.equals(BancsConstant.CABG)) {
								mulsetListProp.add(new Property(BancsConstant.PROCE_DATE, riskInfoReq.getCabgDate()));
							}
							multisetdetail.setProperty(mulsetListProp);
							multiSetDetail.add(multisetdetail);
						}
						multiSetProperty.add(riskMultiSetProperty);
						riskMultiSetProperty.setMultiSetDetail(multiSetDetail);
						riskProperty.setMultiSetProperty(multiSetProperty);
					}
					// prodcure details End
				}
				// propotablity
				logger.info("portability *****" + isport);
				if (isport) {

					List<DetailsOfPrevPolicy> detailOfPreviousPolicy = riskInfoReq.getDetailsOfPrevPolicy();
					ArrayList<MultiSetProperty> multiSetProperty1 = new ArrayList<>();

					riskMultiSetProperty.setMultiSetName(BancsConstant.portability_PreviouSDetails);
					// producer details

					ArrayList<MultiSetDetail> multiSetDetail = new ArrayList<>();
					PortabilityDetail portDetail = riskInfoReq.getPortabilityDetail();
					logger.info("detailOfPreviousPolicy size *****" + detailOfPreviousPolicy.size());
					int ij = 1;
					for (DetailsOfPrevPolicy previoisPolicyList : detailOfPreviousPolicy) {
						MultiSetDetail multisetdetail = new MultiSetDetail();
						ArrayList<Property> mulsetListProp = new ArrayList<>();
						multisetdetail.setSequenceNo(Integer.toString(ij++));
						multisetdetail.setOperationCode(BancsConstant.OPERTAION_CODE_ADD);
						logger.info("portDetails****" + portDetail);

						String insuredCompanyCode = ProsalUtil.getCommonMessage("COMPANYCODE", BancsConstant.COMMON);
						HashMap<String, String> companyListMap = ProsalUtil.jsonTohasMap(insuredCompanyCode);
						String nameOfCompanyCode = companyListMap.get(portDetail.getPreInsurerName());
						if (StringUtils.isNotBlank(nameOfCompanyCode)) {
							mulsetListProp.add(new Property("Insurance Company Code", nameOfCompanyCode));
						} else {
							mulsetListProp.add(new Property("Insurance Company Code", "103"));
						}
						mulsetListProp.add(new Property("Name of the Insurer Company", portDetail.getPreInsurerName()));
						mulsetListProp.add(new Property("Policy issuing  Office Name", portDetail.getPreInsurerName()));
						mulsetListProp.add(new Property("Policy issuing  Office Code", ""));
						mulsetListProp.add(new Property("Name of the Product", previoisPolicyList.getProductName()));
						mulsetListProp.add(new Property("Product UIN No", ""));
						mulsetListProp.add(new Property("Policy Number", previoisPolicyList.getPolicyNo()));
						mulsetListProp.add(new Property("Risk Effective Date", previoisPolicyList.getPolicyFormDate()));
						mulsetListProp.add(new Property("Risk Expiry Date", previoisPolicyList.getPolicyToDate()));
						String cumBonus = previoisPolicyList.getCumBonus();
						if (StringUtils.isEmpty(cumBonus)) {
							cumBonus = "0";
						}
						if (root.getProductType().equals(BancsConstant.INDIVIDUAL)) {
							mulsetListProp
									.add(new Property("Sum Insured Individual", previoisPolicyList.getSumInsured()));
							mulsetListProp.add(new Property("Policy Type", BancsConstant.Individual));
							mulsetListProp.add(new Property("Cumulative Bonus Individual", cumBonus));

							mulsetListProp.add(new Property("Sum Insured Floater", "0"));
							mulsetListProp.add(new Property("Cumulative Bonus Floater", "0"));

						} else {
							mulsetListProp.add(new Property("Policy Type", BancsConstant.FLOATER));
							mulsetListProp.add(new Property("Sum Insured Floater", previoisPolicyList.getSumInsured()));
							mulsetListProp.add(new Property("Cumulative Bonus Floater", cumBonus));

							mulsetListProp.add(new Property("Sum Insured Individual", "0"));
							mulsetListProp.add(new Property("Cumulative Bonus Individual", "0"));

						}

						mulsetListProp.add(
								new Property("Annual Income", root.getObjPolicyEntryETT().getProposerAnnualIncome()));

						String previousPolicyType = "";
						logger.info("retail policy Pertains***" + riskInfoReq.getPolicyTypePertains());
						if (StringUtils.isNotBlank(riskInfoReq.getPolicyTypePertains())) {

							if ("RETAIL_POL".equals(riskInfoReq.getPolicyTypePertains()))
								previousPolicyType = "RETPOL";
							if ("GRP_STAR".equals(riskInfoReq.getPolicyTypePertains())) {
								previousPolicyType = "GRPPOLSH";
							}
							if ("GRP_STAR".equals(riskInfoReq.getPolicyTypePertains())) {
								previousPolicyType = "GRPPOLSH";
							}
							if ("GRP_OTHER".equals(riskInfoReq.getPolicyTypePertains())) {
								previousPolicyType = "GRPPOLOC";
							}

							logger.info("previous****" + previousPolicyType);
							mulsetListProp.add(new Property("Previous Product Type", previousPolicyType));
						}

						mulsetListProp.add(new Property("Customer ID", ""));
						mulsetListProp.add(new Property("Details of PED ICD Codes", ""));
						mulsetListProp.add(new Property("30 Days cover Exclusion", ""));
						mulsetListProp.add(new Property("1St year Exclusion", ""));
						mulsetListProp.add(new Property("2nd Year Exclusion", ""));
						mulsetListProp.add(new Property("PED Exclusion", ""));
						mulsetListProp.add(new Property("No of Claims", previoisPolicyList.getNoOfClaims()));
						mulsetListProp
								.add(new Property("Total Claim Amount  incurred", previoisPolicyList.getClaimAmount()));
						mulsetListProp.add(new Property("Nature of illness resulting the claim",
								previoisPolicyList.getNatureOfIllness()));
						String pedNameport = ProsalUtil.diseaseName(riskInfoReq.getPreExstDisease(), isPed, productCode,
								riskInfoReq);
						if (StringUtils.isNotBlank(pedNameport)) {
							mulsetListProp.add(new Property("Whether PED Declared", "Yes"));

							mulsetListProp.add(new Property("Details of PED", pedNameport));
						} else {
							mulsetListProp.add(new Property("Whether PED Declared", "No"));

							mulsetListProp.add(new Property("Details of PED", ""));

						}
						multisetdetail.setProperty(mulsetListProp);
						multiSetDetail.add(multisetdetail);

						logger.info("multiset Propoerty size***" + multiSetProperty1.size());

					}
					multiSetProperty1.add(riskMultiSetProperty);
					riskMultiSetProperty.setMultiSetDetail(multiSetDetail);
					riskProperty.setMultiSetProperty(multiSetProperty1);
				}
				riskDetails.setRiskProperty(riskProperty);

				// ArrayList<RiskCoverDetail> riskCoverdetailList = new ArrayList<>();

				/*
				 * if (BancsConstant.AACCIND2.equals(productCode)) {
				 * 
				 * RiskCoverDetail riskCvDetail = new RiskCoverDetail();
				 * riskCvDetail.setOperationCode(BancsConstant.OPERTAION_CODE_ADD);
				 * riskCvDetail.setCoverCode(BancsConstant.HOSPCASHPA);
				 * riskCoverdetailList.add(riskCvDetail);
				 * riskDetails.setRiskCoverDetails(riskCoverdetailList); } else {
				 * riskDetails.setRiskCoverDetails(riskCoverdetailList); }
				 */

				if (BancsConstant.TDTRIND1.equals(productCode)) {
					riskCoverdetailList.add(new RiskCoverDetail(BancsConstant.ADD, "ACHOSPITAL"));
					riskCoverdetailList.add(new RiskCoverDetail(BancsConstant.ADD, "PATABLE1"));

				}
				if (BancsConstant.AACCIND2.equals(productCode)) {
					String paMedicalExp = root.getObjPolicyEntryETT().getPaMedicalExtension();

					if (StringUtils.isNotBlank(paMedicalExp)) {
						riskCoverdetailList.add(new RiskCoverDetail(BancsConstant.ADD, "MEDICALEXP"));
					}

					String hospitalCash = root.getObjPolicyEntryETT().getPaHospitalCashCoverYN();

					if (StringUtils.isNotBlank(hospitalCash)) {
						riskCoverdetailList.add(new RiskCoverDetail(BancsConstant.ADD, "HOSPCASHPA"));
					}

					String pacoValEsnc = root.getObjPolicyEntryETT().getPaconvalescenceYN();

					if (StringUtils.isNotBlank(pacoValEsnc)) {
						riskCoverdetailList.add(new RiskCoverDetail(BancsConstant.ADD, "CONVALESNC"));
					}

					// riskCoverdetailList.add(new RiskCoverDetail(BancsConstant.ADD, "PATABLE1"));

				}

				riskDetails.setRiskCoverDetails(riskCoverdetailList);
				i++;
				riskDetailsList.add(riskDetails);

			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return riskDetailsList;

	}

}