package com.shi.purchase.bancs.prosalreqestDto;

import java.util.ArrayList;
import java.util.LinkedHashMap;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.shi.purchase.bancs.apiDto.SimpleProperty;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.constant.BancsConstant;

@Component
public class policyPropertySimplePropertyData {
	@Autowired
	ProposalUtil ProsalUtil;
	@Autowired
	ProductCodeUtil productUtil;
	
	private static final Logger logger = LoggerFactory.getLogger(policyPropertySimplePropertyData.class);
	
//	private static int minCIBILScore = 751, maxCIBILScore = 799;

	public ArrayList<SimpleProperty> getData(ClientRequestRoot root) {
		String productCode = productUtil.getProductDetails(root.getProductCode()).getProductId();
		LinkedHashMap<Integer, SimpleProperty> hm = new LinkedHashMap<Integer, SimpleProperty>();
		String portablility = ProsalUtil.getRiskObject(root).getPortabilityYN();
		
		if(BancsConstant.SUPERSTARPRODUCT.equals(productCode) && BancsConstant.Y.equals(portablility)) {
			
			hm.put(1, new SimpleProperty(BancsConstant.TYPE_PROPOSAL, BancsConstant.portabilityCode));
			hm.put(32, new SimpleProperty(BancsConstant.portabilityReason, ProsalUtil.getReasonValue(root.getObjPolicyEntryETT().getPortabilityReason())));
			hm.put(33, new SimpleProperty(BancsConstant.portabilityRemarks, ProsalUtil.getPortabilityReasonValue(root.getObjPolicyEntryETT().getPortabilityReason())));
		} else if("HCMPIND5".equals(productCode) && BancsConstant.Y.equals(portablility)) {
			hm.put(1, new SimpleProperty(BancsConstant.TYPE_PROPOSAL, BancsConstant.portabilityCode));
			hm.put(32, new SimpleProperty(BancsConstant.portabilityReason,
					ProsalUtil.getReasonValue(root.getObjPolicyEntryETT().getPortabilityReason())));
			hm.put(33, new SimpleProperty(BancsConstant.portabilityRemarks,
					ProsalUtil.getPortabilityReasonValue(root.getObjPolicyEntryETT().getPortabilityReason())));
		} else if (StringUtils.isNotBlank(portablility) && BancsConstant.Y.equals(portablility)) {
			hm.put(1, new SimpleProperty(BancsConstant.TYPE_PROPOSAL, BancsConstant.portabilityCode));
			hm.put(32, new SimpleProperty(BancsConstant.portabilityReason,
					ProsalUtil.getReasonValue(root.getObjPolicyEntryETT().getPortabilityReason())));
			hm.put(33, new SimpleProperty(BancsConstant.portabilityRemarks,
					ProsalUtil.getReasonValue(root.getObjPolicyEntryETT().getPortabilityReason())));
		} else {
			hm.put(1, new SimpleProperty(BancsConstant.TYPE_PROPOSAL, BancsConstant.FR));
		}
		
		hm.put(2, new SimpleProperty(BancsConstant.MODE_OF_BUSINESS, BancsConstant.ONLINE));
		hm.put(3, new SimpleProperty(BancsConstant.PROSOAL_FROM_DATE, root.getObjPolicyEntryETT().getPolFmDt()));
		hm.put(4, new SimpleProperty(BancsConstant.Proposal_Received_Date, root.getObjPolicyEntryETT().getPolFmDt()));
		
		hm.put(5,
				new SimpleProperty(BancsConstant.POLICY_HOLDER_ALSO_MEMBER, ProsalUtil.ispolicyHloderAlsoMember(root)));

		hm.put(6, new SimpleProperty(BancsConstant.PLAN_TYPE, root.getProductType()));

		if (StringUtils.isNotBlank(root.getObjPolicyEntryETT().getPlan()) && !BancsConstant.HMCLIND4.equals(productCode)
				&& !BancsConstant.MEDICLASSIC_REVESION.equals(productCode)
				&& !"null".equals(root.objPolicyEntryETT.getPlan())) {
			// diabetes floater
			if (BancsConstant.HDIAIND4.equals(productCode) || BancsConstant.HDIAFLT4.equals(productCode)) {
				if (BancsConstant.PLAN_A.equals(root.getObjPolicyEntryETT().getPlan())) {
					hm.put(7, new SimpleProperty(BancsConstant.PLAN, BancsConstant.PLANA));
				}
				if (BancsConstant.PLAN_B.equals(root.getObjPolicyEntryETT().getPlan())) {
					hm.put(7, new SimpleProperty(BancsConstant.PLAN, BancsConstant.PLANB));
				}
			} else {

				if (BancsConstant.TDTRIND1.equals(productCode)) {
					hm.put(7, new SimpleProperty(BancsConstant.PLAN, root.getObjPolicyEntryETT().getPlan()));
					hm.put(8, new SimpleProperty(BancsConstant.MEMBER_PLAN, root.getObjPolicyEntryETT().getPlan()));
				} else {

					hm.put(7, new SimpleProperty(BancsConstant.PLAN,
							root.getObjPolicyEntryETT().getPlan().replace("PLATINUM", "PLATINAM")));
					hm.put(8, new SimpleProperty(BancsConstant.MEMBER_PLAN,
							root.getObjPolicyEntryETT().getPlan().replace("PLATINUM", "PLATINAM")));
				}
			}
		} else {
			hm.put(7, new SimpleProperty(BancsConstant.PLAN, ""));
			hm.put(8, new SimpleProperty(BancsConstant.MEMBER_PLAN, ""));
		}

		if (!root.getProductType().equals(BancsConstant.INDIVIDUAL)) {

			if (BancsConstant.SUPERSTARPRODUCT.equals(productCode)
					&& "Unlimited".equals(root.getObjPolicyEntryETT().getSumInsured())) {
				hm.put(9, new SimpleProperty(BancsConstant.FLOAT_SUM_INS, "9999999999"));
			} else if("HSSSSTD1HCSHIND1".equals(root.getObjPolicyEntryETT().getBaseProductcode())) {
				
				hm.put(9, new SimpleProperty(BancsConstant.FLOAT_SUM_INS, "1000"));
			} else {
				hm.put(9, new SimpleProperty(BancsConstant.FLOAT_SUM_INS, root.getObjPolicyEntryETT().getSumInsured()));

			}
		}
		hm.put(10, new SimpleProperty(BancsConstant.SUM_INS_BASIC, ""));
		hm.put(11, new SimpleProperty(BancsConstant.DECALRED_BY, BancsConstant.Y));
		if (!StringUtils.isEmpty(root.getObjPolicyEntryETT().getDeduction())) {
			hm.put(12, new SimpleProperty(BancsConstant.WHETHER_DED_OPTED_FOLATER, BancsConstant.Y));
		} else {
			hm.put(12, new SimpleProperty(BancsConstant.WHETHER_DED_OPTED_FOLATER, BancsConstant.N));
		}

		/*
		 * String familySize =
		 * String.valueOf(root.getAdultCount()).concat("A").concat(String.valueOf(root.
		 * getParentCount())).concat("P")
		 * .concat(String.valueOf(root.getChildCount())).concat("C");
		 * 
		 * hm.put(13, new SimpleProperty(BancsConstant.FAMILY_SIZE, familySize));
		 */

		if (BancsConstant.FLOATER.equalsIgnoreCase(root.getProductType())) {

			if (!BancsConstant.OUTPIND1.equals(productCode)) {
				hm.put(13, new SimpleProperty(BancsConstant.FAMILY_SIZE,
						root.getObjPolicyEntryETT().getScheme().replace("+", "")));
			} else {
				int memberCount = root.getAdultCount() + root.getChildCount() + root.getParentCount();
				hm.put(13, new SimpleProperty(BancsConstant.FAMILY_SIZE, Integer.toString(memberCount)));
			}

			StringBuffer sb = new StringBuffer();
			if (BancsConstant.HFHOSTD6.equals(productCode)) {
				if (root.getAdultCount() != 0) {
					sb.append(root.getAdultCount() + "A");
				}
				if (root.getChildCount() != 0) {
					sb.append(root.getChildCount() + "C");
				}
//				if (root.getParentCount() != 0) {
//					sb.append(root.getParentCount() + "P");
//				}

				hm.put(13, new SimpleProperty(BancsConstant.FAMILY_SIZE, sb.toString()));
			}

			String familySize = "";
			String parenetCount = "";
			if (root.getAdultCount() != 0) {
				familySize = root.getAdultCount() + "A";
			}
			if (root.getParentCount() != 0) {
				parenetCount = root.getParentCount() + "P";
			}

			hm.put(14, new SimpleProperty(BancsConstant.FAMILY_SCHEME, familySize));

			if (BancsConstant.HFHOSTD6.equals(productCode)) {
				hm.put(14, new SimpleProperty(BancsConstant.FAMILY_SCHEME, parenetCount));
			}

			hm.put(15, new SimpleProperty(BancsConstant.DEDUCTIBLE_AMOUNT_FLOATER,
					root.getObjPolicyEntryETT().getDeduction()));

			if (!StringUtils.isEmpty(root.getObjPolicyEntryETT().getAddOnCvrSec1YN())) {
				hm.put(16,
						new SimpleProperty(BancsConstant.SECTION_I, root.getObjPolicyEntryETT().getAddOnCvrSec1YN()));
			} else {
				hm.put(16, new SimpleProperty(BancsConstant.SECTION_I, BancsConstant.N));
			}
			if (!StringUtils.isEmpty(root.getObjPolicyEntryETT().getDeduction())) {
				hm.put(17, new SimpleProperty(BancsConstant.SECTION_II, BancsConstant.Y));
				hm.put(18, new SimpleProperty(BancsConstant.AGRREGAGTE_DEDUCTION,
						root.getObjPolicyEntryETT().getDeduction()));
			}
			// Super Surplus Individ
			if (BancsConstant.HSSPFLT4.equals(productCode)
					&& StringUtils.isNotBlank(root.getObjPolicyEntryETT().getDeduction())) {
				hm.put(20, new SimpleProperty(BancsConstant.DEFINED_LIMIT_DEDUCTIBLE,
						root.getObjPolicyEntryETT().getDeduction()));
			}

			// hospital Cash
			if (BancsConstant.HCSHIND1.equals(productCode)) {
				hm.put(25, new SimpleProperty(BancsConstant.NO_OF_DAYS_Floater, ProsalUtil.getNoofDayas(root)));
				hm.put(26, new SimpleProperty(BancsConstant.LIMIT_DAILY_CASH_FLOATER,
						root.getObjPolicyEntryETT().getSumInsured()));
			}

		} else {
			hm.put(13, new SimpleProperty(BancsConstant.FAMILY_SIZE, ""));
			hm.put(14, new SimpleProperty(BancsConstant.FAMILY_SCHEME,
					root.getObjPolicyEntryETT().getScheme().replace("+", "")));

		}
		if (BancsConstant.HMCLIND4.equals(productCode)) {
			hm.put(19, new SimpleProperty(BancsConstant.FAMILY_PACKAGE_OPTED, BancsConstant.NO));
		}
		if (BancsConstant.TDTRIND1.equals(productCode)) {
			hm.put(21, new SimpleProperty(BancsConstant.Mode_Travel, ProsalUtil.getTravelMode(root)));
			hm.put(22, new SimpleProperty(BancsConstant.Type_Trip, ProsalUtil.getTripMode(root)));
			hm.put(27, new SimpleProperty(BancsConstant.PLACE_OF_ORGIN,
					ProsalUtil.getRiskObject(root).getDeparturePlace()));
			hm.put(28, new SimpleProperty(BancsConstant.PLACE_OF_DESTINATION,
					ProsalUtil.getRiskObject(root).getArrivalPlace()));
			hm.put(29, new SimpleProperty(BancsConstant.Duration_Trip, ProsalUtil.getRiskObject(root).getDays()));
		}
		if (BancsConstant.HGAIIND2.equals(productCode)) {
			String option = root.getObjPolicyEntryETT().getPlanOption();
			if (StringUtils.isNotBlank(option)) {
				String optionarray[] = option.split(" ");
				if (optionarray.length >= 2) {
					hm.put(24, new SimpleProperty(BancsConstant.PLAN_Option, optionarray[0] + optionarray[1]));
				} else {
					hm.put(24, new SimpleProperty(BancsConstant.PLAN_Option, option));
				}
			}
		}
		
		logger.info("policyPropertySimplePropertyData.getData(), get discount before divisionCode :{} - productCode :{}",root.getObjPolicyEntryETT().getDivnCode(), root.getProductCode());

		String discountprecentage = ProsalUtil.getOnlineDiscount(root.getObjPolicyEntryETT().getDivnCode(), root.getProductCode());
		
		logger.info("policyPropertySimplePropertyData.getData(), get discount after divisionCode :{} - productCode :{}",root.getObjPolicyEntryETT().getDivnCode(), root.getProductCode());
		
		String isport=ProsalUtil.getRiskObject(root).getPortabilityYN();
		
		logger.info("policyPropertySimplePropertyData.getData(), discountprecentage :{}",discountprecentage);
		
		if (StringUtils.isNotBlank(isport) && BancsConstant.Y.equals(isport)) {
			discountprecentage=null;
		} 
		
		logger.info("policyPropertySimplePropertyData.getData(), discountprecentage :{}",discountprecentage);
		
		if( StringUtils.isNotBlank(discountprecentage) && "HSSSSTD1HCIMIND1".equals(root.getObjPolicyEntryETT().getBaseProductcode())) {
			
			hm.put(30, new SimpleProperty(BancsConstant.onloineDiscount, BancsConstant.Y));
			
			hm.put(39, new SimpleProperty(BancsConstant.onlinePrecentage, discountprecentage));
		} else if(BancsConstant.SUPERSTARPRODUCT.equals(productCode)) {
			
			hm.put(30, new SimpleProperty(BancsConstant.onloineDiscount, BancsConstant.Y));

			hm.put(31, new SimpleProperty(BancsConstant.onlinePrecentage, ""));
		} else if (StringUtils.isNotBlank(discountprecentage)) {
			hm.put(30, new SimpleProperty(BancsConstant.onloineDiscount, BancsConstant.Y));

			hm.put(31, new SimpleProperty(BancsConstant.onlinePrecentage, discountprecentage));
		} else {
			hm.put(30, new SimpleProperty(BancsConstant.onloineDiscount, BancsConstant.N));

			hm.put(31, new SimpleProperty(BancsConstant.onlinePrecentage, ""));
		}

		if (StringUtils.isNotBlank(root.getObjPolicyEntryETT().getNRIDiscountOpted())) {
			hm.put(31, new SimpleProperty("NRI Discount Opted", root.getObjPolicyEntryETT().getNRIDiscountOpted()));
		}
		
		if (BancsConstant.SUPERSTARPRODUCT.equals(productCode) && StringUtils.isNotBlank(root.getProductSubType())) {
			
			if("Secure".equalsIgnoreCase(root.getProductSubType())) {
				
				hm.put(37, new SimpleProperty("variants", "S"));
			} else if("Preferred".equalsIgnoreCase(root.getProductSubType())) {
				
				hm.put(37, new SimpleProperty("variants", "P"));
			} else if("Classic".equalsIgnoreCase(root.getProductSubType())){
				
				hm.put(37, new SimpleProperty("variants", "C"));
			}
		}
		
		if ("700026".equals(root.getObjPolicyEntryETT().getDivnCode())
				&& "CO0000000262".equals(root.getObjPolicyEntryETT().getIntMdryCode())) {
			hm.put(35, new SimpleProperty(BancsConstant.BANCA_CODE, "BFL"));
			hm.put(36, new SimpleProperty(BancsConstant.BANCA_BRANCH_CODE, "00001"));
		}
		
//		String cibilScore = String.valueOf(new Random().nextInt(maxCIBILScore - minCIBILScore + 1) + minCIBILScore);
		
//		logger.info("policyPropertySimplePropertyData.getData(), cibilScore :{}",cibilScore);
		
//		if(Objects.nonNull(root) && Objects.nonNull(root.getObjPolicyEntryETT()) && "true".equals(root.getObjPolicyEntryETT().getIsAssistedBy()) && !BancsConstant.ZERO_STRING_0.equals(root.getObjPolicyEntryETT().getGst())
//				&& BancsConstant.SUPERSTARPRODUCT.equals(productCode) && !BancsConstant.Y.equals(portablility)) {
			
//			hm.put(40, new SimpleProperty("CIBIL Score",cibilScore));
//		}
		
		
		// risksimpleProperty.add(new SimpleProperty("NRI Discount Opted",
//		isNotBlank(root.getObjPolicyEntryETT().getNRIDiscountOpted())));

		return simplePropertyData.getdata(root, hm);

	}
}