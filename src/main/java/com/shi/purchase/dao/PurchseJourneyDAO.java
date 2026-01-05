package com.shi.purchase.dao;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.math.BigInteger;
import java.net.HttpURLConnection;
import java.net.SocketException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.FieldPosition;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.persistence.NonUniqueResultException;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.soap.SOAPMessage;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.XML;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shi.purchase.bancs.util.PIIDecryption;
import com.shi.purchase.bancs.util.PIIEncryption;
import com.shi.purchase.controller.AppConstants;
import com.shi.purchase.controller.KafkaProducer;
import com.shi.purchase.model.document.DocumentDetails;
import com.shi.purchase.model.document.DocumentMaster;
import com.shi.purchase.model.entity.ApprovalHistory;
import com.shi.purchase.model.entity.ErrorStatus;
import com.shi.purchase.model.entity.KafkaRetryMaster;
import com.shi.purchase.model.entity.NSTPBatchChild;
import com.shi.purchase.model.entity.NSTPBatchMaster;
import com.shi.purchase.model.entity.NstpScenarioMaster;
import com.shi.purchase.model.entity.PaymentHistory;
import com.shi.purchase.model.entity.PaymentRequestURLGenerate;
import com.shi.purchase.model.entity.ProductSchemeMaster;
import com.shi.purchase.model.entity.PropCkycDetails;
import com.shi.purchase.model.entity.PropCkycDocDetails;
import com.shi.purchase.model.entity.ProposalHistory;
import com.shi.purchase.model.entity.UpdateProposals;
import com.shi.purchase.model.response.ProposalCoreResDet;
import com.shi.purchase.repo.ApprovalRepo;
import com.shi.purchase.repo.CkycDocRepo;
import com.shi.purchase.repo.CkycRepo;
import com.shi.purchase.repo.DocumentMasterRepo;
import com.shi.purchase.repo.DocumentRepo;
import com.shi.purchase.repo.ErrorStatusRepo;
import com.shi.purchase.repo.KafkaRetryMasterRepo;
import com.shi.purchase.repo.NSTPStatusDetailsRepo;
import com.shi.purchase.repo.NSTPStatusMasterRepo;
import com.shi.purchase.repo.NstpScenarioMasterRepo;
import com.shi.purchase.repo.PayURLRepo;
import com.shi.purchase.repo.PaymentRepo;
import com.shi.purchase.repo.ProductScenarioMasterRepo;
import com.shi.purchase.repo.ProposalRepo;
import com.shi.purchase.repo.RetryCountRepo;
import com.shi.purchase.repo.UpdateProposalRepo;
import com.shi.purchase.service.PurchaseJourneyService;
import com.shi.purchase.utility.PurchaseUtility;

@Component
public class PurchseJourneyDAO {

	private static final Logger logger = LoggerFactory.getLogger(PurchseJourneyDAO.class);

	private static final String API_STATUS = "Pending";
	private static final String CONTENT_TYPE_HEADER = "Content-Type";
	private static final String SEGGREGATION_VALUE = "~###~";
	@Autowired
	ProposalRepo repo;

	@Autowired
	PaymentRepo payrepo;

	@Autowired
	RetryCountRepo retryrepo;

	@Autowired
	ApprovalRepo approvalrepo;

//	@Autowired
//	VendorCallbackResponseRepo vendorrepo;

	@Autowired
	CkycRepo ckycRepo;

	@Autowired
	CkycDocRepo ckycDocRepo;

	@Autowired
	PayURLRepo urlRepo;

	@Autowired
	RestTemplate restTemplate;

	@Autowired
	DocumentRepo docrepo;

	@Autowired
	NSTPStatusMasterRepo nstpstatusmasterRepo;

	@Autowired
	NSTPStatusDetailsRepo nstpstatuschildRepo;

	@Autowired
	DocumentMasterRepo masterRepo;

	@Autowired
	ProductScenarioMasterRepo productScenarioRepo;

	@Autowired
	NstpScenarioMasterRepo nstpMasterRepo;

	@Autowired
	KafkaRetryMasterRepo kafkaRetryRepo;

	@Autowired
	ErrorStatusRepo errorStatusRepo;

	@Autowired
	PurchaseJourneyService purchaseService;
	
	@Autowired
	private PIIEncryption piiEncryption;

	@Value("${shi.purchase.env}")
	private String currentEnv;

	@Value("${campspay.header.key}")
	private String headerkey;

	@Value("${camspay.key}")
	private String camsPaySecret;

	@Value("${camspay.iv}")
	private String camsPayIv;

	@Value("${camspay.enkey}")
	private String camsPayDecrptingKey;

	@Value("${shi.payment.camspay_encription}")
	private String camspayEncriptUrl;

	@Value("${shi.purchase.core.api-url}")
	private String coreApiUrl;

	@Value("${shi.purchase.nstp-url}")
	private String nstpUrl;

	@Value("${shi.purchase.nstp.smart-url}")
	private String smartnstp;

	private KafkaProducer kafkaProducer;

	public PurchseJourneyDAO(KafkaProducer kafkaProducer) {
		this.kafkaProducer = kafkaProducer;

	}

	@Autowired
	private PurchaseUtility purchaseUtility;

	@Autowired
	private PurchaseJourneyService purchaseSer;

	@Autowired
	private UpdateProposalRepo updateRepo;

	@Value("${shi.purchase.updateProposal-url}")
	private String updateProposalUrl;

	@Value("${shi.purchase.updatePeriod-url}")
	private String updatePeriodUrl;

	public String serviceHistSave(String requestDet) {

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
			PaymentHistory history = getPaymentHistoryByQuoteId(quoteId);
			if (history != null) {
				logger.info("CustId {} and QuoteID {}", history.getCustid(), quoteId);
				objETT.put("custId", history.getCustid());
			}

			if (jsonObj.has("sourceSystem")) {
				sourceSystem = jsonObj.getString("sourceSystem");
			}
			if (StringUtils.isNotEmpty(sourceSystem) && sourceSystem.equals("STAR_PURCHASE")) {
				leadId = String.valueOf(jsonObj.getLong("leadId"));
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
			
			ObjectNode requestData = null;

			try {
				requestData = piiEncryption.getGenerateProposalClientRequestEncrptData(jsonObj.toString());
			} catch (Exception e) {
				logger.error("Error generating encrypted request data :: {} :: {}", e.getMessage(), e.getStackTrace());
			}

			if (requestData != null) {
				entity.setRequest_payload(requestData.toString());
			} else {
				entity.setRequest_payload(null);
			}
			
			entity.setProductcode(productCode);
			entity.setStatus(API_STATUS);
			entity.setCallBackUrl(callBackUrl);
			entity.setProductType(productType);
			entity.setQuoteId(quoteId);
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
		}
		logger.info("proposal request end..");
		return requestDet;
	}

	public boolean getCkycDocStatus(ProposalHistory proposalHist, PropCkycDetails ckycDetails) {
		// Insert CKYC DOC
		boolean failureStatus = false;
		try {
			logger.info("Checking CKYC DOC Status ! ! !");
			java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());
			JSONObject ckycObj = new JSONObject(ckycDetails.getCkycDetails());
			JSONObject ckycImageObject = ckycObj.getJSONObject("requestData").getJSONObject("imageDetails");
			JSONArray ckycImageArray = ckycImageObject.getJSONArray("images");
			Iterator<Object> iterator = ckycImageArray.iterator();
			while (iterator.hasNext()) {
				PropCkycDocDetails ckycDocDetails = new PropCkycDocDetails();
				JSONObject item = (JSONObject) iterator.next();
				String fileName = item.getString("docId");
				String s3File;
				ckycDocDetails.setCkycRefId(proposalHist.getCkycData().getCkycId());
				ckycDocDetails.setPropReqId(String.valueOf(proposalHist.getId()));
				ckycDocDetails.setDocCode(item.getString("docCode"));
				ckycDocDetails.setQuoteId(proposalHist.getQuoteId());
				ckycDocDetails.setS3FileName(fileName);
				ckycDocDetails.setStatus(0);
				ckycDocDetails.setCreatedDate(sqlDate);
				s3File = purchaseUtility.getFileFromS3(fileName, proposalHist.getSourceSystem());
				Long ckycDocReqId = saveCkycDoc(ckycDocDetails);

				PropCkycDocDetails alfrecoObj = new PropCkycDocDetails();

//					alfrecoObj = purchaseUtility.uploadToAlfresco(s3File, fileName, ckycDocReqId);
				alfrecoObj = purchaseUtility.uploadToDmsNew(s3File, fileName, ckycDocReqId);

				if (null == alfrecoObj.getRemarks() || alfrecoObj.getRemarks().equalsIgnoreCase("FAILURE")) {
					failureStatus = true;
				} else {

					// Update

					item.put("docId", alfrecoObj.getAlfrescoFileName());
					ckycDetails.setCkycAlfDetails(ckycObj.toString());
					updateCkycDet(ckycDetails);

				}
				saveCkycDoc(alfrecoObj);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return failureStatus;
	}

	public Long saveCkycDoc(PropCkycDocDetails docDetails) {
		return ckycDocRepo.save(docDetails).getCkycReqId();
	}

	public PropCkycDocDetails getCkycDocDetailsById(String docId) {
		Long id = Long.parseLong(docId);
		return ckycDocRepo.getReferenceById(id);
	}

	public ProposalHistory getRequestDet(String reqid) {
		Long id = Long.parseLong(reqid);

		return repo.getReferenceById(id);
	}

	public ProposalHistory updateDet(ProposalHistory entity) {
		return repo.save(entity);
	}

	public ErrorStatus updateErrorDet(ErrorStatus entity) {
		return errorStatusRepo.save(entity);
	}

	public ProposalHistory getProposalBypropNumber(String propNumber, String sourceSystem) {
		return repo.findAllProposalNumber(propNumber, sourceSystem);
	}

	public ProposalHistory getLeadID(String leadId) {
		return repo.findAllleadId(leadId);
	}

	public ProposalHistory getProposalByquoteId(String propNumber) {
		return repo.getquoteId(propNumber);
	}

	public DocumentDetails getDocDetailsById(String docId) {
		Long id = Long.parseLong(docId);
		return docrepo.getReferenceById(id);
	}

	public DocumentDetails updateDocDetails(DocumentDetails docEntity) {
		return docrepo.save(docEntity);
	}

	public ProductSchemeMaster getCoreProductScenario(String scheme, int status, String productCode) {
		return productScenarioRepo.findAllBysourceSchemeDescAndStatusAndProduct(scheme, status, productCode);
	}

	public String servicePaymentHistSave(String requestDet, String quoteno, PaymentRequestURLGenerate transbean) {
		logger.info("payment request started..");
		try {
			PaymentHistory payentity = new PaymentHistory();
			String productCode = transbean.getProductCode();
			String productType = transbean.getProductType();
			String quoteId = quoteno;
			String callBackUrl = transbean.getCallBackUrl();
			payentity.setStatus(API_STATUS);
			payentity.setCallBackUrl(callBackUrl);
			payentity.setProductType(productType);
			payentity.setQuoteId(quoteId);
			payentity.setProductCode(productCode);
			payentity.setRequest_payload(requestDet);
			java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());
			payentity.setRequested_date(sqlDate);
			payentity.setQuotno(quoteno);
			Long id = payrepo.save(payentity).getPay_reqid();
			requestDet = requestDet + SEGGREGATION_VALUE + id;
		} catch (Exception e) {
			logger.error("Error in servicePaymentHistSave {}", e.getMessage());
			e.printStackTrace();

		}
		logger.info("payment request end..");
		return requestDet;
	}

	public PaymentHistory getPaymentRequestDet(String reqid) {
		long id = Long.parseLong(reqid);

		return payrepo.getReferenceById(id);
	}

	public PaymentHistory getPaymentHistoryByQuoteId(String quoteId) {
		return payrepo.findByquoteId(quoteId);
	}

	public PaymentHistory updatePaymentDet(PaymentHistory entity) {
		return payrepo.save(entity);
	}

	public String serviceApprovalHistSave(String requestDet) {
		logger.info("Approval request service started..");
		ApprovalHistory appentity = new ApprovalHistory();
		JSONObject jsonObj = new JSONObject(requestDet);
		String productCode = jsonObj.getString("productCode");
		String productType = jsonObj.getString("productType");
		String quoteId = jsonObj.getString("quoteId");
		String leadId = jsonObj.getString("leadId");
		String callBackUrl = jsonObj.getString("callBackUrl");
		String sourceSystem = jsonObj.getString("sourceSystem");
		String discountRate = jsonObj.getString("discountRate");
		String divisionCode = jsonObj.getString("divisionCode");
		appentity.setStatus(API_STATUS);
		appentity.setProductType(productType);
		appentity.setQuoteId(quoteId);
		appentity.setCallBackUrl(callBackUrl);
		appentity.setProductCode(productCode);
		appentity.setLeadId(leadId);
		appentity.setSourceSystem(sourceSystem);
		appentity.setRequest_payload(requestDet);
		appentity.setDiscountRate(discountRate);
		appentity.setDivisionCode(divisionCode);
		java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());
		appentity.setRequested_date(sqlDate);
		Long id = approvalrepo.save(appentity).getAproval_reqid();
		requestDet = requestDet + SEGGREGATION_VALUE + id;

		logger.info("approval request end..");
		return requestDet;
	}

	public ApprovalHistory getApprovalRequestDet(String reqid) {
		long id = Long.parseLong(reqid);
		return approvalrepo.getReferenceById(id);
	}

	public ErrorStatus getErrorStatusByLeadID(String leadId) {
		return errorStatusRepo.getByLeadID(leadId);
	}

	public PropCkycDetails getCkycDet(String ckycId) {
		long id = Long.parseLong(ckycId);
		return ckycRepo.getReferenceById(id);
	}

	public ApprovalHistory updateApprovalDet(ApprovalHistory entity) {
		return approvalrepo.save(entity);
	}

	public PropCkycDetails updateCkycDet(PropCkycDetails entity) {
		return ckycRepo.save(entity);
	}

	public String savepayurlandgetId(PaymentRequestURLGenerate paybean) {
		java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());
		paybean.setRequestedDate(sqlDate);
		Long idval = urlRepo.save(paybean).getReqid();
		return idval.toString();
	}

	public PaymentRequestURLGenerate getUrlDetailsById(String trnxId) {
		long transId = Long.parseLong(trnxId);
		return urlRepo.getReferenceById(transId);
	}

	public PaymentRequestURLGenerate getUrlDetailsByQuoteId(String quoteId) {
		PaymentRequestURLGenerate urlEntity = new PaymentRequestURLGenerate();
		try {
			urlEntity = urlRepo.findByAllquoteId(quoteId);
		} catch (NonUniqueResultException ex) {
			throw new NonUniqueResultException(ex.getMessage());
		}
		return urlEntity;
	}

	public PaymentRequestURLGenerate getUrlDetailspropsalNumber(String quoteId) {
		PaymentRequestURLGenerate urlEntity = new PaymentRequestURLGenerate();
		try {
			urlEntity = urlRepo.getAllquoteId(quoteId);
		} catch (NonUniqueResultException ex) {
			throw new NonUniqueResultException(ex.getMessage());
		}
		return urlEntity;
	}

	public DocumentMaster getDocKeyByType(String docType) {
		return masterRepo.findAllBydocType(docType);
	}

	public String getAfter30min() {
		Calendar date = Calendar.getInstance();
		long timeInSecs = date.getTimeInMillis();
		Date afterAdding30Mins = new Date(timeInSecs + (30 * 60 * 1000));
		StringBuffer stringBuffer = new StringBuffer();
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		StringBuffer datetime = simpleDateFormat.format(afterAdding30Mins, stringBuffer, new FieldPosition(0));
		return datetime.toString();
	}

	public String payByLinkEncrypt(String strToEncrypt) {
		try {
			logger.info("Ecryption Utils Method Start");
			byte[] iv = camsPayIv.getBytes();
			IvParameterSpec ivspec = new IvParameterSpec(iv);
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			byte[] encodedhash = digest.digest(camsPaySecret.getBytes(StandardCharsets.UTF_8));
			BigInteger number = new BigInteger(1, encodedhash);
			StringBuilder hexString = new StringBuilder(number.toString(16));
			while (hexString.length() < 32) {
				hexString.insert(0, '0');
			}
			SecretKeySpec secretKey = new SecretKeySpec(hexString.toString().substring(0, 32).getBytes(), "AES");
			Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
			cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivspec);
			String encryptedStr = Base64.getEncoder()
					.encodeToString(cipher.doFinal(strToEncrypt.getBytes(StandardCharsets.UTF_8)));
			encryptedStr = encryptedStr.replace("+", "-");
			encryptedStr = encryptedStr.replace("/", "_");
			logger.info("Ecryption Utils Method End");
			return encryptedStr;
		} catch (Exception e) {
			logger.error("Utils Error while encrypting :: {}", e.toString());
			return e.getMessage();
		}
	}

	public String payByLinkDecrypt(String strToDecrypt, String type) {
		try {
			logger.info("Decryption Utils Method Start");
			String encText = "";
			encText = strToDecrypt;
			encText = encText.replace("-", "+");
			encText = encText.replace("_", "/");
			byte[] iv = camsPayIv.getBytes();
			IvParameterSpec ivspec = new IvParameterSpec(iv);
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			byte[] encodedhash;
			logger.info("Process Type {}", type);
			if (type != null && type.equalsIgnoreCase("Callback")) {
				encodedhash = digest.digest(camsPayDecrptingKey.getBytes(StandardCharsets.UTF_8));
			} else {
				encodedhash = digest.digest(camsPaySecret.getBytes(StandardCharsets.UTF_8));
			}
			BigInteger number = new BigInteger(1, encodedhash);
			StringBuilder hexString = new StringBuilder(number.toString(16));
			while (hexString.length() < 32) {
				hexString.insert(0, '0');
			}
			SecretKeySpec secretKey = new SecretKeySpec(hexString.toString().substring(0, 32).getBytes(), "AES");
			Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5PADDING");
			cipher.init(Cipher.DECRYPT_MODE, secretKey, ivspec);
			logger.info("Decryption Utils Method End");
			return new String(cipher.doFinal(Base64.getDecoder().decode(encText)));
		} catch (Exception e) {
			logger.error("Utils Error while decrypting :: {}", e.toString());
			return e.getMessage();
		}

	}

	public ApprovalHistory getProposerNumber(String proposarNumber) {
		return approvalrepo.findBypropnumber(proposarNumber);
	}

	public ApprovalHistory getApprovalLeadId(String leadId) {
		return approvalrepo.findAllleadId(leadId);
	}

	public String nstpStatusAdhoc(String proposalNumber) {
		try {
			logger.info("NSTP Batch Starts - >{}", new Date());
			ApprovalHistory proposarNumber = getProposerNumber(proposalNumber);
			NSTPBatchMaster nstpmaster = new NSTPBatchMaster();
			java.sql.Date createdDate = new java.sql.Date(new java.util.Date().getTime());
			nstpmaster.setCreated_date(createdDate);
			Long masterId = nstpstatusmasterRepo.save(nstpmaster).getBatch_id();
			if (proposarNumber != null) {
				logger.info(String.format("Bean in Loop %s", proposarNumber));
				getNSTPStaus(proposarNumber.getProp_number(), masterId, proposarNumber);
			}
			java.sql.Date updatedDate = new java.sql.Date(new java.util.Date().getTime());
			nstpmaster = nstpstatusmasterRepo.getReferenceById(masterId);
			nstpmaster.setUpdated_date(updatedDate);
			nstpstatusmasterRepo.save(nstpmaster);
			logger.info("NSTP Batch Ends - >{}", new Date());
		} catch (Exception e) {
			logger.error("NSTP Batch Error - >{}", e.getMessage());
			e.printStackTrace();
		}
		return "NSTP Batch End";
	}

	public void nstpstatus() {

		try {
			logger.info("NSTP Batch Starts - >{}", new Date());
			List<ApprovalHistory> nstpLists = approvalrepo.findAllByisNstpAndNstpStatus("Y", API_STATUS);
			NSTPBatchMaster nstpmaster = new NSTPBatchMaster();
			java.sql.Date createdDate = new java.sql.Date(new java.util.Date().getTime());
			nstpmaster.setCreated_date(createdDate);
			nstpmaster.setRecord_count(nstpLists.size());

			Long masterId = nstpstatusmasterRepo.save(nstpmaster).getBatch_id();

			if (!nstpLists.isEmpty()) {
				nstpLists.parallelStream().forEach(approvenstpbean -> {
					logger.info(String.format("Bean in Loop %s", approvenstpbean));
					getNSTPStaus(approvenstpbean.getProp_number(), masterId, approvenstpbean);
				});

			}
			java.sql.Date updatedDate = new java.sql.Date(new java.util.Date().getTime());
			nstpmaster = nstpstatusmasterRepo.getReferenceById(masterId);
			nstpmaster.setUpdated_date(updatedDate);
			nstpstatusmasterRepo.save(nstpmaster);
			logger.info("NSTP Batch Ends - >{}", new Date());
		} catch (Exception e) {
			logger.error("NSTP Batch Error - >{}", e.getMessage());
			e.printStackTrace();
		}

	}

	public void nstpstatusLastTwoDays() {

		try {
			logger.info("NSTP Batch Starts - >{}", new Date());
			List<ApprovalHistory> nstpLists = approvalrepo.findAllByisNstpAndNstpStatusLastTwoDays();
			logger.info("NSTP Batch Start Record Size ={}", nstpLists.size());
			NSTPBatchMaster nstpmaster = new NSTPBatchMaster();
			java.sql.Date createdDate = new java.sql.Date(new java.util.Date().getTime());
			nstpmaster.setCreated_date(createdDate);
			nstpmaster.setRecord_count(nstpLists.size());
			Long masterId = nstpstatusmasterRepo.save(nstpmaster).getBatch_id();
			if (!nstpLists.isEmpty()) {
				nstpLists.parallelStream().forEach(approvenstpbean -> {
					logger.info(String.format("Bean in Loop %s", approvenstpbean));
					getNSTPStaus(approvenstpbean.getProp_number(), masterId, approvenstpbean);
				});

			}
			java.sql.Date updatedDate = new java.sql.Date(new java.util.Date().getTime());
			nstpmaster = nstpstatusmasterRepo.getReferenceById(masterId);
			nstpmaster.setUpdated_date(updatedDate);
			nstpstatusmasterRepo.save(nstpmaster);
			logger.info("NSTP Batch Ends - >{}", new Date());
		} catch (Exception e) {
			logger.error("NSTP Batch Error - >{}", e.getMessage());
			e.printStackTrace();
		}

	}

	public void getNSTPStaus(String refnumber, Long masterId, ApprovalHistory nstpbean) {

		try {
			logger.info("NSTP Start ---{}", new Date());
			nstpbean.setNstpStatus("In-Progress");
			updateApprovalDet(nstpbean);
			StringBuffer response = new StringBuffer();
			String responseStatus = "";
			java.sql.Date createdDate = new java.sql.Date(new java.util.Date().getTime());
			logger.info("Status Before NSTP Call ->{} for Proposal.No ->{} ", nstpbean.getErr_description(),
					nstpbean.getProp_number());

			String url = coreApiUrl + nstpUrl;

			NSTPBatchChild detailbean = new NSTPBatchChild();
			detailbean.setCreated_date(createdDate);
			detailbean.setBarch_master_id(masterId);
			detailbean.setPropNumber(refnumber);
			detailbean.setCallBackURL(url);

			try {
				URL obj = new URL(url);
				HttpURLConnection con = (HttpURLConnection) obj.openConnection();
				con.setRequestMethod("GET");
				con.setConnectTimeout(30000);
				con.setReadTimeout(30000);
				con.setRequestProperty(CONTENT_TYPE_HEADER, "text/xml");
				String urlParameters = "<?xml version=\"1.0\" encoding=\"utf-8\"?><soap:Envelope xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\"><soap:Body><GetNSTPStatus xmlns=\"http://starhealth.in/\"><PROPOSAL_NO>"
						+ refnumber + "</PROPOSAL_NO></GetNSTPStatus></soap:Body></soap:Envelope>";
				detailbean.setCore_req_payload(urlParameters);
				con.setDoOutput(true);
				DataOutputStream wr = new DataOutputStream(con.getOutputStream());
				wr.writeBytes(urlParameters);
				wr.flush();
				wr.close();
				responseStatus = con.getResponseMessage();
				logger.info("NSTP Core Resposnse {}", responseStatus);
				BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
				String inputLine;
				while ((inputLine = in.readLine()) != null) {
					response.append(inputLine);
				}
				in.close();
			} catch (SocketException se) {
				logger.error("SocketException in getNSTPSmart method - >{} ", se.getMessage());
				se.printStackTrace();
				nstpbean.setNstpStatus("NSTP");
				updateApprovalDet(nstpbean);
			}
			detailbean.setCore_resp_payload(response.toString());
			java.sql.Date updatedDate = new java.sql.Date(new java.util.Date().getTime());
			detailbean.setUpdated_date(updatedDate);
			logger.info("NSTP Response {}", response);

			nstpstatuschildRepo.save(detailbean).getBarch_child_id();

			if (responseStatus.equalsIgnoreCase("OK")) {
				DocumentBuilder builder;
				Document doc = null;

				builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
				InputSource src = new InputSource();
				src.setCharacterStream(new StringReader(response.toString()));

				doc = builder.parse(src);

				if (null != doc) {
					if (nstpbean.getErr_description().contains("Telesales Approval Required")) {
						String tvcStatus = doc.getElementsByTagName("TVC_STATUS").item(0).getTextContent();
						if (tvcStatus.contains("TVC Approve")) {
							String receiptNo = doc.getElementsByTagName("RECEIPT_DOC_NO").item(0).getTextContent();
							if (receiptNo != null && !"".equals(receiptNo)) {
								JSONObject receipt = new JSONObject(nstpbean.getRequest_payload());
								if (!receipt.getJSONObject("objPolicyApprovalETT").has("receiptDocNo") || ""
										.equals(receipt.getJSONObject("objPolicyApprovalETT").get("receiptDocNo"))) {
									receipt.getJSONObject("objPolicyApprovalETT").put("receiptDocNo", receiptNo);
								}
								kafkaProducer.sendMessage(
										receipt.toString() + SEGGREGATION_VALUE + nstpbean.getAproval_reqid());
							} else {
								kafkaProducer.sendMessage(nstpbean.getRequest_payload() + SEGGREGATION_VALUE
										+ nstpbean.getAproval_reqid());
							}
						} else {
							nstpbean.setNstpStatus("Pending");
							updateApprovalDet(nstpbean);
						}
						logger.info("TVC Status after NSTP Call ->{} for Proposal.No ->{}", tvcStatus, refnumber);
					} else {
						String errorStatus = doc.getElementsByTagName("ERR_DESC").item(0).getTextContent();
						if (!errorStatus.equals("") || errorStatus.equalsIgnoreCase(API_STATUS)) {
							nstpbean.setNstpStatus("Pending");
							updateApprovalDet(nstpbean);
							logger.info("Error Status {} .Get nstp status from premia API {}", errorStatus, refnumber);

						} else {
							NodeList nodeList = doc.getElementsByTagName("InsuredDetails").item(0).getChildNodes();
							logger.info("NodeList Size  {}", nodeList.getLength());
							HashMap<String, String> map = new HashMap<>();

							for (int i = 0; i < nodeList.getLength(); i++) {
								String status = doc.getElementsByTagName("MedicalStatus").item(i).getTextContent();
								if (!status.equalsIgnoreCase(""))
									map.put(status, "" + i);
							}
							if (map.containsKey("Approved")) {
								kafkaProducer.sendMessage(nstpbean.getRequest_payload() + SEGGREGATION_VALUE
										+ nstpbean.getAproval_reqid());
							} else {
								nstpbean.setNstpStatus("Pending");
								updateApprovalDet(nstpbean);
								logger.info("Contains Key is {}", map);
							}
						}
					}

				}
			} else {
				logger.error("Unable to get nstp status from premia API {}", refnumber);
			}
		} catch (DOMException | IOException | ParserConfigurationException | SAXException e) {
			nstpbean.setNstpStatus("Pending");
			updateApprovalDet(nstpbean);
			logger.error("Error in getNSTPStaus method - >{} ", e.getMessage());
			e.printStackTrace();
		}

		logger.info("NSTP Ends ---{}", new Date());

	}

	public String saveCkycMasterData() {
		return "";
	}

	public void publishPayment(Long trxnId, JSONObject responseJson, String quoteNo) {
		try {
			PaymentRequestURLGenerate transbean = urlRepo.getReferenceById(trxnId);
			logger.info("Insta Payment transaction request {}", transbean);
			String camspayrefnumber = responseJson.getString("camspayrefno");
			JSONObject childreq = (JSONObject) responseJson.get("req");
			Long mobileno = childreq.getLong("mobile");
			logger.info("Trxnid {} Mobile No {}", trxnId, mobileno);

			JSONObject jsonRequest = new JSONObject();
			jsonRequest.put("paymentType", "insta");
			JSONObject jsoninstaobj = new JSONObject();
			jsoninstaobj.put("firstName", transbean.getFirstName());
			jsoninstaobj.put("lastName", transbean.getLasttName());
			jsoninstaobj.put("dateOfBirth", transbean.getDateOfBirth());
			jsoninstaobj.put("mobileNo", transbean.getMobileNo());
			jsoninstaobj.put("email", transbean.getEmail());
			jsoninstaobj.put("address1", transbean.getAddress1());
			jsoninstaobj.put("address2", transbean.getAddress2());
			jsoninstaobj.put("pincode", transbean.getPincode());
			jsoninstaobj.put("state", transbean.getState());
			jsoninstaobj.put("city", transbean.getCity());
			jsoninstaobj.put("district", transbean.getDistrict());
			jsoninstaobj.put("subDistrict", transbean.getSubDistrict());
			jsoninstaobj.put("intMdryCode", transbean.getIntMdryCode());
			jsoninstaobj.put("ffCode", transbean.getFfCode());
			jsoninstaobj.put("divnCode", transbean.getDivnCode());
			jsoninstaobj.put("pymtRecdDate", transbean.getPaymentReceivedDate());
			jsoninstaobj.put("tranId", camspayrefnumber);
			jsoninstaobj.put("cardNo", camspayrefnumber);
			jsoninstaobj.put("cardType", transbean.getCardType());
			jsoninstaobj.put("bankName", transbean.getBankName());
			jsoninstaobj.put("merchantId", transbean.getMerchantId() + "_" + camspayrefnumber);
			jsoninstaobj.put("createdBy", "Web_700002");
			jsoninstaobj.put("receiptAmt", transbean.getReceiptAmount());
			jsonRequest.put("instantBuyInfo", jsoninstaobj);
			logger.info("Insta Payment core system call request {}", transbean);
			String requestDetails = servicePaymentHistSave(jsonRequest.toString(), quoteNo, transbean);
			kafkaProducer.sendPayment(requestDetails);
		} catch (JSONException e) {
			logger.error("JSON Exception in Publish Payment {} ", e.getMessage());
			e.printStackTrace();
		} catch (InterruptedException e) {
			logger.error("InterruptedException  in Publish Payment {} ", e.getMessage());
			e.printStackTrace();
			Thread.currentThread().interrupt();

		}

	}

	public List<NstpScenarioMaster> checkNstpMaster(String scenarioDesc) {
		return nstpMasterRepo.findAllByscenarioDescLike(scenarioDesc);
	}

	public List<NstpScenarioMaster> checkNstpMasterSmart(String scenarioDesc) {
		return nstpMasterRepo.findAllByscenarioDesc(scenarioDesc);
	}

	public String checkPaymentStatus(String propReqId) {
		String paymentStatus = "";
		try {
			ProposalHistory proposalHistory = getRequestDet(propReqId);
			logger.info("Chekcing Payment Status for QuoteId -> {}", proposalHistory.getQuoteId());

			PaymentHistory paymentDetails = getPaymentHistoryByQuoteId(proposalHistory.getQuoteId());

			if (null != paymentDetails && paymentDetails.getErr_description().contains("Payment Details Captured")) {
				paymentStatus = "SUCCESS";
				logger.info("Payment Status Success for QuoteId -> {},Proceed for Proposal/Approval",
						proposalHistory.getQuoteId());
			} else {
				proposalHistory.setIsPaymentRetry("Y");
				updateDet(proposalHistory);
				logger.info("Retry Payment Call for QuoteId -> {}", proposalHistory.getQuoteId());

			}
		} catch (Exception e) {
			logger.error("Error in checkPaymentStatus - > {}", e.getMessage());
			e.printStackTrace();
		}
		return paymentStatus;
	}

	public List<KafkaRetryMaster> checkRetryKafkaMaster(String errDesc) {
		return kafkaRetryRepo.findAllByerrDescLike(errDesc);
	}

	public void kafkaRetryStatus() {

		try {
			logger.info("Policy Kafka Batch Starts - >{}", new Date());
			List<ApprovalHistory> kafkaLists = approvalrepo.findAllBykafkaRetryAndKafkaRetryStatus("Y", "Pending");
			if (!kafkaLists.isEmpty() && kafkaLists != null) {
				kafkaLists.forEach(approvekafkabean -> {
					logger.info(String.format("Policy Bean in Loop %s", approvekafkabean));
					String sourceSystem = approvekafkabean.getSourceSystem();
					if (sourceSystem != null && !sourceSystem.isEmpty()
							&& sourceSystem.equalsIgnoreCase("STAR_VENDOR_PURCHASE")) {
						kafkaProducer.sendVendorMessage(approvekafkabean.getRequest_payload() + SEGGREGATION_VALUE
								+ approvekafkabean.getAproval_reqid());
					} else {
						kafkaProducer.sendMessage(approvekafkabean.getRequest_payload() + SEGGREGATION_VALUE
								+ approvekafkabean.getAproval_reqid());
					}
				});
			}

			logger.info("Policy Kafka Batch Ends - >{}", new Date());
		} catch (Exception e) {
			logger.error("Policy Kafka Batch Error - >{}", e.getMessage());
			e.printStackTrace();
		}
	}

	public void kafkaRetryStatusPayment() {

		try {
			logger.info("Payment Kafka Batch Starts - >{}", new Date());
			List<PaymentHistory> kafkaLists = payrepo.findAllBykafkaRetryAndKafkaRetryStatus("Y", "Pending");
			if (!kafkaLists.isEmpty()) {
				kafkaLists.forEach(paymentkafkabean -> {
					logger.info(String.format("Payment Bean in Loop %s", paymentkafkabean));
					if (kafkaLists != null) {
						try {
							kafkaProducer.sendPayment(paymentkafkabean.getRequest_payload() + SEGGREGATION_VALUE
									+ paymentkafkabean.getPay_reqid());
						} catch (InterruptedException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
					}
				});
			}

			logger.info("Payment Kafka Batch Ends - >{}", new Date());
		} catch (Exception e) {
			logger.error("Payment Kafka Batch Error - >{}", e.getMessage());
			e.printStackTrace();
		}
	}

	public PaymentRequestURLGenerate findByAllleadIds(String leadId, String sourceSystem) {
		return urlRepo.findByAllleadId(leadId, sourceSystem);
	}

	public PaymentRequestURLGenerate findByAllQuoteId(String quoteId) {
		return urlRepo.findByAllquoteId(quoteId);
	}

	public void smartNSTP() {
		try {
			logger.info("Smart Health NSTP Batch Starts - >{}", new Date());
			List<ApprovalHistory> nstpLists = approvalrepo.findAllByisNstpAndNstpStatus("Y", "NSTP");
			if (!nstpLists.isEmpty()) {
				nstpLists.parallelStream().forEach(approvenstpbean -> {
					logger.info(String.format("Bean in Loop %s", approvenstpbean));
					getNSTPSmart(approvenstpbean.getProp_number(), approvenstpbean, approvenstpbean.getRetryCount());
				});
			}
		} catch (Exception e) {
			logger.error("Smart Health NSTP Batch Error - >{}", e.getMessage());
			e.printStackTrace();
		}
	}

	public String nstpStatusSmartAdhoc(String proposalNumber) {
		try {
			logger.info("NSTP Batch Starts - >{}", new Date());
			ApprovalHistory proposarNumber = approvalrepo.findBypropnumberSmart(proposalNumber);
			if (proposarNumber != null) {
				logger.info(String.format("Bean in Loop %s", proposarNumber));
				getNSTPSmart(proposarNumber.getProp_number(), proposarNumber, proposarNumber.getRetryCount());
			}
			logger.info("NSTP Batch Ends - >{}", new Date());
		} catch (Exception e) {
			logger.error("NSTP Batch Error - >{}", e.getMessage());
			e.printStackTrace();
		}
		return "NSTP Batch End";
	}

	public void getNSTPSmart(String refnumber, ApprovalHistory nstpbean, String count) {

		try {
			logger.info("Smart Health NSTP Start ---{}", new Date());
			nstpbean.setRetryCount(String.valueOf(Integer.parseInt(count) + 1));
			updateApprovalDet(nstpbean);
			StringBuffer response = new StringBuffer();
			String responseStatus = "";
			java.sql.Date createdDate = new java.sql.Date(new java.util.Date().getTime());
			logger.info("Status Before NSTP Call ->{} for Proposal.No ->{} ", nstpbean.getErr_description(),
					nstpbean.getProp_number());
			String url = coreApiUrl + smartnstp;
			NSTPBatchChild detailbean = new NSTPBatchChild();
			detailbean.setCreated_date(createdDate);
			detailbean.setPropNumber(refnumber);
			detailbean.setCallBackURL(url);
			detailbean.setProductCode(nstpbean.getProductCode());

			try {
				URL obj = new URL(url);
				BufferedReader in;
				HttpURLConnection con = (HttpURLConnection) obj.openConnection();
				con.setRequestMethod("POST");
				con.setConnectTimeout(30000);
				con.setReadTimeout(30000);
				con.setRequestProperty(CONTENT_TYPE_HEADER, "text/xml");
				String urlParameters = "<?xml version=\"1.0\" encoding=\"utf-8\"?><soap:Envelope xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\"><soap:Body><GetPremiumComputationDetail xmlns=\"http://starhealth.in/\"><PolicyNo>"
						+ refnumber + "</PolicyNo></GetPremiumComputationDetail></soap:Body></soap:Envelope>";
				detailbean.setCore_req_payload(urlParameters);
				con.setDoOutput(true);
				DataOutputStream wr = new DataOutputStream(con.getOutputStream());
				wr.writeBytes(urlParameters);
				wr.flush();
				wr.close();
				responseStatus = con.getResponseMessage();
				logger.info("Smart NSTP Core Resposnse {}", responseStatus);
				in = new BufferedReader(new InputStreamReader(con.getInputStream()));
				String inputLine;
				while ((inputLine = in.readLine()) != null) {
					response.append(inputLine);
				}
				in.close();
			} catch (SocketException se) {
				logger.error("SocketException in getNSTPSmart method - >{} ", se.getMessage());
				se.printStackTrace();
				nstpbean.setNstpStatus("NSTP");
				updateApprovalDet(nstpbean);
			}
			detailbean.setCore_resp_payload(response.toString());
			java.sql.Date updatedDate = new java.sql.Date(new java.util.Date().getTime());
			detailbean.setUpdated_date(updatedDate);
			logger.info("Smart NSTP Response {}", response);
			nstpstatuschildRepo.save(detailbean).getBarch_child_id();
			if (responseStatus.equalsIgnoreCase("OK")) {
				PaymentRequestURLGenerate baseAmount = urlRepo.findByAllleadId(nstpbean.getLeadId(),
						nstpbean.getSourceSystem());
				int custAmount = (int) Double.parseDouble(baseAmount.getReceiptAmount());
				JSONObject soapDatainJsonObject = XML.toJSONObject(response.toString());
				JSONObject innerObj = soapDatainJsonObject.getJSONObject(AppConstants.SOAP_ENVELOPE);
				JSONObject soapbody = innerObj.getJSONObject(AppConstants.SOAP_BODY);
				JSONObject coverlstDetails = soapbody.getJSONObject("GetPremiumComputationDetailResponse")
						.getJSONObject("GetPremiumComputationDetailResult").getJSONObject("CoverlstDetails");
				String totalPremium = soapbody.getJSONObject("GetPremiumComputationDetailResponse")
						.getJSONObject("GetPremiumComputationDetailResult").get("TotalAmount").toString();
				JSONArray listPed = coverlstDetails.getJSONArray("CoverlstDetail");
				for (int i = 0; i < listPed.length(); i++) {
					JSONObject coverDescription = listPed.getJSONObject(i);
					String pedAmount = "";
					if (coverDescription.get("CoverDescription").equals("PED Loading")) {
						pedAmount = coverDescription.get("CoverPremium").toString();
						if (Integer.parseInt(pedAmount) > 0) {
							if (Integer.parseInt(totalPremium) > custAmount) {
								String totalAmount = String.valueOf(Integer.parseInt(totalPremium) - custAmount);
								pedLoadingProposal(refnumber, pedAmount, totalAmount);
								nstpbean.setNstpStatus("Completed");
								updateApprovalDet(nstpbean);
							} else {
								kafkaProducer.sendMessage(nstpbean.getRequest_payload()
										+ AppConstants.SEGGREGATION_VALUE + nstpbean.getAproval_reqid());
							}
							break;
						}
					}
				}
			}
		} catch (DOMException | IOException e) {
			nstpbean.setNstpStatus("NSTP");
			updateApprovalDet(nstpbean);
			logger.error("Error in getNSTPStaus method - >{} ", e.getMessage());
			e.printStackTrace();
		}

		logger.info("Smart NSTP Ends ---{}", new Date());

	}

	public void pedLoadingProposal(String proposalNumber, String amount, String totalAmount) {
		logger.info("Setting Value for Proposal Starts");
		ProposalHistory propStatus = getProposalByquoteId(proposalNumber);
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
			JSONObject jsonObj = new JSONObject(proresbean);
			jsonObj.put("extraPremium", totalAmount);
			jsonObj.put("TotalAmountWithPed", amount);
			String callbackResponse = purchaseSer.updateCoreResponseToVendor(jsonObj.toString(),
					propStatus.getCallBackUrl(), propStatus.getSourceSystem());
			ProposalHistory proposalDTO = getRequestDet(String.valueOf(propStatus.getId()));
			proposalDTO.setId(propStatus.getId());
			proposalDTO.setSend_core_resp_to_frontend(jsonObj.toString());
			if (callbackResponse != null)
				proposalDTO.setReceive_frontent_res(callbackResponse);
			updateDet(proposalDTO);
		}
	}

	public void approvalNSTP(String request) {

		try {
			logger.info("Smart Health Pro Approval Batch request - >{}", request);
			if (!request.isEmpty()) {
				kafkaProducer.sendMessage(request);
			}
		} catch (Exception e) {
			logger.error("Smart Health Pro Approval Batch Error - >{}", e.getMessage());
			e.printStackTrace();
		}
	}

	public UpdateProposals getRequestId(String reqid) {
		Long id = Long.parseLong(reqid);
		return updateRepo.getReferenceById(id);
	}

	public UpdateProposals updateProposalReq(UpdateProposals entity) {
		return updateRepo.save(entity);
	}

	public String updateProposal(String leadId) {
		String updateProposalRes = "";
		ProposalHistory proposal = repo.findAllleadId(leadId);
		JSONObject updateRequest = new JSONObject();
		JSONObject updateChild = new JSONObject();
		JSONObject baseEtts = new JSONObject(proposal.getRequest_payload());
		String bmiCalculate = purchaseUtility.customAadharGst(baseEtts, baseEtts.getString("productCode"));
		JSONObject baseEtt = new JSONObject(bmiCalculate);
		JSONObject childEtt = baseEtt.getJSONObject("objPolicyEntryETT");
		childEtt.put("proposalNo", proposal.getPropNumber());
		childEtt.put("polSysId", proposal.getPolsysid());
		childEtt.put("custId", proposal.getCustid());
		childEtt.put("propsalFormNo", baseEtt.getString("quoteId"));
		childEtt.put("physicalCopyYN", "Y");
		LocalDate now = LocalDate.now();
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/YYYY");
		childEtt.put("polFmDt", formatter.format(now));
		childEtt.put("polToDt", policyToPeriod(childEtt.getString("period")));
		JSONArray riskInfo = new JSONArray();
		updateRequest.put("productCode", baseEtt.getString("productCode"));
		updateRequest.put("quoteId", baseEtt.getString("quoteId"));
		updateRequest.put("leadId", baseEtt.get("leadId").toString());
		updateRequest.put("productType", baseEtt.getString("productType"));
		updateChild.put("objPolicyEntryETT", childEtt);
		updateChild.put("riskInfo", riskInfo);
		JSONObject insured = new JSONObject();
		insured.put("sumInsured", childEtt.getString("sumInsured"));
		updateChild.put("insuredScheme", insured);
		updateRequest.put("objPolicyEntryETTBase", updateChild);
		UpdateProposals updateHis = new UpdateProposals();
		java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());
		updateHis.setRequestPayload(updateRequest.toString());
		updateHis.setRequestedDate(sqlDate);
		updateHis.setProductCode(baseEtt.getString("productCode"));
		updateHis.setProductType(baseEtt.getString("productType"));
		updateHis.setPropNumber(proposal.getPropNumber());
		updateHis.setLeadId(baseEtt.get("leadId").toString());
		updateHis.setQuoteId(baseEtt.getString("quoteId"));
		updateHis.setPolsysid(proposal.getPolsysid());
		updateHis.setCustId(proposal.getCustid());
		Long id = updateProposalReq(updateHis).getId();
		SOAPMessage updateSoap = purchaseSer.soapConversionCommon(updateRequest.toString(), "UpdateProposal", "",
				String.valueOf(id));
		String updateUrl = coreApiUrl + updateProposalUrl;
		updateProposalRes = purchaseSer.connectToCore(updateSoap, updateUrl, String.valueOf(id), "UpdateProposal", "");
		return updateProposalRes;
	}

	public String updateProposalPreiod(String leadId) {
		String updateProposalRes = "";
		ProposalHistory proposal = repo.findAllleadId(leadId);
		JSONObject baseEtt = new JSONObject(proposal.getRequest_payload());
		JSONObject childEtt = baseEtt.getJSONObject("objPolicyEntryETT");
		JSONObject updateRequest = new JSONObject();
		updateRequest.put("polSysId", proposal.getPolsysid());
		updateRequest.put("period", childEtt.getString("period"));
		LocalDate now = LocalDate.now();
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/YYYY");
		updateRequest.put("polFmDt", formatter.format(now));
		updateRequest.put("polToDt", policyToPeriod(childEtt.getString("period")));
		UpdateProposals updateHis = new UpdateProposals();
		java.sql.Date sqlDate = new java.sql.Date(new java.util.Date().getTime());
		updateHis.setRequestPayload(updateRequest.toString());
		updateHis.setRequestedDate(sqlDate);
		updateHis.setProductCode(baseEtt.getString("productCode"));
		updateHis.setProductType(baseEtt.getString("productType"));
		updateHis.setPropNumber(proposal.getPropNumber());
		updateHis.setLeadId(baseEtt.get("leadId").toString());
		updateHis.setQuoteId(baseEtt.getString("quoteId"));
		updateHis.setPolsysid(proposal.getPolsysid());
		updateHis.setCustId(proposal.getCustid());
		Long id = updateProposalReq(updateHis).getId();
		SOAPMessage updateSoap = purchaseSer.soapConversionCommon(updateRequest.toString(), "UpdatePeriod", "",
				String.valueOf(id));
		String updateUrl = coreApiUrl + updatePeriodUrl;
		updateProposalRes = purchaseSer.connectToCore(updateSoap, updateUrl, String.valueOf(id), "UpdatePeriod", "");
		return updateProposalRes;
	}

	public String policyToPeriod(String year) {
		LocalDate now = LocalDate.now();
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/YYYY");
		String policyEndDate = "";
		if (year.equalsIgnoreCase("1 Year")) {
			LocalDate oneYearAfter = now.plusYears(1);
			policyEndDate = formatter.format(oneYearAfter.minusDays(1));
		} else if (year.equalsIgnoreCase("2 Year")) {
			LocalDate oneYearAfter = now.plusYears(2);
			policyEndDate = formatter.format(oneYearAfter.minusDays(1));
		} else if (year.equalsIgnoreCase("3 Year")) {
			LocalDate oneYearAfter = now.plusYears(3);
			policyEndDate = formatter.format(oneYearAfter.minusDays(1));
		}
		return policyEndDate;
	}
}
