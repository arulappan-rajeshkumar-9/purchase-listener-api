package com.shi.purchase.bancs.prosalreqestDto;

import java.util.ArrayList;

import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.shi.purchase.bancs.apiDto.MultiSetDetail;
import com.shi.purchase.bancs.apiDto.MultiSetProperty;
import com.shi.purchase.bancs.apiDto.Property;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.constant.BancsConstant;

@Component
public class policyPropertyMultiSetProperty {
	@Autowired
	ProposalUtil ProsalUtil;

	public ArrayList<MultiSetProperty> getData(ClientRequestRoot root) {

		ArrayList<ProposerNominee> propposeNomineList = root.getObjPolicyEntryETT().getProposerNominee();

		ArrayList<MultiSetProperty> arrayListmulti = new ArrayList<>();
		MultiSetProperty multisetProperty = new MultiSetProperty();
		multisetProperty.setMultiSetName(BancsConstant.NOMINEE_DETAIL);

		ArrayList<MultiSetDetail> multiArrayList = new ArrayList<>();

		int i = 1;

		for (ProposerNominee proposerNominee : propposeNomineList) {
			MultiSetDetail multisetDetail = new MultiSetDetail();
			ArrayList<Property> mulsetListProp = new ArrayList<>();
			multisetDetail.setOperationCode(BancsConstant.OPERTAION_CODE_ADD);
			multisetDetail.setSequenceNo(Integer.toString(i));
			mulsetListProp.add(new Property(BancsConstant.UQE_NMBER, Integer.toString(i)));
			mulsetListProp.add(new Property(BancsConstant.Nominee_Name, proposerNominee.getNomineeName()));
			
			if(root.getIsRenewalAddOn() != null && root.getIsRenewalAddOn().equalsIgnoreCase("Y")) {
				String rel = proposerNominee.getNomineeRelationship();
				if(StringUtils.isNotBlank(rel)) {
					mulsetListProp.add(new Property(BancsConstant.RELATION_WITH_PROPSER,
							rel));
				}
				else {
					mulsetListProp.add(new Property(BancsConstant.RELATION_WITH_PROPSER,
							"O"));
				}
			}
			else {
				mulsetListProp.add(new Property(BancsConstant.RELATION_WITH_PROPSER,
						ProsalUtil.getNonimiRelatoin(proposerNominee.getNomineeRelationship(), "")));
			}
			mulsetListProp.add(new Property(BancsConstant.DOB, proposerNominee.getNomineeDob()));
			mulsetListProp.add(new Property(BancsConstant.AGE, proposerNominee.getNomineeAge()));
			mulsetListProp.add(new Property(BancsConstant.NOMINEE_PRECNTAGE, proposerNominee.getNomineePercentage()));
			mulsetListProp.add(new Property(BancsConstant.APPOINTEE_NAME, proposerNominee.getAppointeeName()));
			mulsetListProp.add(new Property(BancsConstant.APPOINTEE_AGE, proposerNominee.getAppointeeAge()));
			if(!StringUtils.isEmpty(proposerNominee.getAppointeeRelationship())){
			mulsetListProp.add(new Property(BancsConstant.APPONITE_REALATION_SHIP,
					ProsalUtil.getAPPORelation(proposerNominee.getAppointeeRelationship(), null)));
			}else {
				mulsetListProp.add(new Property(BancsConstant.APPONITE_REALATION_SHIP,
						""));
					
			}
			multisetDetail.setProperty(mulsetListProp);
			multiArrayList.add(multisetDetail);

			i++;
		}
		multisetProperty.setMultiSetDetail(multiArrayList);
		arrayListmulti.add(multisetProperty);

		/*
		 * ArrayList<MultiSetProperty> multipropertyList =
		 * MultiSetPropertyData1.getData(root, listofNomine);
		 */

		return arrayListmulti;
	}

}
