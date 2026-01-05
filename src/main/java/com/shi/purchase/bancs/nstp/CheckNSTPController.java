package com.shi.purchase.bancs.nstp;

import java.util.HashSet;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("purchase-list")
public class CheckNSTPController {
	private static final Logger logger = LoggerFactory.getLogger(CheckNSTPController.class);
	@Autowired GetPolicyStatusService policyStatusService; 
	@PostMapping("/nsptdata")
	public ResponseEntity<Set<String>> publish(@RequestBody String policyApproveRequest) {
		logger.info("getPolicyApproval Request {}", policyApproveRequest);
		Set<String> appResponse = new HashSet<>();
		try {
			policyStatusService.getNstpStatus();
		} catch (Exception e) {
			logger.error("getPolicyApproval Error {}", e.getMessage());
			appResponse.add(e.getMessage());
		}
		logger.info("getPolicyApproval Response {}", appResponse);
		return ResponseEntity.ok(appResponse);
	}
}
