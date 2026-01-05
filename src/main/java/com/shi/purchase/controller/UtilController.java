package com.shi.purchase.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shi.purchase.service.UtilService;

@RestController
@RequestMapping("purchase-list")
public class UtilController {
	
	private static final Logger logger = LoggerFactory.getLogger(UtilController.class);
	
	private UtilService	utilService;
	
	public UtilController(UtilService	utilityService) {

		this.utilService = utilityService;
	}

	@PostMapping(value="insuranceTracker", consumes=MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ObjectNode> getInsuranceTrackerStatus(@RequestBody(required = true) JsonNode inputData) {

		logger.info("UtilController.getInsuranceTrackerStatus(), inputData = " + inputData );

		return utilService.getIssuanceTrackerStatus(inputData);
	}
	
	
	@PostMapping(value="addOnReports", consumes=MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ObjectNode> getAddOnReports(@RequestBody(required = true) JsonNode inputData) {

		logger.info("UtilController.getAddOnReports(), inputData = " + inputData );

		return utilService.getAddOnReports(inputData);
	}
	
	@PostMapping(value="piiEncryption/existingData", consumes=MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ObjectNode> getEncryptPIIData(@RequestBody(required = true) JsonNode inputData) {

		logger.info("UtilController.getEncryptPIIData(), inputData  :{} ",inputData);
		
		ResponseEntity<ObjectNode> responseEntity = utilService.isValidateInputData(inputData);
		ObjectNode response  = responseEntity.getBody();
		
		if(HttpStatus.OK.equals(responseEntity.getStatusCode()) && response.has("status") && "Task started asynchronously".equals(response.get("status").asText())) {
			
			utilService.getEncryptPIIData(inputData);

			return responseEntity;
		} else {
			
			return responseEntity;
		}
	}
}
