package com.shi.purchase.bancs.prosalreqestDto;

import java.util.ArrayList;

import org.apache.commons.lang.StringUtils;

import com.shi.purchase.bancs.apiDto.RiskCoverDetail;
import com.shi.purchase.bancs.apiDto.SimpleProperty;
import com.shi.purchase.constant.BancsConstant;

public class SmartHealthProDetails {

	public static ArrayList<RiskCoverDetail> getTheSmartHealthPro(ArrayList<SimpleProperty> riskSimpleProperty,
			RiskInfo riskInfoReq, ClientRequestRoot root) {
		ArrayList<RiskCoverDetail> riskCoverdetailList = new ArrayList<>();

		if (StringUtils.isNotBlank(riskInfoReq.getReducePEDWPeriod())
				&& !BancsConstant.N.equals(riskInfoReq.getReducePEDWPeriod())) {
			String reduction = riskInfoReq.getReducePEDWPeriod();
			String reductionReplacedStr = reduction.replace("Years", "").replace(" ", "").replace("to", "T");
			riskSimpleProperty.add(new SimpleProperty(BancsConstant.REDUCTION_WATTING_PERIOD, reductionReplacedStr));
			riskCoverdetailList.add(new RiskCoverDetail(BancsConstant.ADD, "PEDCOVER"));
			riskSimpleProperty.add(new SimpleProperty(BancsConstant.Buy_Back_PED, "Y"));
		}else {
			riskSimpleProperty.add(new SimpleProperty(BancsConstant.REDUCTION_WATTING_PERIOD,"N"));
		}
		if (StringUtils.isNotBlank(root.getObjPolicyEntryETT().getRoomRentCatg())
				&& !BancsConstant.N.equals(root.getObjPolicyEntryETT().getRoomRentCatg())) {
			riskSimpleProperty.add(new SimpleProperty(BancsConstant.MODIFICATION_OF_ROOM_CATEGORY,
					getRoomCatg(root.getObjPolicyEntryETT().getRoomRentCatg())));
			riskCoverdetailList.add(new RiskCoverDetail(BancsConstant.ADD, "MODROOMCAT"));
		}
		if (StringUtils.isNotBlank(root.getObjPolicyEntryETT().getCoverNonMobileItems())
				&& BancsConstant.Y.equals(root.getObjPolicyEntryETT().getCoverNonMobileItems())) {
			riskSimpleProperty.add(new SimpleProperty(BancsConstant.COVERAGE_NON_MEDICAL, BancsConstant.Y));
			riskCoverdetailList.add(new RiskCoverDetail(BancsConstant.ADD, "NONMEDICAL"));
		}

		if (StringUtils.isNotBlank(root.getObjPolicyEntryETT().getUnLimitRestoration())
				&& BancsConstant.Y.equals(root.getObjPolicyEntryETT().getUnLimitRestoration())) {
			riskSimpleProperty.add(new SimpleProperty(BancsConstant.UNLIM_AUTIOMATIC_RESTORATION, BancsConstant.Y));
			riskCoverdetailList.add(new RiskCoverDetail(BancsConstant.ADD, "AUTORESTUN"));
		}
		if (StringUtils.isNotBlank(root.getObjPolicyEntryETT().getCumBonus())
				&& BancsConstant.Y.equals(root.getObjPolicyEntryETT().getCumBonus())) {
			riskSimpleProperty.add(new SimpleProperty(BancsConstant.CUMULATIVE_BOOSTER, BancsConstant.Y));
			riskCoverdetailList.add(new RiskCoverDetail(BancsConstant.ADD, "BONUSBOSTR"));
		}
		if (StringUtils.isNotBlank(riskInfoReq.getCumulativeBonus())
				&& BancsConstant.Y.equals(root.getObjPolicyEntryETT().getCumBonus())) {
			
			// riskCoverdetailList.add(new RiskCoverDetail(BancsConstant.ADD,
			// "BONUSBOSTR"));
		}
		riskSimpleProperty.add(new SimpleProperty(BancsConstant.RELATION_CAT, "A"));
		return riskCoverdetailList;

	}

	public static String getRoomCatg(String str) {
		if ("Any Room".equals(str)) {
			return "ANYROOM";
		} else {
			return "SHRDACMO";
		}
	}
}
