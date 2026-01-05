package com.shi.purchase.bancs.util;

import java.security.SecureRandom;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.entity.BancsCommonUtilEntity;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.prosalreqestDto.RelationService;
import com.shi.purchase.bancs.prosalreqestDto.RiskInfo;
import com.shi.purchase.bancs.repo.BancsCommonUtilRepo;
import com.shi.purchase.bancs.repo.BancsOnlineDiscountRepo;
import com.shi.purchase.constant.BancsConstant;

@Component
public class ProposalUtil {
	private static final Logger logger = LoggerFactory.getLogger(ProposalUtil.class);
	@Autowired
	RelationService serv;

	@Autowired
	BancsCommonUtilRepo commonMsgUtil;

	@Autowired
	BancsOnlineDiscountRepo bancsdiscountRepo;

	public String getPaymentMode(ClientRequestRoot request) {
		String isInstallMent = "";
		String paymentMode = request.getObjPolicyEntryETT().getInstallmentYN();
		if (!StringUtils.isEmpty(paymentMode)) {
			if ("Y".equals(paymentMode)) {
				String installmentFrequency = request.getObjPolicyEntryETT().getInstallMethod();
				if ("halfyearly".equals(installmentFrequency)) {
					// half
					isInstallMent = "D";
				} else if ("monthly".equals(installmentFrequency)) {
					// quaterly
					isInstallMent = "A";
				} else if ("quaterly".equals(installmentFrequency)) {
					isInstallMent = "C";
				}
			} else {
				// no installment plan
				isInstallMent = "B";
			}
		}
		return isInstallMent;
	}

	public String getTitle(ClientRequestRoot request) {
		String genderTitle = "";
		String gender = request.getObjPolicyEntryETT().getGender();
		if (!StringUtils.isEmpty(gender)) {

			if ("F".equals(gender)) {
				genderTitle = "Ms.";
			} else {
				genderTitle = "Mr.";
			}
		}
		return genderTitle;
	}

	public String getTitle(String request) {
		String genderTitle = "";
		String gender = request;
		if (!StringUtils.isEmpty(gender)) {

			if ("F".equalsIgnoreCase(gender)) {
				genderTitle = "Ms.";
			} else if ("M".equalsIgnoreCase(gender)) {
				genderTitle = "Mr.";
			} else {
				genderTitle = "Mx.";
			}
		}
		logger.info("risk title " + genderTitle);
		return genderTitle;
	}

	public String getAdharNo(ClientRequestRoot request) {
		String adharNo = request.getObjPolicyEntryETT().getAadharCard();
		String addharYN = request.getObjPolicyEntryETT().getAadharYN();

		if (!StringUtils.isEmpty(addharYN)) {

			if ("Y".equals(addharYN)) {
				if (adharNo.length() > 4) {
					adharNo = StringUtils.right(addharYN, 4);
				}

			} else {
				adharNo = "";
			}
		} else

		{
			adharNo = "";
		}
		return adharNo;
	}

	public String getDDMMYYFormatDate(String date) {
		// logger.info("Formatted Date: " + date);
		String formattedDate = "";
		try {
			Date date1 = new SimpleDateFormat("yyyy-MM-dd").parse(date);
			SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
			formattedDate = formatter.format(date1);
			// logger.info("Formatted Date: " + formattedDate);
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			formattedDate = date;
			e.printStackTrace();
		}

		return formattedDate;
	}

	public String getHeight(Double height, Double weight) {
		String str = "";
		if (height != 0 && weight != 0) {
			double bmi = weight / (height * height);
			DecimalFormat dfZero = new DecimalFormat("0.00");
			str = dfZero.format(bmi);
		}
		logger.info("height*****" + str);
		return str;
	}

	public String heightMeterToCm(String hg) {

		DecimalFormat decfor1 = new DecimalFormat("0.00");
		double meter = Double.parseDouble(hg);
		double cm = meter * 100;
		logger.info("height meter to centimeter***" + decfor1.format(cm));
		return String.valueOf(decfor1.format(cm));

	}

	public String getRelation(String str, String gender) {
		String relation = "O";

		relation = serv.getAllRelationShip(str, "R", gender);
		if (StringUtils.isEmpty(relation)) {
			relation = "O";
		}

		return relation;
	}

	public String getAPPORelation(String str, String gender) {

		if (StringUtils.isEmpty(str)) {
			return str;
		} else {
			String relation = "O";

			relation = serv.getAllRelationShip(str, "A", gender);
			logger.info("appointee Relation ***" + relation);
			if (StringUtils.isEmpty(relation)) {
				relation = "O";
			}
			String relationMap = getCommonMessage("APPOIREL", BancsConstant.COMMON);
			HashMap<String, String> appMap = jsonTohasMap(relationMap);
			logger.info("apponite relation map****" + relationMap);
			String finalRelation = appMap.get(relation);
			if (StringUtils.isEmpty(finalRelation)) {
				finalRelation = "Others";
			}
			return finalRelation;

		}
	}

	public String getNonimiRelatoin(String str, String gender) {
		String relation = "O";

		relation = serv.getAllRelationShip(str, "N", gender);
		if (StringUtils.isEmpty(relation)) {
			relation = "O";
		}
		return relation;
	}

	public String ispolicyHloderAlsoMember(ClientRequestRoot root) {

		ArrayList<RiskInfo> riskInfo = root.getObjPolicyEntryETT().getRiskInfo();
		String isMember = "NO";

		String relation = "O";

		for (RiskInfo riskInfo2 : riskInfo) {
			// String relation = util.getRelation(riskInfo2.getInsRelation());

			relation = serv.getAllRelationShip(riskInfo2.getInsRelation(), "R", riskInfo2.getInsRelation());
			logger.info("is policy holder also relation****" + relation);
			if (StringUtils.isEmpty(relation)) {
				relation = "O";
			}
			if (relation.equals("S")) {
				isMember = "YES";
				break;
			}
		}
		logger.info("is policy holder also member****" + isMember);
		return isMember;
	}

	public String ispolicyHloder(String relation) {
		String isploicyHoder = "MEMBER";
		if (relation.equals("S")) {
			isploicyHoder = "POLICY-HOL";
		}
		logger.info("is policy holder****" + isploicyHoder);
		return isploicyHoder;
	}

	public String getOccupationCode(String OccCode, String productCode, String messagecode) {
		String occupValue = "";

		if (BancsConstant.SUPERSTARPRODUCT.equals(productCode) || "AACCIND2".equals(productCode)) {
			return OccCode;
		}

		HashMap<String, String> hasmap = new HashMap<>();
		if (StringUtils.isNotBlank(OccCode)) {
			try {
				// First find by product Id
				String ocuppation = getCommonMessage(messagecode, productCode);
				// if find by product id is null so taking common product message
				if (ocuppation == null) {
					ocuppation = getCommonMessage(messagecode, BancsConstant.COMMON);
				}
				hasmap = jsonTohasMap(ocuppation);
				occupValue = hasmap.get(OccCode);
				if (StringUtils.isEmpty(occupValue)) {
					occupValue = "020";
				}
				logger.info("message from OccCode ***" + OccCode);
				logger.info("message from key code***" + hasmap);
				logger.info("occupation value is ***" + hasmap.get(OccCode));
			} catch (Exception e) {
				occupValue = "020";
				e.printStackTrace();
			}
		} else {
			occupValue = "";
		}
		return occupValue;
	}

	public String isCoPayCustomer(String age) {
		String copayYesorNo = "N";
		if (!StringUtils.isEmpty(age)) {
			int copayge = Integer.parseInt(age);
			if (copayge > 60) {
				copayYesorNo = "Y";
			}

		}
		return copayYesorNo;
	}

	public String diseaseType(String preExitinsDisease, int i) {
		if (preExitinsDisease.equals("NONE")) {
			return "";
		}
		String diseaseList[] = preExitinsDisease.split("\\~");
		if (!StringUtils.isEmpty(preExitinsDisease) && diseaseList.length > 1 && i < diseaseList.length) {
			return diseaseList[i];
		}
		return "";

	}

	public String diseaseName(String preExitinsDisease, Boolean IsPed) {
		logger.info("disease name**" + preExitinsDisease);
		logger.info("disease IsPed**" + IsPed);
		StringBuffer sb = new StringBuffer();

		if (!IsPed) {
			return "";
		} else {
			if (!"NONE".equalsIgnoreCase(preExitinsDisease) && preExitinsDisease.split("\\~").length == 1) {
				return preExitinsDisease;
			}
			String diseaseName = diseaseType(preExitinsDisease, 1);
			if (BancsConstant.Y.equals(diseaseName)) {
				sb.append("Hypertension");
				sb.append(",");
			}
			String diseaseName2 = diseaseType(preExitinsDisease, 2);
			if (BancsConstant.Y.equals(diseaseName2)) {
				sb.append("Diabetes");
				sb.append(",");
			}
		}
		String diseaseOther = diseaseType(preExitinsDisease, 3);

		if (!StringUtils.isEmpty(diseaseOther) && !"NONE".equalsIgnoreCase(diseaseOther)) {
			sb.append(diseaseOther);
			sb.append(",");
		}

		logger.info("disease Name***" + sb.toString());
		return sb.toString();

	}

	public String diseaseName(String preExitinsDisease, Boolean IsPed, String productCode, RiskInfo riskInfoReq) {
		logger.info("disease name**" + preExitinsDisease);
		logger.info("disease IsPed**" + IsPed);
		StringBuffer sb = new StringBuffer();

		if (!IsPed) {
			return "";
		} else {
			if (!"NONE".equalsIgnoreCase(preExitinsDisease) && preExitinsDisease.split("\\~").length == 1) {
				return preExitinsDisease;
			}
			List<LinkedHashMap<String, String>> docmapList = riskInfoReq.getDocList();
			List<String> skipdiseaseList = Arrays.asList(getCommonMessage("PEDSKIPDOCLIST", BancsConstant.COMMON));

			Long docount = docmapList.stream()
					.filter(s -> !s.containsKey("Proposal_Form") && !s.containsKey("Age_Proof"))
					.collect(Collectors.counting());

			/*
			 * Long docount = docmapList.stream().filter(s ->
			 * !s.containsKey(skipdiseaseList.get(0))) .collect(Collectors.counting());
			 */

			int countdocList = Long.valueOf(docount).intValue();

			// String skipPedDiseaseProduct =
			// "HASISTD1,HFHOSTD6,HCMPIND3,HWCISTD1,HMCLIND4,HPRMSTD1";
			String skipPedDiseaseProduct = getCommonMessage("PEDAUTOAPPROVAL", BancsConstant.COMMON);
			List<String> skipDiseaseList = Arrays.stream(skipPedDiseaseProduct.split(",")).map(String::trim).collect(Collectors.toList());
			logger.info("docount List***" + countdocList);
			logger.info("skip disease product***" + skipPedDiseaseProduct);
			logger.info("skip disease product skipDiseaseList***" + skipDiseaseList);
			logger.info("product code***" + productCode);

			Boolean isageWisePED = false;
			if (productCode.equals(BancsConstant.HWCISTD1)) {
				int ageinInsured = Integer.parseInt(riskInfoReq.getAgeInYears());
				if (ageinInsured > 60) {
					isageWisePED = true;
				}
			}

			if (!skipDiseaseList.contains(productCode) || countdocList != 0 || isageWisePED) {
				String diseaseName = diseaseType(preExitinsDisease, 1);
				if (BancsConstant.Y.equals(diseaseName)) {
					sb.append("Hypertension");
					sb.append(",");
				}
				String diseaseName2 = diseaseType(preExitinsDisease, 2);
				if (BancsConstant.Y.equals(diseaseName2)) {
					sb.append("Diabetes");
					sb.append(",");
				}
			} 
			String diseaseOther = diseaseType(preExitinsDisease, 3);
			logger.info("diseaseOther Name***" + diseaseOther);

			if (!StringUtils.isEmpty(diseaseOther) && !"NONE".equalsIgnoreCase(diseaseOther)) {
				sb.append(diseaseOther);
				sb.append(",");
			}
			logger.info("preExitinsDisease preExitinsDisease***" + preExitinsDisease);

			if (StringUtils.isNotBlank(preExitinsDisease) && preExitinsDisease.split("\\~").length == 2) {
				String anydiseaseOther = diseaseType(preExitinsDisease, 1);
				logger.info("preExitinsDisease anydiseaseOther***" + anydiseaseOther);
				if (!BancsConstant.Y.equals(anydiseaseOther) && !BancsConstant.N.equals(anydiseaseOther)) {
					logger.info("inside anyother disease Name***" + anydiseaseOther);
					sb.append(anydiseaseOther);
					sb.append(",");
				}
			}
			logger.info("final disease Name***" + sb.toString());
			return sb.toString();

		}

	}

	public ArrayList<String> getCardicProcedureList(RiskInfo riskInfoReq) {
		ArrayList<String> procedureList = new ArrayList<>();
		// PTCA
		if (StringUtils.isNotBlank(riskInfoReq.getPtcaYN()) && BancsConstant.Y.equals(riskInfoReq.getPtcaYN())) {
			procedureList.add(BancsConstant.PTCA);
		}
		// CABG
		if (StringUtils.isNotBlank(riskInfoReq.getCabgYN()) && BancsConstant.Y.equals(riskInfoReq.getCabgYN())) {
			procedureList.add(BancsConstant.CABG);
		}
		// ASD
		if (StringUtils.isNotBlank(riskInfoReq.getAsdYN()) && BancsConstant.Y.equals(riskInfoReq.getAsdYN())) {
			procedureList.add(BancsConstant.ASD);
		}
		// VSD
		if (StringUtils.isNotBlank(riskInfoReq.getVsdYN()) && BancsConstant.Y.equals(riskInfoReq.getVsdYN())) {
			procedureList.add(BancsConstant.VSD);
		}
		// PDA
		if (StringUtils.isNotBlank(riskInfoReq.getPdaYN()) && BancsConstant.Y.equals(riskInfoReq.getPdaYN())) {
			procedureList.add(BancsConstant.PDA);
		}
		// RFA
		if (StringUtils.isNotBlank(riskInfoReq.getRfaYN()) && BancsConstant.Y.equals(riskInfoReq.getRfaYN())) {
			procedureList.add(BancsConstant.RFA);
		}
		// CA
		if (StringUtils.isNotBlank(riskInfoReq.getCaYN()) && BancsConstant.Y.equals(riskInfoReq.getCaYN())) {
			procedureList.add(BancsConstant.CA);
		}

		return procedureList;
	}

	public String getTripMode(ClientRequestRoot root) {
		String tripMode = root.getObjPolicyEntryETT().getTripMode();
		if (StringUtils.isNotBlank(tripMode) && tripMode.equals("Single Trip")) {
			return "S";
		}
		if (StringUtils.isNotBlank(tripMode) && tripMode.equals("Multi Trip")) {
			return "M";
		}
		if (StringUtils.isNotBlank(tripMode) && tripMode.equals("Round Trip")) {
			return "R";
		}
		return "";
	}

	public String getTravelMode(ClientRequestRoot root) {
		String tripMode = root.getObjPolicyEntryETT().getTravelMode();
		if (StringUtils.isNotBlank(tripMode) && tripMode.equalsIgnoreCase("Road")) {
			return "RD";
		}
		if (StringUtils.isNotBlank(tripMode)
				&& (tripMode.equalsIgnoreCase("Multimode") || tripMode.startsWith("Multimode"))) {
			return "MM";
		}
		if (StringUtils.isNotBlank(tripMode) && (tripMode.equalsIgnoreCase("Rail") || tripMode.startsWith("Rail"))) {
			return "RL";
		}
		if (StringUtils.isNotBlank(tripMode) && (tripMode.equalsIgnoreCase("Air") || tripMode.startsWith("Air"))) {
			return "A";
		}

		return "";
	}

	public String getNoofDayas(ClientRequestRoot root) {
		ArrayList<RiskInfo> riskInfoReq = root.getObjPolicyEntryETT().getRiskInfo();
		return riskInfoReq.get(0).getDays();
	}

	public RiskInfo getRiskObject(ClientRequestRoot root) {
		ArrayList<RiskInfo> riskInfoReq = root.getObjPolicyEntryETT().getRiskInfo();
		return riskInfoReq.get(0);
	}

	public String getGender(String gender) {

		if ("OG".equals(gender)) {
			return "T";
		} else {
			return gender;
		}

	}

	public String getMonthlyIncome(String annualImcome) {
		String salary = "";
		try {
			double annualSalary = Double.parseDouble(annualImcome); // Example annual salary
			double monthlySalary = annualSalary / 12;
			DecimalFormat decfor = new DecimalFormat("0.0000");
			salary = String.valueOf(decfor.format(monthlySalary));
			logger.info("monthly salary**" + salary);
		} catch (Exception e) {
			e.printStackTrace();
			return "";
		}

		return salary;
	}

	public String getCommonMessage(String messageCode, String productCode) {
		String message = null;
		try {
			logger.info("commmom message***" + messageCode);

			if (CommonDataFetcherUtil.getAllCommondatas == null) {
				logger.info("common message load****");
				CommonDataFetcherUtil.getAllCommondatas = commonMsgUtil.findAll();
			}

			BancsCommonUtilEntity obj = CommonDataFetcherUtil.getAllCommondatas.stream()
					.filter(s -> messageCode.equals(s.getAppCode()) && productCode.equals(s.getProductId())).findAny()
					.orElse(null);

			// logger.info("commmom object******" + obj);
			if (obj == null) {
				obj = CommonDataFetcherUtil.getAllCommondatas.stream().filter(
						s -> messageCode.equals(s.getAppCode()) && BancsConstant.COMMON.equals(s.getProductId()))
						.findAny().orElse(null);
			}
			// logger.info("commmom object*222****" + obj);
			if (obj != null) {
				message = obj.getAppMessage();
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		// logger.info(messageCode + "===>commmom message data&&&&&&***" + message);

		return message;
	}

	public HashMap<String, String> jsonTohasMap(String str) {
		HashMap<String, String> hashMap = null;

		try {
			ObjectMapper objectMapper = new ObjectMapper();
			hashMap = objectMapper.readValue(str, new TypeReference<HashMap<String, String>>() {
			});
		} catch (Exception e) {
			e.printStackTrace();
		}
		return hashMap;
	}

	public String getAlphaNumericRandomNumber() {

		String ALPHANUMERIC = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
		SecureRandom random = new SecureRandom();

		StringBuilder sb = new StringBuilder(8);
		for (int i = 0; i < 5; i++) {
			sb.append(ALPHANUMERIC.charAt(random.nextInt(ALPHANUMERIC.length())));
		}

		return sb.toString();
	}

	public String getOnlineDiscount(String divisionCode, String productCode) {
		logger.info("online discount*****" + divisionCode);
		logger.info("productCode discount*****" + productCode);

		if (CommonDataFetcherUtil.onlineDiscountList == null) {
			CommonDataFetcherUtil.onlineDiscountList = bancsdiscountRepo.findAll();
		}

		String onlineDiscountPrec = CommonDataFetcherUtil.onlineDiscountList.stream()
				.filter(s -> s.getDivisonCode().equals(divisionCode) && s.getProductCode().equals(productCode)
						&& "TRUE".equals(s.getIsActive()))
				.map(s -> s.getOnlineDiscountPerc()).findAny().orElse(null);
		logger.info("onlineDiscountPrec *****" + onlineDiscountPrec);
		return onlineDiscountPrec;
	}

	public String getReasonValue(String data) {

		String reason = "";
		try {
			String jsonData = "{\r\n" + "    \"POR_RSN_001\": \"Service problem\",\r\n"
					+ "\"POR_RSN_002\": \"Price is better\",\r\n" + "\"POR_RSN_003\": \"Product is not suitable\",\r\n"
					+ "\"POR_RSN_004\": \"Dissatisfied with existing insurer\",\r\n"
					+ "\"POR_RSN_005\": \"Claim not handled properly\",\r\n"
					+ "\"POR_RSN_006\": \"Policy servicing by current insurer is not good\",\r\n"
					+ "\"POR_RSN_007\": \"Premium rates with existing insurer is high/costly\",\r\n"
					+ "\"POR_RSN_008\": \"Wider coverage available with new insurer\",\r\n"
					+ "\"POR_RSN_009\": \"Wrong repudiation of claims by current insurer\",\r\n"
					+ "\"POR_RSN_010\": \"Wrong deductions in claims/Claims settled for less amounts\",\r\n"
					+ "\"POR_RSN_011\": \"Delay in claim settlements\",\r\n"
					+ "\"POR_RSN_012\": \"Delay in policy issuance\",\r\n"
					+ "\"POR_RSN_013\": \"Renewal notices not received\",\r\n"
					+ "\"POR_RSN_014\": \"Existing agent not providing service\",\r\n"
					+ "\"POR_RSN_015\": \"Any Other\"\r\n" + "}";
			HashMap<String, String> hm = jsonTohasMap(jsonData);
			reason = hm.get(data);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return reason;
	}

	public ArrayList<String> getOtherDisease(RiskInfo riskInfoReq) {
		ArrayList<String> otherDisease = new ArrayList<>();

		String inverterdiscDiseas = riskInfoReq.getIntervertebraliDisc();
		if (StringUtils.isNotBlank(inverterdiscDiseas) && BancsConstant.Y.equals(inverterdiscDiseas)) {
			otherDisease.add("IVDP");

		}

		String nephroAndUrolithi = riskInfoReq.getNephroAndUrolithi();
		if (StringUtils.isNotBlank(nephroAndUrolithi) && BancsConstant.Y.equals(nephroAndUrolithi)) {
			otherDisease.add("Nephro & Urolithiasis");
		}

		String osteoarthritis = riskInfoReq.getOsteoarthritis();
		if (StringUtils.isNotBlank(osteoarthritis) && BancsConstant.Y.equals(osteoarthritis)) {
			otherDisease.add("Osteoarthritis");
		}
		String trhyroidDisorders = riskInfoReq.getTrhyroidDisorders();
		if (StringUtils.isNotBlank(trhyroidDisorders) && BancsConstant.Y.equals(trhyroidDisorders)) {
			otherDisease.add("THYROID");
		}
		String uterineDisorders = riskInfoReq.getUterineDisorders();
		if (StringUtils.isNotBlank(uterineDisorders) && BancsConstant.Y.equals(uterineDisorders)) {
			otherDisease.add("FEMALE GENITAL SYSTEM-B");
		}

		return otherDisease;
	}

	public static Boolean isExit(long StartedTime, long wattingseconds) {

		long currentMillis = System.currentTimeMillis();
		long seconds = (currentMillis - StartedTime) / 1000;
		if (seconds > wattingseconds) {

			return false;
		} else {

			return true;
		}

	}

	public String getPortabilityReasonValue(String data) {

		String reason = "";
		try {
			String jsonData = "{\r\n" + "    \"POR_RSN_001\": \"01\",\r\n"
					+ "\"POR_RSN_002\": \"02\",\r\n" + "\"POR_RSN_003\": \"03\",\r\n"
					+ "\"POR_RSN_004\": \"04\",\r\n"
					+ "\"POR_RSN_005\": \"05\",\r\n"
					+ "\"POR_RSN_006\": \"06\",\r\n"
					+ "\"POR_RSN_007\": \"07\",\r\n"
					+ "\"POR_RSN_008\": \"08\",\r\n"
					+ "\"POR_RSN_009\": \"09\",\r\n"
					+ "\"POR_RSN_010\": \"10\",\r\n"
					+ "\"POR_RSN_011\": \"11\",\r\n"
					+ "\"POR_RSN_012\": \"12\",\r\n"
					+ "\"POR_RSN_013\": \"13\",\r\n"
					+ "\"POR_RSN_014\": \"14\",\r\n"
					+ "\"POR_RSN_015\": \"15\"\r\n" + "}";
			HashMap<String, String> hm = jsonTohasMap(jsonData);
			reason = hm.get(data);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return reason;
	}
}
