package com.shi.purchase.bancs.prosalreqestDto;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.shi.purchase.bancs.entity.ProductMasterList;
import com.shi.purchase.bancs.repo.ProdutMasterListRepo;
import com.shi.purchase.bancs.util.CommonDataFetcherUtil;

@Component
public class ProductCodeUtil {

	@Autowired
	ProdutMasterListRepo productList;

	ProductMasterList data;

	public ProductMasterList getData() {
		return data;
	}

	public void setData(ProductMasterList data) {
		this.data = data;
	}

	private static final Logger logger = LoggerFactory.getLogger(ProductCodeUtil.class);

	public ProductMasterList getProductDetails(String productid) {

		if (CommonDataFetcherUtil.productAllList == null) {
			CommonDataFetcherUtil.productAllList = productList.findAll();
			for (ProductMasterList productlist : CommonDataFetcherUtil.productAllList) {
				System.out.println("productlist*******" + productlist.getProductId());

			}
		}

		Optional<ProductMasterList> productData = CommonDataFetcherUtil.productAllList.stream()
				.filter(s -> s.getProductName().equals(productid)).findAny();

		// System.out.println("product Id****"+productData);
		if (productData.isPresent()) {
			logger.info("product present successfully");
			setData(productData.get());
			return productData.get();
		}
		logger.info("product not pressent");
		return null;
	}

//	public ProductMasterList getProductDetailsAdddon(String productid) {
//		Optional<ProductMasterList> productData = productList.findAll().stream()
//				.filter(s -> s.getProductName().equals(productid)).findAny();
//
//		// System.out.println("product Id****"+productData);
//		if (productData.isPresent()) {
//			logger.info("product present successfully");
//			// setData(productData.get());
//			return productData.get();
//		}
//		logger.info("product not pressent");
//		return null;
//	}

}
