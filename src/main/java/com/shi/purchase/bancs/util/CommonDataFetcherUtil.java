package com.shi.purchase.bancs.util;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.shi.purchase.bancs.entity.BancsCommonUtilEntity;
import com.shi.purchase.bancs.entity.BancsOnlineDiscountEntity;
import com.shi.purchase.bancs.entity.ProductMasterList;
import com.shi.purchase.bancs.entity.RelationShipEntity;
import com.shi.purchase.bancs.repo.BancsCommonUtilRepo;
import com.shi.purchase.bancs.repo.BancsOnlineDiscountRepo;
import com.shi.purchase.bancs.repo.ProdutMasterListRepo;
import com.shi.purchase.bancs.repo.RelationMasterRepo;

@Component
public class CommonDataFetcherUtil implements ApplicationRunner {

	ProdutMasterListRepo productList;
	public static List<ProductMasterList> productAllList = null;
	public static List<RelationShipEntity> relationList = null;
	public static List<BancsCommonUtilEntity> getAllCommondatas = null;
	public static List<BancsOnlineDiscountEntity> onlineDiscountList = null;
	BancsCommonUtilRepo commonMsgUtil;
	BancsOnlineDiscountRepo bancsdiscountRepo;
	RelationMasterRepo relationRepo;
	private static final Logger logger = LoggerFactory.getLogger(CommonDataFetcherUtil.class);

	@Autowired
	public CommonDataFetcherUtil(ProdutMasterListRepo productList, BancsCommonUtilRepo commonMsgUtil,
			BancsOnlineDiscountRepo bancsdiscountRepo, RelationMasterRepo repo) {
		super();
		this.productList = productList;
		this.commonMsgUtil = commonMsgUtil;
		this.bancsdiscountRepo = bancsdiscountRepo;
		this.relationRepo = repo;
	}

	@Override
	public void run(ApplicationArguments args) throws Exception {
		logger.info("enter loading ****** CommonDataFetcherUtil****");
		productAllList = productList.findAll();
		logger.info("enter loading data*******8" + productAllList.size());
		for (ProductMasterList productMasterList : productAllList) {
			logger.info("CommonDataFetcherUtil productId***" + productMasterList.getProductId() + "productDesc****"
					+ productMasterList.getProductDesc());
		}
		relationList = relationRepo.findAll();
		for (RelationShipEntity productMasterList : relationList) {
			logger.info("CommonDataFetcherUtil Relation util***" + productMasterList.getRelationJson());
		}

		getAllCommondatas = commonMsgUtil.findAll();

		onlineDiscountList = bancsdiscountRepo.findAll();
	}

}
