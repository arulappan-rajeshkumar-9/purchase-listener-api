package com.shi.purchase.controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.validation.Valid;
import javax.xml.bind.JAXBException;

import org.apache.commons.lang.StringUtils;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.emiCancel.CancelEmiService;
import com.shi.purchase.bancs.emiCancel.dto.CancelEmiRequest;
import com.shi.purchase.bancs.entity.CancelEmiEntity;
import com.shi.purchase.bancs.entity.CheckEmiMandate;
import com.shi.purchase.bancs.entity.StarEmiBancsEntity;
import com.shi.purchase.bancs.installment.req.CheckEmiMandateReq;
import com.shi.purchase.bancs.installment.req.GetEmiBalanceReq;
import com.shi.purchase.bancs.installment.req.PostMandateCollectionReq;
import com.shi.purchase.bancs.installment.res.SaveMandateCollectionRes;
import com.shi.purchase.bancs.installment.service.BalanceAmtCheck;
import com.shi.purchase.bancs.installment.service.BancsEmiMandateCheck;
import com.shi.purchase.bancs.installment.service.BancsReceipt;
import com.shi.purchase.bancs.ocr.CallOCRApi;
import com.shi.purchase.bancs.ocr.pojo.BaseResponse;
import com.shi.purchase.bancs.ocr.pojo.UIDocumentReq;
import com.shi.purchase.bancs.repo.CancelEmiRestoreRepo;
import com.shi.purchase.bancs.repo.CheckEmiMandateRepo;
import com.shi.purchase.bancs.repo.EmiPaymentStatusToCRMRepo;
import com.shi.purchase.bancs.repo.GetEmiBalanceAmtRepo;
import com.shi.purchase.bancs.repo.StarInstallmentBancsRepo;
import com.shi.purchase.bancs.util.PIIEncryption;
import com.shi.purchase.dao.PurchseJourneyDAO;
import com.shi.purchase.model.UwriskScoreDto;
import com.shi.purchase.model.common.RequestPayload;
import com.shi.purchase.model.common.ResponsePayload;
import com.shi.purchase.model.entity.PaymentRequestURLGenerate;
import com.shi.purchase.model.entity.ResponseDet;
import com.shi.purchase.model.entity.UwriskScoreEntity;
import com.shi.purchase.renewal.service.ProposalForm;
import com.shi.purchase.repo.ApprovalRepo;
import com.shi.purchase.repo.UwriskScoreEntityRepo;
import com.shi.purchase.service.PayuService;
import com.shi.purchase.service.PurchaseJourneyService;
import com.shi.purchase.serviceImpl.ScheduleServiceImpl;
import com.shi.purchase.sql.DashBoardRepo;
import com.shi.purchase.sql.JdbcDashboardRepository;
import com.shi.purchase.staremi.InstallmentRequest;
import com.shi.purchase.staremi.MandateRequest;
import com.shi.purchase.staremi.StaremiFailureRepo;
import com.shi.purchase.staremi.StaremiService;
import com.shi.purchase.utility.PurchaseUtility;

@RestController
@RequestMapping("purchase-list")
public class PurchaseController {

	private static final Logger logger = LoggerFactory.getLogger(PurchaseController.class);

	private KafkaProducer kafkaProducer;

	@Autowired
	StaremiService emiServ;

	@Autowired
	ScheduleServiceImpl service;

	@Autowired
	StarInstallmentBancsRepo bancsEmiRepo;

	@Autowired
	CancelEmiRestoreRepo cancelEmiRepo;

	@Autowired
	CancelEmiService emiRestore;

	@Autowired
	EmiPaymentStatusToCRMRepo emiPayRepo;

	@Autowired
	BancsEmiMandateCheck emiMandateCheck;

	@Autowired
	DashBoardRepo dashrepo;

	@Autowired
	StaremiFailureRepo staremiRepo;

	@Autowired
	CheckEmiMandateRepo checkemiRepo;

	@Autowired
	ApprovalRepo approvalRepo;

	@Autowired
	ScheduleServiceImpl serviceImpl;

	@Autowired
	BalanceAmtCheck balAmtCheck;

	@Value("${custom.email.resttemplate.timeout}")
	private int customEmailRestTemplateTimeout;

	@Value(value = "${spring.kafka.bootstrap-servers}")
	private String bootstrapAddress;

	@Value(value = "${spring.kafka.consumer.group-id}")
	private String groupId;

	@Value("${shi.purchase.whatsapp.url}")
	private String whatsAppUrl;

	public PurchaseController(KafkaProducer kafkaProducer) {
		this.kafkaProducer = kafkaProducer;
	}

	@Autowired
	private PurchseJourneyDAO purchaseDAO;

	@Autowired
	PurchaseUtility utility;

	@Autowired
	PurchaseJourneyService serv;

	@Autowired
	BancsReceipt bancsReceipt;

	@Autowired
	ProposalForm proposalPDF;

	@Autowired
	private PIIEncryption piiEncryption;

	@Autowired
	RestTemplate restTemplate;

	@Value("${shi.purchase.core.api-url}")
	private String coreUrl;

	@Autowired
	JdbcDashboardRepository jdbcrepo;

	@Autowired
	ApprovalRepo appRepo;

	@Autowired
	GetEmiBalanceAmtRepo getEmiBalAmtRepo;

	@Value("${Premia.ckyc.getckycNumber}")
	private String CKYCNumberUrl;

	@Value("${shi.purchase.core.api-url}")
	private String coreApiUrl;

	@Value("${shi.purchase.epai.user.id}")
	private String eApiUserId;
	@Value("${shi.purchase.epai.pwd}")
	private String eApiPassword;

	@Value("${shi.purchase.epai.credential.base64}")
	private String eApiBase64Credential;

	@Value("${shi.purchase.env}")
	private String currentEnv;

	@Value("${bancsprops.baseurl.emi}")
	private String bancsBaseUrl;

	@Value("${bancs.getPolicyInstAmount.URL}")
	private String getPolicyInstAmount;

	@Autowired
	PayuService payuserv;

	@Value("${shi.uwrisk.score.url}")
	private String uwriskscoreurl;

	@Value("${shi.uwrisk.score.apikey}")
	private String uwriskscoreapikey;

	@Value("${shi.uwrisk.score.requestuuid}")
	private String requestuuid;

	@Value("${shi.uwrisk.score.clientid}")
	private String clientid;

	@Autowired
	UwriskScoreEntityRepo UwriskScorerepo;

	@Autowired
	CallOCRApi callOCRApi;

	@Autowired
	ObjectMapper obj;

	@Value("${bancs.client.id}")
	private String clientId;

	@Value("${bancs.api.key}")
	private String apiKey;

	@Value("${spring.profiles.active:}")
	private String activeProfiles;

	@GetMapping("/healthCheck")
	public String testmehod() {
		logger.info("***** HealthCheck Called *****");
		return "Welcome to purchase journey application.......";
	}

	@PostMapping("/getPolicyApproval")
	public ResponseEntity<Set<String>> publish(@RequestBody String policyApproveRequest) {
		logger.info("getPolicyApproval Request {}", policyApproveRequest);
		Set<String> appResponse = new HashSet<>();
		try {
			String request = purchaseDAO.serviceApprovalHistSave(policyApproveRequest);
			appResponse = kafkaProducer.sendMessage(request);
		} catch (Exception e) {
			logger.error("getPolicyApproval Error {}", e.getMessage());
			appResponse.add(e.getMessage());
		}
		logger.info("getPolicyApproval Response {}", appResponse);
		return ResponseEntity.ok(appResponse);
	}

	@PostMapping("/capturePayment")
	public ResponseEntity<Set<String>> publishPayment(@RequestBody String paymenDetails) {
		logger.info("CapturePayment Request: {}", paymenDetails);
		PaymentRequestURLGenerate transbean = new PaymentRequestURLGenerate();
		Set<String> response = new HashSet<>();

		try {
			String request = purchaseDAO.servicePaymentHistSave(paymenDetails, "", transbean);
			kafkaProducer.sendPayment(request);
			logger.info("CapturePayment Response: {}", paymenDetails);
		} catch (InterruptedException e) {
			logger.error("CapturePayment Error: {}", e.getMessage());
			response.add(e.getMessage());
			Thread.currentThread().interrupt();
			e.printStackTrace();
		}
		return ResponseEntity.ok(response);
	}

	@PostMapping("/AdhocNstp")
	public ResponseEntity<String> adhocNstapStatus(@RequestParam String proposalNumber) {
		logger.info("adhocNstapStatus Request:{}", proposalNumber);
		String proposalData = "";
		try {
			if (StringUtils.isNotEmpty(proposalNumber)) {
				proposalData = purchaseDAO.nstpStatusAdhoc(proposalNumber);
			} else {
				proposalData = "Please Enter the Proposal Number";
			}
		} catch (JSONException e) {
			logger.error("adhocNstapStatus Error:{}", e.getMessage());
			e.printStackTrace();
		}
		return ResponseEntity.ok(proposalData);
	}

	@PostMapping("/updateProposal")
	public ResponseEntity<String> proposalUpdate(@RequestParam String leadId) {
		logger.info("proposalUpdate Request:{}", leadId);
		String proposalData = "";
		try {
			if (StringUtils.isNotEmpty(leadId)) {
				purchaseDAO.updateProposalPreiod(leadId);
			} else {
				proposalData = "Please Enter the LeadId";
			}
		} catch (JSONException e) {
			logger.error("proposalUpdate Error:{}", e.getMessage());
			e.printStackTrace();
		}
		return ResponseEntity.ok(proposalData);
	}

	@PostMapping("/SmartNsto")
	public ResponseEntity<String> smartNstap(@RequestParam String proposalNumber) {
		logger.info("smartNstap Request:{}", proposalNumber);
		String proposalData = "";
		try {
			if (StringUtils.isNotEmpty(proposalNumber)) {
				proposalData = purchaseDAO.nstpStatusSmartAdhoc(proposalNumber.replaceAll("\"", ""));
			} else {
				proposalData = "Please Enter the Proposal Number";
			}
		} catch (JSONException e) {
			logger.error("smartNstap Error:{}", e.getMessage());
			e.printStackTrace();
		}
		return ResponseEntity.ok(proposalData);
	}

	@RequestMapping(value = "/processEmiCancel", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE, produces = {
			"application/json" })
	public ResponseDet emiCancelProcess(@Valid @RequestBody CancelEmiRequest req) {
		logger.info("EMI cancel request:{}", req);
		ResponseDet res = new ResponseDet();
		java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());
		try {
			if (req.getSourceSystem().equalsIgnoreCase("EMI-CANCEL")) {
				String request = obj.writeValueAsString(req);
				CancelEmiEntity ett = obj.readValue(request, CancelEmiEntity.class);
				ett.setRequestPayload(request);
				ett.setRequestDate(sqlDate);
				ett.setEmiRestoreFlag("0");
				ett.setStatus(AppConstants.STATUS_PENDING);
				Long id = cancelEmiRepo.saveAndFlush(ett).getId();
				emiRestore.cancelEmiRestore(id);
			}
			res.setCode(200);
			res.setMessage(AppConstants.STATUS_SUCCESS);
		} catch (Exception e) {
			logger.error("installmentsCollection Error:{}", e.getMessage());
			e.printStackTrace();
			res.setCode(400);
			res.setMessage(AppConstants.STATUS_FAILURE);
		}
		return res;
	}

	@PostMapping("/processInstallment")
	public ResponseDet installmentsCollection(@Valid @RequestBody InstallmentRequest installRequest) {
		logger.info("installmentsCollection Request:{}", installRequest);
		ResponseDet response = new ResponseDet();
		java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());
		try {
			ObjectMapper obj = new ObjectMapper();
			String reqest = obj.writeValueAsString(installRequest);
			StarEmiBancsEntity emi = obj.readValue(reqest, StarEmiBancsEntity.class);
			emi.setRequestPayload(piiEncryption.getEmiBancsEncryptRequest(reqest).toString());
			emi.setRequestDate(sqlDate);
			emi.setStatus(AppConstants.STATUS_PENDING);
			emi.setRetry(AppConstants.RETRY_Y);
			bancsEmiRepo.saveAndFlush(emi);
			response.setCode(200);
			response.setMessage(AppConstants.EMI_RESPONSE);
		} catch (Exception e) {
			logger.error("installmentsCollection Error:{}", e.getMessage());
			e.printStackTrace();
		}
		logger.info("response of process installment:{}", response);
		return response;
	}

	@PostMapping("/checkEmiMandate")
	public Map<String, String> checkEmiMandate(@Valid @RequestBody CheckEmiMandateReq request) {
		logger.info("checkMandateBancs Request: {}", request);
		Map<String, String> resultMap = new HashMap<>();
		java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());
		try {
			ObjectMapper obj = new ObjectMapper();
			String reqest = obj.writeValueAsString(request);
			CheckEmiMandate mandateCheckEtt = obj.readValue(reqest, CheckEmiMandate.class);
			mandateCheckEtt.setSPayRequest(reqest);
			mandateCheckEtt.setSPayReqDate(sqlDate);
			Long id = checkemiRepo.save(mandateCheckEtt).getId();
			resultMap = emiMandateCheck.checkEmiMandate(id);
		} catch (Exception e) {
			logger.error("checkMandateBancs Error: {}", e.getMessage());
			resultMap = emiMandateCheck.updateResponse(AppConstants.STATUS_FAILURE, AppConstants.NA, "", "", "");
		}
		return resultMap;
	}

	@GetMapping("/getEmiBalance")
	public Map<String, String> getEmiBalanceAmount(@Valid @RequestBody GetEmiBalanceReq request) {
		logger.info("Emi balance amt check :: {}", request);
		Map<String, String> resultMap = balAmtCheck.checkBalAmtbancs(request);
		return resultMap;
	}

	/*
	 * Endpoint exposed to Bancs to get the receipt details for EMI cases from Bancs
	 */
	@RequestMapping(value = "/postMandateCollection", method = RequestMethod.POST, produces = { "application/json" })
	public String getBancsReceipt(@Valid @RequestBody PostMandateCollectionReq receiptReq)
			throws JsonProcessingException {
		logger.info("Receipt Details {}", receiptReq);
		ObjectMapper obj = new ObjectMapper();
		SaveMandateCollectionRes res = new SaveMandateCollectionRes();
		try {
			res = bancsReceipt.captureReceiptDetails(receiptReq);
		} catch (Exception e) {
			logger.error("Receipt callback Error {}", e.getMessage());
			res.setErrorCode(-1);
			res.setErrorDescription("Fail");
		}
		return obj.writeValueAsString(res);
	}

	@PostMapping("/processPDF")
	public String generatePDF(@RequestBody String requestPDF) {
		String response = "";
		try {
			logger.info("pdf generation request payload ==>{}", requestPDF);
			JSONObject pdfRequest = new JSONObject(requestPDF);
			logger.info("pdf generation request payload json ==>{}", pdfRequest);
			response = proposalPDF.export(pdfRequest);
		} catch (Exception e) {
			logger.error("generatePDF Error:{}", e.getMessage());
			e.printStackTrace();
		}
		return response;
	}

	@PostMapping("/ProcessBatch")
	public void processNSTPBatch() throws JAXBException {
		try {
			purchaseDAO.kafkaRetryStatus();
		} catch (JSONException e) {
			logger.error("ProcessBatch Error:{}", e.getMessage());
			e.printStackTrace();
		}
	}

	@PostMapping("/processMandate")
	public ResponseDet mandateFailure(@Valid @RequestBody MandateRequest mandateRequest) {
		logger.info("processMandate Request :: {}", mandateRequest);
		ResponseDet response = new ResponseDet();
		try {
			String requestJson = obj.writeValueAsString(mandateRequest);
			emiServ.receiveMandateFailure(requestJson);
			response.setCode(200);
			response.setMessage("Success");
			logger.info("processMandate completed successfully :: {}", mandateRequest.getOrderId());
			return response;
		} catch (Exception e) {
			logger.error("processMandate Error :: {} :: {}", e.getMessage(), e.getStackTrace());
			response.setCode(500);
			response.setMessage("Internal Server Error");
			return response;
		}
	}

	@RequestMapping(value = "/proposalDetUpdate", method = RequestMethod.POST, produces = { "application/json" })
	public String proposaldetupdate(@RequestBody String request) {
		String result = "";
		int res = jdbcrepo.getprposaldet(request);
		result = res + " rows affected";
		return result;
	}

	@RequestMapping(value = "/multipleProposalDetUpdate", method = RequestMethod.POST, produces = {
			"application/json" })
	public String proposaldetupdate(@RequestBody String[] requests) {
		StringBuilder result = new StringBuilder();
		int totalRowsAffected = 0;
		try {
			int batchSize = 1000;
			for (int i = 0; i < requests.length; i += batchSize) {
				String[] batch = Arrays.copyOfRange(requests, i, Math.min(i + batchSize, requests.length));
				int[] rowsAffected = jdbcrepo.getprposaldetBatch(batch);
				for (int count : rowsAffected) {
					totalRowsAffected += count;
				}
				logger.info("Rows affected in batch {}: {}", i / batchSize + 1, rowsAffected.length);
			}
			result.append("Total Rows Affected: ").append(totalRowsAffected);
		} catch (Exception e) {
			e.printStackTrace();
			result.append("Error occurred: ").append(e.getMessage());
		}

		return result.toString();
	}

	@RequestMapping(value = "/DataEncryption", consumes = "application/json", method = RequestMethod.POST, produces = {
			"application/json" })
	public String dataEncryption(@RequestBody String requestData) {
		return jdbcrepo.dataEncryption(requestData);
	}

	@RequestMapping(value = "/DataDecryption", consumes = "application/json", method = RequestMethod.POST, produces = {
			"application/json" })
	public String dataDecryption(@RequestBody String requestData) {
		return jdbcrepo.dataDecryption(requestData);
	}

	@RequestMapping(value = "/payuscoreApi", consumes = "application/json", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponsePayload SendWelcomeServiceDocumentsAll(@RequestBody RequestPayload requestpayload) {
		ResponseEntity<ResponsePayload> res = null;
		try {
			res = payuserv.getPayuScoreDetails(requestpayload);
		} catch (Exception e) {
			logger.error("PayU Score Error:" + e.getMessage());
			e.printStackTrace();
		}
		return res.getBody();
	}

	@RequestMapping(value = "/uwriskscore", consumes = "application/json", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Map<String, Object>> getuwriskscoreApi(@RequestBody @Valid UwriskScoreDto request) {
		logger.info("u/w Risk Score Request {}", request);

		Map<String, Object> response = new HashMap<String, Object>();
		try {

			if (isValidAddress(request.getAddress(), response) && !response.isEmpty()) {

				return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
			}

			UwriskScoreEntity entityObj = UwriskScorerepo.save(requestInitializeEntity(request));
			JSONObject dataobj = new JSONObject();
			dataobj.put("eventName", "UW_PROPOSAL");
			dataobj.put("data", requestInitialize(request));
			logger.info("uwriskscore request json {}", dataobj.toString());

			RestTemplate restTemplate = new RestTemplate();
			HttpHeaders headers = new HttpHeaders();
			headers.set("Content-Type", "application/json");
			headers.set("apikey", uwriskscoreapikey);
			headers.set("requestUUID", requestuuid);
			headers.set("clientid", clientid);
			HttpEntity<String> requestEntity = new HttpEntity<>(dataobj.toString(), headers);
			response = restTemplate.exchange(uwriskscoreurl, HttpMethod.POST, requestEntity, HashMap.class).getBody();
			logger.info("uwriskscore response json {}", response.toString());
			entityObj.setRequest_payload(dataobj.toString());
			java.sql.Date updatedDate = new java.sql.Date(new java.util.Date().getTime());
			entityObj.setUpdated_date(updatedDate);
			entityObj.setResponse_payload(response.toString());
			// entityObj.setPolicyriskScore(response.get("Policy Risk Score").toString());
			// entityObj.setChennalriskScore(response.get("Channel Risk Score").toString());
			// entityObj.setFlag(response.get("Flag").toString());
			UwriskScorerepo.save(entityObj);
		} catch (RestClientException e) {
			logger.error("uwriskscore Error:" + e.getMessage());
			e.printStackTrace();
		}
		return ResponseEntity.ok(response);
	}

	public JSONObject requestInitialize(UwriskScoreDto request) {
		JSONObject data = new JSONObject();
		data.put("PROPOSAL_NO", request.getProposalNumber());
		data.put("SUM_INSURED", request.getSumInsured());
		data.put("PRODUCT_CODE", request.getProductCode());
		data.put("DOB", request.getDob());
		data.put("PIN", request.getPinCode());
		data.put("CHANNEL_CODE", request.getChannelCode());
		data.put("PED", request.getPed());
		data.put("ADDRESS", request.getAddress());
		data.put("OFFICE_CODE", request.getOfficeCode());
		return data;
	}

	public UwriskScoreEntity requestInitializeEntity(UwriskScoreDto request) {
		UwriskScoreEntity entity = new UwriskScoreEntity();
		entity.setProposalNumber(request.getProposalNumber());
		entity.setSumInsured(request.getSumInsured());
		entity.setProductCode(request.getProductCode());
		entity.setDob(request.getDob());
		entity.setPinCode(request.getPinCode());
		entity.setChannelCode(request.getChannelCode());
		entity.setPed(request.getPed());
		entity.setAddress(request.getAddress());
		entity.setOfficeCode(request.getOfficeCode());
		java.sql.Date createdDate = new java.sql.Date(new java.util.Date().getTime());
		entity.setCreated_date(createdDate);
		ObjectMapper objectMapper = new ObjectMapper();
		String initrequestjson;
		try {
			initrequestjson = objectMapper.writeValueAsString(request);
			entity.setInit_request_payload(initrequestjson);
			logger.info("init u/w Risk Score json {}", initrequestjson);
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return entity;
	}
	
	@PostMapping("/validateDocument")
	public BaseResponse validateDocument(@Valid @RequestBody UIDocumentReq req) {
	    logger.info("OCR Request :: {}", req);

	    BaseResponse response = callOCRApi.processReq(req);

	    Optional.ofNullable(response.getError())
	            .filter(errors -> !errors.isEmpty())
	            .map(errors -> errors.get(0))
	            .filter(err -> err.length() > 250)
	            .ifPresent(err -> response.setError((ArrayList<String>) Arrays.asList(err.substring(0, 250))));

	    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
	    response.setTimeStamp(LocalDateTime.now().format(formatter));

	    return response;

	}

	private boolean isValidAddress(String address, Map<String, Object> response) {

		boolean rVal = false;

		String REGEX_PATTERN = "[<>]";

		Pattern pattern = Pattern.compile(REGEX_PATTERN);

		Matcher matcher = pattern.matcher(address);

		if (matcher.find()) {

			response.put("statusMessage", "Invalid Address");
			rVal = true;
		}

		return rVal;
	}
}
