package com.shi.purchase.service;

import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.UnsupportedEncodingException;
import java.net.URL;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.soap.MessageFactory;
import javax.xml.soap.MimeHeaders;
import javax.xml.soap.SOAPBody;
import javax.xml.soap.SOAPConnection;
import javax.xml.soap.SOAPConnectionFactory;
import javax.xml.soap.SOAPEnvelope;
import javax.xml.soap.SOAPException;
import javax.xml.soap.SOAPMessage;
import javax.xml.soap.SOAPPart;
import javax.xml.transform.TransformerException;

import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.XML;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.cfg.CoercionAction;
import com.fasterxml.jackson.databind.cfg.CoercionInputShape;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.type.LogicalType;
import com.shi.purchase.bancs.util.PIIEncryption;
import com.shi.purchase.ckyc.CkycDetails;
import com.shi.purchase.controller.AppConstants;
import com.shi.purchase.controller.KafkaProducer;
import com.shi.purchase.dao.PurchseJourneyDAO;
import com.shi.purchase.model.CaptureMultiInstrumentMER;
import com.shi.purchase.model.InstaBuyPayment;
import com.shi.purchase.model.MERPaymentDetails;
import com.shi.purchase.model.PolicyApproveRequest;
import com.shi.purchase.model.UpdatePolicyPeriod;
import com.shi.purchase.model.common.CommonPayload;
import com.shi.purchase.model.document.DocumentDetails;
import com.shi.purchase.model.document.DocumentMaster;
import com.shi.purchase.model.entity.ApprovalHistory;
import com.shi.purchase.model.entity.DmsUploadDoc;
import com.shi.purchase.model.entity.ErrorStatus;
import com.shi.purchase.model.entity.KafkaRetryMaster;
import com.shi.purchase.model.entity.NstpScenarioMaster;
import com.shi.purchase.model.entity.OfficeCodeAndDiscount;
import com.shi.purchase.model.entity.PaymentHistory;
import com.shi.purchase.model.entity.PaymentRecipt;
import com.shi.purchase.model.entity.PaymentRequestURLGenerate;
import com.shi.purchase.model.entity.ProductNameList;
import com.shi.purchase.model.entity.PropCkycDetails;
import com.shi.purchase.model.entity.ProposalHistory;
import com.shi.purchase.model.entity.RenewalHistory;
import com.shi.purchase.model.entity.UpdateProposals;
import com.shi.purchase.model.entity.WhatsappAndEmailDetails;
import com.shi.purchase.model.omp.OMPNewProposal;
import com.shi.purchase.model.response.ApprovalCoreResDet;
import com.shi.purchase.model.response.PaymentCoreResDet;
import com.shi.purchase.model.response.ProposalCoreResDet;
import com.shi.purchase.model.updateProposal.UpdateProposal;
import com.shi.purchase.renewal.service.ProposalForm;
import com.shi.purchase.repo.OfficeCodeAndDiscountRepo;
import com.shi.purchase.repo.PaymentReciptRepo;
import com.shi.purchase.repo.PaymentRepo;
import com.shi.purchase.repo.PaymentRequestRepo;
import com.shi.purchase.repo.ProductNameListRepo;
import com.shi.purchase.repo.RenewalRepo;
import com.shi.purchase.repo.WhatsappAndEmailDetailsRepo;
import com.shi.purchase.sql.JdbcDashboardRepository;
import com.shi.purchase.staremi.ZohoService;
import com.shi.purchase.utility.PurchaseUtility;

@Service
public class PurchaseJourneyService {

	private static final Logger logger = LoggerFactory.getLogger(PurchaseJourneyService.class);
	private String serviceType = null;
	private MessageFactory messageFactory;
	private SOAPMessage soapMessage;
	@Value("${shi.purchase.core.api-url}")
	private String coreApiUrl;
	@Value("${shi.purchase.core.api-sghi-url}")
	private String coreApiSghiUrl;
	@Value("${shi.purchase.ch.floater.proposal-url}")
	private String chFloaterProposalUrl;
	@Value("${shi.purchase.ch.individual.proposal-url}")
	private String chIndividualProposalUrl;
	@Value("${shi.purchase.fho.proposal-url}")
	private String fhoProposalUrl;
	@Value("${shi.purchase.mcs.proposal-url}")
	private String mcsProposalUrl;
	@Value("${shi.purchase.mcsf.proposal-url}")
	private String mcsfProposalUrl;
	@Value("${shi.purchase.mci.proposal-url}")
	private String mciProposalUrl;
	@Value("${shi.purchase.asf.proposal-url}")
	private String asfProposalUrl;
	@Value("${shi.purchase.asi.proposal-url}")
	private String asiProposalUrl;
	@Value("${shi.purchase.ysf.proposal-url}")
	private String ysfProposalUrl;
	@Value("${shi.purchase.ysi.proposal-url}")
	private String ysiProposalUrl;
	@Value("${shi.purchase.ssi.proposal-url}")
	private String ssiProposalUrl;
	@Value("${shi.purchase.ssf.proposal-url}")
	private String ssfProposalUrl;
	@Value("${shi.purchase.wcf.proposal-url}")
	private String wcfProposalUrl;
	@Value("${shi.purchase.wci.proposal-url}")
	private String wciProposalUrl;
	@Value("${shi.purchase.haf.proposal-url}")
	private String hafProposalUrl;
	@Value("${shi.purchase.hai.proposal-url}")
	private String haiProposalUrl;
	@Value("${shi.purchase.hpf.proposal-url}")
	private String hpfProposalUrl;
	@Value("${shi.purchase.hpi.proposal-url}")
	private String hpiProposalUrl;
	@Value("${shi.purchase.hci.proposal-url}")
	private String hciProposalUrl;
	@Value("${shi.purchase.hcf.proposal-url}")
	private String hcfProposalUrl;
	@Value("${shi.purchase.opi.proposal-url}")
	private String opiProposalUrl;
	@Value("${shi.purchase.opf.proposal-url}")
	private String opfProposalUrl;
	@Value("${shi.purchase.pai.proposal-url}")
	private String paiProposalUrl;
	@Value("${shi.purchase.paf.proposal-url}")
	private String pafProposalUrl;
	@Value("${shi.purchase.sghi.proposal-url}")
	private String sghiProposalUrl;
	@Value("${shi.purchase.omp.proposal-url}")
	private String ompProposalUrl;
	@Value("${shi.purchase.smhi.proposal-url}")
	private String smhiProposalUrl;
	@Value("${shi.purchase.smhf.proposal-url}")
	private String smhfProposalUrl;
	@Value("${shi.purchase.travel.proposal-url}")
	private String domesticTravelUrl;
	@Value("${shi.purchase.dsi.proposal-url}")
	private String dsiProposalUrl;
	@Value("${shi.purchase.dsf.proposal-url}")
	private String dsfProposalUrl;
	@Value("${shi.purchase.ccim.proposal-url}")
	private String ccimProposalUrl;
	@Value("${shi.purchase.cardiac.proposal-url}")
	private String cardiacProposalUrl;
	@Value("${shi.purchase.cardiacPlatinum.proposal-url}")
	private String cardiacPlatinumUrl;
	@Value("${shi.purchase.HGI.proposal-url}")
	private String hgiProposalUrl;
	@Value("${shi.purchase.HGF.proposal-url}")
	private String hgfProposalUrl;
	@Value("${shi.purchase.payment-url}")
	private String paymentUrl;
	@Value("${shi.purchase.merpayment-url}")
	private String merPaymentUrl;
	@Value("${shi.purchase.MultiInstrumentMER-url}")
	private String instaMER;
	@Value("${shi.purchase.approve-url}")
	private String apprvalUrl;
	@Value("${shi.purchase.dms.docupload-url}")
	private String docUploadUrl;
	@Value("${shi.purchase.core.dms-api-url}")
	private String apiUrl;
	@Value("${shi.purchase.ckyc}")
	private String ckycUrl;
	@Value("${shi.purchase.epai.user.id}")
	private String eApiUserId;
	@Value("${shi.purchase.epai.pwd}")
	private String eApiPassword;
	@Value("${shi.purchase.epai.ckyc.getdata.url}")
	private String eApigetCkycDataUrl;
	@Value("${shi.purchase.epai.credential.base64}")
	private String eApiBase64Credential;
	@Value("${shi.purchase.webui.user.id}")
	private String webUiUserId;
	@Value("${shi.purchase.webui.pwd}")
	private String webUiPassword;
	@Value("${shi.purchase.nstp.retry.count}")
	private int nstpRetryCount;

	@Value("${shi.purchase.updateProposal-url}")
	private String updateProposalUrl;

	@Value("${shi.purchase.updatePeriod-url}")
	private String updatePeriodUrl;

	@Value("${shi.purchase.policyapproval}")
	private String approvalUrl;

	@Value("${triple.DES.encryption.secret.key}")
	private String tripleDesEncryptKey;

	@Autowired
	ProposalForm proposalPDF;

	@Value("${Premia.username}")
	private String premiausername;

	@Value("${Premia.password}")
	private String premiapassword;

	@Value("${Premia.policy.doc.url}")
	private String premiapolicydocurl;

	@Value("${Premia.policy.doc.APIKey}")
	private String premiapolicydoc_APIKey;

	@Value("${Premia.policy.doc.ClientID}")
	private String premiapolicydoc_ClientID;

	@Value("${Premia.policy.doc.ConsumerID}")
	private String premiapolicydoc_ConsumerID;

	@Value(value = "${shi.purchase.url.base}")
	private String baseURL;

	@Value(value = "${shi.purchase.oauth.token}")
	private String tokenEndpoint;

	@Value(value = "${shi.purchase.oauth.username}")
	private String oauthUserName;

	@Value(value = "${shi.purchase.oauth.password}")
	private String oauthPassword;

	@Value(value = "${shi.purchase.client.username}")
	private String clientUserName;

	@Value(value = "${shi.purchase.client.password}")
	private String clientPassword;

	@Value(value = "${shi.purchase.proposalgeneration}")
	private String proposaGenerationEndpoint;

	@Value(value = "${shi.purchase.paymentgeneration}")
	private String PaymentProcessEndpoint;

	@Value("${shi.purchase.env}")
	private String currentEnv;

	private String typeOfPayment = null;

	public String getTypeOfPayment() {
		return typeOfPayment;
	}

	public void setTypeOfPayment(String typeOfPayment) {
		this.typeOfPayment = typeOfPayment;
	}

//	@Bean
//	public RestTemplate restTemplate(RestTemplateBuilder builder) {
//
//		return builder.build();
//	}

//	@Autowired
//	RestTemplate restTemplate;

	@Autowired
	private PurchseJourneyDAO purchaseDAO;

	private StringBuilder errorDesc = new StringBuilder();

	@Autowired
	private PurchaseUtility purchaseUtility;
	@Autowired
	private OfficeCodeAndDiscountRepo officeCodeAndDiscountRepo;

	@Autowired
	private PaymentRepo paymentHis;

	@Autowired
	private ProductNameListRepo productRepo;

	@Autowired
	private PaymentReciptRepo payRepo;

	@Autowired
	private PaymentRequestRepo payRequestRepo;

	@Autowired
	RenewalRepo renewalRepo;

	@Autowired
	KafkaProducer postingToKafka;

	@Autowired
	ZohoService zohoServ;

	@Autowired
	JdbcDashboardRepository jdbcrepo;

	@Autowired
	WhatsappAndEmailDetailsRepo whatsapprepo;

	@Autowired
	private PIIEncryption piiEncryption;

	public void receiveProposalMessage(String proposalMessage) {
		long startTime = System.currentTimeMillis();

		try {
			String finalCoreResponse = null;
			ProposalHistory propStatus = null;
			JSONObject jsonObj = new JSONObject(proposalMessage);
			logger.info("proposal request Payload {}", jsonObj.toString());
			String[] msg = proposalMessage.split(AppConstants.SEGGREGATION_VALUE);
			String requestid = msg[1];
			proposalMessage = msg[0];
			proposalMessage = proposalMessage.replaceAll(AppConstants.SEGGREGATION_VALUE + requestid, "");
			propStatus = purchaseDAO.getRequestDet(requestid);

			ObjectMapper mapper = new ObjectMapper();
			mapper.coercionConfigFor(LogicalType.POJO).setCoercion(CoercionInputShape.EmptyString,
					CoercionAction.AsEmpty);
			mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

			CommonPayload commonPayload = mapper.readValue(jsonObj.toString(), CommonPayload.class);
			String jsonStr = mapper.writeValueAsString(commonPayload);
			logger.info("Common Payload {}", jsonStr);

			SOAPMessage soap = soapConversionProposal(proposalMessage, requestid);

			if (StringUtils.isNotEmpty(serviceType)) {
				String proposalUrl = getProposalUrl(serviceType);
				finalCoreResponse = connectToCore(soap, proposalUrl, requestid, AppConstants.PROCESS_PROPOSAL,
						serviceType);
				if (finalCoreResponse.contains(AppConstants.PROPOSAL_IRDA_ERROR)) {
					JSONObject newJsonObj = new JSONObject(proposalMessage);
					JSONObject newPolicyETT = newJsonObj.getJSONObject("objPolicyEntryETT");
					logger.info("oldPolicyETT :: {}", newPolicyETT.toString());
					String resiRuralUrban = newPolicyETT.optString("resiRuralUrban");
					String ruralUrban = newPolicyETT.optString("ruralUrban");
					if ("0".equalsIgnoreCase(resiRuralUrban) && "0".equalsIgnoreCase(ruralUrban)) {
						newPolicyETT.put("resiRuralUrban", "1");
						newPolicyETT.put("ruralUrban", "1");
						logger.info("Updating resiRuralUrban and ruralUrban to 1");
						newJsonObj.put("objPolicyEntryETT", newPolicyETT);
						logger.info("newJsonObj :: {}", newJsonObj.toString());
						soap = soapConversionProposal(newJsonObj.toString(), requestid);
						finalCoreResponse = connectToCore(soap, proposalUrl, requestid, AppConstants.PROCESS_PROPOSAL,
								serviceType);
					}
				}

				propStatus = purchaseDAO.getRequestDet(requestid);

				if (finalCoreResponse != null && ((finalCoreResponse.contains(AppConstants.PROPOSAL_SUCCESS)
						|| finalCoreResponse.contains(AppConstants.PROPOSAL_SUCCESS_SMART))
						|| (finalCoreResponse.contains(AppConstants.PROPOSAL_NSTP)
								|| finalCoreResponse.contains(AppConstants.PROPOSAL_NSTP_SMART)))) {
					boolean eligibility = validateApprovalEligibility(propStatus, finalCoreResponse, "");
					logger.info("Eligibity Check for Approval - > {}", eligibility);

				} else {
					setProposalData(propStatus, finalCoreResponse);
				}
			} else {
				setProposalData(propStatus, "Invalid Product");
			}

		} catch (JsonProcessingException | JSONException e) {
			logger.error("Error in  receiveProposalMessage - > {}", e.getMessage());
			e.printStackTrace();
		}
		long endTime = System.currentTimeMillis();
		float sec = (endTime - startTime) / 1000F;
		logger.info("receiveProposalMessage Ends in seconds :: {} ", sec);

	}

	public void receiveApprovalMessage(String approvalMessage) {
		try {
			JSONObject approvalObject = new JSONObject(approvalMessage);
			JSONObject objETT = approvalObject.getJSONObject("objPolicyApprovalETT");
			String proposalNo = objETT.getString("proposalNo");
			String sourceSystem = approvalObject.getString("sourceSystem");
			ProposalHistory history = purchaseDAO.getProposalBypropNumber(proposalNo, sourceSystem);
			String[] msg = approvalMessage.split(AppConstants.SEGGREGATION_VALUE);
			String requestid = msg[1];
			approvalMessage = msg[0];
			approvalMessage = approvalMessage.replaceAll(AppConstants.SEGGREGATION_VALUE + requestid, "");
			ApprovalHistory checkNstp = purchaseDAO.getApprovalRequestDet(requestid);
			boolean approvalEligibity = true;

			if (!approvalObject.getString("productType").equalsIgnoreCase("isRenewal")) {
				if (null == checkNstp.getIsNstp()) {

					approvalEligibity = checkApprovalEligibity(history, "Direct");
				}
			}

			String approveUrl = coreApiUrl + apprvalUrl;

			if (approvalEligibity) {
				SOAPMessage approvalMsg = soapConversionCommon(approvalMessage, AppConstants.PROCESS_APPROVAL,
						apprvalUrl, requestid);
				connectToCore(approvalMsg, approveUrl, requestid, AppConstants.PROCESS_APPROVAL, "");
			} else {
				ApprovalHistory appHistory = purchaseDAO.getApprovalRequestDet(requestid);
				ErrorStatus errEntity = purchaseDAO.getErrorStatusByLeadID(approvalObject.getString("leadId"));
				String apiremarks = errEntity.getError();
				ApprovalCoreResDet aprbean = new ApprovalCoreResDet();
				aprbean.setCode("200");
				aprbean.setServiceType(AppConstants.PROCESS_APPROVAL);
				aprbean.setDescription("");
				aprbean.setPaymentInitDate("");
				aprbean.setPaymentRecDate("");
				aprbean.setRecAmount("");
				aprbean.setProposalNumber("");
				aprbean.setReceiptDocNo("");
				aprbean.setAcntYear("");
				aprbean.setApprovePolNumber("");
				aprbean.setApprovePolsysId(history.getPolsysid());
				aprbean.setBackDate_yn("");
				aprbean.setTransId("");
				aprbean.setCardNumber("");
				aprbean.setCardType("");
				aprbean.setMerchantId("");
				aprbean.setCreatedBy("");
				aprbean.setQuoteId(history.getQuoteId());
				aprbean.setApiRemarks("Policy Conversion Failed. " + apiremarks);
				JSONObject jsonObj = new JSONObject(aprbean);
				String callbackResponse = updateCoreResponseToVendor(jsonObj.toString(), appHistory.getCallBackUrl(),
						appHistory.getSourceSystem());
				ApprovalHistory apprDTO = purchaseDAO.getApprovalRequestDet(requestid);
				apprDTO.setAproval_reqid(Long.parseLong(requestid));
				apprDTO.setSend_core_resp_to_frontend(jsonObj.toString());
				if (callbackResponse != null)
					apprDTO.setReceive_frontent_res(callbackResponse);
				purchaseDAO.updateApprovalDet(apprDTO);
			}
		} catch (NumberFormatException | JSONException e) {
			logger.error("Error in  receiveApprovalMessage - > {}", e.getMessage());
			e.printStackTrace();
		}
	}

	public void receivePaymentMessage(String paymentMessage) {
		serviceType = AppConstants.PROCESS_PAYMENT;
		String[] msg = paymentMessage.split(AppConstants.SEGGREGATION_VALUE);
		String requestid = msg[1];
		paymentMessage = msg[0];
		paymentMessage = paymentMessage.replaceAll(AppConstants.SEGGREGATION_VALUE + requestid, "");
		JSONObject afterPay = new JSONObject(paymentMessage.toString());
		System.out.println("payment source system-------------->" + afterPay);

		JSONObject resonse = new JSONObject(afterPay.get("instantBuyInfo").toString());
		if (resonse.get("proposalNumber") == null || resonse.get("proposalNumber").equals("")
				|| resonse.get("proposalNumber").equals("Y")) {
			SOAPMessage soap = null;
			String url = null;
			if (afterPay != null && afterPay.get("paymentType").equals("MER")) {
				soap = soapConversionCommon(paymentMessage, serviceType, merPaymentUrl, requestid);
				url = coreApiUrl + merPaymentUrl;
			} else if (afterPay != null && afterPay.get("paymentType").equals("INSTAMER") && afterPay.has("quoteId1")
					&& !"".equals(afterPay.get("quoteId1"))) {
				String multiplePay = purchaseUtility.mulitiplePayments(paymentMessage,
						afterPay.get("leadId").toString(), afterPay.get("quoteId1").toString());
				soap = soapConversionCommon(multiplePay, serviceType, instaMER, requestid);
				url = coreApiUrl + instaMER;
			} else {
				soap = soapConversionCommon(paymentMessage, serviceType, paymentUrl, requestid);
				url = coreApiUrl + paymentUrl;
			}
			String finalCoreResponse = connectToCore(soap, url, requestid, serviceType, typeOfPayment);
			logger.info("Payment Core Response {}", finalCoreResponse);
		} else if (afterPay.getJSONObject("instantBuyInfo").optString("cardNo").contains("OMP")
				&& serviceType.equalsIgnoreCase("PAYMENT") && resonse.get("proposalNumber") != null) {
			SOAPMessage soap = null;
			String url = null;
			soap = soapConversionCommon(paymentMessage, serviceType, paymentUrl, requestid);
			url = coreApiUrl + paymentUrl;
			String finalCoreResponse = connectToCore(soap, url, requestid, serviceType, typeOfPayment);
			logger.info("Payment Core Response {}", finalCoreResponse);

		} else {
			String proposalNumber = resonse.get("proposalNumber").toString();
			String response = afterProposal(proposalNumber);
			logger.info("Payment After move to Approval Response {}", response);
		}

	}

	public void receivePaymentproposal(String paymentMessage) {
		serviceType = AppConstants.PROCESS_PAYMENT;
		String[] msg = paymentMessage.split(AppConstants.SEGGREGATION_VALUE);
		String requestid = msg[1];
		paymentMessage = msg[0];
		paymentMessage = paymentMessage.replaceAll(AppConstants.SEGGREGATION_VALUE + requestid, "");
		JSONObject afterPay = new JSONObject(paymentMessage.toString());
		JSONObject resonse = new JSONObject(afterPay.get("instantBuyInfo").toString());
		if (resonse.get("proposalNumber") == null || resonse.get("proposalNumber").equals("")
				|| resonse.get("proposalNumber").equals("Y")) {
			SOAPMessage soap = soapConversionCommon(paymentMessage, serviceType, paymentUrl, requestid);
			String url = coreApiUrl + paymentUrl;
			String finalCoreResponse = connectToCore(soap, url, requestid, serviceType, typeOfPayment);
			logger.info("Payment Core Response {}", finalCoreResponse);
		} else {
			String proposalNumber = resonse.get("proposalNumber").toString();
			String response = afterProposal(proposalNumber);
			logger.info("Payment After move to Approval Response {}", response);
		}

	}

	public SOAPMessage soapConversionProposal(String message, String requestid)

	{
		StringWriter sw = new StringWriter();

		try {
			ObjectMapper mapper = new ObjectMapper();
			mapper.coercionConfigFor(LogicalType.POJO).setCoercion(CoercionInputShape.EmptyString,
					CoercionAction.AsEmpty);
			mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
			JSONObject jsonObj = new JSONObject(message);
			JSONObject policyETT = jsonObj.getJSONObject("objPolicyEntryETT");
			String productCode = jsonObj.getString("productCode");
			String productType = jsonObj.getString("productType");
			String quoteId = jsonObj.getString("quoteId");
			policyETT.put("propsalFormNo", quoteId + "_" + jsonObj.get("leadId").toString());
			policyETT.put("physicalCopyYN", "Y");
			policyETT.put("ckycNumber", policyETT.get("ckycNumber").toString().replaceAll("[^\\d.]", ""));
			if (productCode != null && productCode.equalsIgnoreCase("OMP-PRD-001")) {
				JSONArray policyArray = policyETT.getJSONArray("riskInfo");
				JSONObject childETT = policyArray.getJSONObject(0);
				if (childETT.getString("medicalReportYN").toString() != null
						&& childETT.getString("medicalReportYN").toString().equalsIgnoreCase("Y")) {
					childETT.put("medicalReportYN", "1");
				} else if (childETT.getString("medicalReportYN").toString() != null
						&& childETT.getString("medicalReportYN").toString().equalsIgnoreCase("N")) {
					childETT.put("medicalReportYN", "0");
				}

				if (!"STAR_VENDOR_PURCHASE".equalsIgnoreCase(jsonObj.optString("sourceSystem"))) {

					String place = Objects.toString(childETT.getString("place1"), "");
					if (place != "") {
						String[] placeArray = place.split(",");
						String[] places = new String[5];
						for (int i = 0; i < placeArray.length && i < 5; i++) {
							places[i] = placeArray[i];
						}
						if (placeArray.length > 5) {
							StringBuilder remainingCountries = new StringBuilder();
							for (int i = 4; i < placeArray.length; i++) {
								if (remainingCountries.length() > 0) {
									remainingCountries.append(",");
								}
								remainingCountries.append(placeArray[i]);
							}
							places[4] = remainingCountries.toString();
						}
						childETT.put("place1", places[0]);
						childETT.put("place2", places[1]);
						childETT.put("place3", places[2]);
						childETT.put("place4", places[3]);
						childETT.put("place5", places[4]);
						logger.info("childEtt=={}", childETT.toString());
					}
				}
			}
			PaymentRequestURLGenerate paymentDetails = purchaseDAO.findByAllleadIds(jsonObj.get("leadId").toString(),
					jsonObj.get("sourceSystem").toString());
			if (paymentDetails != null) {
				PaymentHistory history = purchaseDAO.getPaymentHistoryByQuoteId(paymentDetails.getQuoteId());
				if (history != null) {
					policyETT.put("custId", history.getCustid());
				} else {
					logger.info("Payment History Not Available for Quote {} ", quoteId);
				}
			} else {
				if (jsonObj.getString("sourceSystem").equals("STAR_PURCHASE")) {
					if (policyETT != null && policyETT.get("baseProductYN").equals("Y") && policyETT.has("leadId1")
							&& !"".equals(policyETT.get("leadId1"))) {
						ProposalHistory cusId = purchaseDAO.getLeadID(policyETT.get("leadId1").toString());
						policyETT.put("custId", cusId.getCustid());
					} else {
						logger.info("CustId Not Available for Quote {} ", jsonObj.get("leadId").toString());
					}
				} else {
					PaymentHistory history = purchaseDAO.getPaymentHistoryByQuoteId(jsonObj.getString("quoteId"));
					if (history != null) {
						policyETT.put("custId", history.getCustid());
					} else {
						logger.info("Payment History Not Available for Quote {} ", quoteId);
					}
				}
			}
			if (policyETT != null) {
				JSONArray policyArray = policyETT.getJSONArray("riskInfo");
				for (int i = 0; i < policyArray.length(); i++) {
					if (policyArray.getJSONObject(i).get("portabilityYN") != null
							&& policyArray.getJSONObject(i).get("portabilityYN").equals("Y")) {
						JSONObject chlidEtt = policyArray.getJSONObject(i);
						JSONArray detailsOfPrevPolicy = chlidEtt.getJSONArray("detailsOfPrevPolicy");
						for (int j = 0; j < detailsOfPrevPolicy.length(); j++) {
							if (detailsOfPrevPolicy.getJSONObject(j).get("cumBonus") != null) {
								String year = detailsOfPrevPolicy.getJSONObject(j).get("policyFormDate").toString();
								String[] uwYear = year.split("/");
								detailsOfPrevPolicy.getJSONObject(j).put("uwritingYear", uwYear[2]);
							} else {
								logger.info("Cum Bonus is not there !");
							}
						}

					} else {
						logger.info("Portability is No !");
					}
				}
			}
			logger.info("SOAP Conversion Starts...");

			messageFactory = MessageFactory.newInstance();
			soapMessage = messageFactory.createMessage();
			SOAPPart soapPart = soapMessage.getSOAPPart();
			String xsiURI = "http://www.w3.org/2001/XMLSchema-instance";
			String xsdURI = "http://www.w3.org/2001/XMLSchema";
			String soapURI = "http://schemas.xmlsoap.org/soap/envelope/";
			SOAPEnvelope envelope = soapPart.getEnvelope();
			envelope.addNamespaceDeclaration("xsi", xsiURI);
			envelope.addNamespaceDeclaration("xsd", xsdURI);
			envelope.addNamespaceDeclaration("soap", soapURI);
			MimeHeaders headers = soapMessage.getMimeHeaders();
			SOAPBody soapBody = envelope.getBody();
			String modifiedObject = purchaseUtility.customAadharGst(jsonObj, productCode);
			if (productCode != null && productCode.equalsIgnoreCase("OMP-PRD-001")) {
				if (productType != null && productType.equalsIgnoreCase(AppConstants.PROPOSAL_INDIVIDUAL)) {
					OMPNewProposal ompProposal = mapper.readValue(modifiedObject, OMPNewProposal.class);
					JAXBContext jaxbContextInd = JAXBContext.newInstance(OMPNewProposal.class);
					Marshaller jaxbMarshallerInd = jaxbContextInd.createMarshaller();
					jaxbMarshallerInd.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
					jaxbMarshallerInd.marshal(ompProposal, sw);
					headers.addHeader(AppConstants.SOAP_ACTION_HEADER, AppConstants.STAR_URL + ompProposalUrl);
					serviceType = "OMP";
				}
			} else {
				logger.info("Please Provide Valid Product Code");
			}
			DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
			dbFactory.setNamespaceAware(true);
			DocumentBuilder docBuilder = dbFactory.newDocumentBuilder();
			Document xmlDom = docBuilder.parse(new InputSource(new StringReader(sw.toString())));

			soapBody.addDocument(xmlDom);
			soapMessage.getSOAPPart().getEnvelope().removeNamespaceDeclaration("SOAP-ENV");
			soapMessage.getSOAPPart().getEnvelope().setPrefix("soap");
			soapMessage.getSOAPBody().setPrefix("soap");

			soapMessage.saveChanges();
			logger.info("SOAP Conversion Ends...");
			String soapAsString = purchaseUtility.printSOAPResponse(soapMessage);
			logger.info("Converted Soap Message {}", soapAsString);

			ProposalHistory entity = purchaseDAO.getRequestDet(requestid);
			entity.setProductname(serviceType);
			entity.setStatus(AppConstants.PROCESS);

			ObjectNode requestData = null;

			try {
				requestData = piiEncryption.getGenerateProposalClientRequestEncrptData(message);
			} catch (Exception e) {
				logger.error("Error generating encrypted request data :: {} :: {}", e.getMessage(), e.getStackTrace());
			}

			if (requestData != null) {
				entity.setRequest_payload(requestData.toString());
			} else {
				entity.setRequest_payload(null);
			}

			entity.setCore_req_payload(purchaseUtility.printSOAPResponse(soapMessage));
			java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());
			entity.setConvert_date(sqlDate);

			purchaseDAO.updateDet(entity);
		} catch (DOMException | JSONException | SOAPException | JAXBException | ParserConfigurationException
				| SAXException | IOException | TransformerException e) {
			logger.error("Error in SoapConversion - > {} ", e.getMessage());
			e.printStackTrace();
		}

		return soapMessage;
	}

	public boolean validateApprovalEligibility(ProposalHistory propStatus, String finalCoreResponse, String afterPay) {
		boolean approvalEligibity = false;
		try {
			if (afterPay != null && afterPay.equalsIgnoreCase("Y")) {
				PaymentRequestURLGenerate paymentDetails = purchaseDAO
						.getUrlDetailspropsalNumber(propStatus.getPropNumber());
				ProductNameList productName = productRepo.getpaymentRecipt(propStatus.getProductcode());
				PaymentRecipt transId = payRepo.getAllquoteId(paymentDetails.getQuoteId());
				if (StringUtils.isEmpty(transId.getTranId())) {
					errorDesc = errorDesc
							.append(" Payment:TransId not Generated for QuoteId " + propStatus.getQuoteId());
					setProposalData(propStatus, "Policy Conversion Failed.." + errorDesc);
				} else {
					ProposalHistory proposal = null;
					proposal = purchaseDAO.getRequestDet(String.valueOf(propStatus.getId()));
					if (productName != null && productName.getPaymentReciptYN().equalsIgnoreCase("Y")) {
						if (StringUtils.isEmpty(paymentDetails.getReceiptDocNo())) {
							purchaseUtility.receiptCreate(proposal);
							if (!productName.getProductCode().equalsIgnoreCase("OMP-PRD-001")) {
								purchaseDAO.updateProposalPreiod(proposal.getLeadId());
							}
						} else {
							logger.info("Payment receipt Already There in ", paymentDetails.getLeadId());
							if (!productName.getProductCode().equalsIgnoreCase("OMP-PRD-001")) {
								purchaseDAO.updateProposalPreiod(proposal.getLeadId());
							}
						}
					} else {
						logger.info("Payment receipt no mandatory ", productName.getProductCode());
					}
					JSONObject portability = new JSONObject(propStatus.getRequest_payload());
					JSONObject portabilityCheck = portability.getJSONObject("objPolicyEntryETT");
					if (portabilityCheck.has("portabilityReason") && portabilityCheck.get("portabilityReason") != null
							&& !portabilityCheck.get("portabilityReason").equals("")
							&& !portabilityCheck.get("portabilityReason").toString().equals("null")) {
						errorDesc = errorDesc.append(
								" Portability: Proposal Under Review for Conversion " + propStatus.getQuoteId());
						setProposalData(propStatus, "Policy Conversion Failed.." + errorDesc);
					} else {
						setApprovalData(propStatus, paymentDetails);

						if (paymentDetails != null && paymentDetails.getAddOnProductYN().equalsIgnoreCase("Y")
								&& productName.getPaymentReciptYN().equalsIgnoreCase("Y")) {
							ProposalHistory proposals = purchaseDAO.getLeadID(paymentDetails.getLeadId());
							JSONArray addOnLeadId = purchaseUtility
									.checkSkipAddOnAfterPayment(proposals.getRequest_payload());
							for (int i = 0; i < addOnLeadId.length(); i++) {
								JSONObject list = addOnLeadId.getJSONObject(i);
								String leadId = list.get("leadId").toString();
								if (leadId != null) {
									ProposalHistory addOnProposal = purchaseDAO.getLeadID(leadId);
									setApprovalData(addOnProposal, paymentDetails);
								} else {
									logger.info("AddOn Product Lead Id is Empty ", paymentDetails.getLeadId());
								}
							}
						}
					}
				}
			} else {
				approvalEligibity = checkApprovalEligibity(propStatus, finalCoreResponse);
				if (approvalEligibity) {
					JSONObject findBaseProduct = new JSONObject(propStatus.getRequest_payload());
					JSONObject findBase = findBaseProduct.getJSONObject("objPolicyEntryETT");
					PaymentRequestURLGenerate paymentDetails;
					if (findBase != null && findBase.get("baseProductYN").equals("Y") && findBase.has("leadId1")
							&& !"".equals(findBase.get("leadId1"))) {
						paymentDetails = purchaseDAO.findByAllleadIds(findBase.get("leadId1").toString(),
								findBaseProduct.get("sourceSystem").toString());
					} else {
						paymentDetails = purchaseDAO.findByAllleadIds(propStatus.getLeadId(),
								propStatus.getSourceSystem());
					}
					ProductNameList productName = productRepo.getpaymentRecipt(propStatus.getProductcode());
					if (paymentDetails != null) {
						if (paymentDetails != null && paymentDetails.getProposalNumber().equals("Y")) {
							if (StringUtils.isEmpty(paymentDetails.getReceiptDocNo())) {
								if (productName != null && productName.getPaymentReciptYN().equalsIgnoreCase("Y")) {
									errorDesc = errorDesc.append(
											" Receipt Doc.No Not Generated for QuoteId " + propStatus.getQuoteId());
									setProposalData(propStatus, "Policy Conversion Failed.." + errorDesc);
								} else {
									setApprovalData(propStatus, paymentDetails);
								}
							} else {
								JSONObject portability = new JSONObject(propStatus.getRequest_payload());
								JSONObject portabilityCheck = portability.getJSONObject("objPolicyEntryETT");
								if (portabilityCheck.has("portabilityReason")
										&& portabilityCheck.get("portabilityReason") != null
										&& !portabilityCheck.get("portabilityReason").equals("")
										&& !portabilityCheck.get("portabilityReason").toString().equals("null")) {
									errorDesc = errorDesc.append(" Portability: Proposal Under Review for Conversion "
											+ propStatus.getQuoteId());
									setProposalData(propStatus, "Policy Conversion Failed.." + errorDesc);
								} else {
									setApprovalData(propStatus, paymentDetails);
								}
							}
						} else {
							if (findBase != null && findBase.get("baseProductYN").equals("Y") && findBase.has("leadId1")
									&& !"".equals(findBase.get("leadId1"))) {
								PaymentRequestURLGenerate paymentDetail = purchaseDAO.findByAllleadIds(
										findBase.get("leadId1").toString(), propStatus.getSourceSystem());
								PaymentRecipt recipYN = payRepo.findByquoteIdAll(paymentDetail.getQuoteId());
								if (recipYN == null) {
									errorDesc = errorDesc.append(
											" Payment:TransId not Generated for QuoteId " + propStatus.getQuoteId());
									setProposalData(propStatus, "Policy Conversion Failed.." + errorDesc);
								} else {
									setApprovalData(propStatus, paymentDetail);
								}
							} else {
								PaymentRequestURLGenerate paymentDetai = purchaseDAO
										.findByAllleadIds(propStatus.getLeadId(), propStatus.getSourceSystem());
								PaymentRecipt recipYN = payRepo.findByquoteIdAll(paymentDetai.getQuoteId());
								if (recipYN == null) {
									errorDesc = errorDesc.append(
											" Payment:TransId not Generated for QuoteId " + propStatus.getQuoteId());
									setProposalData(propStatus, "Policy Conversion Failed.." + errorDesc);
								} else {
									ProposalHistory proposal = null;
									proposal = purchaseDAO.getRequestDet(String.valueOf(propStatus.getId()));
									if (productName != null && productName.getPaymentReciptYN().equalsIgnoreCase("Y")) {
										if (StringUtils.isEmpty(paymentDetai.getReceiptDocNo())) {
											purchaseUtility.receiptCreate(proposal);
										} else {
											logger.info("Payment receipt Already There in ", paymentDetai.getLeadId());
										}
									} else {
										logger.info("Payment receipt no mandatory ", productName.getProductCode());
									}
									JSONObject portability = new JSONObject(propStatus.getRequest_payload());
									JSONObject portabilityCheck = portability.getJSONObject("objPolicyEntryETT");
									if (portabilityCheck.has("portabilityReason")
											&& portabilityCheck.get("portabilityReason") != null
											&& !portabilityCheck.get("portabilityReason").equals("")
											&& !portabilityCheck.get("portabilityReason").toString().equals("null")) {
										errorDesc = errorDesc
												.append(" Portability: Proposal Under Review for Conversion "
														+ propStatus.getQuoteId());
										setProposalData(propStatus, "Policy Conversion Failed.." + errorDesc);
									} else {
										setApprovalData(propStatus, paymentDetai);
									}
								}
							}
						}
					} else {
						errorDesc = errorDesc.append(" Payment details not available " + propStatus.getQuoteId());
						setProposalData(propStatus, "Policy Conversion Failed.." + errorDesc);
					}
				} else {
					setProposalData(propStatus, "Policy Conversion Failed.." + errorDesc);
				}
			}
		} catch (Exception e) {
			logger.error("Error in Validate Approval Eligibility - > {}", e.getMessage());
			e.printStackTrace();
		}
		return approvalEligibity;
	}

	public String checkProposalCkyc(ProposalHistory propDet) {
		logger.info("CKYC Checking Starts ! ! !");
		String ckycReponse = AppConstants.FAILURE;
		try {
			if (propDet != null) {
				String ckycStatus = propDet.getCkycYN();
				if (ckycStatus.equals("N")) {
					PropCkycDetails ckycDetails = purchaseDAO.getCkycDet("" + propDet.getCkycData().getCkycId());
					boolean docStatus = purchaseDAO.getCkycDocStatus(propDet, ckycDetails);
					if (!docStatus) {
						PropCkycDetails updatedCkyc = purchaseDAO.getCkycDet("" + propDet.getCkycData().getCkycId());
						SOAPMessage ckycSoap = soapConversionCommon(updatedCkyc.getCkycAlfDetails(), "CKYC",
								propDet.getPropNumber() + "_" + propDet.getCustid(), propDet.getId().toString());
						String ckycCoreUrl = coreApiUrl + ckycUrl;
						ckycReponse = connectToCore(ckycSoap, ckycCoreUrl, propDet.getId().toString(), "CKYC", "CKYC");
					}
				}

			}

		} catch (Exception e) {
			logger.error("Error in checkProposalCkyc method {} ", e.getMessage());
			e.printStackTrace();
			ckycReponse = "ckycError " + e.getMessage();
		}
		logger.info("CKYC Checking Ends ! ! !");
		return ckycReponse;
	}

	public ProposalHistory checkDocStatus(ProposalHistory propStatus) {
		try {
			logger.info("Document Check Starts {}", new Date());
			List<DocumentDetails> docList = propStatus.getDocDetails();
			int successCount = 0;

			if (docList != null && propStatus.getDocStatus() == 1) {
				logger.info("Total Document - {} for the Proposal - {} ", docList.size(), propStatus.getPropNumber());
				String dmsUrl = apiUrl + docUploadUrl;
				String docResponse = null;
				for (DocumentDetails document : docList) {
					if (document.getDocName() != null) {
						logger.info("Doc_Name {}", document.getDocName());
						DocumentMaster docKey = purchaseDAO.getDocKeyByType(document.getDocType());
						String s3File = purchaseUtility.getFileFromS3(document.getDocName(),
								propStatus.getSourceSystem());
						if (docKey != null) {
							logger.info("Doc_Key {}", docKey.getDocKey());
							if (null != s3File) {

								String extension = FilenameUtils.getExtension(document.getDocName());
								JSONObject jsonObj = new JSONObject();
								jsonObj.put("type", AppConstants.PROCESS_PROPOSAL);
								jsonObj.put("uniqId", propStatus.getPolsysid());
								if (docKey.getDocKey().trim().equals("DOC1") || docKey.getDocKey().equals("DOC21")
										|| docKey.getDocKey().equals("DOC22") || docKey.getDocKey().equals("DOC23")
										|| docKey.getDocKey().equals("DOC24")) {
									jsonObj.put(AppConstants.KEY_FILENAME, propStatus.getPolsysid() + "_"
											+ docKey.getDocKey().trim() + "." + extension);
									if (docKey.getDocType().trim().equals("Proposal_Form")) {
										jsonObj.put(AppConstants.KEY_ACTION, "R");
									} else
										jsonObj.put(AppConstants.KEY_ACTION, "");

								} else {
									jsonObj.put(AppConstants.KEY_FILENAME, propStatus.getPolsysid() + "_"
											+ docKey.getDocKey().trim() + document.getInsuredName() + "." + extension);
									jsonObj.put(AppConstants.KEY_ACTION, "");
								}
								jsonObj.put("file", s3File);
								jsonObj.put("category", "TYPE1");
								jsonObj.put("docSubCategory", "CUST_DOC4");
								document.setCoreDocName(jsonObj.getString(AppConstants.KEY_FILENAME));

								SOAPMessage docSoapMessage = soapConversionCommon(jsonObj.toString(),
										AppConstants.PROCESS_DOCUPLOAD, docUploadUrl,
										document.getDoc_reqid().toString());
								logger.info("docMessage=====>{}", docSoapMessage);
								docResponse = connectToCore(docSoapMessage, dmsUrl, document.getDoc_reqid().toString(),
										AppConstants.PROCESS_DOCUPLOAD, "");
								if (docResponse != null && docResponse.equals("Uploaded Successfully")) {
									successCount++;
								}
							} else {
								errorDesc = errorDesc
										.append(" Doc_Status:Error While Processing S3 Bucket" + document.getDocType());
								logger.info("Error While Processing S3 bucket {} for Proposal No.{}",
										document.getDocType(), propStatus.getPropNumber());
								docResponse = "Error While Processing S3 Bucket " + document.getDocType();
							}

						} else {
							errorDesc = errorDesc
									.append(" Doc_Status:Invalid Key Type for the document" + document.getDocType());
							logger.info("Key Type invalid for the Document Type {} and Proposal No. {}",
									document.getDocType(), propStatus.getPropNumber());
							docResponse = "Invalid Key Type for the document " + document.getDocType();
						}
						document.setCoreStatus(docResponse);
						purchaseDAO.updateDocDetails(document);
					} else {
						errorDesc = errorDesc.append(" Doc_Status:Document Name is Null");
						logger.info("Document Name Should not be null for the Proposal {}", propStatus.getPropNumber());
					}
				}
			}
			if (docList != null && propStatus.getDocStatus() == 2) {
				errorDesc = errorDesc.append(" Doc_Status:SUCCESS");
				logger.info("Successfully Processed Document for the Proposal -{} with SuccessCount {}",
						propStatus.getPropNumber(), propStatus.getDocCount());
			} else {
				if (propStatus.getDocCount() > 0) {
					if (successCount == propStatus.getDocCount()) {
						propStatus.setDocStatus(2);
						propStatus.setId(propStatus.getId());
						errorDesc = errorDesc.append(" Doc_Status:SUCCESS");
						logger.info("Successfully Processed Document for the Proposal -{} with SuccessCount {}",
								propStatus.getPropNumber(), successCount);
					} else {
						errorDesc = errorDesc.append(" Doc_Status:Error While Processing Document");
						logger.info("Partially Processed Document for the Proposal -{} with SuccessCount {} ",
								propStatus.getPropNumber(), successCount);
					}
				} else {
					errorDesc = errorDesc.append(" Doc_Status:Atleast One Document Should be Available");
					logger.info("Atleast One Document Should be Available for the Proposal {}",
							propStatus.getPropNumber());
				}
			}

		} catch (IllegalArgumentException | IOException | JSONException e) {
			errorDesc = errorDesc.append("Doc_Status:" + e.getMessage());
			logger.error("Error While Processing Document - >{}", e.getMessage());
			e.printStackTrace();
			if (propStatus.getSourceSystem().equalsIgnoreCase("STAR_PURCHASE")) {
				propStatus.setEligibilityRetry("Y");
			}
		}

		return propStatus;
	}

	public boolean checkApprovalEligibity(ProposalHistory proposalHist, String status) {
		try {
			errorDesc = new StringBuilder();
			ProposalHistory propResponse = checkDocStatus(proposalHist);
			propResponse = purchaseDAO.updateDet(propResponse);
			ProductNameList productName = productRepo.getpaymentRecipt(proposalHist.getProductcode());
			if (productName != null && productName.getCkycYN().equalsIgnoreCase("Y")) {
				String ckycStatus = AppConstants.SUCCESS;
				if (propResponse.getCkycYN() != null) {
					ckycStatus = checkProposalCkyc(propResponse);
					if (null != ckycStatus && ckycStatus.equals(AppConstants.SUCCESS)) {
						logger.info("CKYC_Status:Success for the Quote {}", propResponse.getQuoteId());
						errorDesc = errorDesc.append(" CKYC_Status:Success");
					} else {
						logger.info("CKYC_Status: {} for the Quote {}", ckycStatus, propResponse.getQuoteId());
						errorDesc = errorDesc.append(" CKYC_Status:" + ckycStatus);
					}
				}

				if ("STAR_VENDOR_PURCHASE".equalsIgnoreCase(proposalHist.getSourceSystem()))
					propResponse.setDocStatus(2);

				if (ckycStatus != null && ckycStatus.equals(AppConstants.SUCCESS) && propResponse.getDocStatus() == 2) {
					if (status != null && (status.contains(AppConstants.PROPOSAL_SUCCESS)
							|| status.contains(AppConstants.PROPOSAL_NSTP) || status.equalsIgnoreCase("Direct")
							|| status.contains(AppConstants.PROPOSAL_SUCCESS_SMART)
							|| status.contains(AppConstants.PROPOSAL_NSTP_SMART))) {
						return true;
					}
				}
			} else {
				logger.info("CKYC_Status: CKYC Not check for the Quote {}", propResponse.getQuoteId());
				errorDesc = errorDesc.append(" CKYC_Status: CKYC details no mandatory");
				return true;
			}
		} catch (Exception e) {
			errorDesc = errorDesc.append(" " + e.getMessage());
			logger.error("Error in checkApprovalEligibity {} ->", e.getMessage());
			e.printStackTrace();
		} finally {
			ErrorStatus errStatus = new ErrorStatus();
			java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());
			errStatus.setError(errorDesc.toString());
			errStatus.setLead_id(proposalHist.getLeadId());
			errStatus.setUpdated_date(sqlDate);
			purchaseDAO.updateErrorDet(errStatus);
		}

		return false;
	}

	public String getProposalUrl(String serviceType) {
		String proposalUrl = null;

		try {
			if (serviceType.equals("OMP"))
				proposalUrl = coreApiUrl + ompProposalUrl;
			else
				proposalUrl = "No Url Available";
		} catch (Exception e) {
			logger.error("Error in getProposalUrl {} - >", e.getMessage());
			e.printStackTrace();
		}

		return proposalUrl;
	}

	public void setProposalData(ProposalHistory propStatus, String apiRemarks) {
		try {
			logger.info("Setting Value for Proposal Starts");
			ProposalCoreResDet proresbean = new ProposalCoreResDet();
			proresbean.setServiceType(AppConstants.PROCESS_PROPOSAL);
			proresbean.setCode("200");
			if (null != propStatus && null != propStatus.getPropNumber()) {
				proresbean.setPolsysId(propStatus.getPolsysid());
				proresbean.setProposalNumber(propStatus.getPropNumber());
				proresbean.setGrossPremium(propStatus.getGrossPremium());
				proresbean.setServiceTax(propStatus.getServiceTax());
				proresbean.setTotalPremium(propStatus.getTotalPremium());
				proresbean.setStampduty(propStatus.getStampDuty());
				proresbean.setCustId(propStatus.getCustid());
				proresbean.setDescription(propStatus.getErr_description());
				proresbean.setInstallmentPremium(propStatus.getInstallmentPremium());
				proresbean.setInstallmentGrossPremium(propStatus.getInstallmentGrossPremium());
				proresbean.setInstallmentPremiumTax(propStatus.getInstallmentPremiunTax());
			}
			if (null != propStatus) {
				proresbean.setLeadId(propStatus.getLeadId());
				proresbean.setQuoteId(propStatus.getQuoteId());
				proresbean.setApiRemarks(apiRemarks);
				JSONObject jsonObj = new JSONObject(proresbean);
				String callbackResponse = null;
				if (propStatus.getSourceSystem().equalsIgnoreCase("STAR_PURCHASE")) {
					callbackResponse = updateCoreResponseToVendor(jsonObj.toString(), propStatus.getCallBackUrl(),
							propStatus.getSourceSystem());
				} else {
					callbackResponse = updateCoreResponseRenewal(jsonObj.toString(), propStatus.getCallBackUrl(),
							propStatus.getSourceSystem());
				}
				ProposalHistory proposalDTO = purchaseDAO.getRequestDet(String.valueOf(propStatus.getId()));
				proposalDTO.setId(propStatus.getId());
				proposalDTO.setSend_core_resp_to_frontend(jsonObj.toString());
				if (callbackResponse != null)
					proposalDTO.setReceive_frontent_res(callbackResponse);
				purchaseDAO.updateDet(proposalDTO);
			}

			logger.info("Setting Value for Proposal Ends");
		} catch (NumberFormatException e) {
			logger.error("NumberFormatException in setProposalData - > {}", e.getMessage());
			e.printStackTrace();
		}

	}

	public void setApprovalData(ProposalHistory propStatus, PaymentRequestURLGenerate paymentDetails) {
		try {
			logger.info("Setting Value for Approval Starts");
			OfficeCodeAndDiscount officeCodeAndDiscount = officeCodeAndDiscountRepo
					.getOfficecodeDiscounts(paymentDetails.getDivnCode().trim(), propStatus.getProductcode().trim());
			logger.info("Office Discount ={}", officeCodeAndDiscount);
			JSONObject childElement = new JSONObject();
			ProductNameList paymentRecipt = productRepo.getpaymentRecipt(propStatus.getProductcode().toString());
			if (paymentRecipt != null && paymentRecipt.getPaymentReciptYN().equalsIgnoreCase("N")) {
				PaymentRecipt paymentTranId = payRepo.findByquoteIdAll(paymentDetails.getQuoteId());
				childElement.put("apprUid", "PORTAL");
				childElement.put("pmtInitDate", paymentTranId.getPymtRecdDate());
				childElement.put("pmtRecvdDate", paymentTranId.getPymtRecdDate());
				childElement.put("proposalNo", propStatus.getPropNumber());
				childElement.put("receiptAmt", paymentTranId.getReceiptAmt());
				childElement.put("acntYear", "");
				childElement.put("cardType", paymentTranId.getCardType());
				childElement.put("bankName", paymentTranId.getCardType());
				if (paymentRecipt.getCkycYN().equalsIgnoreCase("N")) {
					childElement.put("merchantId", paymentTranId.getTranId());
					childElement.put("tranId", paymentTranId.getTranId());
					childElement.put("cardNo", paymentTranId.getTranId());
				} else {
					childElement.put("merchantId", paymentDetails.getMerchantId() + "_" + paymentTranId.getTranId());
					childElement.put("tranId", paymentTranId.getTranId());
					childElement.put("cardNo", paymentTranId.getTranId());
				}
				childElement.put("createdBy", paymentDetails.getCreatedBy());
				childElement.put("approvPolicyNo", "");
				childElement.put("approvPolicySysId", "");
				childElement.put("policySysId", propStatus.getPolsysid());
				childElement.put("cardValid", "");
				childElement.put("errorDesc", "");
			} else {
				PaymentHistory paymentTrans = paymentHis.findByquoteIdAll(paymentDetails.getQuoteId());
				PaymentRecipt paymentTranId = payRepo.findByquoteIdAll(paymentTrans.getQuoteId());
				childElement.put("apprUid", "PORTAL");
				childElement.put("pmtInitDate", paymentDetails.getPaymentReceivedDate());
				childElement.put("pmtRecvdDate", paymentDetails.getPaymentReceivedDate());
				childElement.put("proposalNo", propStatus.getPropNumber());
				childElement.put("receiptAmt", paymentDetails.getReceiptAmount());
				childElement.put("receiptDocNo", paymentTrans.getReceipt_no());
				childElement.put("acntYear", "");
				childElement.put("tranId", paymentTrans.getTransid());
				childElement.put("cardNo", paymentTrans.getTransid());
				childElement.put("cardType", paymentTranId.getCardType());
				childElement.put("bankName", paymentTranId.getCardType());
				childElement.put("merchantId", paymentDetails.getMerchantId() + "_" + paymentTrans.getTransid());
				childElement.put("createdBy", paymentDetails.getCreatedBy());
				childElement.put("approvPolicyNo", "");
				childElement.put("approvPolicySysId", "");
				childElement.put("policySysId", propStatus.getPolsysid());
				childElement.put("cardValid", "");
				childElement.put("errorDesc", "");
			}
			JSONObject discountChild = new JSONObject();
			JSONObject objParent = new JSONObject();
			if (officeCodeAndDiscount != null && StringUtils.isNotBlank(officeCodeAndDiscount.getDiscountRate())) {
				discountChild.put("discountCode", officeCodeAndDiscount.getDiscountCode().trim());
				discountChild.put("discountRate", officeCodeAndDiscount.getDiscountRate().trim());
				objParent.put("discountRate", officeCodeAndDiscount.getDiscountRate().trim());
			} else {
				discountChild.put("discountCode", "");
				discountChild.put("discountRate", "");
				objParent.put("discountRate", "");
			}
			JSONArray discountArray = new JSONArray();
			discountArray.put(discountChild);
			childElement.put("additionalDiscount", discountArray);
			objParent.put("objPolicyApprovalETT", childElement);
			objParent.put("productType", propStatus.getProductcode());
			objParent.put("callBackUrl", propStatus.getCallBackUrl());
			objParent.put("quoteId", propStatus.getQuoteId());
			objParent.put("productCode", propStatus.getProductcode());
			objParent.put("leadId", propStatus.getLeadId());
			objParent.put("sourceSystem", propStatus.getSourceSystem());
			objParent.put("divisionCode", paymentDetails.getDivnCode().trim());
			String approveUrl = coreApiUrl + apprvalUrl;
			String approvalDetails = purchaseDAO.serviceApprovalHistSave(objParent.toString());
			String[] apprStr = approvalDetails.split(AppConstants.SEGGREGATION_VALUE);
			String approvalId = apprStr[1];
			SOAPMessage approvalMsg = soapConversionCommon(objParent.toString(), AppConstants.PROCESS_APPROVAL,
					apprvalUrl, approvalId);
			String coreResponse = connectToCore(approvalMsg, approveUrl, approvalId, AppConstants.PROCESS_APPROVAL, "");
			logger.info("Approval Core Response {}", coreResponse);
			logger.info("Setting Value for Proposal Ends");
		} catch (JSONException e) {
			logger.error("Error in setApprovalData - >{} ", e.getMessage());
			e.printStackTrace();
		}
	}

	public SOAPMessage soapConversionCommon(String message, String objParam, String param, String requestid) {
		try {
			StringWriter sw = new StringWriter();
			ObjectMapper mapper = new ObjectMapper();
			mapper.coercionConfigFor(LogicalType.POJO).setCoercion(CoercionInputShape.EmptyString,
					CoercionAction.AsEmpty);

			logger.info("SOAP Conversion Starts...");

			messageFactory = MessageFactory.newInstance();
			soapMessage = messageFactory.createMessage();
			SOAPPart soapPart = soapMessage.getSOAPPart();
			String xsiURI = "http://www.w3.org/2001/XMLSchema-instance";
			String xsdURI = "http://www.w3.org/2001/XMLSchema";
			String soapURI = "http://schemas.xmlsoap.org/soap/envelope/";
			SOAPEnvelope envelope = soapPart.getEnvelope();
			envelope.addNamespaceDeclaration("xsi", xsiURI);
			envelope.addNamespaceDeclaration("xsd", xsdURI);
			envelope.addNamespaceDeclaration("soap", soapURI);
			MimeHeaders headers = soapMessage.getMimeHeaders();

			SOAPBody soapBody = envelope.getBody();
			String custId = "";
			String tranId = "";
			String receiptno = "";
			String ffCode = "";
			String merchantId = "";
			String referenceNo = "";
			String officecode = "";
			if (objParam.equals(AppConstants.PROCESS_PAYMENT)) {
				JSONObject object = new JSONObject(message);
				String paymentType = object.getString("paymentType");
				if (paymentType.equals("MER")) {
					JSONObject objectEtt = object.getJSONObject("instantBuyInfo");
					objectEtt.remove("proposalNumber");
					objectEtt.put("receiptDocNo", "");
					objectEtt.put("acntYear", "");
					MERPaymentDetails merPayment = mapper.readValue(objectEtt.toString(), MERPaymentDetails.class);
					JAXBContext jaxbContext = JAXBContext.newInstance(MERPaymentDetails.class);
					Marshaller jaxbMarshaller = jaxbContext.createMarshaller();
					jaxbMarshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE); // To format
					jaxbMarshaller.marshal(merPayment, sw);
					typeOfPayment = "MER";
					headers.addHeader(AppConstants.SOAP_ACTION_HEADER, AppConstants.STAR_URL + merPaymentUrl);
				} else if (paymentType.equals("INSTAMER")) {
					CaptureMultiInstrumentMER instMer = mapper.readValue(message, CaptureMultiInstrumentMER.class);
					JAXBContext jaxbContext = JAXBContext.newInstance(CaptureMultiInstrumentMER.class);
					Marshaller jaxbMarshaller = jaxbContext.createMarshaller();
					jaxbMarshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
					jaxbMarshaller.marshal(instMer, sw);
					typeOfPayment = "INSTAMER";
					headers.addHeader(AppConstants.SOAP_ACTION_HEADER, AppConstants.STAR_URL + instaMER);
				} else {
					JSONObject paymentRequest = new JSONObject(message);
					paymentRequest.getJSONObject("instantBuyInfo").put("bankName",
							paymentRequest.getJSONObject("instantBuyInfo").getString("cardType"));
					InstaBuyPayment instaBuy = mapper.readValue(paymentRequest.toString(), InstaBuyPayment.class);
					JAXBContext jaxbContext = JAXBContext.newInstance(InstaBuyPayment.class);
					Marshaller jaxbMarshaller = jaxbContext.createMarshaller();
					jaxbMarshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE); // To format
					jaxbMarshaller.marshal(instaBuy, sw);
					typeOfPayment = "INSTA";
					custId = instaBuy.getInstantBuyInfo().getCustId();
					tranId = instaBuy.getInstantBuyInfo().getTranId();
					officecode = instaBuy.getInstantBuyInfo().getDivnCode();
					ffCode = instaBuy.getInstantBuyInfo().getFfCode();
					merchantId = instaBuy.getInstantBuyInfo().getMerchantId();
					referenceNo = instaBuy.getInstantBuyInfo().getReferenceNo();
					headers.addHeader(AppConstants.SOAP_ACTION_HEADER, AppConstants.STAR_URL + paymentUrl);
				}
			} else if (objParam.equals(AppConstants.PROCESS_APPROVAL)) {
				PolicyApproveRequest policyApprove = mapper.readValue(message, PolicyApproveRequest.class);
				JAXBContext jaxbContext = JAXBContext.newInstance(PolicyApproveRequest.class);
				Marshaller jaxbMarshaller = jaxbContext.createMarshaller();
				jaxbMarshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE); // To format
				jaxbMarshaller.marshal(policyApprove, sw);
				tranId = policyApprove.getObjPolicyApprovalETT().getTranId();
				merchantId = policyApprove.getObjPolicyApprovalETT().getMerchantId();
				referenceNo = policyApprove.getObjPolicyApprovalETT().getProposalNo();
				receiptno = policyApprove.getObjPolicyApprovalETT().getReceiptDocNo();
				headers.addHeader(AppConstants.SOAP_ACTION_HEADER, AppConstants.STAR_URL + apprvalUrl);
			} else if (objParam.equals(AppConstants.PROCESS_DOCUPLOAD)) {
				DmsUploadDoc dmsDoc = mapper.readValue(message, DmsUploadDoc.class);
				JAXBContext jaxbContext = JAXBContext.newInstance(DmsUploadDoc.class);
				Marshaller jaxbMarshaller = jaxbContext.createMarshaller();
				jaxbMarshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE); // To format
				jaxbMarshaller.marshal(dmsDoc, sw);

				headers.addHeader(AppConstants.SOAP_ACTION_HEADER, "http://tempuri.org/" + docUploadUrl);
			} else if (objParam.equals("CKYC")) {
				CkycDetails ckyc = mapper.readValue(message, CkycDetails.class);
				String[] strArr = param.split("_");
				ckyc.getRequestData().setPropNumber(strArr[0]);
				ckyc.getRequestData().setPartyId(strArr[1]);
				JAXBContext jaxbContext = JAXBContext.newInstance(CkycDetails.class);
				Marshaller jaxbMarshaller = jaxbContext.createMarshaller();
				jaxbMarshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE); // To format
				jaxbMarshaller.marshal(ckyc, sw);

				headers.addHeader(AppConstants.SOAP_ACTION_HEADER, AppConstants.STAR_URL + ckycUrl);
			} else if (objParam.equals("UpdateProposal")) {
				mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
				UpdateProposal updateProposal = mapper.readValue(message, UpdateProposal.class);
				JAXBContext jaxbContext = JAXBContext.newInstance(UpdateProposal.class);
				Marshaller jaxbMarshaller = jaxbContext.createMarshaller();
				jaxbMarshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE); // To format
				jaxbMarshaller.marshal(updateProposal, sw);
				headers.addHeader(AppConstants.SOAP_ACTION_HEADER, AppConstants.STAR_URL + updateProposalUrl);
			} else if (objParam.equals("UpdatePeriod")) {
				UpdatePolicyPeriod updatePeriod = mapper.readValue(message, UpdatePolicyPeriod.class);
				JAXBContext jaxbContext = JAXBContext.newInstance(UpdatePolicyPeriod.class);
				Marshaller jaxbMarshaller = jaxbContext.createMarshaller();
				jaxbMarshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE); // To format
				jaxbMarshaller.marshal(updatePeriod, sw);
				headers.addHeader(AppConstants.SOAP_ACTION_HEADER, AppConstants.STAR_URL + updatePeriodUrl);
			}
			DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
			dbFactory.setNamespaceAware(true);
			DocumentBuilder docBuilder = dbFactory.newDocumentBuilder();
			Document xmlDom = docBuilder.parse(new InputSource(new StringReader(sw.toString())));

			soapBody.addDocument(xmlDom);
			soapMessage.getSOAPPart().getEnvelope().removeNamespaceDeclaration("SOAP-ENV");
			soapMessage.getSOAPPart().getEnvelope().setPrefix("soap");
			soapMessage.getSOAPBody().setPrefix("soap");

			soapMessage.saveChanges();
			logger.info("SOAP Conversion Ends...");
			String soapAsString = purchaseUtility.printSOAPResponse(soapMessage);
			logger.info("Converted SOAP XML {}", soapAsString);

			if (objParam.equals(AppConstants.PROCESS_PAYMENT)) {
				PaymentHistory entity = purchaseDAO.getPaymentRequestDet(requestid);
				entity.setCustid(custId);
				entity.setTransid(tranId);
				entity.setReceipt_no(receiptno);
				entity.setOfficeCode(officecode);
				entity.setFfCode(ffCode);
				entity.setMerchant_id(merchantId);
				entity.setProp_number(referenceNo);
				entity.setStatus(AppConstants.PROCESS);
				if (!typeOfPayment.equalsIgnoreCase("INSTAMER")) {
					ObjectNode payData = null;

					try {
						payData = piiEncryption.getPaymentClientRequestEncrptDataPremia(message.toString());
					} catch (Exception e) {
						logger.error("Error generating encrypted request data :: {} :: {}", e.getMessage(),
								e.getStackTrace());
					}

					if (payData != null) {
						entity.setRequest_payload(payData.toString());
					} else {
						entity.setRequest_payload(message);
					}
				}
				entity.setCore_req_payload(soapAsString);
				java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());
				entity.setConvert_date(sqlDate);
				purchaseDAO.updatePaymentDet(entity);
			} else if (objParam.equals(AppConstants.PROCESS_APPROVAL)) {

				ApprovalHistory appEntity = purchaseDAO.getApprovalRequestDet(requestid);
				appEntity.setTransid(tranId);
				appEntity.setMerchant_id(merchantId);
				appEntity.setReceipt_no(receiptno);
				appEntity.setProp_number(referenceNo);
				appEntity.setReceipt_no(receiptno);

				appEntity.setStatus(AppConstants.PENDING);

				ObjectNode approvalData = null;

				try {
					approvalData = piiEncryption.getApprovalClientRequestEncrptDataPremia(message.toString());
				} catch (Exception e) {
					logger.error("Error generating encrypted request data :: {} :: {}", e.getMessage(),
							e.getStackTrace());
				}

				if (approvalData != null) {
					appEntity.setRequest_payload(approvalData.toString());
				} else {
					appEntity.setRequest_payload(message);
				}

				appEntity.setResponse_payload(purchaseUtility.printSOAPResponse(soapMessage));
				java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());
				appEntity.setConvert_date(sqlDate);
				purchaseDAO.updateApprovalDet(appEntity);
			} else if (objParam.equals("CKYC")) {
				ProposalHistory hist = purchaseDAO.getRequestDet(requestid);
				PropCkycDetails ckycDetails = purchaseDAO.getCkycDet("" + hist.getCkycData().getCkycId());
				ckycDetails.setCkycReqPayload(purchaseUtility.printSOAPResponse(soapMessage));
				java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());
				ckycDetails.setModifiedDate(sqlDate);
				purchaseDAO.updateCkycDet(ckycDetails);
			} else if (objParam.equals("UpdatePeriod")) {
				UpdateProposals updateHis = purchaseDAO.getRequestId(requestid);
				updateHis.setCoreReqPayload(purchaseUtility.printSOAPResponse(soapMessage));
				java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());
				updateHis.setCorePostDate(sqlDate);
				purchaseDAO.updateProposalReq(updateHis);
			}
		} catch (DOMException | SOAPException | JSONException | JAXBException | ParserConfigurationException
				| SAXException | IOException | TransformerException e) {
			logger.error("Error Occured During Soap Conversion - > {}", e.getMessage());
			e.printStackTrace();
		}

		return soapMessage;
	}

	public String connectToCore(SOAPMessage soapMessage, String coreUrl, String requestid, String process,
			String serviceType) {
		long startTime = System.currentTimeMillis();
		logger.info("Start very expensive operations");
		logger.info("Proposal Request ID {}", requestid);
		String finalResponse = "";
		try {
			logger.info("Connecting to SOAP Webservice....");
			SOAPMessage soapResponse = null;
			java.sql.Date coreReq = new java.sql.Date(new java.util.Date().getTime());
			SOAPConnectionFactory soapConnectionFactory = SOAPConnectionFactory.newInstance();
			SOAPConnection soapConnection = soapConnectionFactory.createConnection();
			URL timeOutApi = null;
			if (process.equals(AppConstants.PROCESS_PROPOSAL)) {
				timeOutApi = purchaseUtility.soapAPICall(coreUrl, AppConstants.PROPOSAL_TIME_OUT);
			} else {
				timeOutApi = purchaseUtility.soapAPICall(coreUrl, AppConstants.API_TIME_OUT);
			}
			if (null != timeOutApi) {
				soapResponse = soapConnection.call(soapMessage, timeOutApi);
			} else {
				return finalResponse = "Soap Api Url Exception";
			}
			logger.info("SOAP Webservice Connected Successfully");
			// Process the SOAP Response
			logger.info("SOAP Body part Printing Starts...");
			String soapResponseStr = purchaseUtility.printSOAPResponse(soapResponse);
			logger.info("SOAP Body part Printing Ends...");
			logger.info("Core Response {}", soapResponseStr);
			HttpHeaders headers = new HttpHeaders();
			headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
			if (process.equals(AppConstants.PROCESS_PROPOSAL)) {
				JSONObject soapDatainJsonObject = XML.toJSONObject(soapResponseStr);
				JSONObject innerObj = soapDatainJsonObject.getJSONObject(AppConstants.SOAP_ENVELOPE);
				JSONObject soapbody = innerObj.getJSONObject(AppConstants.SOAP_BODY);
				String errdesc = null;
				ProposalHistory proposalValues = null;

				if (serviceType.equals("OMP")) {
					JSONObject rephead = soapbody.getJSONObject("GenerateOMPProposalResponse");
					JSONObject resjson = rephead.getJSONObject("GenerateOMPProposalResult");
					errdesc = resjson.getString(AppConstants.ERROR_DESC_TAG);
					if (errdesc.contains(AppConstants.PROPOSAL_SUCCESS)
							|| errdesc.contains(AppConstants.PROPOSAL_NSTP)) {
						proposalValues = setProposalCoreValues(resjson);
					}
					finalResponse = errdesc;
				}
				ProposalHistory entityhist = purchaseDAO.getRequestDet(requestid);
				entityhist.setProductname(serviceType);
				entityhist.setStatus(AppConstants.COMPLETED);
				entityhist.setCore_req_payload(purchaseUtility.printSOAPResponse(soapMessage));
				entityhist.setCore_resp_payload(soapResponseStr);
				java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());
				entityhist.setCore_post_date(coreReq);
				entityhist.setCore_response_date(sqlDate);
				entityhist.setErr_description(errdesc);
				if (proposalValues != null) {
					entityhist.setPolsysid(proposalValues.getPolsysid());
					entityhist.setCustid(proposalValues.getCustid());
					entityhist.setPropNumber(proposalValues.getPropNumber());
					entityhist.setGrossPremium(proposalValues.getGrossPremium());
					entityhist.setServiceTax(proposalValues.getServiceTax());
					entityhist.setTotalPremium(proposalValues.getTotalPremium());
					entityhist.setStampDuty(proposalValues.getStampDuty());
					entityhist.setInstallmentPremium(proposalValues.getInstallmentPremium());
					entityhist.setInstallmentGrossPremium(proposalValues.getInstallmentGrossPremium());
					entityhist.setInstallmentPremiunTax(proposalValues.getInstallmentPremiunTax());
					entityhist.setKafkaRetry("N");
				}

				if ("Exception of type System.OutOfMemoryException was thrown.".equalsIgnoreCase(errdesc)) {
					entityhist.setKafkaRetry("Y");
				}

				purchaseDAO.updateDet(entityhist);

			} else if (process.equals(AppConstants.PROCESS_PAYMENT)) {

				JSONObject soapDatainJsonObject = XML.toJSONObject(soapResponseStr);

				JSONObject innerObj = soapDatainJsonObject.getJSONObject(AppConstants.SOAP_ENVELOPE);
				JSONObject innerObj1 = innerObj.getJSONObject(AppConstants.SOAP_BODY);

				String errdesc = null;
				String custid = null;
				Long receiptNo = null;
				int acntyear = 0;
				PaymentHistory entityhist = purchaseDAO.getPaymentRequestDet(requestid);
				PaymentRequestURLGenerate paymentGenerate = purchaseDAO.getUrlDetailsByQuoteId(entityhist.getQuoteId());
				List<KafkaRetryMaster> kafkaErrDescListPay = new ArrayList<>();
				if (serviceType.equals("INSTA")) {
					JSONObject innerObj2 = innerObj1.getJSONObject("CaptureInstantBuyPaymentResponse");
					JSONObject innerObj3 = innerObj2.getJSONObject("CaptureInstantBuyPaymentResult");
					errdesc = innerObj3.getString(AppConstants.ERROR_DESC_TAG);
					if (errdesc.contains("Payment Details Captured")) {
						finalResponse = AppConstants.SUCCESS;
						if (!paymentGenerate.getSourceSystem().equalsIgnoreCase("STAR_RENEWAL")) {
							if (entityhist.getProductCode().equalsIgnoreCase("MED-PRD-121")
									&& !paymentGenerate.getProposalNumber().equals("Y")) {
								custid = innerObj3.getString(AppConstants.KEY_CUSTID);
							} else {
								custid = String.valueOf(innerObj3.getLong(AppConstants.KEY_CUSTID));
							}
						} else {
							logger.info("This Renewal Payments ");
						}
						receiptNo = innerObj3.getLong("ReceiptNo");
						acntyear = innerObj3.getInt("AcntYear");
						if (null != entityhist.getKafkaRetry() && entityhist.getKafkaRetry().equals("Y")) {
							entityhist.setKafkaRetryStatus("Completed");
						} else
							entityhist.setKafkaRetry("N");
					} else {
						if (errdesc.contains("ORA-30006: resource busy")) {
							errdesc = "ORA-30006: resource busy; acquire with WAIT timeout expired";
						} else {
							finalResponse = errdesc;
						}
						kafkaErrDescListPay = purchaseDAO.checkRetryKafkaMaster(errdesc);
					}
				} else if (serviceType.equals("MER")) {

					JSONObject innerObj2 = innerObj1.getJSONObject("CaptureMERPaymentDetailsResponse");
					String innerObj3 = innerObj2.getString("CaptureMERPaymentDetailsResult");
					errdesc = innerObj3;
					if (errdesc.contains("Payment Details Captured")) {
						finalResponse = AppConstants.SUCCESS;
					} else
						finalResponse = errdesc;
				} else if (serviceType.equals("INSTAMER")) {
					JSONObject innerObj2 = innerObj1.getJSONObject("CaptureMultiInstrumentMERResponse");
					String innerObj3 = innerObj2.getString("CaptureMultiInstrumentMERResult");
					errdesc = innerObj3;
					if (errdesc.contains("ORA-20001: 01-12345678-ERR1 ERR2 ERR3 ERR4 ERR5ERR1: Telesales Approval")) {
						errdesc = "Telesales Approval Required";
					}
					if (errdesc.contains("Payment Details Captured")
							|| errdesc.contains("Telesales Approval Required")) {
						finalResponse = AppConstants.SUCCESS;
						if (entityhist.getQuotno() != null) {
							PaymentRequestURLGenerate paymentDetails = purchaseDAO
									.findByAllQuoteId(entityhist.getQuotno());
							ApprovalHistory propos = purchaseDAO.getApprovalLeadId(paymentDetails.getLeadId());
							String updateProposal = purchaseDAO.updateProposalPreiod(propos.getLeadId());
							logger.info("UpdateProposal Response -->{}", updateProposal);
							JSONObject findAmount = new JSONObject(propos.getRequest_payload());
							int firstPremium = (int) Double.parseDouble(
									findAmount.getJSONObject("objPolicyApprovalETT").getString("receiptAmt"));
							PaymentRequestURLGenerate paymentDetail = purchaseDAO
									.findByAllQuoteId(entityhist.getQuoteId());
							int secondPremium = (int) Double.parseDouble(paymentDetail.getReceiptAmount());
							findAmount.getJSONObject("objPolicyApprovalETT").put("receiptAmt",
									String.valueOf(firstPremium + secondPremium));
							purchaseDAO.approvalNSTP(
									findAmount + AppConstants.SEGGREGATION_VALUE + propos.getAproval_reqid());
						}
					} else {
						if (errdesc.contains("ORA-30006: resource busy")) {
							errdesc = "ORA-30006: resource busy; acquire with WAIT timeout expired";
						} else {
							finalResponse = errdesc;
						}
						kafkaErrDescListPay = purchaseDAO.checkRetryKafkaMaster(errdesc);
					}
				}
				entityhist.setStatus(AppConstants.COMPLETED);
				entityhist.setCore_resp_payload(soapResponseStr);
				java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());
				entityhist.setCore_post_date(coreReq);
				entityhist.setCore_response_date(sqlDate);
				entityhist.setErr_description(errdesc);
				if (!serviceType.equals("INSTAMER")) {
					if (!paymentGenerate.getSourceSystem().equalsIgnoreCase("STAR_RENEWAL")) {
						entityhist.setCustid("" + custid);
					}
					entityhist.setReceipt_no("" + receiptNo);
				} else {
					logger.info("This INSTAMER Payments ");
				}
				if (null != kafkaErrDescListPay && !kafkaErrDescListPay.isEmpty()) {
					entityhist.setKafkaRetry("Y");
					entityhist.setKafkaRetryStatus("Pending");
				} else {
					entityhist.setKafkaRetry("Y");
					entityhist.setKafkaRetryStatus("Completed");
				}
				entityhist = purchaseDAO.updatePaymentDet(entityhist);
				if (!serviceType.equals("INSTAMER")) {
					if (paymentGenerate != null) {
						paymentGenerate.setReceiptDocNo("" + entityhist.getReceipt_no());
						purchaseDAO.savepayurlandgetId(paymentGenerate);
						logger.info("Receipt No is {}", receiptNo);
					} else {
						logger.info("Receipt Number not inserted");
					}
				} else {
					logger.info("This INSTAMER Payments");
				}
				ResponseEntity<String> respObj = null;
				PaymentCoreResDet payDTO = new PaymentCoreResDet();
				if (!serviceType.equals("INSTAMER")) {
					payDTO.setCode("200");
					payDTO.setServiceType(process);
					payDTO.setCustId("" + custid);
					payDTO.setReceiptNo("" + receiptNo);
					payDTO.setAcntYear("" + acntyear);
					payDTO.setDescription(errdesc);
					payDTO.setQuotNo(entityhist.getQuotno());
					payDTO.setPaytransId(entityhist.getTransid());
					payDTO.setQuoteId(entityhist.getQuotno());
				} else {
					payDTO.setCode("200");
					payDTO.setServiceType(process);
					payDTO.setCustId("");
					payDTO.setReceiptNo("");
					payDTO.setAcntYear("");
					payDTO.setDescription(errdesc);
					payDTO.setQuotNo(entityhist.getQuotno());
					payDTO.setPaytransId(entityhist.getTransid());
					payDTO.setQuoteId(entityhist.getQuotno());
				}
				JSONObject jsonObj = new JSONObject(payDTO);
				HttpStatus statusCode = null;
				HttpHeaders payheaders = new HttpHeaders();
				payheaders.setAccept(Arrays.asList(MediaType.ALL));
				payheaders.set("Content-Type", "application/json");
				if (StringUtils.isNotBlank(paymentGenerate.getSourceSystem())
						&& (paymentGenerate.getSourceSystem().equals("STAR_PURCHASE"))) {

					String credentialEncoding = Base64.getEncoder()
							.encodeToString((webUiUserId + ":" + webUiPassword).getBytes());
					payheaders.add("Authorization", "Basic " + credentialEncoding);
				} else {
					String credentialEncoding = Base64.getEncoder()
							.encodeToString((webUiUserId + ":" + webUiPassword).getBytes());
					payheaders.add("Authorization", "Basic " + credentialEncoding);
				}
				HttpEntity<String> decriptEntity = new HttpEntity<>(jsonObj.toString(), payheaders);
				RestTemplate restTemplate = new RestTemplate();
				respObj = restTemplate.postForEntity(paymentGenerate.getCallBackUrl(), decriptEntity, String.class);
				System.out.println("respObj========>" + respObj);
				logger.info("Callback done for - >{}", paymentGenerate.getCallBackUrl());
				statusCode = respObj.getStatusCode();

				if (statusCode == HttpStatus.OK) {
					logger.error("Payment request send to frontend errror");
				}

				PaymentHistory entityDTO = purchaseDAO.getPaymentRequestDet(requestid);
				entityDTO.setPay_reqid(Long.parseLong(requestid));
				entityDTO.setSend_core_resp_to_frontend(jsonObj.toString());
				entityDTO.setReceive_frontent_res(respObj.toString());
				purchaseDAO.updatePaymentDet(entityDTO);

			}
			if (process.equals(AppConstants.PROCESS_APPROVAL)) {

				JSONObject soapDatainJsonObject = XML.toJSONObject(soapResponseStr);
				JSONObject innerObj = soapDatainJsonObject.getJSONObject(AppConstants.SOAP_ENVELOPE);
				JSONObject innerObj1 = innerObj.getJSONObject(AppConstants.SOAP_BODY);
				JSONObject innerObj2 = innerObj1.getJSONObject("PolicyApproveRequestResponse");
				JSONObject innerObj3 = innerObj2.getJSONObject("PolicyApproveRequestResult");
				String errdesc = innerObj3.getString("ERR_DESC");
				String errdesc1 = innerObj3.getString("ERR_DESC");
				String polno = "";
				Long polsysid = null;
				Long receiptdocno = null;
				List<NstpScenarioMaster> nstpScenarioList = new ArrayList<>();
				List<NstpScenarioMaster> nstpScenarioListSmart = new ArrayList<>();

				int acntyear = 0;
				ApprovalHistory entityhist = purchaseDAO.getApprovalRequestDet(requestid);

				List<KafkaRetryMaster> kafkaErrDescList = new ArrayList<>();

				if (errdesc.contains("Proposal approved successfully") || errdesc.contains("Online Conversion")) {
					finalResponse = AppConstants.SUCCESS;
					polno = innerObj3.getString("APPRV_POL_NO");
					polsysid = innerObj3.getLong("APPRV_POL_SYS_ID");
					receiptdocno = innerObj3.getLong("RECEIPT_DOC_NO");
					acntyear = innerObj3.getInt("ACNT_YEAR");
					ProposalHistory propHistory = purchaseDAO.getProposalBypropNumber(entityhist.getProp_number(),
							entityhist.getSourceSystem());

					if (entityhist.getSourceSystem().equalsIgnoreCase("STAR_PURCHASE")
							|| entityhist.getSourceSystem().equalsIgnoreCase("STAR_VENDOR_PURCHASE")) {
						WhatsappAndEmailDetails we = new WhatsappAndEmailDetails();
						WhatsappAndEmailDetails existingWE = whatsapprepo.findByPolNumber(polno);
						if (existingWE == null) {
							we.setAprovalReqid(Long.parseLong(requestid));
							we.setPolNumber(polno);
							we.setPolSysId(polsysid.toString());
							we.setMailId(propHistory.getMailId());
							we.setMobNumber(propHistory.getMobileNo());
							we.setLeadId(propHistory.getLeadId());
							java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());
							we.setCreatedDate(sqlDate);
							we.setRetryCount("0");
							whatsapprepo.saveAndFlush(we);
						}
					}

					if (propHistory == null) {
						RenewalHistory renewal = renewalRepo.findByAllleadId(entityhist.getLeadId());
						renewal.setCurrentPolicyNo(polno);
						renewal.setStatus("Completed");
						renewalRepo.save(renewal);
					} else {
						propHistory.setPolNumber(polno);
						purchaseDAO.updateDet(propHistory);
					}
					if (null != entityhist.getIsNstp() && entityhist.getIsNstp().equals("Y")) {
						entityhist.setNstpStatus("Completed");
					} else
						entityhist.setIsNstp("N");
					if (null != entityhist.getKafkaRetry() && entityhist.getKafkaRetry().equals("Y")) {
						entityhist.setKafkaRetryStatus("Completed");
					} else
						entityhist.setKafkaRetry("N");
				} else {
					finalResponse = errdesc;
					if (errdesc.contains(AppConstants.DOCTOR_APPROVAL)) {
						errdesc = AppConstants.PROPOSAL_DOCTOR_APPROVAL;
					}
					nstpScenarioList = purchaseDAO.checkNstpMaster(errdesc);
					nstpScenarioListSmart = purchaseDAO.checkNstpMasterSmart(errdesc);
					kafkaErrDescList = purchaseDAO.checkRetryKafkaMaster(errdesc);
				}
				entityhist.setStatus(AppConstants.COMPLETED);
				entityhist.setCore_req_payload(purchaseUtility.printSOAPResponse(soapMessage));
				entityhist.setCore_resp_payload(soapResponseStr);
				java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());
				entityhist.setCore_post_date(coreReq);
				entityhist.setCore_response_date(sqlDate);
				entityhist.setErr_description(errdesc1);
				entityhist.setAppr_polsysid("" + polsysid);
				entityhist.setPolnumber(polno);
				entityhist.setReceipt_no("" + receiptdocno);
				if (null != nstpScenarioList && !nstpScenarioList.isEmpty()
						&& !entityhist.getProductCode().equals("MED-PRD-121")) {
					entityhist.setIsNstp("Y");
					entityhist.setNstpStatus("Pending");
				} else if (null != kafkaErrDescList && !kafkaErrDescList.isEmpty()) {
					entityhist.setKafkaRetry("Y");
					entityhist.setKafkaRetryStatus("Pending");
				} else {
					entityhist.setKafkaRetry("Y");
					entityhist.setKafkaRetryStatus("Completed");
				}
				if (entityhist.getProductCode().equals("MED-PRD-121")) {
					if (null != nstpScenarioListSmart && !nstpScenarioListSmart.isEmpty()) {
						entityhist.setNstpStatus("NSTP");
						entityhist.setRetryCount("0");
						entityhist.setIsNstp("Y");
					} else {
						if (null != nstpScenarioList && !nstpScenarioList.isEmpty()) {
							entityhist.setNstpStatus("Pending");
							entityhist.setIsNstp("Y");
						} else if (null != kafkaErrDescList && !kafkaErrDescList.isEmpty()) {
							entityhist.setKafkaRetry("Y");
							entityhist.setKafkaRetryStatus("Pending");
						} else {
							entityhist.setKafkaRetry("Y");
							entityhist.setKafkaRetryStatus("Completed");
						}
					}
				}
				purchaseDAO.updateApprovalDet(entityhist);

				ApprovalCoreResDet aprbean = new ApprovalCoreResDet();
				aprbean.setCode("200");
				aprbean.setServiceType(process);
				aprbean.setDescription(errdesc1);
				aprbean.setPaymentInitDate("");
				aprbean.setPaymentRecDate("");
				aprbean.setRecAmount("");
				aprbean.setProposalNumber("" + entityhist.getProp_number());
				aprbean.setReceiptDocNo("" + receiptdocno);
				aprbean.setAcntYear("" + acntyear);
				aprbean.setApprovePolNumber(polno);
				aprbean.setApprovePolsysId("" + polsysid);
				aprbean.setBackDate_yn("");
				aprbean.setTransId("");
				aprbean.setCardNumber("");
				aprbean.setCardType("");
				aprbean.setMerchantId("");
				aprbean.setCreatedBy("");
				aprbean.setQuoteId(entityhist.getQuoteId());
				aprbean.setLeadId(entityhist.getLeadId());
				JSONObject jsonObj = new JSONObject(aprbean);
				ApprovalHistory apprDTO = purchaseDAO.getApprovalRequestDet(requestid);
				ProposalHistory proposalHistory = purchaseDAO.getProposalBypropNumber(entityhist.getProp_number(),
						entityhist.getSourceSystem());
				if (proposalHistory == null || proposalHistory.getSourceSystem().equalsIgnoreCase("STAR_RENEWAL")) {
					String callbackResponse = updateCoreResponseRenewal(jsonObj.toString(), entityhist.getCallBackUrl(),
							entityhist.getSourceSystem());
					apprDTO.setAproval_reqid(Long.parseLong(requestid));
					apprDTO.setSend_core_resp_to_frontend(jsonObj.toString());
					if (callbackResponse != null)
						apprDTO.setReceive_frontent_res(callbackResponse);
					purchaseDAO.updateApprovalDet(apprDTO);
//					zohoServ.zohoPaymentHisRenewal(apprDTO, requestid);
				} else {
					String callbackResponse = updateCoreResponseToVendor(jsonObj.toString(),
							entityhist.getCallBackUrl(), entityhist.getSourceSystem());
					apprDTO.setAproval_reqid(Long.parseLong(requestid));
					apprDTO.setSend_core_resp_to_frontend(jsonObj.toString());
					if (callbackResponse != null)
						apprDTO.setReceive_frontent_res(callbackResponse);
					purchaseDAO.updateApprovalDet(apprDTO);
				}

			} else if (process.equals(AppConstants.PROCESS_DOCUPLOAD)) {
				JSONObject soapDatainJsonObject = XML.toJSONObject(soapResponseStr);
				JSONObject innerObj = soapDatainJsonObject.getJSONObject(AppConstants.SOAP_ENVELOPE);
				JSONObject innerObj1 = innerObj.getJSONObject(AppConstants.SOAP_BODY);
				JSONObject innerObj2 = innerObj1.getJSONObject("DmsUploadDocsResponse");
				JSONObject innerObj3 = innerObj2.getJSONObject("DmsUploadDocsResult");
				String docStauts = innerObj3.getString("Status");
				String docRemarks = innerObj3.getString("Remarks");

				DocumentDetails docDetails = purchaseDAO.getDocDetailsById(requestid);
				docDetails.setCoreRemarks(docRemarks);
				docDetails.setCoreStatus(docStauts);
				purchaseDAO.updateDocDetails(docDetails);
				finalResponse = docStauts;

			} else if (process.equals("CKYC")) {
				JSONObject ckycObj = XML.toJSONObject(soapResponseStr);
				logger.info("CKYC Obj {}", ckycObj);
				JSONObject innerObj = ckycObj.getJSONObject(AppConstants.SOAP_ENVELOPE);
				JSONObject innerObj1 = innerObj.getJSONObject(AppConstants.SOAP_BODY);
				JSONObject innerObj2 = innerObj1.getJSONObject("CaptureCkycDetailsResponse");
				JSONObject innerObj3 = innerObj2.getJSONObject("CaptureCkycDetailsResult");
				int errorCode = innerObj3.getInt("ErrorCode");
				String errorDec = innerObj3.getString("ErrorDesc");

				ProposalHistory hist = purchaseDAO.getRequestDet(requestid);
				PropCkycDetails ckyc = purchaseDAO.getCkycDet("" + hist.getCkycData().getCkycId());
				ckyc.setErrorCode("" + errorCode);
				ckyc.setErrorDesc(errorDec);
				ckyc.setCkycResPayload(soapResponseStr);
				purchaseDAO.updateCkycDet(ckyc);
				finalResponse = errorDec;
			} else if (process.equals("UpdateProposal")) {
				JSONObject updateProposal = XML.toJSONObject(soapResponseStr);
				logger.info("UpdateProposal Obj {}", updateProposal);
				JSONObject innerObj = updateProposal.getJSONObject(AppConstants.SOAP_ENVELOPE);
				JSONObject innerObj1 = innerObj.getJSONObject(AppConstants.SOAP_BODY);
				JSONObject innerObj2 = innerObj1.getJSONObject("UpdateProposalInfoResponse");
				JSONObject innerObj3 = innerObj2.getJSONObject("UpdateProposalInfoResult");
				String errorDec = innerObj3.getString("ErrorDesc");
				UpdateProposals hist = purchaseDAO.getRequestId(requestid);
				hist.setCoreRespPayload(soapResponseStr);
				java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());
				hist.setCoreResponseDate(sqlDate);
				hist.setErrDescription(errorDec);
				purchaseDAO.updateProposalReq(hist);
				finalResponse = errorDec;
			} else if (process.equals("UpdatePeriod")) {
				JSONObject updateProposal = XML.toJSONObject(soapResponseStr);
				logger.info("UpdateProposal Obj {}", updateProposal);
				JSONObject innerObj = updateProposal.getJSONObject(AppConstants.SOAP_ENVELOPE);
				JSONObject innerObj1 = innerObj.getJSONObject(AppConstants.SOAP_BODY);
				JSONObject innerObj2 = innerObj1.getJSONObject("UpdatePolicyPeriodResponse");
				JSONObject innerObj3 = innerObj2.getJSONObject("UpdatePolicyPeriodResult");
				String errorDec = innerObj3.getString("ERROR_DESC");
				UpdateProposals hist = purchaseDAO.getRequestId(requestid);
				hist.setCoreRespPayload(soapResponseStr);
				java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());
				hist.setCoreResponseDate(sqlDate);
				hist.setErrDescription(errorDec);
				purchaseDAO.updateProposalReq(hist);
				finalResponse = errorDec;
			}
			logger.info("Core Final Response--> {}", finalResponse);
			long endTime = System.currentTimeMillis();
			float sec = (endTime - startTime) / 1000F;
			logger.info("ConnectCore Ends in seconds :: {} ", sec);
			return finalResponse;
		} catch (Exception e) {
			finalResponse = e.getMessage();
			logger.error("Error in ConnectToCore {} ", e.getMessage());
			e.printStackTrace();
			if (process.equals("PROPOSAL")) {
				ProposalHistory proposalEtt = purchaseDAO.getRequestDet(requestid);
				proposalEtt.setErr_description("Time out Exception");
				proposalEtt.setKafkaRetry("Y");
				purchaseDAO.updateDet(proposalEtt);
			} else if (process.equals("PAYMENT")) {
				PaymentHistory paymentEtt = purchaseDAO.getPaymentRequestDet(requestid);
				paymentEtt.setErr_description("Time out Exception");
				String status = StringUtils.defaultString(paymentEtt.getErr_description());
				logger.info("status == {}", status);
				if (!status.contains("DUPLICATE TRANSACTION DETAILS FOUND")
						&& !status.contains("Payment Details Captured")) {
					paymentEtt.setKafkaRetry("Y");
					paymentEtt.setKafkaRetryStatus("Pending");
				}
				purchaseDAO.updatePaymentDet(paymentEtt);
			} else if (process.equals("APPROVAL")) {
				ApprovalHistory approvalEtt = purchaseDAO.getApprovalRequestDet(requestid);
				if (!approvalEtt.getSourceSystem().equalsIgnoreCase("STAR_VENDOR_PURCHASE")) {
					approvalEtt.setErr_description("Time out Exception");
					approvalEtt.setKafkaRetry("Y");
					approvalEtt.setKafkaRetryStatus("Pending");
				}
				approveResponse(approvalEtt);
				purchaseDAO.updateApprovalDet(approvalEtt);
			} else if (process.equals("DOCUPLOAD")) {
				DocumentDetails docDetails = purchaseDAO.getDocDetailsById(requestid);
				docDetails.setCoreStatus("Error in DocUpload connectToCore");
				purchaseDAO.updateDocDetails(docDetails);
				ProposalHistory proposal = purchaseDAO.getRequestDet(requestid);
				proposal.setEligibilityRetry("Y");
				purchaseDAO.updateDet(proposal);
			} else if (process.equals("CKYC")) {
				ProposalHistory hist = purchaseDAO.getRequestDet(requestid);
				PropCkycDetails ckyc = purchaseDAO.getCkycDet("" + hist.getCkycData().getCkycId());
				ckyc.setErrorDesc("Error in Ckyc connectToCore");
				purchaseDAO.updateCkycDet(ckyc);
				ProposalHistory proposal = purchaseDAO.getRequestDet(requestid);
				proposal.setEligibilityRetry("Y");
				purchaseDAO.updateDet(proposal);
			}
			return finalResponse;
		}
	}

	public ProposalHistory setProposalCoreValues(JSONObject resJson) {
		ProposalHistory proposalHist = new ProposalHistory();
		try {
			logger.info("Set Proposal Core Values Starts");
			proposalHist.setPolsysid("" + resJson.getLong("POL_SYS_ID"));
			if (resJson.get("ERROR_DESC") != null
					&& (resJson.get("ERROR_DESC").equals(AppConstants.PROPOSAL_SUCCESS_SMART)
							|| resJson.get("ERROR_DESC").equals(AppConstants.PROPOSAL_NSTP_SMART))) {
				proposalHist.setCustid("" + resJson.getString(AppConstants.KEY_CUSTID));
			} else {
				proposalHist.setCustid("" + resJson.getLong(AppConstants.KEY_CUSTID));
			}
			proposalHist.setPropNumber("" + resJson.getString("PROPOSAL_NO"));
			proposalHist.setGrossPremium("" + resJson.getLong("GROSSPREMIUM"));
			proposalHist.setServiceTax("" + resJson.getLong("SERVICE_TAX"));
			proposalHist.setTotalPremium("" + resJson.getLong("TOTALPREMIUM"));
			proposalHist.setStampDuty("" + resJson.getInt("STAMPDUTY"));
			if (!resJson.isNull("InstallmentPremium") && !resJson.isNull("InstallmentGrossPremium")
					&& !resJson.isNull("InstallmentPremiumTax")) {
				proposalHist.setInstallmentPremium("" + resJson.getLong("InstallmentPremium"));
				proposalHist.setInstallmentGrossPremium("" + resJson.getLong("InstallmentGrossPremium"));
				proposalHist.setInstallmentPremiunTax("" + resJson.getLong("InstallmentPremiumTax"));
			}
			logger.info("Set Proposal Core Values Ends");
		} catch (JSONException e) {
			logger.error("Error in setProposalCoreValues - > {}", e.getMessage());
			e.printStackTrace();
		}

		return proposalHist;
	}

	public String updateCoreResponseToVendor(String responseString, String callBackUrl, String sourceSystem) {
		logger.info("OMP product Policy Convert Core Response--> {} :: callback url--> {}", responseString,
				callBackUrl);
		ResponseEntity<String> respObj = null;
		try {
			HttpHeaders coreheaders = new HttpHeaders();
			if (StringUtils.isNotEmpty(sourceSystem) && sourceSystem.equals("STAR_PURCHASE")) {
				coreheaders.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
				coreheaders.set("Content-Type", "application/json");
				String credentialEncoding = Base64.getEncoder()
						.encodeToString((webUiUserId + ":" + webUiPassword).getBytes());
				coreheaders.add("Authorization", "Basic " + credentialEncoding);

				HttpEntity<String> decriptEntity = new HttpEntity<>(responseString, coreheaders);
				RestTemplate restTemplate = new RestTemplate();
				respObj = restTemplate.postForEntity(callBackUrl, decriptEntity, String.class);
				logger.info("Response Status Code {}", respObj);
			}
		} catch (Exception e) {
			e.printStackTrace();
			respObj = ResponseEntity.ok("Error While Sending Response to Vendor");
		}
		return respObj.toString();
	}

	public String afterProposal(String proposalNo) {
		String response = "";
		if (proposalNo != null) {
			PaymentRequestURLGenerate proposalNumber = payRequestRepo.getproposalNumber(proposalNo);
			if (proposalNumber != null) {
				ProposalHistory proposalRes = purchaseDAO.getProposalByquoteId(proposalNumber.getProposalNumber());
				boolean processApproval = validateApprovalEligibility(proposalRes, proposalRes.getErr_description(),
						"Y");
				if (processApproval) {
					response = proposalRes.getErr_description();
				}
			} else {
				logger.info("While finding the payment quote, it is not there.");
			}
		}
		return response;
	}

	public String updateCoreResponseRenewal(String responseString, String callBackUrl, String sourceSystem) {
		ResponseEntity<String> respObj = null;
		try {

			HttpHeaders coreheaders = new HttpHeaders();
			coreheaders.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
			coreheaders.set("Content-Type", "application/json");
			if (StringUtils.isNotEmpty(sourceSystem) && sourceSystem.equals("STAR_RENEWAL")) {
				String credentialEncoding = Base64.getEncoder()
						.encodeToString((webUiUserId + ":" + webUiPassword).getBytes());
				coreheaders.add("Authorization", "Basic " + credentialEncoding);
			}
			HttpEntity<String> decriptEntity = new HttpEntity<>(responseString, coreheaders);
			RestTemplate restTemplate = new RestTemplate();
			respObj = restTemplate.postForEntity(callBackUrl, decriptEntity, String.class);
			logger.info("Vendor Response Status Code {}", respObj);

		} catch (Exception e) {
			e.printStackTrace();
			respObj = ResponseEntity.ok("Error While Sending Response to Vendor");
		}
		return respObj.toString();
	}

	public void approveResponse(ApprovalHistory approveHis) {
		logger.info("Vendor request start");
		ApprovalCoreResDet aprbean = new ApprovalCoreResDet();
		aprbean.setCode("200");
		aprbean.setServiceType("");
		aprbean.setDescription("connection TimeOut");
		aprbean.setPaymentInitDate("");
		aprbean.setPaymentRecDate("");
		aprbean.setRecAmount("");
		aprbean.setProposalNumber("" + approveHis.getProp_number());
		aprbean.setReceiptDocNo("");
		aprbean.setAcntYear("");
		aprbean.setApprovePolNumber("");
		aprbean.setApprovePolsysId("");
		aprbean.setBackDate_yn("");
		aprbean.setTransId("");
		aprbean.setCardNumber("");
		aprbean.setCardType("");
		aprbean.setMerchantId("");
		aprbean.setCreatedBy("");
		aprbean.setQuoteId(approveHis.getQuoteId());
		aprbean.setLeadId(approveHis.getLeadId());
		JSONObject jsonObj = new JSONObject(aprbean);
		if (approveHis.getSourceSystem().equals("STAR_RENEWAL")) {
			String callbackResponse = updateCoreResponseRenewal(jsonObj.toString(), approveHis.getCallBackUrl(),
					approveHis.getSourceSystem());
			approveHis.setSend_core_resp_to_frontend(jsonObj.toString());
			if (callbackResponse != null)
				approveHis.setReceive_frontent_res(callbackResponse);
			purchaseDAO.updateApprovalDet(approveHis);
		} else {
			String callbackResponse = updateCoreResponseToVendor(jsonObj.toString(), approveHis.getCallBackUrl(),
					approveHis.getSourceSystem());
			approveHis.setSend_core_resp_to_frontend(jsonObj.toString());
			if (callbackResponse != null)
				approveHis.setReceive_frontent_res(callbackResponse);
			purchaseDAO.updateApprovalDet(approveHis);
		}
		logger.info("Vendor Response End");
	}

	public String getpremiaResponseDocURL(String polnumber) {
		ResponseEntity<String> response = null;
		try {
			String encoding = Base64.getEncoder().encodeToString((premiausername + ":" + premiapassword).getBytes());
			HttpHeaders headers = new HttpHeaders();
			headers.add("Authorization", "Basic " + encoding);

			headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
			headers.set("Content-Type", "application/json");

			String polnum = "\"" + polnumber + "\"";
			RestTemplate restTemplate = new RestTemplate();
			HttpEntity<String> httpEntity = new HttpEntity<>(polnum, headers);
			response = restTemplate.postForEntity(premiapolicydocurl, httpEntity, String.class);
		} catch (RestClientException e) {
			e.printStackTrace();
		}
		return response.getBody().toString();
	}

	public String getToken() {
		String token = "";
		try {
			String url = baseURL + tokenEndpoint + "?username=" + clientUserName + "&password=" + clientPassword
					+ "&grant_type=password";
			System.out.println("oauth url=" + url);
			String encoding = Base64.getEncoder().encodeToString((oauthUserName + ":" + oauthPassword).getBytes());
			RestTemplate restTemplate = new RestTemplate();
			HttpHeaders headers = new HttpHeaders();
			headers.add("Authorization", "Basic " + encoding);
			HttpEntity<String> request = new HttpEntity<String>(headers);
			ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, request, String.class);
			JSONObject jsonRes = new JSONObject(response.getBody());
			token = jsonRes.getString("access_token");
			System.out.println("token==>" + token);
		} catch (RestClientException e) {
			e.printStackTrace();
		}
		return token;
	}

	public String getCurrentLocalDateTimeStamp() {
		return LocalDateTime.now().format(DateTimeFormatter.ofPattern("ddMMyyyyhhmmssSSS"));
	}

	public String encryptString(String value) {
		SecretKey secretKey = new SecretKeySpec(tripleDesEncryptKey.getBytes(), "DESede");
		String base64EncryptedString;
		try {
			Cipher cipher = Cipher.getInstance("DESede/ECB/PKCS5Padding");
			cipher.init(Cipher.ENCRYPT_MODE, secretKey);
			byte[] plainTextBytes = value.getBytes("utf-8");
			byte[] buf = cipher.doFinal(plainTextBytes);
			byte[] base64Bytes = org.apache.commons.codec.binary.Base64.encodeBase64(buf);
			base64EncryptedString = new String(base64Bytes);
			logger.info("TripleDES encrypted String ==>{}", base64EncryptedString);
		} catch (InvalidKeyException | NoSuchAlgorithmException | NoSuchPaddingException | UnsupportedEncodingException
				| IllegalBlockSizeException | BadPaddingException e) {
			logger.info("TripleDES encrypted String Error==>{}", e.getMessage());
			base64EncryptedString = "";
		}

		return base64EncryptedString;
	}

}
