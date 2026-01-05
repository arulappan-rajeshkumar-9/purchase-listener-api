package com.shi.purchase.renewal.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.net.URL;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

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
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.TransformerFactoryConfigurationError;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.json.JSONException;
import org.json.JSONObject;
import org.json.XML;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.w3c.dom.DOMException;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.cfg.CoercionAction;
import com.fasterxml.jackson.databind.cfg.CoercionInputShape;
import com.fasterxml.jackson.databind.type.LogicalType;
import com.shi.purchase.controller.AppConstants;
import com.shi.purchase.controller.KafkaProducer;
import com.shi.purchase.model.UpdatePolicyPeriod;
import com.shi.purchase.model.entity.PaymentHistory;
import com.shi.purchase.model.entity.RenewalHistory;
import com.shi.purchase.renewal.pojo.GetPolicyDetails;
import com.shi.purchase.renewal.pojo.PolicyDetails;
import com.shi.purchase.renewal.pojo.UpdatePolicyDuringRenewal;
import com.shi.purchase.repo.PaymentRepo;
import com.shi.purchase.repo.RenewalRepo;
import com.shi.purchase.utility.PurchaseUtility;

@Component
public class RenewalUtility {
	private static final Logger logger = LoggerFactory.getLogger(RenewalUtility.class);

	@Autowired
	RenewalService renewalServ;

	MessageFactory messageFactory;

	private SOAPMessage soapMessage;

	private KafkaProducer kafkaProducer;

	public RenewalUtility(KafkaProducer kafkaProducer) {
		this.kafkaProducer = kafkaProducer;
	}

	@Autowired
	PaymentRepo paymentHisRepo;

	@Value("${shi.purchase.updatePeriod-url}")
	private String updatePolicyPeriod;

	@Value("${shi.purchase.core.api-url}")
	private String baseUrl;

	@Autowired
	PurchaseUtility purchaseUtility;

	@Autowired
	RenewalRepo renewalRepo;

	@Autowired
	ProposalGenerate proposalGen;

	@Autowired
	ProposalGenerate proposalCreate;

	@Value("${shi.purchase.policyDetails.url}")
	private String policyDetails;

	@Value("${shi.purchase.update.url}")
	private String updateRenewal;

	public String policyToPeriod(String year, String polFDate) throws ParseException {
		String policyEndDate = "";
		try {
			SimpleDateFormat inputDateFormat = new SimpleDateFormat("dd/MM/yyyy");
			Date date = inputDateFormat.parse(polFDate);
			Calendar c = Calendar.getInstance();
			c.setTime(date);
			if (year.equalsIgnoreCase("1 Year")) {
				c.add(Calendar.YEAR, 1);
				c.add(Calendar.DAY_OF_MONTH, -1);
				policyEndDate = inputDateFormat.format(c.getTime());
			} else if (year.equalsIgnoreCase("2 Year")) {
				c.add(Calendar.YEAR, 2);
				c.add(Calendar.DAY_OF_MONTH, -1);
				policyEndDate = inputDateFormat.format(c.getTime());
			} else if (year.equalsIgnoreCase("3 Year")) {
				c.add(Calendar.YEAR, 3);
				c.add(Calendar.DAY_OF_MONTH, -1);
				policyEndDate = inputDateFormat.format(c.getTime());
			}
		} catch (Exception e) {
			logger.error("Error in policyToPeriod {} ", e.getMessage());
			e.printStackTrace();
		}
		return policyEndDate;
	}

	public String policyDateBeforeAndAfterCheck(String paymentDate, String CoreDate) {
		String dateRespose = "";
		try {
			Date paymentsDate = new SimpleDateFormat("yyyy-MM-dd").parse(paymentDate);
			Date coreDate = new SimpleDateFormat("dd/MM/yyyy").parse(CoreDate);
			Calendar calePaymentDate = Calendar.getInstance();
			Calendar caleCoreDate = Calendar.getInstance();
			calePaymentDate.setTime(paymentsDate);
			caleCoreDate.setTime(coreDate);
			if (calePaymentDate.after(caleCoreDate)) {
				dateRespose = "After";
			} else if (calePaymentDate.before(caleCoreDate)) {
				dateRespose = "Before";
			} else if (calePaymentDate.equals(caleCoreDate)) {
				dateRespose = "equal";
			}
		} catch (Exception e) {
			logger.error("Error in policyDateBeforeAndAfterCheck {} ", e.getMessage());
			e.printStackTrace();
		}
		return dateRespose;
	}

	public void updatePolicyPeriod(RenewalHistory policyRenewal, String policyFDate, String previousPolicyTerm) {
		try {
			PaymentHistory findPayment = paymentHisRepo.findByquoteId(policyRenewal.getQuoteId());
			if (findPayment != null) {
				JSONObject processReceipt = new JSONObject();
				processReceipt.put("polSysId", policyRenewal.getCurrentSysId());
				processReceipt.put("period", previousPolicyTerm);
				if (policyFDate != null) {
					String paymentDate = findPayment.getRequested_date().toString().split(" ")[0];
					String dateCheck = policyDateBeforeAndAfterCheck(
							findPayment.getRequested_date().toString().split(" ")[0], policyFDate);
					if (dateCheck.equals("After")) {
						processReceipt.put("polFmDt", paymentDate.split("-")[2] + "/" + paymentDate.split("-")[1] + "/"
								+ paymentDate.split("-")[0]);
						processReceipt.put("polToDt", policyToPeriod(previousPolicyTerm, paymentDate.split("-")[2] + "/"
								+ paymentDate.split("-")[1] + "/" + paymentDate.split("-")[0]));
					} else if (dateCheck.equals("Before")) {
						processReceipt.put("polFmDt", policyFDate);
						processReceipt.put("polToDt", policyToPeriod(previousPolicyTerm, policyFDate));
					} else {
						processReceipt.put("polFmDt", policyFDate);
						processReceipt.put("polToDt", policyToPeriod(previousPolicyTerm, policyFDate));
					}
				} else {
					processReceipt.put("polFmDt", policyFDate);
					processReceipt.put("polToDt", policyToPeriod(previousPolicyTerm, policyFDate));
				}
//				processReceipt.put("polFmDt", policyFDate);
				SOAPMessage soap = soapConversionCommon(processReceipt.toString(), "UpdatePeriod", "",
						String.valueOf(policyRenewal.getId()));
				String url = baseUrl + updatePolicyPeriod;
				connectToCore(soap, url, String.valueOf(policyRenewal.getId()), "UpdatePeriod", "");
			} else {
				logger.info("Payment details not there!");
			}
		} catch (Exception e) {
			logger.error("Error in updatePolicyPeriod {} ", e.getMessage());
		}
	}

	public String printSOAPResponse(SOAPMessage soapResponse) throws TransformerException {
		StringWriter sw = new StringWriter();
		try {
			TransformerFactory.newInstance().newTransformer().transform(new DOMSource(soapResponse.getSOAPPart()),
					new StreamResult(sw));
		} catch (TransformerException | TransformerFactoryConfigurationError e) {
			logger.error("Error in printSOAPResponse - > {}", e.getMessage());
			e.printStackTrace();
		}
		return sw.toString();
	}

	public JSONObject stringBufferToJSONObject(StringBuffer response) throws Exception {
		messageFactory = MessageFactory.newInstance();
		SOAPMessage soapMessage = messageFactory.createMessage();
		SOAPPart soapPart = soapMessage.getSOAPPart();
		SOAPEnvelope envelope = soapPart.getEnvelope();
		SOAPBody soapBody = envelope.getBody();
		DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
		dbFactory.setNamespaceAware(true);
		DocumentBuilder docBuilder = dbFactory.newDocumentBuilder();
		Document xmlDom = docBuilder.parse(new InputSource(new StringReader(response.toString())));
		soapBody.addDocument(xmlDom);
		soapMessage.saveChanges();
		soapMessage.writeTo(System.out);
		String stringSoap = convertSOAPMessageToString(soapMessage);
		JSONObject jsonObj = XML.toJSONObject(stringSoap);
		logger.info("jsonObj=" + jsonObj);
		return jsonObj;
	}

	public String convertSOAPMessageToString(SOAPMessage msg) throws SOAPException, IOException {
		ByteArrayOutputStream byteArrayOS = new ByteArrayOutputStream();
		msg.writeTo(byteArrayOS);
		return new String(byteArrayOS.toByteArray());
	}

	public SOAPMessage soapConversionCommon(String message, String objParam, String param, String requestid)
			throws JAXBException {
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
			if (objParam.equals("UPR")) {
				UpdatePolicyDuringRenewal renewal = mapper.readValue(message, UpdatePolicyDuringRenewal.class);
				JAXBContext jaxbContext = JAXBContext.newInstance(UpdatePolicyDuringRenewal.class);
				Marshaller jaxbMarshaller = jaxbContext.createMarshaller();
				jaxbMarshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
				jaxbMarshaller.marshal(renewal, sw);
				headers.addHeader(AppConstants.SOAP_ACTION_HEADER, AppConstants.STAR_URL + updateRenewal);
			} else if (objParam.equals("UpdatePeriod")) {
				UpdatePolicyPeriod renewal = mapper.readValue(message, UpdatePolicyPeriod.class);
				JAXBContext jaxbContext = JAXBContext.newInstance(UpdatePolicyPeriod.class);
				Marshaller jaxbMarshaller = jaxbContext.createMarshaller();
				jaxbMarshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
				jaxbMarshaller.marshal(renewal, sw);
				headers.addHeader(AppConstants.SOAP_ACTION_HEADER, AppConstants.STAR_URL + updatePolicyPeriod);
			} else if (objParam.equals("PolicyDetails")) {
				JSONObject policyNo = new JSONObject();
				policyNo.put("policyNo", message);
				GetPolicyDetails renewal = mapper.readValue(policyNo.toString(), GetPolicyDetails.class);
				JAXBContext jaxbContext = JAXBContext.newInstance(GetPolicyDetails.class);
				Marshaller jaxbMarshaller = jaxbContext.createMarshaller();
				jaxbMarshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
				jaxbMarshaller.marshal(renewal, sw);
				headers.addHeader(AppConstants.SOAP_ACTION_HEADER, AppConstants.STAR_URL + policyDetails);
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
			String soapAsString = printSOAPResponse(soapMessage);
			if (objParam.equals("UPR")) {
				RenewalHistory updateRenewal = renewalRepo.getReferenceById(Long.parseLong(requestid));
				updateRenewal.setCoreCustIdReq(printSOAPResponse(soapMessage));
				updateRenewal.setCoreCustIdReqDate(new java.sql.Timestamp(new java.util.Date().getTime()));
				renewalRepo.save(updateRenewal);
			} else if (objParam.equals("UpdatePeriod")) {
				RenewalHistory updateRenewal = renewalRepo.getReferenceById(Long.parseLong(requestid));
				updateRenewal.setCoreUpdatePeriodReq((printSOAPResponse(soapMessage)));
				renewalRepo.save(updateRenewal);
			} else if (objParam.equals("PolicyDetails")) {
				RenewalHistory updateRenewal = renewalRepo.getReferenceById(Long.parseLong(requestid));
				updateRenewal.setCoreSysIdReqDate(new java.sql.Timestamp(new java.util.Date().getTime()));
				updateRenewal.setCoreSysIdReq((printSOAPResponse(soapMessage)));
				renewalRepo.save(updateRenewal);
			}
			logger.info("Converted SOAP XML {}", soapAsString);

		} catch (DOMException | SOAPException | JSONException | ParserConfigurationException | SAXException
				| IOException | TransformerException e) {
			logger.error("Error Occured During Soap Conversion - > {}", e.getMessage());
			e.printStackTrace();
		}
		return soapMessage;
	}

	public String connectToCore(SOAPMessage soapMessage, String coreUrl, String requestid, String process,
			String obje) {
		String respone = "";
		JSONObject requestPolicy = new JSONObject();
		logger.info("Start very expensive operations");
		logger.info("Update Renewal Request ID {}", requestid);
		try {
			SOAPMessage soapResponse = null;
			logger.info("Connecting to SOAP Webservice....");
			SOAPConnectionFactory soapConnectionFactory = SOAPConnectionFactory.newInstance();
			SOAPConnection soapConnection = soapConnectionFactory.createConnection();
			URL timeOutApi = purchaseUtility.soapAPICall(coreUrl, AppConstants.API_TIME_OUT);
			if (null != timeOutApi) {
				soapResponse = soapConnection.call(soapMessage, timeOutApi);
			} else {
				return respone = "Soap Api Url Exception";
			}
			logger.info("SOAP Webservice Connected Successfully");
			logger.info("SOAP Body part Printing Starts...");
			String soapResponseStr = printSOAPResponse(soapResponse);
			logger.info("SOAP Body part Printing Ends...");
			logger.info("Core Response {}", soapResponseStr);
			HttpHeaders headers = new HttpHeaders();
			headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
			JSONObject updateProposal = XML.toJSONObject(soapResponseStr);
			logger.info("Update Renewal Obj {}", updateProposal);
			if (process.equals("UPR")) {
				JSONObject innerObj = updateProposal.getJSONObject(AppConstants.SOAP_ENVELOPE);
				JSONObject innerObj1 = innerObj.getJSONObject(AppConstants.SOAP_BODY);
				JSONObject innerObj2 = innerObj1.getJSONObject("UpdatePolicyDuringRenewalResponse");
				JSONObject innerObj3 = innerObj2.getJSONObject("UpdatePolicyDuringRenewalResult");
				RenewalHistory updateRenewal = renewalRepo.getReferenceById(Long.parseLong(requestid));
				updateRenewal.setCoreCustIdResDate(new java.sql.Timestamp(new java.util.Date().getTime()));
				updateRenewal.setCoreCustIdres(soapResponseStr);
				renewalRepo.save(updateRenewal);
				if (!innerObj3.has("ERROR_DESC")) {
					respone = "Success";
				} else {
					respone = "Failure";
				}
			} else if (process.equals("UpdatePeriod")) {
				JSONObject updatePeriod = XML.toJSONObject(soapResponseStr);
				logger.info("UpdateProposal Obj {}", updatePeriod);
				JSONObject innerObj = updatePeriod.getJSONObject(AppConstants.SOAP_ENVELOPE);
				JSONObject innerObj1 = innerObj.getJSONObject(AppConstants.SOAP_BODY);
				JSONObject innerObj2 = innerObj1.getJSONObject("UpdatePolicyPeriodResponse");
				JSONObject innerObj3 = innerObj2.getJSONObject("UpdatePolicyPeriodResult");
				String errorDec = innerObj3.getString("ERROR_DESC");
				RenewalHistory updateRenewal = renewalRepo.getReferenceById(Long.parseLong(requestid));
				updateRenewal.setCoreUpdatePeriodRes(soapResponseStr);
				renewalRepo.save(updateRenewal);
				respone = errorDec;
			} else if (process.equals("PolicyDetails")) {
				Set<String> responsee = new HashSet<>();
				JSONObject proposalJson = null;
				JSONObject policyDetails = XML.toJSONObject(soapResponseStr);
				JSONObject innerObj = policyDetails.getJSONObject(AppConstants.SOAP_ENVELOPE);
				JSONObject innerObj1 = innerObj.getJSONObject(AppConstants.SOAP_BODY);
				JSONObject innerObj2 = innerObj1.getJSONObject("GetFullPolicyDetailsResponse");
				JSONObject innerObj3 = innerObj2.getJSONObject("GetFullPolicyDetailsResult");
				RenewalHistory updateRenewal = renewalRepo.getReferenceById(Long.parseLong(requestid));
				updateRenewal.setCoreSysIdres(soapResponseStr);
				updateRenewal.setCoreSysIdResDate(new java.sql.Timestamp(new java.util.Date().getTime()));
				renewalRepo.save(updateRenewal);
				if (innerObj3.getString("ErrDesc").equals("")) {
					if (obje.equals("update")) {
						ObjectMapper mapper = new ObjectMapper();
						PolicyDetails policyDetail = mapper.readValue(innerObj3.toString(), PolicyDetails.class);
						String policyEtt = mapper.writeValueAsString(policyDetail);
						requestPolicy = new JSONObject(policyEtt);
						JSONObject insuredDetails = innerObj3.getJSONObject("InsuredDetails");
						boolean isObject = proposalGen.process(insuredDetails);
						if (isObject == true) {
							ArrayList<Object> insuredListArray = new ArrayList<>();
							JSONObject listData = new JSONObject();
							if (policyDetail.getScheme().equals("")) {
								for (int i = 0; i < insuredDetails.getJSONArray("PolicyInsuredDetail").length(); i++) {
									listData.put("idCardNo", insuredDetails.getJSONArray("PolicyInsuredDetail").getJSONObject(i)
											.get("HealthCardNo").toString());
									listData.put("insuredSI", insuredDetails.getJSONArray("PolicyInsuredDetail").getJSONObject(i)
											.get("SumInsured").toString());
									listData.put("ssDeductible", insuredDetails.getJSONArray("PolicyInsuredDetail")
											.getJSONObject(i).get("DeductiableAmt").toString());
									listData.put("addOnCvrSec1YN", insuredDetails.getJSONArray("PolicyInsuredDetail")
											.getJSONObject(i).getString("AddOnCvrSec1YN"));
									listData.put("plan", insuredDetails.getJSONArray("PolicyInsuredDetail").getJSONObject(i)
											.getString("Plan"));
									listData.put("vaccineCount", "");
									insuredListArray.add(listData);
									requestPolicy.put("SchemeType", "I");
								}
							} else {
								listData.put("idCardNo", "");
								listData.put("insuredSI", "");
								listData.put("ssDeductible", "");
								listData.put("addOnCvrSec1YN", "");
								listData.put("vaccineCount", "");
								insuredListArray.add(listData);
								requestPolicy.put("SchemeType", "F");
							}
							requestPolicy.put("updateInsured", insuredListArray);
						} else {
							JSONObject insuredEtty = insuredDetails.getJSONObject("PolicyInsuredDetail");
							ArrayList<Object> insuredList = new ArrayList<>();
							JSONObject listData = new JSONObject();
							listData.put("idCardNo", insuredEtty.get("HealthCardNo").toString());
							listData.put("insuredSI", insuredEtty.get("SumInsured").toString());
							listData.put("ssDeductible", insuredEtty.get("DeductiableAmt").toString());
							listData.put("addOnCvrSec1YN", insuredEtty.get("AddOnCvrSec1YN").toString());
							listData.put("plan", insuredEtty.get("Plan").toString());
							listData.put("vaccineCount", "");
							insuredList.add(listData);
							requestPolicy.put("updateInsured", insuredList);
							requestPolicy.put("SchemeType", "I");
						}
						renewalRepo.save(updateRenewal);
						requestPolicy.put("status", "Success");
					} else {
						RenewalHistory checkAddOnCount = renewalRepo.getReferenceById(Long.parseLong(requestid));
						JSONObject addOnList = new JSONObject(checkAddOnCount.getRequestPayload());
						updateRenewal.setAddOnCount(addOnList.getJSONArray("addOnProduct").length());
						for (int i = 0; i < addOnList.getJSONArray("addOnProduct").length(); i++) {
							proposalJson = proposalCreate.setProposalData(updateRenewal, innerObj3,
									addOnList.getJSONArray("addOnProduct").getJSONObject(i),checkAddOnCount.getProductCode());
							if (proposalJson.get("status").equals("success")) {
								String request = renewalServ.serviceHistSave(proposalJson.toString());
								String[] requestSplit = request.split("~###~");
								if (requestSplit.length == 2) {
									responsee = kafkaProducer.sendProposalMessage(request);
								} else {
									logger.info("Issue While Saving Proposal - >{}", proposalJson.toString());
									responsee.add(requestSplit[2]);
								}
							} else {
								logger.info("While Generating the Proposal Json Error");
							}
						}
						renewalRepo.save(updateRenewal);
					}
				} else {
					updateRenewal.setErr_description(innerObj3.getString("ErrDesc"));
					requestPolicy.put("status", "Failure");
					renewalRepo.save(updateRenewal);
				}
			}
			if (process.equals("PolicyDetails")) {
				return requestPolicy.toString();
			} else {
				return respone;
			}
		} catch (Exception e) {
			logger.error("Error in Update Renewal ConnectToCore {} ", e.getMessage());
			if (process.equals("UPR")) {
				respone = "Failure";
				RenewalHistory updateRenewal = renewalRepo.getReferenceById(Long.parseLong(requestid));
				updateRenewal.setRetry("Y");
				updateRenewal.setRetryStatus("Pending");
				renewalRepo.save(updateRenewal);
			} else if (process.equals("UpdatePeriod")) {
				respone = "Failure";
				RenewalHistory updateRenewal = renewalRepo.getReferenceById(Long.parseLong(requestid));
				updateRenewal.setRetry("Y");
				updateRenewal.setRetryStatus("Pending");
				renewalRepo.save(updateRenewal);
			} else if (process.equals("PolicyDetails")) {
				respone = "Failure";
				RenewalHistory updateRenewal = renewalRepo.getReferenceById(Long.parseLong(requestid));
				updateRenewal.setRetry("Y");
				updateRenewal.setRetryStatus("Pending");
				renewalRepo.save(updateRenewal);
			}
			e.printStackTrace();
			return "Time Out Exception";
		}
	}

}
