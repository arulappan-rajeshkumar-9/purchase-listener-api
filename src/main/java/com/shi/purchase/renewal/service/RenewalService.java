package com.shi.purchase.renewal.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import javax.xml.soap.SOAPMessage;
import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.shi.purchase.controller.AppConstants;
import com.shi.purchase.controller.KafkaProducer;
import com.shi.purchase.model.document.DocumentDetails;
import com.shi.purchase.model.entity.ApprovalHistory;
import com.shi.purchase.model.entity.PaymentHistory;
import com.shi.purchase.model.entity.PaymentRecipt;
import com.shi.purchase.model.entity.PaymentRequestURLGenerate;
import com.shi.purchase.model.entity.PropCkycDetails;
import com.shi.purchase.model.entity.ProposalHistory;
import com.shi.purchase.model.entity.RenewalDiscountOfficeCode;
import com.shi.purchase.model.entity.RenewalHistory;
import com.shi.purchase.model.response.ProposalCoreResDet;
import com.shi.purchase.repo.ApprovalRepo;
import com.shi.purchase.repo.PayURLRepo;
import com.shi.purchase.repo.PaymentReciptRepo;
import com.shi.purchase.repo.PaymentRepo;
import com.shi.purchase.repo.ProposalRepo;
import com.shi.purchase.repo.RenewalDiscountOfficeCodeRepo;
import com.shi.purchase.repo.RenewalRepo;
import com.shi.purchase.service.PurchaseJourneyService;

@Service
public class RenewalService {
	private static final Logger logger = LoggerFactory.getLogger(RenewalService.class);

	private static final String SEGGREGATION_VALUE = "~###~";

	private KafkaProducer kafkaProducer;

	public RenewalService(KafkaProducer kafkaProducer) {
		this.kafkaProducer = kafkaProducer;
	}

	@Autowired
	PayURLRepo paymentRepo;

	@Autowired
	RenewalRepo renewalRepo;

	@Autowired
	PaymentReciptRepo payReceipt;

	@Autowired
	PaymentRepo paymentHisRepo;

	@Autowired
	ApprovalRepo approvalRepo;

	@Autowired
	ProposalForm proposalForms;

//	@Autowired
//	RestTemplate restTemplate;

	@Autowired
	ProposalRepo repo;

	@Autowired
	ProposalGenerate proposalCreate;

	@Autowired
	PurchaseJourneyService purchaseSrv;

	@Autowired
	ProposalGenerate proposalGen;

	@Autowired
	RenewalDiscountOfficeCodeRepo renewalDiscount;

	@Value("${shi.purchase.webui.user.id}")
	private String webUiUserId;
	@Value("${shi.purchase.webui.pwd}")
	private String webUiPassword;

	@Value("${shi.purchase.core.api-url}")
	private String baseUrl;

	@Value("${shi.purchase.sysId.url}")
	private String sysId;

	@Value("${shi.purchase.custId.url}")
	private String cusId;

	@Value("${shi.purchase.updatePeriod-url}")
	private String updatePolicyPeriod;

	@Value("${shi.purchase.policyDetails.url}")
	private String policyDetails;

	@Value("${shi.purchase.update.url}")
	private String updateRenewal;

	@Autowired
	RenewalUtility renewalUtility;

	public void renewalPolicy(String policyApproveReq) {
		try {
			logger.info("Renewal request for Proposal Number {}", policyApproveReq);
			String[] msg = policyApproveReq.split(SEGGREGATION_VALUE);
			String requestid = msg[1];
			policyApproveReq = msg[0];
			String error = "";
			policyApproveReq = policyApproveReq.replaceAll(AppConstants.SEGGREGATION_VALUE + requestid, "");
			RenewalHistory renewalDetails = renewalRepo.getReferenceById(Long.parseLong(requestid));
			PaymentRequestURLGenerate payment = paymentRepo.findByAllleadIdRenewal(renewalDetails.getLeadId());
			if (StringUtils.isNotBlank(renewalDetails.getProposalNumber())) {
				SOAPMessage soapRespons = renewalUtility.soapConversionCommon(renewalDetails.getProposalNumber(),
						"PolicyDetails", "", String.valueOf(renewalDetails.getId()));
				String urlPolicy = baseUrl + policyDetails;
				String policyresponse = renewalUtility.connectToCore(soapRespons, urlPolicy,
						String.valueOf(renewalDetails.getId()), "PolicyDetails", "update");
				JSONObject policyDetail = new JSONObject(policyresponse);
				logger.info("policyDetails {}",policyDetail);
				if (payment != null) {
					if (policyDetail.getString("status").equals("Success")) {
						renewalDetails.setIntermediaryCode(policyDetail.getString("AgentCode"));
						renewalDetails.setFfCode(policyDetail.getString("SMCode"));
						renewalDetails.setCurrentCustId(policyDetail.getString("ProposerCode"));
						renewalDetails.setCurrentSysId(policyDetail.getString("PolSysID"));
						renewalDetails.setProductCode(policyDetail.getString("ProductCode"));
						renewalDetails.setStatus("Process");
						renewalRepo.save(renewalDetails);
						if (policyDetail.has("RenewalPolicyNo")
								&& !policyDetail.getString("RenewalPolicyNo").equals("")) {
							SOAPMessage soapResponsOldPolicy = renewalUtility.soapConversionCommon(
									policyDetail.getString("RenewalPolicyNo"), "PolicyDetails", "RenewlPolicy",
									String.valueOf(renewalDetails.getId()));
							String urlPolicyOldPolicy = baseUrl + policyDetails;
							String policyresponseOldPolicy = renewalUtility.connectToCore(soapResponsOldPolicy,
									urlPolicyOldPolicy, String.valueOf(renewalDetails.getId()), "PolicyDetails",
									"update");
							JSONObject policyDetailOld = new JSONObject(policyresponseOldPolicy);
							logger.info("Current Policy InstallmentYN {}",policyDetail.getString("InstallmentYN"));
							logger.info("Previous Policy InstallmentYN {}",policyDetailOld.getString("InstallmentYN"));
							if (policyDetailOld.getString("status").equals("Success")) {
								String previousPolicyTerm = policyDetailOld.getString("PolicyTerm");
								String finalCoreResponse = "";
								policyDetail.put("polFmDt", "");
								policyDetail.put("polToDt", "");
								policyDetail.put("InstallmentYN", policyDetailOld.getString("InstallmentYN"));
								if (policyDetail.getString("SchemeType").equals("I")) {
									policyDetail.put("polType", "I");
									policyDetail.put("PolicySumInsured", "");
									JSONArray sumInsured = policyDetail.getJSONArray("updateInsured");
									JSONArray sumInsuredOldPolicy = policyDetailOld.getJSONArray("updateInsured");
									if (!renewalDetails.getUpsell().equals("")) {
										for (int i = 0; i < sumInsured.length(); i++) {
											sumInsured.getJSONObject(i).put("insuredSI", renewalDetails.getUpsell());
										}
										for (int j = 0; j < sumInsuredOldPolicy.length(); j++) {
											sumInsured.getJSONObject(j).put("addOnCvrSec1YN", sumInsuredOldPolicy
													.getJSONObject(j).get("addOnCvrSec1YN").toString());
										}
									} else {
										for (int i = 0; i < sumInsuredOldPolicy.length(); i++) {
											sumInsured.getJSONObject(i).put("insuredSI",
													sumInsuredOldPolicy.getJSONObject(i).get("insuredSI").toString());
											sumInsured.getJSONObject(i).put("addOnCvrSec1YN", sumInsuredOldPolicy
													.getJSONObject(i).get("addOnCvrSec1YN").toString());
										}
									}
								} else {
									policyDetail.put("polType", "F");
									if (!renewalDetails.getUpsell().equals("")) {
										policyDetail.put("PolicySumInsured", renewalDetails.getUpsell());
										policyDetail.put("AddOnCvrSec1YN", policyDetailOld.getString("AddOnCvrSec1YN"));
									} else {
										policyDetail.put("PolicySumInsured",
												policyDetailOld.getString("PolicySumInsured"));
										policyDetail.put("AddOnCvrSec1YN", policyDetailOld.getString("AddOnCvrSec1YN"));
									}
								}
								policyDetail.put("PolicyTerm", previousPolicyTerm);
								logger.info("policyDetails2 {}",policyDetail);
								JSONObject policyEtt = new JSONObject();
								policyEtt.put("oUpdateProposal", policyDetail);
								SOAPMessage soap = renewalUtility.soapConversionCommon(policyEtt.toString(), "UPR", "",
										requestid);
								String url = baseUrl + updateRenewal;
								finalCoreResponse = renewalUtility.connectToCore(soap, url,
										String.valueOf(renewalDetails.getId()).toString(), "UPR", "");
								PaymentHistory paymentHisEtt = paymentHisRepo.findByquoteIdAll(payment.getQuoteId());
								if (paymentHisEtt == null) {
									String receiptNo = getReceiptNo(renewalDetails);
									renewalUtility.updatePolicyPeriod(renewalDetails,policyDetail.getString("PolicyStartDate").split(" ")[0],
											previousPolicyTerm);
									if ("Success".equalsIgnoreCase(receiptNo)) {
										PaymentHistory paymentHis = paymentHisRepo
												.findByquoteIdAll(payment.getQuoteId());
										if (StringUtils.isNotBlank(paymentHis.getReceipt_no())) {
											getPolicyApproval(renewalDetails);
											if (renewalDetails.getAddOnProductYN() != null
													&& renewalDetails.getAddOnProductYN().equalsIgnoreCase("Y")) {
												SOAPMessage soapAddOn = renewalUtility.soapConversionCommon(
														renewalDetails.getProposalNumber(), "PolicyDetails", "",
														String.valueOf(renewalDetails.getId()));
												String urlAddOn = baseUrl + policyDetails;
												renewalUtility.connectToCore(soapAddOn, urlAddOn,
														String.valueOf(renewalDetails.getId()), "PolicyDetails", "");
											}
										} else {
											renewalDetails.setRetry("Y");
											renewalDetails.setRetryStatus(AppConstants.FAILURE);
											renewalDetails.setErr_description("Receipt no Unavailable");
											logger.info("Receipt no Unavailable for this LeadId ",
													renewalDetails.getLeadId());
											error = "Receipt no Unavailable for this LeadId"
													+ renewalDetails.getLeadId();
											renewalRepo.save(renewalDetails);
											setProposalData(renewalDetails, error);
										}
									} else {
										renewalDetails.setRetry("Y");
										renewalDetails.setRetryStatus(AppConstants.FAILURE);
										renewalDetails.setErr_description("Payment details process Error");
										error = "Payment details process Error for this LeadId"
												+ renewalDetails.getLeadId();
										renewalRepo.save(renewalDetails);
										setProposalData(renewalDetails, error);
									}
								} else {
									PaymentHistory paymentHis = paymentHisRepo.findByquoteIdAll(payment.getQuoteId());
									if (StringUtils.isNotBlank(paymentHis.getReceipt_no())) {
										getPolicyApproval(renewalDetails);
										if (renewalDetails.getAddOnProductYN() != null
												&& renewalDetails.getAddOnProductYN().equalsIgnoreCase("Y")) {
											SOAPMessage soapAddOn = renewalUtility.soapConversionCommon(
													renewalDetails.getProposalNumber(), "PolicyDetails", "",
													String.valueOf(renewalDetails.getId()));
											String urlAddOn = baseUrl + policyDetails;
											renewalUtility.connectToCore(soapAddOn, urlAddOn,
													String.valueOf(renewalDetails.getId()), "PolicyDetails", "");
										}
									} else {
										renewalDetails.setRetry("Y");
										logger.info("Receipt No not there", renewalDetails.getLeadId());
										renewalDetails.setRetryStatus(AppConstants.FAILURE);
										error = "Receipt No not there " + renewalDetails.getLeadId();
										renewalDetails.setErr_description("Receipt No Unavailable");
										renewalRepo.save(renewalDetails);
										setProposalData(renewalDetails, error);
									}
								}
							} else {
								logger.info("Renewal policy invalid", renewalDetails.getLeadId());
								error = "Renewal policy invalid " + renewalDetails.getLeadId();
								renewalDetails.setRetryStatus(AppConstants.FAILURE);
								renewalDetails.setErr_description("Renewal policy invalid");
								renewalRepo.save(renewalDetails);
								setProposalData(renewalDetails, error);
							}
						} else {
							logger.info("Renewal old policy unavailable in core", renewalDetails.getLeadId());
							error = "Renewal old policy unavailable in core" + renewalDetails.getLeadId();
							renewalDetails.setRetryStatus(AppConstants.FAILURE);
							renewalDetails.setErr_description("Renewal old policy unavailable in core");
							renewalRepo.save(renewalDetails);
							setProposalData(renewalDetails, error);
						}
					} else {
						logger.info("Proposal No invalid ", renewalDetails.getLeadId());
						error = "Proposal No invalid " + renewalDetails.getLeadId();
						renewalDetails.setRetryStatus(AppConstants.FAILURE);
						renewalDetails.setErr_description("Proposal No invalid");
						renewalRepo.save(renewalDetails);
						setProposalData(renewalDetails, error);
					}
				} else {
					logger.info("Payment details unavailable ", renewalDetails.getLeadId());
					error = "Payment details unavailable " + renewalDetails.getLeadId();
					renewalDetails.setRetryStatus(AppConstants.FAILURE);
					renewalDetails.setErr_description("Payment details unavailable");
					renewalRepo.save(renewalDetails);
					setProposalData(renewalDetails, error);
				}
			} else {
				logger.info("Proposal No unavailable ", renewalDetails.getLeadId());
				error = "Proposal No unavailable " + renewalDetails.getLeadId();
				renewalDetails.setRetryStatus(AppConstants.FAILURE);
				renewalDetails.setErr_description("Proposal No unavailable");
				renewalRepo.save(renewalDetails);
				setProposalData(renewalDetails, error);
			}
		} catch (Exception e) {
			logger.error("getPolicyApproval Error: {}", e.getMessage());
			e.printStackTrace();
		}
	}

	public String servicePaymentHistSave(String requestDet, String quoteno, PaymentRequestURLGenerate transbean) {
		logger.info("payment request started..");
		String requestRes = "";
		try {
			PaymentHistory payentity = new PaymentHistory();
			String quoteId = transbean.getQuoteId();
			String callBackUrl = transbean.getCallBackUrl();
			payentity.setStatus("Pending");
			payentity.setCallBackUrl(callBackUrl);
			payentity.setQuoteId(quoteId);
			java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());
			payentity.setRequested_date(sqlDate);
			payentity.setQuotno(quoteId);
			payentity.setRequest_payload(requestDet);
			Long id = paymentHisRepo.save(payentity).getPay_reqid();
			requestRes = requestDet + SEGGREGATION_VALUE + id;
		} catch (Exception e) {
			logger.error("Error in servicePaymentHistSave {}", e.getMessage());
			e.printStackTrace();
		}
		logger.info("payment request end..");
		return requestRes;
	}

	public String serviceApprovalHistSave(String requestDet) throws JSONException {
		logger.info("Approval request service started..");
		try {
			ApprovalHistory appentity = new ApprovalHistory();
			JSONObject jsonObj = new JSONObject(requestDet);
			String productCode = jsonObj.getString("productCode");
			String productType = jsonObj.getString("productType");
			String quoteId = jsonObj.getString("quoteId");
			String leadId = jsonObj.getString("leadId");
			String callBackUrl = jsonObj.getString("callBackUrl");
			String discountRate = jsonObj.getString("discountRate");
			String divisionCode = jsonObj.getString("divisionCode");
			String sourceSystem = jsonObj.getString("sourceSystem");
			appentity.setStatus("Pending");
			appentity.setProductType(productType);
			appentity.setQuoteId(quoteId);
			appentity.setCallBackUrl(callBackUrl);
			appentity.setProductCode(productCode);
			appentity.setLeadId(leadId);
			appentity.setRequest_payload(requestDet);
			appentity.setSourceSystem(sourceSystem);
			appentity.setDiscountRate(discountRate);
			appentity.setDivisionCode(divisionCode);
			java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());
			appentity.setRequested_date(sqlDate);
			Long id = approvalRepo.save(appentity).getAproval_reqid();
			requestDet = requestDet + SEGGREGATION_VALUE + id;
		} catch (JSONException e) {
			logger.error("Error in Policy Approval Save - >{}", e.getMessage());
			e.printStackTrace();
		}

		logger.info("approval request end..");
		return requestDet;
	}

	public String getReceiptNo(RenewalHistory policyRenewal) {
		String response = "";
		try {
			PaymentRequestURLGenerate paymentHis = paymentRepo.findByAllleadIdRenewal(policyRenewal.getLeadId());
			String[] policyInfo = policyRenewal.getProposalNumber().split("/");
			if (paymentHis != null) {
				PaymentRecipt findPayment = payReceipt.getAllquoteId(paymentHis.getQuoteId());
				JSONObject processReceiptEtt = new JSONObject();
				JSONObject processReceipt = new JSONObject();
				processReceipt.put("tranId", findPayment.getTranId());
				processReceipt.put("bankName", findPayment.getCardType());
				processReceipt.put("cardNo", findPayment.getCardNo());
				processReceipt.put("merchantId", findPayment.getCardNo());
				processReceipt.put("receiptAmt", paymentHis.getReceiptAmount());
				processReceipt.put("multiPolicyYN", paymentHis.getAddOnProductYN());
				processReceipt.put("cardType", findPayment.getCardType());
				processReceipt.put("custId", policyRenewal.getCurrentCustId());
				processReceipt.put("intMdryCode", policyRenewal.getIntermediaryCode());
				processReceipt.put("divnCode", policyInfo[1]);
				processReceipt.put("ffCode", policyRenewal.getFfCode());
				processReceipt.put("proposalNumber", "");
				processReceiptEtt.put("instantBuyInfo", processReceipt);
				processReceiptEtt.put("paymentType", "insta");
				processReceiptEtt.put("quoteId", paymentHis.getQuoteId());
				String paymentHisSave = servicePaymentHistSave(processReceiptEtt.toString(), paymentHis.getQuoteId(),
						paymentHis);
				if (StringUtils.isNotBlank(paymentHisSave)) {
					purchaseSrv.receivePaymentproposal(paymentHisSave);
					response = "Success";
				} else {
					logger.info("Error While Saving Payment ");
					response = "Failure";
				}
			} else {
				logger.info("Error While Fetch the Payment Request Details");
			}
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Setting payment details error {}", e.getMessage());
		}
		return response;
	}

	public void getPolicyApproval(RenewalHistory policyRenewal) {
		try {
			PaymentRequestURLGenerate paymentHis = paymentRepo.findByAllleadIdRenewal(policyRenewal.getLeadId());
			String[] policyInfo = policyRenewal.getProposalNumber().split("/");
			if (paymentHis != null) {
				PaymentHistory checkReceipt = paymentHisRepo.findByquoteIdAll(paymentHis.getQuoteId());
				PaymentRecipt findPayment = payReceipt.getAllquoteId(paymentHis.getQuoteId());
				JSONObject renewalRequest = new JSONObject(policyRenewal.getRequestPayload());
				JSONObject processReceiptEtt = new JSONObject();
				JSONObject processReceipt = new JSONObject();
				JSONObject disCountDetails = new JSONObject();
				JSONArray disCount = new JSONArray();
				RenewalDiscountOfficeCode officeCodeAndDiscount = renewalDiscount.getOfficecodeDiscounts(policyInfo[1],
						policyRenewal.getProductCode());
				if (officeCodeAndDiscount != null && StringUtils.isNotBlank(officeCodeAndDiscount.getDiscountRate())) {
					disCountDetails.put("discountCode", officeCodeAndDiscount.getDiscountCode().trim());
					disCountDetails.put("discountRate", officeCodeAndDiscount.getDiscountRate().trim());
					processReceiptEtt.put("discountRate", officeCodeAndDiscount.getDiscountRate().trim());
				} else {
					disCountDetails.put("discountRate", "");
					disCountDetails.put("discountCode", "");
					processReceiptEtt.put("discountRate", "");
				}
				disCount.put(disCountDetails);
				processReceiptEtt.put("divisionCode", policyInfo[1]);
				processReceiptEtt.put("callBackUrl", policyRenewal.getCallBackUrl());
				processReceiptEtt.put("productCode", "");
				processReceiptEtt.put("sourceSystem", policyRenewal.getSourceSystem());
				processReceiptEtt.put("productType", "isRenewal");
				processReceiptEtt.put("quoteId", policyRenewal.getQuoteId());
				processReceiptEtt.put("leadId", policyRenewal.getLeadId());
				processReceipt.put("additionalDiscount", disCount);
				processReceipt.put("tranId", findPayment.getTranId());
				processReceipt.put("approvPolicySysId", "");
				processReceipt.put("errorDesc", "");
				processReceipt.put("apprUid", "PORTAL");
				processReceipt.put("cardType", findPayment.getCardType());
				processReceipt.put("approvPolicyNo", "");
				processReceipt.put("bankName", findPayment.getCardType());
				processReceipt.put("cardNo", findPayment.getTranId());
				processReceipt.put("proposalNo", policyRenewal.getProposalNumber());
				processReceipt.put("cardValid", "");
				processReceipt.put("merchantId", findPayment.getTranId());
				processReceipt.put("createdBy", renewalRequest.get("createdBy"));
				processReceipt.put("policySysId", policyRenewal.getCurrentSysId());
				processReceipt.put("acntYear", "");
				processReceipt.put("receiptAmt", paymentHis.getReceiptAmount());
				processReceipt.put("receiptDocNo", checkReceipt.getReceipt_no());
				processReceipt.put("pmtInitDate", renewalRequest.get("pmtInitDate"));
				processReceipt.put("pmtRecvdDate", renewalRequest.get("pmtRecvdDate"));
				processReceiptEtt.put("objPolicyApprovalETT", processReceipt);
				String approvalHisSave = serviceApprovalHistSave(processReceiptEtt.toString());
				if (StringUtils.isNotBlank(approvalHisSave)) {
					kafkaProducer.sendMessage(approvalHisSave);
				} else {
					logger.info("Error While Saving Payment ");
				}
			} else {
				logger.info("Error While Fetch the Payment Request Details");
			}
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("Setting Approval data Error {}", e.getMessage());
		}
	}

	public void shareVendor(RenewalHistory renewal, String finalRes) {
		JSONObject shareRes = new JSONObject();
		shareRes.put("LeadId", renewal.getLeadId());
		shareRes.put("quoteId", renewal.getQuoteId());
		shareRes.put("ProposalNo", renewal.getProposalNumber());
		shareRes.put("ErrorDes", renewal.getErr_description());
		shareRes.put("Error", finalRes);
		shareRes.put("PolicyNo", renewal.getCurrentPolicyNo());
		String callbackResponse = updateCoreResponseToVendor(shareRes.toString(), renewal.getCallBackUrl(),
				renewal.getSourceSystem());
		RenewalHistory renewalDTO = renewalRepo.getReferenceById(Long.parseLong(renewal.getLeadId()));
		renewalDTO.setSendCoreResVendor(shareRes.toString());
		if (callbackResponse != null)
			renewalDTO.setReceiveVendorRes(callbackResponse);
		renewalRepo.save(renewalDTO);
	}

	public String updateCoreResponseToVendor(String responseString, String callBackUrl, String sourceSystem) {
		ResponseEntity<String> respObj = null;
		try {

			HttpHeaders coreheaders = new HttpHeaders();
			coreheaders.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
			coreheaders.set("Content-Type", "application/json");
			if (StringUtils.isNotBlank(sourceSystem) && sourceSystem.equals("STAR_RENEWAL")) {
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

	public String serviceHistSave(String requestDet) throws JSONException {

		logger.info("proposal request started..");
		try {
			ProposalHistory entity = new ProposalHistory();
			JSONObject jsonObj = new JSONObject(requestDet);
			String productCode = jsonObj.getString("productCode");
			String productType = jsonObj.getString("productType");
			String quoteId = jsonObj.getString("quoteId");
			String leadId = "";
			String sourceSystem = "";
			String callBackUrl = jsonObj.getString("callBackUrl");
			JSONObject objETT = jsonObj.getJSONObject("objPolicyEntryETT");
			String ckycYN = objETT.getString("ckycYN");
			String ckycNumber = objETT.getString("ckycNumber");
			String mobileNo = objETT.getString("mobileNo");
			String mailId = objETT.getString("mailId");
			String insuredDob = objETT.getString(AppConstants.CKYC_DOB);
			JSONArray riskArr = objETT.getJSONArray("riskInfo");
			PaymentHistory history = paymentHisRepo.findByquoteId(quoteId);
			if (history != null) {
				logger.info("CustId {} and QuoteID {}", history.getCustid(), quoteId);
				objETT.put("custId", history.getCustid());
			}
			if (jsonObj.has("sourceSystem")) {
				sourceSystem = jsonObj.getString("sourceSystem");
			}
			if (StringUtils.isNotBlank(sourceSystem) && sourceSystem.equals("STAR_RENEWAL")) {
				leadId = jsonObj.getString("leadId");
			} else
				leadId = "999";
			List<DocumentDetails> docList = new ArrayList<>();
			for (Object obj : riskArr) {
				JSONObject innerObj = (JSONObject) obj;
				JSONArray docArray = innerObj.getJSONArray("docList");
				for (int i = 0; i < docArray.length(); i++) {
					DocumentDetails docDetails = new DocumentDetails();
					JSONObject docObject = docArray.getJSONObject(i);
					String strDoc = docObject.keys().next();
					docDetails.setInsuredName(innerObj.getString("insuredName"));
					docDetails.setInsRelation(innerObj.getString("insRelation"));
					docDetails.setDateOfBirth(innerObj.getString("dateOfBirth"));
					docDetails.setInsGender(innerObj.getString("insGender"));
					docDetails.setQuoteId(quoteId);
					docDetails.setDocType(strDoc);
					docDetails.setDocName(docObject.getString(strDoc));
					docList.add(docDetails);
				}
			}
			if (!docList.isEmpty())
				entity.setDocStatus(1);
			else {
				entity.setDocStatus(0);
			}
			entity.setProductcode(productCode);
			entity.setStatus("Pending");
			entity.setCallBackUrl(callBackUrl);
			entity.setProductType(productType);
			entity.setQuoteId(quoteId);
			entity.setRequest_payload(jsonObj.toString());
			entity.setCkycYN(ckycYN);
			entity.setCkycNumber(ckycNumber);
			entity.setDocCount(docList.size());
			entity.setSourceSystem(sourceSystem);
			entity.setMobileNo(mobileNo);
			entity.setMailId(mailId);
			entity.setLeadId(leadId);
			entity.setInsuredDob(insuredDob);
			java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());
			if (ckycYN != null && ckycYN.equals("N")) {
				JSONObject propCkyc = objETT.getJSONObject("ckycDetails");
				PropCkycDetails ckyc = new PropCkycDetails();
				ckyc.setCkycDetails(propCkyc.toString());
				ckyc.setCreatedDate(sqlDate);
				ckyc.setModifiedDate(sqlDate);
				entity.setCkycData(ckyc);
			} else if (ckycYN != null && ckycYN.equals("Y")) {
				entity.setCkycNumber(ckycNumber);
				PropCkycDetails ckyc = new PropCkycDetails();
				ckyc.setCreatedDate(sqlDate);
				ckyc.setModifiedDate(sqlDate);
				entity.setCkycData(ckyc);
			}
			entity.setRequested_date(sqlDate);
			entity.setDocDetails(docList);
			Long id = repo.save(entity).getId();
			requestDet = requestDet + SEGGREGATION_VALUE + id;
		} catch (JSONException e) {
			logger.error("Error in serviceHistSave {}", e.getMessage());
			requestDet = requestDet + SEGGREGATION_VALUE + "Failed" + SEGGREGATION_VALUE + e.getMessage();
		}
		logger.info("proposal request end..");
		return requestDet;
	}

	public void setProposalData(RenewalHistory renewalStatus, String apiRemarks) {
		try {
			logger.info("Setting Value for Proposal Starts");
			ProposalCoreResDet proresbean = new ProposalCoreResDet();
			proresbean.setServiceType("RENEWAL");
			proresbean.setCode("200");
			if (null != renewalStatus && null != renewalStatus.getProposalNumber()) {
				proresbean.setPolsysId("");
				proresbean.setProposalNumber(renewalStatus.getProposalNumber());
				proresbean.setGrossPremium("");
				proresbean.setServiceTax("");
				proresbean.setTotalPremium("");
				proresbean.setStampduty("");
				proresbean.setCustId(renewalStatus.getCurrentCustId());
				proresbean.setDescription(apiRemarks);
				proresbean.setInstallmentPremium("");
				proresbean.setInstallmentGrossPremium("");
				proresbean.setInstallmentPremiumTax("");
			}
			if (null != renewalStatus) {
				proresbean.setLeadId(renewalStatus.getLeadId());
				proresbean.setQuoteId(renewalStatus.getQuoteId());
				proresbean.setApiRemarks(apiRemarks);
				JSONObject jsonObj = new JSONObject(proresbean);
				String callbackResponse = null;
				if (renewalStatus.getSourceSystem().equalsIgnoreCase("STAR_RENEWAL")) {
					callbackResponse = updateCoreResponseToVendor(jsonObj.toString(), renewalStatus.getCallBackUrl(),
							renewalStatus.getSourceSystem());
				}
				RenewalHistory proposalDTO = renewalRepo.getReferenceById(renewalStatus.getId());
				proposalDTO.setId(renewalStatus.getId());
				proposalDTO.setSendCoreResVendor(jsonObj.toString());
				proposalDTO.setReceiveVendorRes(callbackResponse);
				renewalRepo.save(proposalDTO);
			}

			logger.info("Setting Value for Proposal Ends");
		} catch (NumberFormatException e) {
			logger.error("NumberFormatException in setProposalData - > {}", e.getMessage());
			e.printStackTrace();
		}

	}
}