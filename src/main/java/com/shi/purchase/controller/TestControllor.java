
package com.shi.purchase.controller;

import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.nstp.GetPolicyStatusService;
import com.shi.purchase.bancs.nstp.SmartHealthProNstp;
import com.shi.purchase.bancs.proposalpdfcreation.OtherProductsJasperPdfForm;
import com.shi.purchase.bancs.proposalpdfcreation.PortabilityFormAPDFGeneration;
import com.shi.purchase.bancs.proposalpdfcreation.PortabilityProductsPdfForm;
import com.shi.purchase.bancs.proposalpdfcreation.ProposalPDFForm;
import com.shi.purchase.bancs.proposalpdfcreation.SuperStarPortabilityPdfForm;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;
import com.shi.purchase.bancs.retry.AiRetryScanEngine;
import com.shi.purchase.bancs.retry.BancsReportUtil;
import com.shi.purchase.bancs.retry.BancsRetry;
import com.shi.purchase.bancs.retry.BancsRetryNew;
import com.shi.purchase.bancs.retry.BancsRetryNewUtil;
import com.shi.purchase.bancs.retry.CheckThePolicyStatus;
import com.shi.purchase.bancs.searchpolicy.SearchPolicyService;
import com.shi.purchase.bancs.superstar.SuperStarProposalPdfForm;
import com.shi.purchase.bancs.util.PIIDecryption;
import com.shi.purchase.bancs.util.PIIEncryption;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.constant.BancsConstant;

@RestController
@RequestMapping("purchase-list")
public class TestControllor {

	private static final Logger logger = LoggerFactory.getLogger(TestControllor.class);

	@Autowired
	ProposalPDFForm PDFform;

	@Autowired
	BancsRetry bancsRetry;

	@Autowired
	BancsRetryNew bancsRetryNew;

	@Autowired
	SmartHealthProNstp smartHealthPro;
	@Autowired
	AiRetryScanEngine aiRetryScanEngineutil;

	@Autowired
	GetPolicyStatusService policyStatusService;
	@Autowired
	CheckThePolicyStatus checkproposeStatus;

	@Autowired
	BancsRetryNewUtil newRetryUtil;
	@Autowired
	SuperStarProposalPdfForm superStarProposalForm;
	@Autowired
	GenerateProposalRepo generateProsalRepo;

	@Autowired
	SearchPolicyService searchPolicyService;

	@Value("${spring.datasource.url}")
	private String databaseurl;

	@Autowired
	private ProposalPDFForm proposalPDF;

	@Autowired
	private OtherProductsJasperPdfForm otherProductsJasperPdfForm;

	@Autowired
	private BancsReportUtil bancsReportUtil;

	@Autowired
	private SuperStarPortabilityPdfForm superStarPortabilityPdfForm;

	@Autowired
	private PortabilityProductsPdfForm portabilityProductsPdfForm;

	@Autowired
	private PortabilityFormAPDFGeneration portabilityFormAPdf;

	@Autowired
	private ProposalUtil prosalUtil;

	private ObjectMapper om = new ObjectMapper();

	@Autowired
	private PIIEncryption piiEncryption;

	@Autowired
	private PIIDecryption piiDecryption;

	private ObjectMapper mapper = new ObjectMapper();

//	@PostMapping({ "/testKyc" })
//	public ResponseEntity<Set<String>> generateNewProposal(@RequestBody String proposal) throws ParseException {
//		Set<String> response = new HashSet<>();
//		try {
//			bancsRetry.doRetry();
//			PDFform.getProposalPDF("");
//		} catch (Exception e) { // TODO: handle exception } return
//			ResponseEntity.ok(response);
//		}
//		return null;
//	}

	@PostMapping({ "/bancsretry" })
	public ResponseEntity<Set<String>> BancsRetry(@RequestBody String proposal) throws ParseException {
		Set<String> response = new HashSet<>();
		try {
			bancsRetryNew.doRetry();
			// PDFform.getProposalPDF("");
		} catch (Exception e) { // TODO: handle exception } return
			ResponseEntity.ok(response);
		}
		return null;
	}

	@PostMapping({ "/getLastThreeDaysRecords" })
	public ResponseEntity<Set<String>> getLastThreeDaysRecords(@RequestBody String noOfDays) throws ParseException {
		Set<String> response = new HashSet<>();
		try {

			aiRetryScanEngineutil.getLastThreeDaysRecords(noOfDays);
		} catch (Exception e) { // TODO: handle exception } return
			ResponseEntity.ok(response);
		}
		return null;
	}

	@PostMapping({ "/newRetryUtil" })
	public ResponseEntity<Set<String>> newRetryUtil(@RequestBody String noOfDays) throws ParseException {
		Set<String> response = new HashSet<>();
		try {

			newRetryUtil.doRetry(null);
		} catch (Exception e) { // TODO: handle exception } return
			ResponseEntity.ok(response);
		}
		return null;
	}

	@PostMapping({ "/checktheProposal" })
	public ResponseEntity<Set<String>> checktheProposalStatus(@RequestBody String request) throws ParseException {
		Set<String> response = new HashSet<>();
		try {

			checkproposeStatus.checktheProposal(request);
		} catch (Exception e) { // TODO: handle exception } return
			ResponseEntity.ok(response);
		}
		return null;
	}

	@PostMapping({ "/superstarproposalform" })
	public ResponseEntity<Set<String>> superStarProposalForm(@RequestBody String request) throws ParseException {
		Set<String> response = new HashSet<>();
		try {
			System.out.println("sssdata base url is ***" + databaseurl);
			// superStarProposalForm.pdfExport(request);
			// superStarProposalForm.SuperStarpdfExport(request);
			GenerateProposalEntity prosalEntity = generateProsalRepo.getProsalObject(request);

			ClientRequestRoot clientobject = om.readValue(prosalEntity.getClientRequest(), ClientRequestRoot.class);
			String dateOfBirth = clientobject.getObjPolicyEntryETT().getDateOfBirth();

			if (StringUtils.isNotBlank(dateOfBirth) && !isValidDate(dateOfBirth, "dd/MM/yyyy")) {

				ObjectNode clientRequest = piiDecryption
						.getGenerateProposalClientRequestDecrptData(prosalEntity.getClientRequest());
				clientobject = om.readValue(clientRequest.toString(), ClientRequestRoot.class);
			}

			if (BancsConstant.SUPERSTARPRODUCT.equals(prosalEntity.getProductCode())) {

				proposalPDF.getProposalPDF(prosalEntity, clientobject);
			} else {

				otherProductsJasperPdfForm.getProposalPDF(prosalEntity, clientobject);
			}
		} catch (Exception e) { // TODO: handle exception } return
			ResponseEntity.ok(response);
		}
		return null;
	}

	@PostMapping({ "/BancsDailyReport" })
	public ResponseEntity<Set<String>> getTheDailyReport(@RequestBody String request) throws ParseException {

		logger.info("TestControllor.getTheDailyReport(), request :{}" + request);

		Set<String> response = new HashSet<>();
		try {

			bancsReportUtil.getTheReport(request);
		} catch (Exception ex) {

			logger.info("TestControllor.getTheDailyReport(), message :{} - strackTrack :{}", ex.getMessage(),
					ex.getStackTrace());
			ex.printStackTrace();
		}

		return null;
	}

	@PostMapping({ "/portabilityProposalform" })
	public ResponseEntity<Set<String>> processPortabilityProposalForm(@RequestBody String request)
			throws ParseException {

		logger.info("TestControllor.processPortabilityProposalForm(), request :{}" + request);

		Set<String> response = new HashSet<>();
		try {

			GenerateProposalEntity prosalEntity = generateProsalRepo.getProsalObject(request);

			ClientRequestRoot clientobject = om.readValue(prosalEntity.getClientRequest(), ClientRequestRoot.class);
			String dateOfBirth = clientobject.getObjPolicyEntryETT().getDateOfBirth();

			if (StringUtils.isNotBlank(dateOfBirth) && !isValidDate(dateOfBirth, "dd/MM/yyyy")) {

				ObjectNode clientRequest = piiDecryption
						.getGenerateProposalClientRequestDecrptData(prosalEntity.getClientRequest());
				clientobject = om.readValue(clientRequest.toString(), ClientRequestRoot.class);
			}

			String portablility = prosalUtil.getRiskObject(clientobject).getPortabilityYN();

			if (BancsConstant.SUPERSTARPRODUCT.equals(prosalEntity.getProductCode())
					&& BancsConstant.Y.equals(portablility)) {

				superStarPortabilityPdfForm.getProposalPDF(prosalEntity, clientobject);
			} else {

				portabilityProductsPdfForm.getProposalPDF(prosalEntity, clientobject);
			}
		} catch (Exception ex) {

			ResponseEntity.ok(response);
			logger.info("TestControllor.processPortabilityProposalForm(), message :{} - strackTrack :{}",
					ex.getMessage(), ex.getStackTrace());
			ex.printStackTrace();
		}

		return null;
	}

	@PostMapping({ "/portabilityFormA" })
	public ResponseEntity<Set<String>> processPortabilityFormA(@RequestBody String request) throws ParseException {

		logger.info("TestControllor.processPortabilityFormA(), request :{}" + request);

		Set<String> response = new HashSet<>();
		try {

			GenerateProposalEntity prosalEntity = generateProsalRepo.getProsalObject(request);

			ClientRequestRoot clientobject = om.readValue(prosalEntity.getClientRequest(), ClientRequestRoot.class);
			String dateOfBirth = clientobject.getObjPolicyEntryETT().getDateOfBirth();

			if (StringUtils.isNotBlank(dateOfBirth) && !isValidDate(dateOfBirth, "dd/MM/yyyy")) {

				ObjectNode clientRequest = piiDecryption
						.getGenerateProposalClientRequestDecrptData(prosalEntity.getClientRequest());
				clientobject = om.readValue(clientRequest.toString(), ClientRequestRoot.class);
			}

			String portablility = prosalUtil.getRiskObject(clientobject).getPortabilityYN();

			if (BancsConstant.Y.equals(portablility)) {

				portabilityFormAPdf.getFormAPDF(prosalEntity, clientobject);
			} else {

				logger.info(
						"TestControllor.processPortabilityFormA(), please check the portabilty form A client request");
			}

		} catch (Exception ex) {

			ResponseEntity.ok(response);
			logger.info("TestControllor.processPortabilityFormA(), message :{} - strackTrack :{}", ex.getMessage(),
					ex.getStackTrace());
			ex.printStackTrace();
		}

		return null;
	}

	@PostMapping({ "/piEncryption" })
	public ResponseEntity<ObjectNode> getEncryptData(@RequestBody String request) throws Exception {

		ObjectNode response = JsonNodeFactory.instance.objectNode();

		try {
			if (StringUtils.isNotBlank(request)) {

				ObjectNode objectNode = (ObjectNode) mapper.readTree(request);

				ObjectNode requestData;

				if (objectNode.has("requestName") && StringUtils.isNotBlank(objectNode.get("requestName").asText())
						&& objectNode.has("requestData") && Objects.nonNull(objectNode.get("requestData"))) {

					String requestName = objectNode.get("requestName").asText().toLowerCase();

					ObjectNode reqData = (ObjectNode) objectNode.get("requestData");

					switch (requestName) {

					case "approval_client_request":

						requestData = piiEncryption.getApprovalClientRequestEncrptDataPremia(reqData.toString());
						break;
					case "payment_client_request":

						requestData = piiEncryption.getPaymentClientRequestEncrptData(reqData.toString());
						break;
					case "payment_client_request_premia":

						requestData = piiEncryption.getPaymentClientRequestEncrptDataPremia(reqData.toString());
						break;

					case "party_details_core_request":

						requestData = piiEncryption.getPartyDetailsCoreRequestEncrptData(reqData.toString());
						break;
					case "generate_proposal_client_request":

						requestData = piiEncryption.getGenerateProposalClientRequestEncrptData(reqData.toString());
						break;
					case "generate_proposal_core_request":

						requestData = piiEncryption.getGenerateProposalCoreRequestEncrptData(reqData.toString());
						break;
					case "generate_proposal_core_response":

						requestData = piiEncryption.getGenerateProposalCoreResponseEncrptData(reqData.toString());
						break;
					case "ckyc_detail_request":

						requestData = piiEncryption.getCkycDetailsRequestEncrptData(reqData.toString());
						break;
					case "ckyc_otp_request":

						requestData = piiEncryption.getCkycOtpRequestEncrptData(reqData.toString());
						break;
					case "ckyc_response":

						requestData = piiEncryption.getCkycResponseEncrptData(reqData.toString());
						break;
					case "ckyc_core_response":

						requestData = piiEncryption.getCkycCoreResponseEncrptData(reqData.toString());
						break;
					case "uw_request":

						requestData = piiEncryption.getUWRequestEncrptData(reqData.toString());
						break;
					case "payment_history_log":

						requestData = piiEncryption.getPaymentHistoryLogEncrptData(reqData.toString());
						break;
					case "emi_bancs_request":

						requestData = piiEncryption.getEmiBancsEncryptRequest(reqData.toString());
						break;
					case "zoho_callback_request":

						requestData = piiEncryption.getZohoCallbackEncryptRequest(reqData.toString());
						break;
					case "cancel_emi_restore":

						requestData = piiEncryption.getCancelEmiRestoreDataEncryptRequest(reqData.toString());
						break;
					default:

						requestData = JsonNodeFactory.instance.objectNode();
					}

					logger.info("TestControllor.getEncryptData(), requestData :{}", requestData);

					if (!requestData.isEmpty()) {

						return new ResponseEntity<>(requestData, HttpStatus.OK);
					}
				}
			}
		} catch (Exception e) {

			logger.info("TestControllor.getEncryptData(), message :{} - strackTrack :{}", e.getMessage(),
					e.getStackTrace());
			e.printStackTrace();
		}

		response.put("status", "Data Not Found");
		logger.info("TestControllor.getEncryptData(), response :{}", response);
		return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
	}

	@PostMapping({ "/piDecryption" })
	public ResponseEntity<ObjectNode> getDecryptData(@RequestBody String request) throws Exception {

		ObjectNode response = JsonNodeFactory.instance.objectNode();

		try {

			if (StringUtils.isNotBlank(request)) {

				ObjectNode objectNode = (ObjectNode) mapper.readTree(request);

				ObjectNode requestData;

				if (objectNode.has("requestName") && StringUtils.isNotBlank(objectNode.get("requestName").asText())
						&& objectNode.has("requestData") && Objects.nonNull(objectNode.get("requestData"))) {

					String requestName = objectNode.get("requestName").asText().toLowerCase();

					ObjectNode reqData = (ObjectNode) objectNode.get("requestData");

					switch (requestName) {

					case "approval_client_request":

						requestData = piiDecryption.getApprovalClientRequestDecryptDataPremia(reqData.toString());
						break;
					case "payment_client_request":

						requestData = piiDecryption.getPaymentClientRequestDecrptData(reqData.toString());
						break;
					case "payment_client_request_premia":

						requestData = piiDecryption.getPaymentClientRequestDecrptDataPremia(reqData.toString());
						break;

					case "party_details_core_request":

						requestData = piiDecryption.getPartyDetailsCoreRequestDecrptData(reqData.toString());
						break;
					case "generate_proposal_client_request":

						requestData = piiDecryption.getGenerateProposalClientRequestDecrptData(reqData.toString());
						break;
					case "generate_proposal_core_request":

						requestData = piiDecryption.getGenerateProposalCoreRequestDecrptData(reqData.toString());
						break;
					case "generate_proposal_core_response":

						requestData = piiDecryption.getGenerateProposalCoreResponseDecrptData(reqData.toString());
						break;
					case "ckyc_detail_request":

						requestData = piiDecryption.getCkycDetailsRequestDecrptData(reqData.toString());
						break;
					case "ckyc_otp_request":

						requestData = piiDecryption.getCkycOtpRequestDecryptData(reqData.toString());
						break;
					case "ckyc_response":

						requestData = piiDecryption.getCkycResponseDecryptData(reqData.toString());
						break;
					case "ckyc_core_response":

						requestData = piiDecryption.getCkycCoreResponseDecryptData(reqData.toString());
						break;
					case "uw_request":

						requestData = piiDecryption.getUWRequestDecryptData(reqData.toString());
						break;
					case "payment_history_log":

						requestData = piiDecryption.getPaymentHistoryLogDecrptData(reqData.toString());
						break;
					case "zoho_callback_request":

						requestData = piiDecryption.getZohoCallbackRequestDecryptRequest(reqData.toString());
						break;
					case "emi_bancs_request":

						requestData = piiDecryption.getEmiBancsDecryptRequest(reqData.toString());
						break;
					case "cancel_emi_restore":

						requestData = piiDecryption.getCancelEmiRestoreDataDecryptRequest(reqData.toString());
						break;
					default:

						requestData = JsonNodeFactory.instance.objectNode();
					}

					logger.info("TestControllor.getDecryptData(), requestData :{}", requestData);

					if (!requestData.isEmpty()) {

						return new ResponseEntity<>(requestData, HttpStatus.OK);
					}
				}
			}
		} catch (Exception e) {

			logger.info("TestControllor.getDecryptData(), message :{} - strackTrack :{}", e.getMessage(),
					e.getStackTrace());
			e.printStackTrace();
		}

		response.put("status", "Data Not Found");
		logger.info("TestControllor.getDecryptData(), response :{}", response);
		return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
	}

	@PostMapping({ "/encryption" })
	public String getRenewalEncrypt(@RequestBody String request) throws Exception {
		String requestData;

		requestData = piiEncryption.getEncrptData(request);

		return requestData;
	}

	@PostMapping({ "/decryption" })
	public String getRenewalDecrypt(@RequestBody String request) throws Exception {
		String requestData;

		requestData = piiDecryption.getDecrptData(request);

		return requestData;
	}

	private boolean isValidDate(String dateStr, String format) {

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);

		try {
			LocalDate.parse(dateStr, formatter);
			return true;
		} catch (DateTimeParseException e) {
			return false;
		}
	}

}