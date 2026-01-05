package com.shi.purchase.bancs.prosalreqestDto;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.shi.purchase.bancs.apiDto.MultiSetDetail;
import com.shi.purchase.bancs.apiDto.MultiSetProperty;
import com.shi.purchase.bancs.apiDto.Property;
import com.shi.purchase.constant.BancsConstant;

public class MultiSetPropertyData1 {

	public static ArrayList<MultiSetProperty> getData(ClientRequestRoot root, List<LinkedHashMap> listhm) {

		ArrayList<MultiSetProperty> arrayListmulti = new ArrayList<>();
		MultiSetProperty multisetProperty = new MultiSetProperty();
		multisetProperty.setMultiSetName(BancsConstant.NOMINEE_DETAIL);
		MultiSetDetail multisetDetail = new MultiSetDetail();
		ArrayList<MultiSetDetail> multiArrayList = new ArrayList<>();
		int multisetSeqeunceNo = 1;
		multisetDetail.setOperationCode(BancsConstant.OPERTAION_CODE_ADD);
		ArrayList<Property> mulsetListProp = new ArrayList<>();
		for (LinkedHashMap hmlist : listhm) {
			multisetDetail.setSequenceNo(Integer.toString(multisetSeqeunceNo++));
			LinkedHashMap<Integer, Property> hmlist1 = hmlist;
			for (Map.Entry m : hmlist1.entrySet()) {
				mulsetListProp.add((Property) m.getValue());
			}
		}
		multisetDetail.setProperty(mulsetListProp);
		multiArrayList.add(multisetDetail);
		multisetProperty.setMultiSetDetail(multiArrayList);
		arrayListmulti.add(multisetProperty);
		return arrayListmulti;

	}

}
