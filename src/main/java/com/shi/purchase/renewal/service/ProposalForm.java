package com.shi.purchase.renewal.service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.apache.commons.lang.StringUtils;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.shi.purchase.aws.s3.AuthenticateS3;
import com.shi.purchase.bancs.proposalpdfcreation.Datasss;
import com.shi.purchase.bancs.proposalpdfcreation.PDFUtil;
import com.shi.purchase.bancs.proposalpdfcreation.QuestionList;
import com.shi.purchase.bancs.proposalpdfcreation.SocialQuestions;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.constant.BancsConstant;
import com.shi.purchase.model.dto.OMPNewProposal;
import com.shi.purchase.model.dto.OMPProposalRiskETT;
import com.shi.purchase.model.dto.ProposalAnswers;
import com.shi.purchase.model.dto.ProposerNomineeDetail;
import com.shi.purchase.model.entity.ProductNameList;
import com.shi.purchase.repo.ProductNameListRepo;

import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

@Component
public class ProposalForm {
	private static final Logger logger = LoggerFactory.getLogger(ProposalForm.class);

	@Autowired
	public ProductNameListRepo productRepo;

	@Autowired
	private AuthenticateS3 authenticateS3;

	@Value("${aws.s3.web.bucket.name}")
	private String webBucketName;

	// @Autowired
	// RestTemplate restTemplate;

	// @Bean
	// public RestTemplate restTemplate(RestTemplateBuilder builder){
	// return builder.build();
	// }

	// CKYC
	@Value("${shi.purchase.url.base}")
	private String baseurl;
	@Value("${shi.purchase.status.inquiry}")
	private String getpincode;
	@Value("${shi.purchase.oauth.token}")
	private String oauthToken;
	@Value("${shi.purchase.oauth.username}")
	private String basicUName;
	@Value("${shi.purchase.oauth.password}")
	private String basicPWord;
	@Value("${shi.purchase.client.username}")
	private String clienUName;
	@Value("${shi.purchase.client.password}")
	private String clientPWord;

	@Value("${shi.star.logo}")
	private String starLogoUrl;

	private ObjectMapper mapper = new ObjectMapper();

	@Autowired
	private ProposalUtil proposalUtil;

	private static Map<String, String> nomineeRelationshipMap = new HashMap<>();

	static {
		nomineeRelationshipMap.put("NOM_REL_01", "Father");
		nomineeRelationshipMap.put("NOM_REL_02", "Mother");
		nomineeRelationshipMap.put("NOM_REL_03", "Sister");
		nomineeRelationshipMap.put("NOM_REL_04", "Brother");
		nomineeRelationshipMap.put("NOM_REL_05", "Son");
		nomineeRelationshipMap.put("NOM_REL_06", "Daughter");
		nomineeRelationshipMap.put("NOM_REL_07", "Spouse");
	}

	private static Map<String, String> appointeeRelationshipMap = new HashMap<>();

	static {
		appointeeRelationshipMap.put("APP_REL_01", "Mother");
		appointeeRelationshipMap.put("APP_REL_02", "Father");
		appointeeRelationshipMap.put("APP_REL_05", "Brother");
		appointeeRelationshipMap.put("APP_REL_06", "Sister");
	}

	public void uploadFileTos3bucket(String fileName, InputStream inputStream) {

		logger.info("ProposalForm.uploadFileTos3bucket(), inputStream :{} - fileName:{} - webBucketName:{}",
				inputStream, fileName, webBucketName);
		try {
			S3Client s3Client = authenticateS3.s3Config();
			PutObjectRequest putObjectRequest = PutObjectRequest.builder().bucket(webBucketName).key(fileName)
					.contentType(MediaType.APPLICATION_PDF_VALUE).build();
			s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(inputStream, inputStream.available()));
			URL objectUrl = s3Client.utilities().getUrl(builder -> builder.bucket(webBucketName).key(fileName).build());
			logger.info(
					"ProposalForm.uploadFileTos3bucket(), File uploaded successful on S3 : fileName : {} - objectUrl : {}",
					fileName, objectUrl.toString());
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public String getFileFroms3bucket(String fileName) { // get s3bucket
															// documents link

		logger.info("BancsProposalForm.uploadFileTos3bucket(), fileName:{} - webBucketName:{}", fileName,
				webBucketName);
		String url = "";
		try (S3Presigner presigner = S3Presigner.create()) {

			GetObjectRequest objectRequest = GetObjectRequest.builder().bucket(webBucketName).key(fileName).build();

			GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
					.signatureDuration(Duration.ofMillis(1000 * 60 * 60)) // The
																			// URL
																			// will
																			// expire
																			// in
																			// 1
																			// hour.
					.getObjectRequest(objectRequest).build();

			PresignedGetObjectRequest presignedRequest = presigner.presignGetObject(presignRequest);
			logger.info("Presigned URL: [{}]", presignedRequest.url().toString());
			logger.info("HTTP method: [{}]", presignedRequest.httpRequest().method());

			url = presignedRequest.url().toExternalForm();
		}
		return url;
	}

	// Oauth token for CKYC
	private String getAuthToken() {
		String url = baseurl.concat(oauthToken);
		HttpHeaders headers = new HttpHeaders();
		headers.set(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE);
		headers.set(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
		headers.set(HttpHeaders.AUTHORIZATION,
				"Basic " + java.util.Base64.getEncoder().encodeToString((basicUName + ":" + basicPWord).getBytes()));
		HttpEntity<HttpHeaders> entity = new HttpEntity<>(headers);
		String urlTemplate = UriComponentsBuilder.fromHttpUrl(url).queryParam("username", clienUName)
				.queryParam("password", clientPWord).queryParam("grant_type", "password").encode().toUriString();
		Map<String, String> params = new HashMap<>();
		params.put("username", clienUName);
		params.put("password", clientPWord);
		params.put("grant_type", "password");
		logger.info("CKYC Token params ->{}", params);
		RestTemplate restTemplate = new RestTemplate();
		ResponseEntity<String> response = restTemplate.exchange(urlTemplate, org.springframework.http.HttpMethod.POST,
				entity, String.class, params);
		logger.info("CKYC Token response ->{}", response.getBody());
		JSONObject jsonRes = new JSONObject(response.getBody());
		return jsonRes.getString("access_token");
	}

	public JSONObject enquireCkyc(String panNumer, String dob) {
		logger.info("Pan Number Request Start -> {}", panNumer);
		JSONObject res = new JSONObject();
		try {
			String url = baseurl.concat(getpincode);
			HttpHeaders headers = new HttpHeaders();
			headers.set(HttpHeaders.AUTHORIZATION, "Bearer ".concat(getAuthToken()));
			JSONObject params = new JSONObject();
			params.put("panno", panNumer);
			params.put("ckycnumber", "");
			if (dob.equals("Y")) {
				params.put("source", "renewal");
				params.put("dob", "27-06-1998");
			} else {
				params.put("dob", dob);
			}
			HttpEntity<String> entity = new HttpEntity<>(params.toString(), headers);
			RestTemplate restTemplate = new RestTemplate();
			String responsee = restTemplate.postForObject(url, entity, String.class);
			JSONObject response = new JSONObject(responsee);
			logger.info("Pan Number details response ->{} : ", response);
			if (dob.equals("Y")) {
				if (response != null && response.get("Status").equals("Success")) {
					res.put("imageType", response.getJSONObject("PanDetails").get("imageType"));
					res.put("photo", response.getJSONObject("PanDetails").get("photo"));
					res.put("status", "success");
				} else {
					logger.info("Pan Number Details body response ->{} : ", response);
					res.put("status", "failure");
				}
			} else {
				if (response != null && response.get("Status").equals("Success")) {
					res.put("ckycNumber", response.getJSONObject("CKYCDetails").getJSONObject("accountDetails")
							.getString("ckycNumber"));
					res.put("status", "success");
				} else {
					logger.info("Pan Number Details body response ->{} : ", response);
					res.put("status", "failure");
				}
			}
		} catch (Exception e) {
			logger.error("Fetch CKYC Details Error On Renewal! -> {}", e.getMessage());
			res.put("status", "failure");
		}
		logger.info("Pan Number Request End");
		return res;
	}

	private static final Map<String, String> occupationmap = new HashMap<String, String>() {
		{
			put("OCC1", "BUSINESS/TRADERS");
			put("OCC2", "PROFESSIONAL-DOCTOR");
			put("OCC3", "PROFESSIONAL-ENGINEER");
			put("OCC4", "PROFESSIONAL-LAWYER");
			put("OCC5", "CLERICAL/SUPERVISORY AND RELATED WORKERS");
			put("OCC6", "HOSPITALITY AND SUPPORT WORKERS");
			put("OCC7", "PRODUCTION WORKERS, SKILLED AND NON-AGRICULTURAL");
			put("OCC8", "FARMERS AND AGRICULTURAL WORKERS");
			put("OCC9", "POLICE/PARA MILITARY/DEFENCE");
			put("OCC10", "HOUSEWIFE");
			put("OCC11", "RETIRED PERSONS");
			put("OCC12", "STUDENTS-SCHOOL AND COLLEGE");
			put("OCC13", "ANY OTHER");
			put("OCC14", "INFANT");
			put("OCC15", "SERVICE");
			put("OCC32", "RETIRED PERSONS");
			put("2", "Business/Traders");
			put("1", "Professional / Administrative / Managerial");
			put("3", "Clerical/Supervisory And Related Workers");
			put("4", "Hospitality And Support Workers");
			put("5", "Workers, Skilled and non-Agricultural Labourers");
			put("6", "Farmers And Agricultural Workers");
			put("7", "Police/Para Military/Defence");
			put("8", "Housewife");
			put("9", "Retired Persons");
			put("10", "Students-School And College");
			put("99", "Any Other");
			put("11", "Service");
			put("12", "Private Sectors");
			put("13", "Public Sectors");
			put("OCCUP1", "BUSINESS");
			put("OCCUP2", "SERVICE");
			put("OCCUP3", "HOUSE WIFE");
			put("OCCUP4", "RETIRED");
			put("OCCUP6", "PENSIONER");
			put("OCCUP7", "RURAL ARTISAN");
			put("OCCUP8", "STATE GOVERNMENT");
			put("OCCUP9", "AGRICULTURIST");
			put("OCCUP10", "PUBLIC SECTOR");
			put("OCCUP11", "PRIVATE SECTOR");
			put("OCCUP12", "STUDENT");
			put("OCCUP13", "STUDENT GRADUATE");
			put("OCCUP14", "STUDENT POST GRADUATE");
			put("OCCUP15", "CENTRAL GOVERNMENT");
			put("OCCUP16", "PROFESSIONAL");
			put("OCCUP17", "SERVICE");
			put("OCCUP19", "INFANT");
			put("OCCUP18", "OTHERS");
		}
	};

	private static final Map<String, String> occupationPAmap = new HashMap<String, String>() {
		{
			put("OCC1", "OCCUP1");
			put("OCC2", "OCCUP16");
			put("OCC3", "OCCUP16");
			put("OCC4", "OCCUP16");
			put("OCC5", "OCCUP2");
			put("OCC6", "OCCUP2");
			put("OCC7", "OCCUP2");
			put("OCC8", "OCCUP9");
			put("OCC9", "OCCUP8");
			put("OCC10", "OCCUP3");
			put("OCC11", "OCCUP4");
			put("OCC12", "OCCUP12");
			put("OCC13", "OCCUP18");
			put("OCC14", "OCCUP19");
			put("OCC15", "OCCUP2");
			put("OCC16", "OCCUP10");
			put("OCC17", "OCCUP11");
		}
	};

	private static final Map<String, String> nomineerelationmap = new HashMap<String, String>() {
		{
			put("REL_01", "Father");
			put("REL_02", "Mother");
			put("REL_03", "Sister");
			put("REL_04", "Brother");
			put("REL_05", "Son");
			put("REL_06", "Daughter");
			put("REL_08", "Spouse");
			put("REL_09", "Grandfather");
			put("REL_10", "Grand Mother");
			put("REL_11", "Father in Law");
			put("REL_12", "Brother in Law");
			put("REL_13", "Others");
			put("REL_14", "Son in Law");
			put("REL_15", "Daughter in Law");
			put("REL_16", "Cousin Son");
			put("REL_17", "Grand Daughter");
			put("REL_18", "Grand Son");
		}
	};

	private static final Map<String, String> appointeerelationmap = new HashMap<String, String>() {
		{
			put("APP_REL_01", "Mother");
			put("APP_REL_02", "Father");
			put("APP_REL_03", "Grand Father");
			put("APP_REL_04", "Grand Mother");
			put("APP_REL_05", "Brother");
			put("APP_REL_06", "Sister");
			put("APP_REL_07", "Brother in law");
			put("APP_REL_08", "Others");
		}
	};

	private static final Map<String, String> Relationmap = new HashMap<String, String>() {
		{
			put("REL_MED_01", "SELF");
			put("REL_MED_03", "SPOUSE-EMPLOYED");
			put("REL_MED_07", "FATHER");
			put("REL_MED_08", "MOTHER");
			put("REL_MED_06", "EMPLOYEE");
			put("REL_MED_09", "FATHER IN LAW");
			put("REL_MED_10", "MOTHER IN LAW");
			put("REL_MED_11", "BROTHER");
			put("REL_MED_12", "SISTER");
			put("REL_MED_13", "BROTHER IN LAW");
			put("REL_MED_14", "SISTER IN LAW");
			put("REL_MED_21", "SON IN LAW 1");
			put("REL_MED_24", "DAUGHTER IN LAW 1");
			put("REL_MED_27", "OTHERS");
			put("REL_01", "Self");
			put("REL_02", "Spouse");
			put("REL_03", "Dependand children");
			put("REL_04", "Dependand Parent");
			put("REL_06", "Employee");
			put("REL_07", "Father -in-law");
			put("REL_08", "mother-in-law");
			put("REL_09", "Brother");
			put("REL_10", "Sister");
			put("REL_11", "Brother in-law");
			put("REL_12", "Sister in-law");
			put("REL_13", "Son in Law 1");
			put("REL_16", "Daughter in law 1");
			put("REL_20", "Grand father");
			put("REL_21", "Grand mother");
			put("REL_22", "Aunt");
			put("REL_23", "Uncle");
			put("REL_19", "Others");
			put("REL_05", "member");
			put("REL_14", "Son in Law 1");
			put("REL_15", "Son in Law 1");
			put("REL_17", "Daughter in law 2");
			put("REL_18", "Daughter in law 3");
			put("REL_24", "Blood_Relatives");
			put("REL_25", "Dependant Brother");
			put("REL_26", "Dependant Sister");
			put("REL_MED_04", "SPOUSE-UNEMPLOYED");
			put("REL_MED_22", "SON IN LAW 2");
			put("REL_MED_23", "SON IN LAW 3");
			put("REL_MED_25", "DAUGHTER IN LAW 2");
			put("REL_MED_26", "DAUGHTER IN LAW 3");
		}
	};

	public String pdfExport(JSONObject proposalEtt) throws Exception {

		String filename = "";

		if (proposalEtt.getString("sourceSystem").equals("STAR_PURCHASE")) {

			filename = "/purchaseAddOn/" + proposalEtt.get("leadId") + "_p-purchaseAddOn.pdf";
		} else if (proposalEtt.getString("sourceSystem").equals("STAR_VENDOR_PURCHASE")) {

			filename = "/TravelBaseProposal/" + proposalEtt.get("leadId") + "_proposalcreate.pdf";
		} else {

			filename = "/renewalAddonProposal/" + proposalEtt.get("leadId") + "_p-renewalAddOn.pdf";
		}

		logger.info("ProposalForm.pdfExport(), proposalEtt :{} - filename:{}", proposalEtt, filename);

		try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

			OMPNewProposal ompNewProposal = mapper.readValue(proposalEtt.toString(), OMPNewProposal.class);

			ProductNameList productList = productRepo.getpaymentRecipt(ompNewProposal.getProductCode());

			Map<String, Object> parameters = new HashMap<String, Object>();

			parameters.put("Title", "STAR HEALTH AND ALLIED INSURANCE COMPANY LTD");
			parameters.put("policyname", productList.getProductName());
			parameters.put("QuotId", productList.getNameIR());
			parameters.put("sysid", "Unique Reference No."
					+ (StringUtils.isNotBlank(ompNewProposal.getQuoteId()) ? ompNewProposal.getQuoteId() : "-"));

			parameters.put("logo", "classpath:star-new-logo.png");
			parameters.put("TableHeaderName", "Following are the details entered to obtain your policy");

			parameters.put("Proposer Details", "Proposer Details:");

			// PropposerDetails
			parameters.put("propname", ompNewProposal.getObjPolicyEntryETT().getFirstName());

			String occupation = ompNewProposal.getObjPolicyEntryETT().getProposerOccupation();

			logger.info("occupation1 *****" + occupation);

			if (StringUtils.isEmpty(occupation)) {
				occupation = "OTHERS";
			}

			logger.info("ProposalForm.export(), occupation = " + occupation);

			parameters.put("occupation", occupatimap.get(occupation));

			parameters.put("nationality", "Indian");
			parameters.put("gstNumber", isNull(ompNewProposal.getObjPolicyEntryETT().getGstId()));
			parameters.put("gsttype", "");
			parameters.put("lastfour", isNull(ompNewProposal.getObjPolicyEntryETT().getAadharCard()));
			parameters.put("elanumber", isNull(ompNewProposal.getObjPolicyEntryETT().getEiaNumber()));

			parameters.put("dob", isNull(ompNewProposal.getObjPolicyEntryETT().getDateOfBirth()));

			String geneder = ompNewProposal.getObjPolicyEntryETT().getGender();
			String genderpdf = "";
			if ("M".equalsIgnoreCase(geneder)) {
				genderpdf = "Male";
			}
			if ("F".equalsIgnoreCase(geneder)) {
				genderpdf = "Female";
			}
			parameters.put("gender", genderpdf);

			parameters.put("AnnuIncome", ompNewProposal.getObjPolicyEntryETT().getProposerAnnualIncome());
			parameters.put("PanNumber", ompNewProposal.getObjPolicyEntryETT().getPanNo());
			String isAvilable = "No";
			if (StringUtils.isNotBlank(ompNewProposal.getObjPolicyEntryETT().getEiaNumber())) {
				isAvilable = "Yes";
			}

			parameters.put("IsEIAAvilable", isAvilable);
			parameters.put("socialSec", "No");

			parameters.put("OtherHealthCoer", "No");
			String isckyc = "No";
			if (StringUtils.isNotBlank(ompNewProposal.getObjPolicyEntryETT().getCkycNumber())) {
				isckyc = ompNewProposal.getObjPolicyEntryETT().getCkycNumber();
			}

			parameters.put("CKYC", isckyc);

			// Residential Address
			parameters.put("Address1", isNull(ompNewProposal.getObjPolicyEntryETT().getResiAddres1()));
			parameters.put("pincode", isNull(ompNewProposal.getObjPolicyEntryETT().getResiPinCode()));
			parameters.put("cityorvillage", isNull(ompNewProposal.getObjPolicyEntryETT().getResiCity()));
			parameters.put("mobileNumber", isNull(ompNewProposal.getObjPolicyEntryETT().getMobileNo()));
			parameters.put("distric", isNull(ompNewProposal.getObjPolicyEntryETT().getResiDistrict()));

			parameters.put("AddressLine2", isNull(ompNewProposal.getObjPolicyEntryETT().getResiAddres2()));
			parameters.put("StateCode", isNull(ompNewProposal.getObjPolicyEntryETT().getResiState()));
			parameters.put("Area", isNull(ompNewProposal.getObjPolicyEntryETT().getResiArea()));
			parameters.put("Email", isNull(ompNewProposal.getObjPolicyEntryETT().getMailId()));
			parameters.put("subDistric", isNull(ompNewProposal.getObjPolicyEntryETT().getResiSubDistrict()));

			// Communication Address
			parameters.put("commAddr1", isNull(ompNewProposal.getObjPolicyEntryETT().getAddress1()));
			parameters.put("commPincode", isNull(ompNewProposal.getObjPolicyEntryETT().getPincode()));
			parameters.put("commCityOrVillage", isNull(ompNewProposal.getObjPolicyEntryETT().getCity()));
			parameters.put("mobileNumber", isNull(ompNewProposal.getObjPolicyEntryETT().getMobileNo()));
			parameters.put("commDist", isNull(ompNewProposal.getObjPolicyEntryETT().getDistrict()));

			parameters.put("commAddr2", isNull(ompNewProposal.getObjPolicyEntryETT().getAddress2()));
			parameters.put("commStateCode", isNull(ompNewProposal.getObjPolicyEntryETT().getState()));
			parameters.put("commArea", isNull(ompNewProposal.getObjPolicyEntryETT().getArea()));
			parameters.put("Email", isNull(ompNewProposal.getObjPolicyEntryETT().getMailId()));
			parameters.put("commSubDist", isNull(ompNewProposal.getObjPolicyEntryETT().getSubDistrict()));

			List<Datasss> nomineDetails = new ArrayList<Datasss>();

			/*
			 * List<ProposerNomineeDetail> propposeNomineList =
			 * ompNewProposal.getObjPolicyEntryETT().getProposerNominee(); int i = 1; for
			 * (ProposerNomineeDetail proposerNominee : propposeNomineList) { Datasss
			 * nomineData = new Datasss(); nomineData.setLeftlabel("<u>Nominee Details " + i
			 * + " :<u><br><br>"); nomineData.setLeftparamValue(null);
			 * nomineData.setRightLable(null); nomineData.setRightLableValue(null);
			 * nomineDetails.add(nomineData);
			 * 
			 * // this param will be print black color text Datasss nomineData1 = new
			 * Datasss(); nomineData1.setLeftlabel("Nominee Name : ");
			 * nomineData1.setLeftparamValue(proposerNominee.getNomineeName());
			 * nomineData1.setRightLable("Nominee Age :");
			 * nomineData1.setRightLableValue(proposerNominee.getNomineeAge());
			 * nomineDetails.add(nomineData1); Datasss nomineData2 = new Datasss();
			 * 
			 * nomineData2.setLeftlabel("Nominee Relation : ");
			 * nomineData2.setLeftparamValue(proposerNominee.getNomineeRelationship());
			 * 
			 * nomineData2.setRightLable("Nominee Claim % :");
			 * nomineData2.setRightLableValue(proposerNominee.getNomineePercentage());
			 * nomineDetails.add(nomineData2);
			 * 
			 * // appointee details Datasss nomineDataAppointee = new Datasss();
			 * 
			 * nomineDataAppointee.setLeftlabel("<u>Appointee Details " + i +
			 * ":<u><br><br>"); nomineDataAppointee.setLeftparamValue(null);
			 * nomineDataAppointee.setRightLable(null);
			 * nomineDataAppointee.setRightLableValue(null);
			 * nomineDetails.add(nomineDataAppointee);
			 * 
			 * // this param will be print black color text Datasss nomineDataAppointee1 =
			 * new Datasss(); nomineDataAppointee1.setLeftlabel("Appointee Name :");
			 * nomineDataAppointee1.setLeftparamValue(proposerNominee.getAppointeeName());
			 * nomineDataAppointee1.setRightLable("Appointee Age:");
			 * nomineDataAppointee1.setRightLableValue(proposerNominee.getAppointeeAge());
			 * nomineDetails.add(nomineDataAppointee1); Datasss nomineDataAppointee2 = new
			 * Datasss();
			 * 
			 * nomineDataAppointee2.setLeftlabel("AppointeeRelation:");
			 * nomineDataAppointee2.setLeftparamValue(proposerNominee.
			 * getAppointeeRelationship());
			 * 
			 * nomineDataAppointee2.setRightLable(null);
			 * nomineDataAppointee2.setRightLableValue(null);
			 * nomineDetails.add(nomineDataAppointee2); i++;
			 * 
			 * }
			 */

			// Plan Details;
			Datasss PlanDetils = new Datasss();
			PlanDetils.setLeftlabel("<u>Plan Details :<u><br><br>");
			PlanDetils.setLeftparamValue(null);
			PlanDetils.setRightLable(null);
			PlanDetils.setRightLableValue(null);
			nomineDetails.add(PlanDetils);

			Datasss PlanDetils1 = new Datasss();
			PlanDetils1.setLeftlabel("Start Date :");
			PlanDetils1.setLeftparamValue(ompNewProposal.getObjPolicyEntryETT().getPolFmDt());
			PlanDetils1.setRightLable("End Date :");
			PlanDetils1.setRightLableValue(ompNewProposal.getObjPolicyEntryETT().getPolToDt());
			nomineDetails.add(PlanDetils1);

			Datasss PlanDetils3 = new Datasss();
			PlanDetils3.setLeftlabel("Policy Period :");
			PlanDetils3.setLeftparamValue("1 Year");
			PlanDetils3.setRightLable("Scheme :");
			PlanDetils3.setRightLableValue(ompNewProposal.getObjPolicyEntryETT().getScheme());
			nomineDetails.add(PlanDetils3);

			Datasss PlanDetils4 = new Datasss();
			PlanDetils4.setLeftlabel("Sum Insured :");
			PlanDetils4.setLeftparamValue(ompNewProposal.getObjPolicyEntryETT().getSumInsured());
			PlanDetils4.setRightLable("Installment Plan :");
			PlanDetils4.setRightLableValue(ompNewProposal.getObjPolicyEntryETT().getPlan());
			nomineDetails.add(PlanDetils4);

			// Bank Details
			Datasss bankDetails = new Datasss();
			bankDetails.setLeftlabel("<u>Bank Details:<u><br><br>");
			bankDetails.setLeftparamValue(null);
			bankDetails.setRightLable(null);
			bankDetails.setRightLableValue(null);
			nomineDetails.add(bankDetails);

			Datasss bankDetails1 = new Datasss();
			bankDetails1.setLeftlabel("Account Number :");
			bankDetails1.setLeftparamValue(ompNewProposal.getObjPolicyEntryETT().getProposerBank().getAccountNo());
			bankDetails1.setRightLable("Type of Account : ");
			bankDetails1.setRightLableValue(
					typeOfAccount.get(ompNewProposal.getObjPolicyEntryETT().getProposerBank().getAccountType().trim()));
			nomineDetails.add(bankDetails1);

			Datasss bankDetails2 = new Datasss();
			bankDetails2.setLeftlabel("Bank Name : ");
			bankDetails2.setLeftparamValue(ompNewProposal.getObjPolicyEntryETT().getProposerBank().getBankName());
			bankDetails2.setRightLable("Bank Branch : ");
			bankDetails2
					.setRightLableValue(ompNewProposal.getObjPolicyEntryETT().getProposerBank().getBankBranchName());
			nomineDetails.add(bankDetails2);

			Datasss bankDetails3 = new Datasss();
			bankDetails3.setLeftlabel("IFSC Code : ");
			bankDetails3.setLeftparamValue(ompNewProposal.getObjPolicyEntryETT().getProposerBank().getIfscCode());
			nomineDetails.add(bankDetails3);

			// insured Details
			PDFUtil pdfUtil = new PDFUtil();
			List<OMPProposalRiskETT> riskInfo = ompNewProposal.getObjPolicyEntryETT().getRiskInfo();
			int riskSerialNo = 1;
			for (OMPProposalRiskETT riskInfoReq : riskInfo) {

				Datasss insureDetails = new Datasss();
				insureDetails.setLeftlabel("<u>Insured " + riskSerialNo + " :<u><br><br>");
				insureDetails.setLeftparamValue(null);
				insureDetails.setRightLable(null);
				insureDetails.setRightLableValue(null);
				nomineDetails.add(insureDetails);

				Datasss insureDetails1 = new Datasss();
				insureDetails1.setLeftlabel("Relationship with Proposer :<br><br>");
				insureDetails1.setLeftparamValue(getappointieeRelation(riskInfoReq.getInsRelation()));
				insureDetails1.setRightLable("Date Of Birth : ");
				insureDetails1.setRightLableValue(riskInfoReq.getDateOfBirth());
				nomineDetails.add(insureDetails1);

				Datasss insureDetails2 = new Datasss();
				insureDetails2.setLeftlabel("Height :");
				insureDetails2.setLeftparamValue(
						StringUtils.isNotBlank(riskInfoReq.getHeight()) ? (riskInfoReq.getHeight() + " mts") : "0 mts");
				insureDetails2.setRightLable("Name :");
				insureDetails2.setRightLableValue(riskInfoReq.getInsuredName());
				nomineDetails.add(insureDetails2);

				Datasss insureDetails3 = new Datasss();
				insureDetails3.setLeftlabel("Occupation :");
				insureDetails3.setLeftparamValue(occupatimap.get(riskInfoReq.getOccupation()));
				insureDetails3.setRightLable("Gender :");
				insureDetails3.setRightLableValue(riskInfoReq.getInsGender());
				nomineDetails.add(insureDetails3);

				Datasss insureDetails4 = new Datasss();
				insureDetails4.setLeftlabel("Weight :");
				insureDetails4.setLeftparamValue(
						StringUtils.isNotBlank(riskInfoReq.getWeight()) ? (riskInfoReq.getWeight() + " kg") : "0 kg");
				insureDetails4.setRightLable("Engage Manual Labour :");
				insureDetails4.setRightLableValue("No");
				nomineDetails.add(insureDetails4);

				Datasss insureDetails5 = new Datasss();
				insureDetails5.setLeftlabel("Engage WinterSports :<br><br>");
				insureDetails5.setLeftparamValue("No");
				insureDetails5.setRightLable(null);
				insureDetails5.setRightLableValue(null);

				pdfUtil.addQuestionHeader(nomineDetails, "<u>Health History<u><br><br>");

				if (StringUtils.isNotBlank(riskInfoReq.getPreExstDisease())
						&& !("NONE".equalsIgnoreCase(riskInfoReq.getPreExstDisease()))) {

					pdfUtil.setOptionData(nomineDetails, "Do you have any health problems?", "Yes");
				} else {

					pdfUtil.setOptionData(nomineDetails, "Do you have any health problems?", "No");
				}

				if ("STAR_PURCHASE".equals(ompNewProposal.getSourceSystem())) {

					if (riskSerialNo == riskInfo.size()) {
						Datasss underLine = new Datasss();
						underLine.setMediQuestions(null);
						underLine.setColorText(null);
						underLine.setLeftparamValue(null);
						underLine.setRightLable(null);
						underLine.setRightLableValue(null);
						underLine.setLine("Y");
						nomineDetails.add(underLine);
						Datasss totalAmountData = new Datasss();
						totalAmountData.setMediQuestions("Cover Description" + getSpace() + "Amount");
						totalAmountData.setColorText("Y");
						totalAmountData.setLeftparamValue(null);
						totalAmountData.setRightLable(null);
						totalAmountData.setRightLableValue(null);
						nomineDetails.add(totalAmountData);

						Datasss totalAmountData1 = new Datasss();

						String coreespreium = ompNewProposal.getObjPolicyEntryETT().getTotalPremium();

						totalAmountData1.setMediQuestions(
								"<font color='#354BA0'>TOTAL PREMIUM &nbsp; &nbsp; &nbsp;</font>" + coreespreium);
						totalAmountData1.setColorText("N");
						totalAmountData1.setLeftparamValue(null);
						totalAmountData1.setRightLable(null);
						totalAmountData1.setRightLableValue(null);
						nomineDetails.add(totalAmountData1);
						Datasss totalAmountData2 = new Datasss();
						String gst = ompNewProposal.getObjPolicyEntryETT().getTotalGst();
						totalAmountData2.setMediQuestions(
								"<font color='#354BA0'>GST &nbsp;  &nbsp; &nbsp; &nbsp;&nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; </font>"
										+ gst);
						totalAmountData2.setColorText("N");
						totalAmountData2.setLeftparamValue(null);
						totalAmountData2.setRightLable(null);
						totalAmountData2.setRightLableValue(null);
						nomineDetails.add(totalAmountData2);

						Datasss totalAmountData3 = new Datasss();
						String totalPreium = ompNewProposal.getObjPolicyEntryETT().getTotalAmount();
						totalAmountData3.setMediQuestions(
								"<font color='#354BA0'>TOTAL AMOUNT &nbsp; &nbsp; &nbsp;</font>" + totalPreium);
						totalAmountData3.setColorText("N");
						totalAmountData3.setLeftparamValue(null);
						totalAmountData3.setRightLable(null);
						totalAmountData3.setRightLableValue(null);
						nomineDetails.add(totalAmountData3);

						Datasss underLine1 = new Datasss();
						// reflexQuestion.setMediQuestions("<u>Reflex Medical questions: <u><br><br>");
						underLine1.setMediQuestions(null);
						underLine1.setColorText(null);
						underLine1.setLeftparamValue(null);
						underLine1.setRightLable(null);
						underLine1.setRightLableValue(null);
						underLine1.setLine("Y");
						nomineDetails.add(underLine1);

					}
				}

				riskSerialNo++;
			}

			Datasss medicalDecalrations = new Datasss();
			// reflexQuestion.setMediQuestions("<u>Reflex Medical questions: <u><br><br>");
			medicalDecalrations.setMediQuestions("<u>Medical Declaration:<u>");
			medicalDecalrations.setColorText("Y");
			medicalDecalrations.setLeftparamValue(null);
			medicalDecalrations.setRightLable(null);
			medicalDecalrations.setRightLableValue(null);
			nomineDetails.add(medicalDecalrations);

			Datasss medicalDecalrations1 = new Datasss();
			// reflexQuestion.setMediQuestions("<u>Reflex Medical questions: <u><br><br>");
			medicalDecalrations1.setMediQuestions(
					"Have you or any member of your family proposed to be insured, suffered or are suffering from any\r\n"
							+ "disease/ailment/adverse medical condition of any kind especially Heart/Stroke/Cancer/Renal\r\n"
							+ "disorder/Alzheimer's disease/Parkinsons's disease");
			medicalDecalrations1.setColorText("Y");
			medicalDecalrations1.setLeftparamValue(null);
			medicalDecalrations1.setRightLable(null);
			medicalDecalrations1.setRightLableValue(null);
			nomineDetails.add(medicalDecalrations1);

			Datasss medicalDecalrations2 = new Datasss();
			// reflexQuestion.setMediQuestions("<u>Reflex Medical questions: <u><br><br>");
			medicalDecalrations2.setMediQuestions("No");
			medicalDecalrations2.setColorText("N");
			medicalDecalrations2.setLeftparamValue(null);
			medicalDecalrations2.setRightLable(null);
			medicalDecalrations2.setRightLableValue(null);
			nomineDetails.add(medicalDecalrations2);

			Datasss agenedec = new Datasss();
			// reflexQuestion.setMediQuestions("<u>Reflex Medical questions: <u><br><br>");
			agenedec.setMediQuestions("<u>Agent Declaration:<u>");
			agenedec.setColorText("Y");
			agenedec.setLeftparamValue(null);
			agenedec.setRightLable(null);
			agenedec.setRightLableValue(null);
			nomineDetails.add(agenedec);

			Datasss agentDecalrations = new Datasss();
			// reflexQuestion.setMediQuestions("<u>Reflex Medical questions: <u><br><br>");
			agentDecalrations.setMediQuestions(
					"I / We confirm that the product‘s suitability has been explained to the proposer. The information furnished in the proposal is true to the best of my knowledge and recommend acceptance of the proposal. (Please Enclose Insurance Agent’s Confidential Report, If Any)");
			agentDecalrations.setColorText("Y");
			agentDecalrations.setLeftparamValue(null);
			agentDecalrations.setRightLable(null);
			agentDecalrations.setRightLableValue(null);
			nomineDetails.add(agentDecalrations);

			Datasss agentDecalrations1 = new Datasss();
			// reflexQuestion.setMediQuestions("<u>Reflex Medical questions: <u><br><br>");
			agentDecalrations1.setMediQuestions("Yes");
			agentDecalrations1.setColorText("N");
			agentDecalrations1.setLeftparamValue(null);
			agentDecalrations1.setRightLable(null);
			agentDecalrations1.setRightLableValue(null);
			nomineDetails.add(agentDecalrations1);

			Datasss Declaration = new Datasss();
			// reflexQuestion.setMediQuestions("<u>Reflex Medical questions: <u><br><br>");
			Declaration.setMediQuestions("<u>Declaration<u>");
			Declaration.setColorText("Y");
			Declaration.setLeftparamValue(null);
			Declaration.setRightLable(null);
			Declaration.setRightLableValue(null);
			nomineDetails.add(Declaration);

			Datasss declaration1 = new Datasss();
			// reflexQuestion.setMediQuestions("<u>Reflex Medical questions: <u><br><br>");
			declaration1.setMediQuestions(
					"I hereby declare, on behalf of all persons proposed to be insured, that the above statements, answers and/or particulars given by me are true and complete in all respects to the best of my knowledge and that I am authorised to propose on behalf of these persons. I understand that the information provided by me will form the basis of the insurance policy, is subject to the Board approved underwriting policy of the insurance company and that the policy will come into force only after full payment of the premium chargeable. I understand that acceptance of the proposal is subject to evaluation of the proposal by Company's medical team I further declare that I will notify in writing any change occurring in the occupation or general health of the person proposed for insurance after the proposal has been submitted but before communication of the risk acceptance by the company. I declare that I consent to the company seeking medical information from any doctor or hospital who/which at any time has attended on the person to be insured or from any past or present employer concerning anything which affects the physical or mental health of the person to be insured and seeking information from any insurer to whom an application for insurance on the person to be insured has been made for the purpose of underwriting the proposal and/or claim settlement. I authorize the company to share information pertaining to my proposal including the medical records of the person to be insured for the sole purpose of underwriting the proposal and/or claims settlement and with any Governmental and/or Regulatory authority. I confirm that the payment is made through my card / bank account. I also confirm that the source of funds for premium paid under this policy is legal. I hereby confirm that the features of the product have been understood by me. I hereby authorize Star Health and Allied Insurance Company to contact me. It will override my registry on the NCPR<br><br>");
			declaration1.setColorText("Y");
			declaration1.setLeftparamValue(null);
			declaration1.setRightLable(null);
			declaration1.setRightLableValue(null);
			nomineDetails.add(declaration1);

			pdfUtil.addQuestionHeader(nomineDetails, "<u>Prohibition of rebates:<u>");
			pdfUtil.addQuestionHeader(nomineDetails,
					"Section 41 of the Insurance Act 1938: No person shall allow or offer to allow either directly or indirectly as an inducement to any person to take out or renew or continue an insurance in respect of any kind of risk relation to lives or property in India, any rebate of the whole or part of the commission payable or any rebate of the premium shown on the policy, nor shall any person taking out or renewing or continuing a policy accept any rebate, except such rebate as may be allowed in accordance with the published prospectuses or tables of the insurer.");
			pdfUtil.addQuestionHeader(nomineDetails,
					"Any person making default in complying with the provision of this section shall be liable for a penalty\r\n"
							+ "which may extend to ten lakh rupees");
			pdfUtil.addQuestionHeader(nomineDetails,
					"Please note that the Payment to be made only from Proposer’s Card / Bank Account");

			pdfUtil.addQuestionHeader(nomineDetails,
					"I also confirm that the source of funds for premium paid under this policy is legal.");

			DateTimeFormatter format = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
			String formatDateTime = LocalDateTime.now().format(format);
			pdfUtil.addQuestionHeader(nomineDetails, "Authenticated through OTP at" + formatDateTime);

			pdfUtil.addQuestionHeader(nomineDetails, "<u>Go Green Initiative:<u>");
			pdfUtil.addQuestionHeader(nomineDetails,
					"Please note that the policy document for this product will be delivered over email. If you require a physical\r\n"
							+ "copy of the policy document, kindly contact our customer care or consult your advisor. Join us in our\r\n"
							+ "efforts to promote a more sustainable, eco-friendly, and cleaner environment.");

			JRBeanCollectionDataSource nomineeBean = new JRBeanCollectionDataSource(nomineDetails);

			parameters.put("NomineeDataSource", nomineeBean);

			// socialQuestions
			if (BancsConstant.Y.equals(ompNewProposal.getObjPolicyEntryETT().getSocialYN())) {
				parameters.put("SocialQuestionHdr", "socialQuestion");
				List<SocialQuestions> socialQuestions = new ArrayList<SocialQuestions>();

				parameters.put("SocialQuestionHdr", "Social Status");
				socialQuestions.add(new SocialQuestions("Please choose Yes in case of BPL families, Disabled Persons"
						+ "etc, Persons working in UnOrganized/Informal Sectors aksdmkaskdsakdskadksadkaskandkjaskdjksjdkjsky",
						"NO"));

				socialQuestions
						.add(new SocialQuestions("Please choose Yes if you are working in UnOrganized Sector", "NO"));

				socialQuestions
						.add(new SocialQuestions("Please choose Yes if you are working in Informal Sector", "NO"));
				socialQuestions.add(new SocialQuestions(
						"Please choose Yes if you are Economically Vulnerable or" + "Backward Classes", "NO"));

				JRBeanCollectionDataSource SocialQuestions = new JRBeanCollectionDataSource(socialQuestions);
			} else {
				parameters.put("SocialSector", null);
			}
			// social question End

			JRBeanCollectionDataSource declationQuestions = new JRBeanCollectionDataSource(QuestionList.getQuestion());
			parameters.put("DeclartionCovers", declationQuestions);

			InputStream reportStream = Thread.currentThread().getContextClassLoader()
					.getResourceAsStream("OtherProducts.jrxml");

			JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);

			JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, new JREmptyDataSource());

			JasperExportManager.exportReportToPdfStream(jasperPrint, outputStream);

//			JasperExportManager.exportReportToPdfFile(jasperPrint, "D:\\" + filename);

			if (proposalEtt.getString("sourceSystem").equals("STAR_PURCHASE")) {

				uploadFileTos3bucket(filename, new ByteArrayInputStream(outputStream.toByteArray()));
			} else if (proposalEtt.getString("sourceSystem").equals("STAR_VENDOR_PURCHASE")) {

				uploadFileTos3bucket(filename, new ByteArrayInputStream(outputStream.toByteArray()));
			} else {

				uploadFileTos3bucket(filename, new ByteArrayInputStream(outputStream.toByteArray()));
			}

		} catch (Exception ex) {

			logger.error("ProposalForm.pdfExport(), Exception :{}", ex);
		} finally {

			logger.info("ProposalForm.pdfExport(), PDF generated successfully");
		}

		return filename;
	}

	public String export(JSONObject proposalEtt) throws Exception {

		logger.info("ProposalForm.export(), proposalEtt1 = " + proposalEtt);

		String filename = "";

		if (proposalEtt.getString("sourceSystem").equals("STAR_PURCHASE")) {

			filename = "/purchaseAddOn/" + proposalEtt.get("leadId") + "_p-purchaseAddOn.pdf";
//			filename = "demo.pdf";
		} else {

			filename = "/renewalAddonProposal/" + proposalEtt.get("leadId") + "_p-renewalAddOn.pdf";
		}

		logger.info("ProposalForm.export(), proposalEtt = " + proposalEtt + ", filename = " + filename);

		try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

			OMPNewProposal clientobject = mapper.readValue(proposalEtt.toString(), OMPNewProposal.class);

			ProductNameList productList = productRepo.getpaymentRecipt(clientobject.getProductCode());

			Map<String, Object> parameters = new HashMap<String, Object>();

			parameters.put("Title", "STAR HEALTH AND ALLIED INSURANCE COMPANY LTD");
			parameters.put("policyname", productList.getProductName());
			parameters.put("QuotId", productList.getNameIR());
			parameters.put("sysid", "Unique Reference No. SHAI/PR0020");

			parameters.put("logo", "classpath:star-new-logo.png");
			parameters.put("TableHeaderName", "Following are the details entered to obtain your policy");

			parameters.put("Proposer Details", "Proposer Details:");

			// PropposerDetails
			parameters.put("propname", clientobject.getObjPolicyEntryETT().getFirstName());

			String occupation = clientobject.getObjPolicyEntryETT().getProposerOccupation();

			logger.info("occupation1 *****" + occupation);

			if (StringUtils.isEmpty(occupation)) {
				occupation = "OTHERS";
			}

			logger.info("ProposalForm.export(), occupation = " + occupation);

			parameters.put("occupation", "");

			parameters.put("nationality", "Indian");
			parameters.put("gstNumber", isNull(clientobject.getObjPolicyEntryETT().getGstId()));
			parameters.put("gsttype", "");
			parameters.put("lastfour", isNull(clientobject.getObjPolicyEntryETT().getAadharCard()));
			parameters.put("elanumber", isNull(clientobject.getObjPolicyEntryETT().getEiaNumber()));

			parameters.put("dob", isNull(clientobject.getObjPolicyEntryETT().getDateOfBirth()));

			String geneder = clientobject.getObjPolicyEntryETT().getGender();
			String genderpdf = "";
			if ("M".equalsIgnoreCase(geneder)) {
				genderpdf = "Male";
			}
			if ("F".equalsIgnoreCase(geneder)) {
				genderpdf = "Female";
			}
			parameters.put("gender", genderpdf);

			parameters.put("AnnuIncome", "");
			parameters.put("PanNumber", clientobject.getObjPolicyEntryETT().getPanNo());
			String isAvilable = "No";
			if (StringUtils.isNotBlank(clientobject.getObjPolicyEntryETT().getEiaNumber())) {
				isAvilable = "Yes";
			}

			parameters.put("IsEIAAvilable", isAvilable);
			parameters.put("socialSec", "No");

			parameters.put("OtherHealthCoer", "No");
			String isckyc = "No";
			if (StringUtils.isNotBlank(clientobject.getObjPolicyEntryETT().getCkycNumber())) {
				isckyc = clientobject.getObjPolicyEntryETT().getCkycNumber();
			}

			parameters.put("CKYC", isckyc);

			// Residential Address
			parameters.put("Address1", isNull(clientobject.getObjPolicyEntryETT().getResiAddres1()));
			parameters.put("pincode", isNull(clientobject.getObjPolicyEntryETT().getResiPinCode()));
			parameters.put("cityorvillage", isNull(clientobject.getObjPolicyEntryETT().getResiCity()));
			parameters.put("mobileNumber", isNull(clientobject.getObjPolicyEntryETT().getMobileNo()));
			parameters.put("distric", isNull(clientobject.getObjPolicyEntryETT().getResiDistrict()));

			parameters.put("AddressLine2", clientobject.getObjPolicyEntryETT().getResiAddres2());
			parameters.put("StateCode", isNull(clientobject.getObjPolicyEntryETT().getResiState()));
			parameters.put("Area", isNull(clientobject.getObjPolicyEntryETT().getResiArea()));
			parameters.put("Email", isNull(clientobject.getObjPolicyEntryETT().getMailId()));
			parameters.put("subDistric", isNull(clientobject.getObjPolicyEntryETT().getResiSubDistrict()));

			// Communication Address
			parameters.put("commAddr1", isNull(clientobject.getObjPolicyEntryETT().getAddress1()));
			parameters.put("commPincode", isNull(clientobject.getObjPolicyEntryETT().getPincode()));
			parameters.put("commCityOrVillage", isNull(clientobject.getObjPolicyEntryETT().getCity()));
			parameters.put("mobileNumber", isNull(clientobject.getObjPolicyEntryETT().getMobileNo()));
			parameters.put("commDist", isNull(clientobject.getObjPolicyEntryETT().getDistrict()));

			parameters.put("commAddr2", isNull(clientobject.getObjPolicyEntryETT().getAddress2()));
			parameters.put("commStateCode", isNull(clientobject.getObjPolicyEntryETT().getState()));
			parameters.put("commArea", isNull(clientobject.getObjPolicyEntryETT().getArea()));
			parameters.put("Email", isNull(clientobject.getObjPolicyEntryETT().getMailId()));
			parameters.put("commSubDist", isNull(clientobject.getObjPolicyEntryETT().getSubDistrict()));

			List<Datasss> nomineDetails = new ArrayList<Datasss>();

			List<ProposerNomineeDetail> nomineeDet = clientobject.getObjPolicyEntryETT().getProposerNominee();

			if (null != nomineeDet) {
				int nomineeSerialNo = 1;
				for (ProposerNomineeDetail nominee : nomineeDet) {
					
					Datasss nomineeDet0 = new Datasss();
					nomineeDet0.setMediQuestions("<u>Nominee " + nomineeSerialNo + " Details :<u><br><br>");
					nomineeDet0.setLeftlabel(null);
					nomineeDet0.setLeftparamValue(null);
					nomineeDet0.setRightLable(null);
					nomineeDet0.setRightLableValue(null);
					nomineDetails.add(nomineeDet0);

					Datasss nomineeDet1 = new Datasss();
					nomineeDet1.setLeftlabel("Nominee Name :");
					nomineeDet1.setLeftparamValue(
							StringUtils.isNotBlank(nominee.getNomineeName()) ? nominee.getNomineeName() : "");
					nomineeDet1.setRightLable("Nominee Relation :");
					nomineeDet1.setRightLableValue(StringUtils.isNotBlank(nominee.getNomineeRelationship())
							? nomineeRelationshipMap.get(nominee.getNomineeRelationship().trim())
							: "");
					nomineDetails.add(nomineeDet1);

					Datasss nomineeDet2 = new Datasss();
					nomineeDet2.setLeftlabel("Nominee Age :");
					nomineeDet2.setLeftparamValue(
							StringUtils.isNotBlank(nominee.getNomineeAge()) ? nominee.getNomineeAge() : "");
					nomineeDet2.setRightLable("Nominee DOB :");
					nomineeDet2.setRightLableValue(
							StringUtils.isNotBlank(nominee.getNomineeDob()) ? nominee.getNomineeDob() : "");
					nomineDetails.add(nomineeDet2);

					Datasss nomineeDet3 = new Datasss();
					nomineeDet3.setLeftlabel("Nominee    Percentage :");
					nomineeDet3.setLeftparamValue(
							StringUtils.isNotBlank(nominee.getNomineePercentage()) ? nominee.getNomineePercentage() : "");
					nomineDetails.add(nomineeDet3);

					if (StringUtils.isNotBlank(nominee.getAppointeeName())) {
						
						Datasss appointeeDet0 = new Datasss();
						appointeeDet0.setMediQuestions("<br><u>Nominee " + nomineeSerialNo + " Appointee Details :<u><br><br>");
						appointeeDet0.setLeftlabel(null);
						appointeeDet0.setLeftparamValue(null);
						appointeeDet0.setRightLable(null);
						appointeeDet0.setRightLableValue(null);
						nomineDetails.add(appointeeDet0);

						Datasss appointeeDet1 = new Datasss();
						appointeeDet1.setLeftlabel("Appointee Name :");
						appointeeDet1.setLeftparamValue(
								StringUtils.isNotBlank(nominee.getAppointeeName()) ? nominee.getAppointeeName() : "");
						appointeeDet1.setRightLable("Appointee Relation :");
						appointeeDet1.setRightLableValue(StringUtils.isNotBlank(nominee.getAppointeeRelationship())
								? appointeeRelationshipMap.get(nominee.getAppointeeRelationship().trim())
								: "");
						nomineDetails.add(appointeeDet1);

						Datasss appointeeDet2 = new Datasss();
						appointeeDet2.setLeftlabel("Appointee Age :");
						appointeeDet2.setLeftparamValue(
								StringUtils.isNotBlank(nominee.getAppointeeAge()) ? nominee.getAppointeeAge() : "");
						appointeeDet2.setRightLable("Appointee DOB :");
						appointeeDet2.setRightLableValue(
								StringUtils.isNotBlank(nominee.getAppointeeDOB()) ? nominee.getAppointeeDOB() : "");
						nomineDetails.add(appointeeDet2);

					}
					nomineeSerialNo++;
				}
			}

			// Plan Details;
			Datasss PlanDetils = new Datasss();
			PlanDetils.setLeftlabel("<br><u>Plan Details :<u><br><br>");
			PlanDetils.setLeftparamValue(null);
			PlanDetils.setRightLable(null);
			PlanDetils.setRightLableValue(null);
			nomineDetails.add(PlanDetils);

			ProposalAnswers proposalAns = clientobject.getProposalAnswers();
			Datasss PlanDetils1 = new Datasss();
			PlanDetils1.setLeftlabel("Start Date :");
			PlanDetils1.setLeftparamValue(Objects.nonNull(proposalAns) ? proposalAns.getTravelquestion4() : "");
			PlanDetils1.setRightLable("End Date :");
			PlanDetils1.setRightLableValue(Objects.nonNull(proposalAns) ? proposalAns.getTravelquestion5() : "");
			nomineDetails.add(PlanDetils1);

			Datasss PlanDetils3 = new Datasss();
			PlanDetils3.setLeftlabel("Policy Period :");
			PlanDetils3.setLeftparamValue(
					Objects.nonNull(proposalAns) ? (proposalAns.getTravelquestion6() + " days") : "");
			PlanDetils3.setRightLable("Scheme :");
			PlanDetils3.setRightLableValue(clientobject.getObjPolicyEntryETT().getScheme());
			nomineDetails.add(PlanDetils3);

			Datasss PlanDetils4 = new Datasss();
			PlanDetils4.setLeftlabel("Sum Insured :");
			PlanDetils4.setLeftparamValue(clientobject.getObjPolicyEntryETT().getSumInsured());
			PlanDetils4.setRightLable("Installment Plan :");
			PlanDetils4.setRightLableValue("");
			nomineDetails.add(PlanDetils4);

			// Bank Details
			Datasss bankDetails = new Datasss();
			bankDetails.setLeftlabel("<u>Bank Details:<u><br><br>");
			bankDetails.setLeftparamValue(null);
			bankDetails.setRightLable(null);
			bankDetails.setRightLableValue(null);
			nomineDetails.add(bankDetails);

			Datasss bankDetails1 = new Datasss();
			bankDetails1.setLeftlabel("Account Number :");
			bankDetails1.setLeftparamValue(clientobject.getObjPolicyEntryETT().getProposerBank().getAccountNo());
			bankDetails1.setRightLable("Type of Account : ");
			bankDetails1.setRightLableValue(
					typeOfAccount.get(clientobject.getObjPolicyEntryETT().getProposerBank().getAccountType().trim()));
			nomineDetails.add(bankDetails1);

			Datasss bankDetails2 = new Datasss();
			bankDetails2.setLeftlabel("Bank Name : ");
			bankDetails2.setLeftparamValue(clientobject.getObjPolicyEntryETT().getProposerBank().getBankName());
			bankDetails2.setRightLable("Bank Branch : ");
			bankDetails2.setRightLableValue(clientobject.getObjPolicyEntryETT().getProposerBank().getBankBranchName());
			nomineDetails.add(bankDetails2);

			Datasss bankDetails3 = new Datasss();
			bankDetails3.setLeftlabel("IFSC Code : ");
			bankDetails3.setLeftparamValue(clientobject.getObjPolicyEntryETT().getProposerBank().getIfscCode());
			nomineDetails.add(bankDetails3);

			// insured Details
			PDFUtil pdfUtil = new PDFUtil();
			List<OMPProposalRiskETT> riskInfo = clientobject.getObjPolicyEntryETT().getRiskInfo();
			int riskSerialNo = 1;
			for (OMPProposalRiskETT riskInfoReq : riskInfo) {

				Datasss insureDetails = new Datasss();
				insureDetails.setLeftlabel("<u>Insured " + riskSerialNo + " :<u><br><br>");
				insureDetails.setLeftparamValue(null);
				insureDetails.setRightLable(null);
				insureDetails.setRightLableValue(null);
				nomineDetails.add(insureDetails);

				Datasss insureDetails1 = new Datasss();
				insureDetails1.setLeftlabel("Relationship with Proposer :<br><br>");
				// insureDetails1.setLeftparamValue(riskInfoReq.getInsRelation());
				insureDetails1.setLeftparamValue("Self");
				insureDetails1.setRightLable("Date Of Birth : ");
				insureDetails1.setRightLableValue(riskInfoReq.getDateOfBirth());
				nomineDetails.add(insureDetails1);

				Datasss insureDetails2 = new Datasss();
				insureDetails2.setLeftlabel("Height :");
				insureDetails2.setLeftparamValue(
						StringUtils.isNotBlank(riskInfoReq.getHeight()) ? (riskInfoReq.getHeight() + " mts") : "0 mts");
				insureDetails2.setRightLable("Name :");
				insureDetails2.setRightLableValue(riskInfoReq.getInsuredName());
				nomineDetails.add(insureDetails2);

				Datasss insureDetails3 = new Datasss();
				insureDetails3.setLeftlabel("Occupation :");
				insureDetails3.setLeftparamValue(occupatimap.get(riskInfoReq.getOccupation()));
				insureDetails3.setRightLable("Gender :");
				insureDetails3.setRightLableValue(getGender(riskInfoReq.getInsGender()));
				nomineDetails.add(insureDetails3);

				Datasss insureDetails4 = new Datasss();
				insureDetails4.setLeftlabel("Weight :");
				insureDetails4.setLeftparamValue(
						StringUtils.isNotBlank(riskInfoReq.getWeight()) ? (riskInfoReq.getWeight() + " kg") : "0 kg");
				insureDetails4.setRightLable("Engage Manual Labour :");
				insureDetails4.setRightLableValue("No");
				nomineDetails.add(insureDetails4);

				Datasss insureDetails5 = new Datasss();
				insureDetails5.setLeftlabel("Engage WinterSports :<br><br>");
				insureDetails5.setLeftparamValue("No");
				insureDetails5.setRightLable("Plan :<br><br>");
				insureDetails5.setRightLableValue(riskInfoReq.getPlan());
				nomineDetails.add(insureDetails5);

				String passportNo = "", passportExpDate = "";

				if (StringUtils.isNotBlank(riskInfoReq.getProposalAnswers())) {

					ProposalAnswers proposalAnswer = mapper.readValue(riskInfoReq.getProposalAnswers(),
							ProposalAnswers.class);

					if (Objects.nonNull(proposalAnswer) && StringUtils.isNotBlank(proposalAnswer.getInspassportno())) {

						passportNo = proposalAnswer.getInspassportno();
					}

					if (Objects.nonNull(proposalAnswer)
							&& StringUtils.isNotBlank(proposalAnswer.getInspassportexpirydate())) {

						passportExpDate = proposalAnswer.getInspassportexpirydate();
					}
				}

				Datasss insureDetails6 = new Datasss();
				insureDetails6.setLeftlabel("Passport Number :<br><br>");
				insureDetails6.setLeftparamValue(passportNo);
				insureDetails6.setRightLable("Passport Expiry Date :<br><br>");
				insureDetails6.setRightLableValue(passportExpDate);
				nomineDetails.add(insureDetails6);

				Datasss insureDetails7 = new Datasss();
				insureDetails7.setLeftlabel("Number of days :<br><br>");
				insureDetails7.setLeftparamValue(
						(Objects.nonNull(proposalAns) && StringUtils.isNotBlank(proposalAns.getTravelquestion6()))
								? proposalAns.getTravelquestion6()
								: "");
				insureDetails7.setRightLable("Purpose of Visit :<br><br>");
				insureDetails7.setRightLableValue(
						Objects.nonNull(proposalAns) && StringUtils.isNotBlank(proposalAns.getTravelquestion7())
								? proposalAns.getTravelquestion7()
								: "");
				nomineDetails.add(insureDetails7);

				Datasss insureDetails8 = new Datasss();
				insureDetails8.setLeftlabel("Travel includes USA/Canada :<br><br>");
				insureDetails8.setLeftparamValue(
						(Objects.nonNull(proposalAns) && StringUtils.isNotBlank(proposalAns.getTravelquestion1()))
								? proposalAns.getTravelquestion1()
								: "");
				insureDetails8.setRightLable(null);
				insureDetails8.setRightLableValue(null);
				nomineDetails.add(insureDetails8);

				pdfUtil.addQuestionHeader(nomineDetails, "<u>Health History<u><br><br>");

				if (StringUtils.isNotBlank(riskInfoReq.getPreExstDisease())
						&& !("NONE".equalsIgnoreCase(riskInfoReq.getPreExstDisease()))) {

					pdfUtil.setOptionData(nomineDetails, "Do you have any health problems?", "Yes");
				} else {

					pdfUtil.setOptionData(nomineDetails, "Do you have any health problems?", "No");
				}

				if ("STAR_PURCHASE".equals(clientobject.getSourceSystem())) {

					if (riskSerialNo == riskInfo.size()) {
						Datasss underLine = new Datasss();
						underLine.setMediQuestions(null);
						underLine.setColorText(null);
						underLine.setLeftparamValue(null);
						underLine.setRightLable(null);
						underLine.setRightLableValue(null);
						underLine.setLine("Y");
						nomineDetails.add(underLine);
						Datasss totalAmountData = new Datasss();
						totalAmountData.setMediQuestions("Cover Description" + getSpace() + "Amount");
						totalAmountData.setColorText("Y");
						totalAmountData.setLeftparamValue(null);
						totalAmountData.setRightLable(null);
						totalAmountData.setRightLableValue(null);
						nomineDetails.add(totalAmountData);

						Datasss totalAmountData1 = new Datasss();

						String coreespreium = (Objects.nonNull(clientobject.getProposalAnswers())
								&& StringUtils.isNotBlank(clientobject.getProposalAnswers().getGrosspremium()))
										? clientobject.getProposalAnswers().getGrosspremium()
										: "";

						totalAmountData1.setMediQuestions(
								"<font color='#354BA0'>TOTAL PREMIUM &nbsp; &nbsp; &nbsp;</font>" + coreespreium);
						totalAmountData1.setColorText("N");
						totalAmountData1.setLeftparamValue(null);
						totalAmountData1.setRightLable(null);
						totalAmountData1.setRightLableValue(null);
						nomineDetails.add(totalAmountData1);
						Datasss totalAmountData2 = new Datasss();

						String gst = (Objects.nonNull(clientobject.getProposalAnswers())
								&& StringUtils.isNotBlank(clientobject.getProposalAnswers().getGst()))
										? clientobject.getProposalAnswers().getGst()
										: "";
						;
						totalAmountData2.setMediQuestions(
								"<font color='#354BA0'>GST &nbsp;  &nbsp; &nbsp; &nbsp;&nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; </font>"
										+ gst);
						totalAmountData2.setColorText("N");
						totalAmountData2.setLeftparamValue(null);
						totalAmountData2.setRightLable(null);
						totalAmountData2.setRightLableValue(null);
						nomineDetails.add(totalAmountData2);

						Datasss totalAmountData3 = new Datasss();
						String totalPreium = (Objects.nonNull(clientobject.getProposalAnswers())
								&& StringUtils.isNotBlank(clientobject.getProposalAnswers().getFullTotalAmount()))
										? clientobject.getProposalAnswers().getFullTotalAmount()
										: "";
						totalAmountData3.setMediQuestions(
								"<font color='#354BA0'>TOTAL AMOUNT &nbsp; &nbsp; &nbsp; &nbsp;</font>" + totalPreium);
						totalAmountData3.setColorText("N");
						totalAmountData3.setLeftparamValue(null);
						totalAmountData3.setRightLable(null);
						totalAmountData3.setRightLableValue(null);
						nomineDetails.add(totalAmountData3);

						Datasss underLine1 = new Datasss();
						// reflexQuestion.setMediQuestions("<u>Reflex Medical questions: <u><br><br>");
						underLine1.setMediQuestions(null);
						underLine1.setColorText(null);
						underLine1.setLeftparamValue(null);
						underLine1.setRightLable(null);
						underLine1.setRightLableValue(null);
						underLine1.setLine("Y");
						nomineDetails.add(underLine1);

					}
				}
				riskSerialNo++;

			}

			Datasss medicalDecalrations = new Datasss();
			// reflexQuestion.setMediQuestions("<u>Reflex Medical questions: <u><br><br>");
			medicalDecalrations.setMediQuestions("<u>Medical Declaration:<u>");
			medicalDecalrations.setColorText("Y");
			medicalDecalrations.setLeftparamValue(null);
			medicalDecalrations.setRightLable(null);
			medicalDecalrations.setRightLableValue(null);
			nomineDetails.add(medicalDecalrations);

			Datasss medicalDecalrations1 = new Datasss();
			// reflexQuestion.setMediQuestions("<u>Reflex Medical questions: <u><br><br>");
			medicalDecalrations1.setMediQuestions(
					"Have you or any member of your family proposed to be insured, suffered or are suffering from any\r\n"
							+ "disease/ailment/adverse medical condition of any kind especially Heart/Stroke/Cancer/Renal\r\n"
							+ "disorder/Alzheimer's disease/Parkinsons's disease");
			medicalDecalrations1.setColorText("Y");
			medicalDecalrations1.setLeftparamValue(null);
			medicalDecalrations1.setRightLable(null);
			medicalDecalrations1.setRightLableValue(null);
			nomineDetails.add(medicalDecalrations1);

			Datasss medicalDecalrations2 = new Datasss();
			// reflexQuestion.setMediQuestions("<u>Reflex Medical questions: <u><br><br>");
			medicalDecalrations2.setMediQuestions("No");
			medicalDecalrations2.setColorText("N");
			medicalDecalrations2.setLeftparamValue(null);
			medicalDecalrations2.setRightLable(null);
			medicalDecalrations2.setRightLableValue(null);
			nomineDetails.add(medicalDecalrations2);

			Datasss agenedec = new Datasss();
			// reflexQuestion.setMediQuestions("<u>Reflex Medical questions: <u><br><br>");
			agenedec.setMediQuestions("<u>Agent Declaration:<u>");
			agenedec.setColorText("Y");
			agenedec.setLeftparamValue(null);
			agenedec.setRightLable(null);
			agenedec.setRightLableValue(null);
			nomineDetails.add(agenedec);

			Datasss agentDecalrations = new Datasss();
			// reflexQuestion.setMediQuestions("<u>Reflex Medical questions: <u><br><br>");
			agentDecalrations.setMediQuestions(
					"I / We confirm that the product‘s suitability has been explained to the proposer. The information furnished in the proposal is true to the best of my knowledge and recommend acceptance of the proposal. (Please Enclose Insurance Agent’s Confidential Report, If Any)");
			agentDecalrations.setColorText("Y");
			agentDecalrations.setLeftparamValue(null);
			agentDecalrations.setRightLable(null);
			agentDecalrations.setRightLableValue(null);
			nomineDetails.add(agentDecalrations);

			Datasss agentDecalrations1 = new Datasss();
			// reflexQuestion.setMediQuestions("<u>Reflex Medical questions: <u><br><br>");
			agentDecalrations1.setMediQuestions("Yes");
			agentDecalrations1.setColorText("N");
			agentDecalrations1.setLeftparamValue(null);
			agentDecalrations1.setRightLable(null);
			agentDecalrations1.setRightLableValue(null);
			nomineDetails.add(agentDecalrations1);

			Datasss Declaration = new Datasss();
			// reflexQuestion.setMediQuestions("<u>Reflex Medical questions: <u><br><br>");
			Declaration.setMediQuestions("<u>Declaration<u>");
			Declaration.setColorText("Y");
			Declaration.setLeftparamValue(null);
			Declaration.setRightLable(null);
			Declaration.setRightLableValue(null);
			nomineDetails.add(Declaration);

			Datasss declaration1 = new Datasss();
			// reflexQuestion.setMediQuestions("<u>Reflex Medical questions: <u><br><br>");
			declaration1.setMediQuestions(
					"I hereby declare, on behalf of all persons proposed to be insured, that the above statements, answers and/or particulars given by me are true and complete in all respects to the best of my knowledge and that I am authorised to propose on behalf of these persons. I understand that the information provided by me will form the basis of the insurance policy, is subject to the Board approved underwriting policy of the insurance company and that the policy will come into force only after full payment of the premium chargeable. I understand that acceptance of the proposal is subject to evaluation of the proposal by Company's medical team I further declare that I will notify in writing any change occurring in the occupation or general health of the person proposed for insurance after the proposal has been submitted but before communication of the risk acceptance by the company. I declare that I consent to the company seeking medical information from any doctor or hospital who/which at any time has attended on the person to be insured or from any past or present employer concerning anything which affects the physical or mental health of the person to be insured and seeking information from any insurer to whom an application for insurance on the person to be insured has been made for the purpose of underwriting the proposal and/or claim settlement. I authorize the company to share information pertaining to my proposal including the medical records of the person to be insured for the sole purpose of underwriting the proposal and/or claims settlement and with any Governmental and/or Regulatory authority. I confirm that the payment is made through my card / bank account. I also confirm that the source of funds for premium paid under this policy is legal. I hereby confirm that the features of the product have been understood by me. I hereby authorize Star Health and Allied Insurance Company to contact me. It will override my registry on the NCPR<br><br>");
			declaration1.setColorText("Y");
			declaration1.setLeftparamValue(null);
			declaration1.setRightLable(null);
			declaration1.setRightLableValue(null);
			nomineDetails.add(declaration1);

			pdfUtil.addQuestionHeader(nomineDetails, "<u>Prohibition of rebates:<u>");
			pdfUtil.addQuestionHeader(nomineDetails,
					"Section 41 of the Insurance Act 1938: No person shall allow or offer to allow either directly or indirectly as an inducement to any person to take out or renew or continue an insurance in respect of any kind of risk relation to lives or property in India, any rebate of the whole or part of the commission payable or any rebate of the premium shown on the policy, nor shall any person taking out or renewing or continuing a policy accept any rebate, except such rebate as may be allowed in accordance with the published prospectuses or tables of the insurer.");
			pdfUtil.addQuestionHeader(nomineDetails,
					"Any person making default in complying with the provision of this section shall be liable for a penalty\r\n"
							+ "which may extend to ten lakh rupees");
			pdfUtil.addQuestionHeader(nomineDetails,
					"Please note that the Payment to be made only from Proposer’s Card / Bank Account");

			pdfUtil.addQuestionHeader(nomineDetails,
					"I also confirm that the source of funds for premium paid under this policy is legal.");

			DateTimeFormatter format = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
			String formatDateTime = LocalDateTime.now().format(format);
			pdfUtil.addQuestionHeader(nomineDetails, "Authenticated through OTP at" + formatDateTime);

			pdfUtil.addQuestionHeader(nomineDetails, "<u>Go Green Initiative:<u>");
			pdfUtil.addQuestionHeader(nomineDetails,
					"Please note that the policy document for this product will be delivered over email. If you require a physical\r\n"
							+ "copy of the policy document, kindly contact our customer care or consult your advisor. Join us in our\r\n"
							+ "efforts to promote a more sustainable, eco-friendly, and cleaner environment.");

			JRBeanCollectionDataSource nomineeBean = new JRBeanCollectionDataSource(nomineDetails);

			parameters.put("NomineeDataSource", nomineeBean);

			// socialQuestions
			if (BancsConstant.Y.equals(clientobject.getObjPolicyEntryETT().getSocialYN())) {
				parameters.put("SocialQuestionHdr", "socialQuestion");
				List<SocialQuestions> socialQuestions = new ArrayList<SocialQuestions>();

				parameters.put("SocialQuestionHdr", "Social Status");
				socialQuestions.add(new SocialQuestions("Please choose Yes in case of BPL families, Disabled Persons"
						+ "etc, Persons working in UnOrganized/Informal Sectors aksdmkaskdsakdskadksadkaskandkjaskdjksjdkjsky",
						"NO"));

				socialQuestions
						.add(new SocialQuestions("Please choose Yes if you are working in UnOrganized Sector", "NO"));

				socialQuestions
						.add(new SocialQuestions("Please choose Yes if you are working in Informal Sector", "NO"));
				socialQuestions.add(new SocialQuestions(
						"Please choose Yes if you are Economically Vulnerable or" + "Backward Classes", "NO"));

				JRBeanCollectionDataSource SocialQuestions = new JRBeanCollectionDataSource(socialQuestions);
			} else {
				parameters.put("SocialSector", null);
			}
			// social question End

			JRBeanCollectionDataSource declationQuestions = new JRBeanCollectionDataSource(QuestionList.getQuestion());
			parameters.put("DeclartionCovers", declationQuestions);

			InputStream reportStream = Thread.currentThread().getContextClassLoader()
					.getResourceAsStream("OtherProducts.jrxml");

			JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);

			JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, new JREmptyDataSource());

			JasperExportManager.exportReportToPdfStream(jasperPrint, outputStream);

//			JasperExportManager.exportReportToPdfFile(jasperPrint, "D:\\" + filename);

			uploadFileTos3bucket(filename, new ByteArrayInputStream(outputStream.toByteArray()));

		} catch (Exception e1) {

			e1.printStackTrace();
		} finally {

			logger.info("ProposalForm.export(), PDF generated successfully");
		}

		return filename;
	}

	public String isNull(String str) {

		if (StringUtils.isNotEmpty(str)) {
			return str;

		}
		if ("null".equals(str)) {
			return " ";
		}

		return " ";
	}

	private static final Map<String, String> occupatimap = new HashMap<String, String>() {
		{
			put("001", "Business/Traders");
			put("002", "Clerical/Supervisory and Related Worker");
			put("003", "Public Sector-Service");
			put("004", "Government-Service");
			put("005", "Private Sector-Service");
			put("006", "Production Workers, Skilled and Non-Agricultural");
			put("007", "Farmers and Agricultural Worker");
			put("008", "Labourers");
			put("009", "Professional");
			put("010", "Professor/Lecturer/School Teacher");
			put("011", "Athletes and Sports Person");
			put("012", "Social Worker");
			put("013", "Politician");
			put("014", "Artist");
			put("015", "Housewife");
			put("016", "Retired Person");
			put("017", "Student");
			put("018", "Infant");
			put("019", "Police/Para Military/Defence");
			put("020", "Others");
			put("20", "Others");
		}
	};

	private static final Map<String, String> typeOfAccount = new HashMap<String, String>() {
		{
			put("CA", "Current Account");
			put("SA", "Saving Account");
			put("Others", "Others");
		}
	};

	public String getappointieeRelation(String relation) {
		String relationMap = proposalUtil.getCommonMessage("APPOIREL", BancsConstant.COMMON);
		HashMap<String, String> appMap = proposalUtil.jsonTohasMap(relationMap);
		logger.info("apponite relation map****" + relationMap);
		String finalRelation = appMap.get(relation);
		if (StringUtils.isNotBlank(finalRelation)) {
			return finalRelation;
		} else {
			return relation;
		}
	}

	public String getSpace() {

		return "          ";
	}

	private static Font StarHeaderFont = new Font(Font.FontFamily.TIMES_ROMAN, 14, Font.NORMAL);
	private static Font StarHeaderFontSmall = new Font(Font.FontFamily.TIMES_ROMAN, 12, Font.NORMAL);
	private static Font StarHeaderFontSpcNorm = new Font(Font.FontFamily.TIMES_ROMAN, 13, Font.NORMAL);

	public void addTitlePage(Document document, JSONObject proposalEtt) throws DocumentException, IOException {
		Image image = Image.getInstance(new URL(starLogoUrl));
		image.setAlignment(Element.ALIGN_CENTER);
		float preferredImageHeight = 60;
		float widthScale = image.getScaledHeight() / preferredImageHeight;
		image.scaleAbsolute(image.getScaledWidth() / widthScale, preferredImageHeight);
		image.scaleAbsolute(120f, 50f);
		Paragraph title = new Paragraph();
		Chunk headerTitle = new Chunk("STAR HEALTH ALLIED INSURANCE AND COMPANY LTD", StarHeaderFont);
		ProductNameList productList = productRepo.getpaymentRecipt(proposalEtt.get("productCode").toString());
		Chunk headerSubTitle = new Chunk(productList.getProductName(), StarHeaderFontSmall).setLineHeight(28f);
		PdfPTable table = new PdfPTable(new float[] { 20, 85 });
		headerTitle.setUnderline(1f, -9f);
		title.add(headerTitle);
		title.add(Chunk.NEWLINE);
		title.add(headerSubTitle);
		title.add(Chunk.NEWLINE);
		title.add(new Chunk(productList.getNameIR(), StarHeaderFontSmall).setLineHeight(20f));
		title.add(Chunk.NEWLINE);
		title.add(new Chunk("Unique Reference No. ", StarHeaderFontSmall).setLineHeight(20f));
		title.add(new Chunk(proposalEtt.get("quoteId").toString(), StarHeaderFontSpcNorm).setLineHeight(20f));
		PdfPCell cell1 = new PdfPCell(image);
		PdfPCell cell2 = new PdfPCell(title);
		Paragraph preface = new Paragraph();
		cell1.setHorizontalAlignment(Element.ALIGN_LEFT);
		cell2.setHorizontalAlignment(Element.ALIGN_CENTER);
		cell1.setBorder(Rectangle.NO_BORDER);
		cell2.setBorder(Rectangle.NO_BORDER);
		table.setWidthPercentage(100);
		table.addCell(cell1);
		table.addCell(cell2);
		preface.add(table);
		document.add(preface);
	}

	public void addSubSec(Document document) throws DocumentException, IOException {
		Paragraph subTitle = new Paragraph();
		Chunk headerSubTitle = new Chunk("Following are the details entered to obtain your policy", StarHeaderFontSmall)
				.setLineHeight(28f);
		subTitle.add(headerSubTitle);
		document.add((subTitle));

	}

	public String filemerge(String image, String imageType, String leadId)
			throws DocumentException, MalformedURLException, IOException {

		byte[] bI = org.apache.commons.codec.binary.Base64
				.decodeBase64((image.substring(image.indexOf(",") + 1)).getBytes());
		java.io.InputStream fis = new ByteArrayInputStream(bI);
		String fileName = "";
		if (imageType != null && imageType.equalsIgnoreCase("pdf")) {
			fileName = leadId + "_" + new Date().getTime() + "_p-renewalckyc.pdf";
		} else if (imageType != null && imageType.equalsIgnoreCase("jpeg")) {
			fileName = leadId + "_" + new Date().getTime() + "_p-renewalckyc.jpg";
		} else {
			fileName = leadId + "_" + new Date().getTime() + "_p-renewalckyc.jpg";
		}
		uploadFileTos3bucket("/renewalAddonProposal/" + fileName, fis);
		return "/renewalAddonProposal/" + fileName;
	}

	private String getGender(String gender) {

		String rVal = "";

		if ("M".equalsIgnoreCase(gender)) {
			rVal = "Male";
		} else if ("F".equalsIgnoreCase(gender)) {
			rVal = "Female";
		}
		return rVal;
	}
}
