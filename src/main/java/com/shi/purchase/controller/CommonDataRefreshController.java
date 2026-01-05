package com.shi.purchase.controller;

import java.text.ParseException;
import java.util.HashSet;
import java.util.Set;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shi.purchase.bancs.util.CommonDataFetcherUtil;

@RestController
@RequestMapping("purchase-list")
public class CommonDataRefreshController {
	private static final Logger logger = LoggerFactory.getLogger(CommonDataRefreshController.class);

	@PostMapping({ "/refresh" })
	public ResponseEntity<Set<String>> getRefresh(@RequestBody String refreshjson) throws ParseException {
		Set<String> response = new HashSet<>();
		try {
			logger.info("refresh json*****" + refreshjson);
			JSONObject obj = new JSONObject(refreshjson);
			String refreshModule = obj.getString("refreshval");

			if ("productList".equals(refreshModule)) {
				CommonDataFetcherUtil.productAllList = null;
				response.add("product list is refresh suuccessFully");
			} else if ("relationList".equals(refreshModule)) {
				CommonDataFetcherUtil.relationList = null;
				response.add("relationList list is refresh suuccessFully");
			} else if ("onlineDiscount".equals(refreshModule)) {
				CommonDataFetcherUtil.onlineDiscountList = null;
				response.add("onlineDiscountList list is refresh suuccessFully");
			} else if ("commonList".equals(refreshModule)) {
				response.add("commonList list is refresh suuccessFully");
				CommonDataFetcherUtil.getAllCommondatas = null;
			}
		} catch (Exception e) {
			e.printStackTrace();

		}

		return ResponseEntity.ok(response);
	}
}
