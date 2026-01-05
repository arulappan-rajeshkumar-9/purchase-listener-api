package com.shi.purchase.bancs.prosalreqestDto;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.stream.Collectors;

import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.shi.purchase.bancs.apiDto.SimpleProperty;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.constant.BancsConstant;

@Component
public class PartyPropertySimpleData {
	@Autowired
	ProposalUtil ProsalUtil;

	public ArrayList<SimpleProperty> getdata(ClientRequestRoot root) {
		LinkedHashMap<Integer, SimpleProperty> hm = new LinkedHashMap<Integer, SimpleProperty>();
		hm.put(1, new SimpleProperty(BancsConstant.PHYSICALLY_CHALLENGED, BancsConstant.NO));
		if (!StringUtils.isEmpty(root.getObjPolicyEntryETT().getProposerBank().getAccountNo())) {
			hm.put(2, new SimpleProperty(BancsConstant.PARTY_PAYMENT_MODE, BancsConstant.NEFT));
		} else {
			// empty account no case..using DD
			hm.put(2, new SimpleProperty(BancsConstant.PARTY_PAYMENT_MODE, BancsConstant.DD));
		}
		ArrayList<String> socialSectorCodeList = root.getObjPolicyEntryETT().getSocialSector();
		if (socialSectorCodeList != null && socialSectorCodeList.size() > 0) {
			String socialSectorCode = socialSectorCodeList.stream().collect(Collectors.joining(","));
			hm.put(3, new SimpleProperty(BancsConstant.SOCIAL_SECTOR_CODE, socialSectorCode));
		} else {
			hm.put(3, new SimpleProperty(BancsConstant.SOCIAL_SECTOR_CODE, BancsConstant.NO));
		}

		String annualIncome = root.getObjPolicyEntryETT().getProposerAnnualIncome();
		if (StringUtils.isEmpty(annualIncome)) {
			hm.put(4, new SimpleProperty(BancsConstant.ANNUAL_INCOME, ""));
		} else {
			hm.put(4, new SimpleProperty(BancsConstant.ANNUAL_INCOME, annualIncome));
		}

		hm.put(5, new SimpleProperty(BancsConstant.AADHAAR_NO, ProsalUtil.getAdharNo(root)));
		hm.put(6, new SimpleProperty(BancsConstant.ADHAR_ENROLL, root.getObjPolicyEntryETT().getAadharEnrollmentNo()));
		hm.put(7, new SimpleProperty(BancsConstant.SUB_CAT_OF_MEM, BancsConstant.Individual));
		hm.put(8, new SimpleProperty(BancsConstant.PARTY_CLASSFICATION, BancsConstant.GC));
		hm.put(9, new SimpleProperty(BancsConstant.PARTY_SUB_CAT, BancsConstant.GOVT));
		hm.put(10, new SimpleProperty(BancsConstant.EIA_CREID_REQUIRED, " "));
		hm.put(11, new SimpleProperty(BancsConstant.EIA_AVIALBLIE, BancsConstant.N));
		hm.put(12, new SimpleProperty(BancsConstant.EIA_WHEN_LINKED, ""));
		hm.put(14, new SimpleProperty(BancsConstant.EIA_STATUS, ""));
		hm.put(15, new SimpleProperty(BancsConstant.LEGACY_PRTY_CODE, " "));
		hm.put(16, new SimpleProperty(BancsConstant.POLICY_HOL_TYPE, BancsConstant.CUSTOMER));
		hm.put(17, new SimpleProperty(BancsConstant.INSUREANCE_REPO_CODE, ""));
		hm.put(18, new SimpleProperty(BancsConstant.ASHA_WORKERS, BancsConstant.NO));
		hm.put(19, new SimpleProperty(BancsConstant.MGNREGA_WORK, BancsConstant.NO));
		hm.put(20, new SimpleProperty(BancsConstant.PAN, root.getObjPolicyEntryETT().getPanNo()));
		hm.put(21, new SimpleProperty(BancsConstant.EIA_REQUIRED, BancsConstant.N));
		hm.put(22, new SimpleProperty(BancsConstant.SUB_POLICY_HOL, BancsConstant.IND));
		if (StringUtils.isNotBlank(root.getObjPolicyEntryETT().getGstId())) {
			hm.put(23, new SimpleProperty(BancsConstant.GSTN_NUMBER, root.getObjPolicyEntryETT().getGstId()));
			hm.put(24, new SimpleProperty(BancsConstant.GSTN_IS_APPLICABLE, BancsConstant.YES));
		}
		return simplePropertyData.getdata(root, hm);
	}

}
