package com.shi.purchase.bancs.flexi;

import java.util.ArrayList;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.shi.purchase.bancs.apiDto.SimpleProperty;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.prosalreqestDto.RiskInfo;
import com.shi.purchase.constant.BancsConstant;

public class CommonQuestions {
	
	private static final Logger logger = LoggerFactory.getLogger(CommonQuestions.class);
	
	public static void addCommonQuestion(ArrayList<SimpleProperty> riskSimpleProperty, RiskInfo riskInfoReq, ClientRequestRoot root) {	
		
		riskSimpleProperty.add(new SimpleProperty(BancsConstant.Diabetes_Type, riskInfoReq.getDiabeticType()));
		
		if (StringUtils.isNotBlank(riskInfoReq.getDeduction())) {
			
			riskSimpleProperty.add(new SimpleProperty(BancsConstant.DEFINED_LIMIT_DEDUCTIBLE, riskInfoReq.getDeduction()));
		} else {
			
			riskSimpleProperty.add(new SimpleProperty(BancsConstant.DEFINED_LIMIT_DEDUCTIBLE, BancsConstant.EMPTY_STR));
		}
		
		String disabilityDetails = riskInfoReq.getDisabilityReason();
		
		if(StringUtils.isNotBlank(disabilityDetails)) {
			
			riskSimpleProperty.add(new SimpleProperty(BancsConstant.PRE_EXISTING_DISABLITY, BancsConstant.EMPTY_STR));
			
			riskSimpleProperty.add(new SimpleProperty(BancsConstant.PRE_EXISTING_DISABILITY_DETAILS, disabilityDetails));
		} else {
			
			riskSimpleProperty.add(new SimpleProperty(BancsConstant.PRE_EXISTING_DISABLITY, BancsConstant.NO));
		}
		
		if (!StringUtils.isEmpty(riskInfoReq.getMedicalReportYN()) && BancsConstant.Y.equals(riskInfoReq.getMedicalReportYN())) {
			
			riskSimpleProperty.add(new SimpleProperty(BancsConstant.SENIOR_CITIZEN_TEST_REPORT, BancsConstant.YES));
			riskSimpleProperty.add(new SimpleProperty(BancsConstant.SENIOR_TEST_DATE, riskInfoReq.getMedicalTestDate()));
		}
		
		riskSimpleProperty.add(new SimpleProperty("Lump Sum Cover opted", BancsConstant.N));
		
		if (StringUtils.isNotBlank(riskInfoReq.getReducePEDWPeriod()) && !BancsConstant.N.equals(riskInfoReq.getReducePEDWPeriod())) {
			String reduction = riskInfoReq.getReducePEDWPeriod();
			String reductionReplacedStr = reduction.replace("Years", "").replace(" ", "").replace("to", "T");
			riskSimpleProperty.add(new SimpleProperty(BancsConstant.REDUCTION_WATTING_PERIOD, reductionReplacedStr));
			riskSimpleProperty.add(new SimpleProperty(BancsConstant.Buy_Back_PED, "Y"));
		}else {
			riskSimpleProperty.add(new SimpleProperty(BancsConstant.REDUCTION_WATTING_PERIOD,"N"));
		}
		if (StringUtils.isNotBlank(root.getObjPolicyEntryETT().getRoomRentCatg())
				&& !BancsConstant.N.equals(root.getObjPolicyEntryETT().getRoomRentCatg())) {
			riskSimpleProperty.add(new SimpleProperty(BancsConstant.MODIFICATION_OF_ROOM_CATEGORY,
					getRoomCatg(root.getObjPolicyEntryETT().getRoomRentCatg())));			
		}
		
		riskSimpleProperty.add(new SimpleProperty(BancsConstant.ZONE_CHANGES,
				BancsConstant.N));
		
		riskSimpleProperty.add(new SimpleProperty(BancsConstant.BASE_POLICY,
				BancsConstant.NO));
		
		riskSimpleProperty.add(new SimpleProperty(BancsConstant.RELATION_CAT, "A"));
	}
	
	private static String getRoomCatg(String str) {
		
		if ("Any Room".equals(str)) {
			return "ANYROOM";
		} else {
			return "SHRDACMO";
		}
	}
}
