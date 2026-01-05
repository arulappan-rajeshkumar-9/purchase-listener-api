package com.shi.purchase.bancs.prosalreqestDto;

import java.util.HashMap;
import java.util.Objects;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.shi.purchase.bancs.entity.RelationShipEntity;
import com.shi.purchase.bancs.repo.ProdutMasterListRepo;
import com.shi.purchase.bancs.repo.RelationMasterRepo;
import com.shi.purchase.bancs.util.CommonDataFetcherUtil;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.constant.BancsConstant;

@Component
public class RelationService {
	@Autowired
	RelationMasterRepo repo;
	@Autowired
	ProductCodeUtil productUtil;
	@Autowired
	ProposalUtil propsoalUtil;
	@Autowired
	CommonObjects commonObj;
@Autowired
	ProdutMasterListRepo productList;
	private static final Logger logger = LoggerFactory.getLogger(ProposalUtil.class);

	public String getAllRelationShip(String relationcode, String relationType, String gender) {
		String relationVal = "O";
		try {
			if (CommonDataFetcherUtil.relationList == null) {
				CommonDataFetcherUtil.relationList = repo.findAll();
			}
			if(CommonDataFetcherUtil.productAllList==null) {
				CommonDataFetcherUtil.productAllList = productList.findAll();
			}
			
			String productId = productUtil.getData().getProductId();

			logger.info("Relation product****" + productId);

			if (BancsConstant.SUPERSTARPRODUCT.equals(productId) || "HSSSSTD1HCIMIND1".equals(commonObj.getAddonBaseProductId()) || "HSSSSTD1HCSHIND1".equals(commonObj.getAddonBaseProductId()) || "HSSSSTD1OUTPIND1".equals(commonObj.getAddonBaseProductId())) {
				return relationcode;
			}

			RelationShipEntity relationobj = null;
			if (Objects.nonNull(commonObj.getRoot()) && Objects.nonNull(commonObj.getRoot().getObjPolicyEntryETT()) && BancsConstant.YES.equals(commonObj.getRoot().getObjPolicyEntryETT().getIsAddonProduct2())) {

				logger.info("Addon Product Id**" + commonObj.getAddonBaseProductId());
				relationobj = CommonDataFetcherUtil.relationList.stream()
						.filter(s -> commonObj.getAddonBaseProductId().equals(s.getProductCode())
								&& s.getRelationType().equals(relationType))
						.findAny().orElse(null);
			} else {
				relationobj = CommonDataFetcherUtil.relationList.stream()
						.filter(s -> productId.equals(s.getProductCode()) && s.getRelationType().equals(relationType))
						.findAny().orElse(null);
			}

			logger.info("Relation json from producct wise**** relationType" + relationobj);
			if (relationobj == null) {
				relationobj = CommonDataFetcherUtil.relationList.stream()
						.filter(s -> BancsConstant.COMMON.equals(s.getProductCode())
								&& s.getRelationType().equals(relationType))
						.findAny().orElse(null);
			}

			HashMap<String, String> relationMap = propsoalUtil.jsonTohasMap(relationobj.getRelationJson());
			relationVal = relationMap.get(relationcode);
			logger.info("Relation code**** relationType" + relationType);
			logger.info("Relation code**** relatijson" + relationobj.getRelationJson());
			logger.info("relationVal**** " + relationVal);

			if (relationVal.contains("Dependent") || relationVal.equals("SON")) {
				relationVal = getDepentRelationCode(relationVal, gender);
			}
			logger.info("Relation code**** value" + relationVal);
		} catch (Exception e) {
			relationVal = "O";
			logger.info("execption from " + relationType + " errror==>" + "relation code ** " + relationcode + " "
					+ e.getMessage());
			e.printStackTrace();
			return null;
		}

		return relationVal;

	}

	public String getDepentRelationCode(String relationVal, String gender) {
		String relationValue = relationVal;

		// logger.info("realation code*****ssss");

		if (!StringUtils.isEmpty(gender)) {
			if (relationVal.equals("SON")) {
				if (gender.equals("F")) {
					relationValue = "D";
				} else {
					relationValue = "SON";
				}
			} else {
				if ("F".equals(gender)) {

					relationValue = getRelationValues(relationVal, 2);
				}
				if ("M".equals(gender)) {
					relationValue = getRelationValues(relationVal, 4);
				}

			}

		}
		return relationValue;

	}

	public String getRelationValues(String relations, int i) {
		String relationarray[] = relations.split("\\@@");
		if (relationarray.length > 1 && i < relationarray.length) {
			return relationarray[i];
		}
		return "O";

	}

}
