package com.shi.purchase.bancs.retry;

import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.shi.purchase.bancs.entity.BancsRetryEntity;
import com.shi.purchase.bancs.repo.BancsRetryRepo;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.constant.BancsConstant;

@Component
public class BancsRetryUnableToCalulate {

	@Autowired
	BancsRetryRepo bancsRetryRepo;
	@Autowired
	ProposalUtil proposalUtil;
	@Autowired
	BancsRetryNewUtil bancsRetryUtil;
	@Autowired
	AiRetryScanEngine retryScan;
	private static final Logger logger = LoggerFactory.getLogger(BancsRetryUnableToCalulate.class);

	public void doTheRetry() {
		try {
			retryScan.getLastThreeDaysRecords("0");
			String connectiontimeoutJson = proposalUtil.getCommonMessage("RETRY_ERROR_LIST", BancsConstant.COMMON);
			HashMap<String, String> errorListMap = proposalUtil.jsonTohasMap(connectiontimeoutJson);
			List<BancsRetryEntity> retryList = bancsRetryRepo.getRetryList();
			retryList = retryList.stream().filter(s -> errorListMap.containsValue(s.getErrorDesc()))
					.collect(Collectors.toList());
			logger.info("retry size *****" + retryList.size());
			if (retryList != null && retryList.size() > 0) {
				bancsRetryUtil.doRetry(retryList);
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

}
