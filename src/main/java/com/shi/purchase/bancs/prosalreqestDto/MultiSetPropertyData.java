package com.shi.purchase.bancs.prosalreqestDto;

import java.util.ArrayList;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.shi.purchase.bancs.apiDto.MultiSetDetail;
import com.shi.purchase.bancs.apiDto.MultiSetProperty;
import com.shi.purchase.bancs.apiDto.Property;
import com.shi.purchase.constant.BancsConstant;

public class MultiSetPropertyData {
	private static final Logger logger = LoggerFactory.getLogger(GenerateProsalData.class);
	public static ArrayList<MultiSetProperty> getData(ClientRequestRoot root, Boolean isBankdetailsUpdate) {
	
		ArrayList<MultiSetProperty> arrayListmulti = new ArrayList<>();
		MultiSetProperty multisetProperty = new MultiSetProperty();
		multisetProperty.setMultiSetName(BancsConstant.BANK_DETAILS);

		MultiSetDetail multisetDetail = new MultiSetDetail();
		ArrayList<MultiSetDetail> multiArrayList = new ArrayList<>();
		multisetDetail.setSequenceNo("1");
	 	String isAddonProduct=root.getObjPolicyEntryETT().getIsAddonProduct2();
	 	logger.info("bank addon "+isAddonProduct);
	 	if((StringUtils.isNotBlank(isAddonProduct) && BancsConstant.YES.equals(isAddonProduct))|| isBankdetailsUpdate) {
	 		multisetDetail.setOperationCode(BancsConstant.OPERTAION_CODE_UPDATE);
	 	}else {
	 		multisetDetail.setOperationCode(BancsConstant.OPERTAION_CODE_ADD);	
	 	}
		
		ArrayList<Property> mulsetListProp = new ArrayList<>();
		mulsetListProp.add(
				new Property(BancsConstant.NAME_AS_PER_BANK_AC, root.getObjPolicyEntryETT().getProposerBank().getNameAsPerBank()));
		mulsetListProp.add(new Property(BancsConstant.BANK_NAME, root.getObjPolicyEntryETT().getProposerBank().getBankName()));
		mulsetListProp.add(new Property(BancsConstant.BRANCH_NAME, root.getObjPolicyEntryETT().getProposerBank().getBankBranchName()));
		mulsetListProp.add(new Property(BancsConstant.ACCOUNT_TYPE, root.getObjPolicyEntryETT().getProposerBank().getAccountType()));
		mulsetListProp.add(new Property(BancsConstant.BANK_ACC_NO, root.getObjPolicyEntryETT().getProposerBank().getAccountNo()));
		mulsetListProp.add(new Property(BancsConstant.IFSC_CODE, root.getObjPolicyEntryETT().getProposerBank().getIfscCode()));
		mulsetListProp.add(new Property(BancsConstant.MICR_CODE, ""));
		mulsetListProp.add(new Property(BancsConstant.START_DATE, root.getObjPolicyEntryETT().getPolFmDt()));
		mulsetListProp.add(new Property(BancsConstant.PREFERENCE, BancsConstant.PRIMARY));
		multisetDetail.setProperty(mulsetListProp);
		multiArrayList.add(multisetDetail);
		multisetProperty.setMultiSetDetail(multiArrayList);
		arrayListmulti.add(multisetProperty);
		return arrayListmulti;

	}

}

