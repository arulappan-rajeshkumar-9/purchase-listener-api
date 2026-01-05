package com.shi.purchase.renewal.service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.text.ParseException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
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
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Image;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.shi.purchase.aws.s3.AuthenticateS3;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.prosalreqestDto.RestTemplateFileUpload;
import com.shi.purchase.model.entity.ProductNameList;
import com.shi.purchase.repo.ProductNameListRepo;

import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Component
public class BancsProposalForm {
	private static final Logger logger = LoggerFactory.getLogger(BancsProposalForm.class);

	@Autowired
	public ProductNameListRepo productRepo;
	
	@Autowired
	RestTemplateFileUpload restTemplate;

	@Autowired
	private AuthenticateS3 authenticateS3;

	@Value("${aws.s3.web.bucket.name}")
	private String webBucketName;

	// @Autowired
	// RestTemplate restTemplate;

//	@Bean 
//	public RestTemplate restTemplate(RestTemplateBuilder builder){
//	  return builder.build();
//	}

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

	@Autowired
	ObjectMapper om;

	private PdfPTable createTable() throws DocumentException {
		PdfPTable detailstable = new PdfPTable(4);
		detailstable.setWidthPercentage(100f);
		detailstable.setWidths(new float[] { 2.5f, 3.5f, 2.5f, 3.5f });
		detailstable.setSpacingBefore(5);

		return detailstable;
	}

	private PdfPTable createFullWidthTable() throws DocumentException {
		PdfPTable detailstable = new PdfPTable(1);
		detailstable.setWidthPercentage(100f);
		detailstable.setSpacingBefore(5);

		return detailstable;
	}

	private PdfPTable createHeading(String text) throws DocumentException {
		PdfPTable headingtable = createFullWidthTable();
		PdfPCell detailscell = new PdfPCell();
		detailscell.setBackgroundColor(BaseColor.WHITE);
		detailscell.setPaddingBottom(10);
		detailscell.setBorder(Rectangle.NO_BORDER);
		Font underlineFont = new Font(Font.FontFamily.TIMES_ROMAN, 12, Font.UNDERLINE);
		underlineFont.setColor(new BaseColor(53, 72, 149));
		detailscell.setPhrase(new Phrase(text, underlineFont));
		headingtable.addCell(detailscell);

		return headingtable;
	}

	private PdfPCell createCell(String text, Font font) {
		PdfPCell detailscell = new PdfPCell();
		detailscell.setBackgroundColor(BaseColor.WHITE);
		detailscell.setPaddingBottom(10);
		detailscell.setBorder(Rectangle.NO_BORDER);
		detailscell.setPhrase(new Phrase(text, font));

		return detailscell;
	}

	private static Font StarHeaderFont = new Font(Font.FontFamily.TIMES_ROMAN, 14, Font.NORMAL);
	private static Font StarHeaderFontSmall = new Font(Font.FontFamily.TIMES_ROMAN, 12, Font.NORMAL);
	private static Font StarHeaderFontSpcNorm = new Font(Font.FontFamily.TIMES_ROMAN, 13, Font.NORMAL);

	private void setDetails(PdfPTable detailstable, String title, String answer) {
		Font bluefont = FontFactory.getFont(FontFactory.TIMES_ROMAN);
		BaseColor baseColor = new BaseColor(53, 72, 149);
		bluefont.setColor(baseColor);

		Font normalfont = FontFactory.getFont(FontFactory.TIMES_ROMAN);
		detailstable.addCell(createCell(title, bluefont));
		detailstable.addCell(createCell(answer, normalfont));
	}

	public void addSubSec(Document document) throws DocumentException, IOException {
		Paragraph subTitle = new Paragraph();
		Chunk headerSubTitle = new Chunk("Following are the details entered to obtain your policy", StarHeaderFontSmall)
				.setLineHeight(28f);
		subTitle.add(headerSubTitle);
		document.add((subTitle));

	}

	public void pdfGen(PdfPTable table, JSONObject proposalEtt, ClientRequestRoot clientobject, Document document)
			throws DocumentException, ParseException {

		Font bluefont = FontFactory.getFont(FontFactory.TIMES_ROMAN);
		BaseColor baseColor = new BaseColor(53, 72, 149);
		bluefont.setColor(baseColor);

		Font normalfont = FontFactory.getFont(FontFactory.TIMES_ROMAN);

		PdfPCell maincell = new PdfPCell();
		maincell.addElement(createHeading("Proposer Details :"));
		maincell.setBorderWidthBottom(0);

		String baseproduct = proposalEtt.getString("baseProductCode");

		PdfPTable detailstable = createTable();

		setDetails(detailstable, "Name :", proposalEtt.getJSONObject("objPolicyEntryETT").get("firstName").toString());
		setDetails(detailstable, "Date Of Birth :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("dateOfBirth").toString());

		setDetails(detailstable, "Occupation :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("proposerOccupation") != null
						? occupatimap.get(
								proposalEtt.getJSONObject("objPolicyEntryETT").get("proposerOccupation").toString())
						: "");

		setDetails(detailstable, "Gender :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("gender") != null
						? proposalEtt.getJSONObject("objPolicyEntryETT").get("gender").toString()
						: "");
		setDetails(detailstable, "Nationality :", "Indian");
		setDetails(detailstable, "Annual Income :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("proposerAnnualIncome").toString());
		setDetails(detailstable, "PAN Number :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("panNo") != null
						? proposalEtt.getJSONObject("objPolicyEntryETT").get("panNo").toString()
						: "");

		setDetails(detailstable, "GST Type :", "");
		setDetails(detailstable, "GST IN Number :", "");
		setDetails(detailstable, "Last 4 digit of Aadhaar Number :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("aadharCard").toString());
		setDetails(detailstable, "Social Sector :", "No");
		if (StringUtils.isNotBlank(clientobject.getObjPolicyEntryETT().getEiaNumber())) {
			setDetails(detailstable, "is EIA Available :", "YES");
			setDetails(detailstable, "Please Enter your eIA Number :",
					clientobject.getObjPolicyEntryETT().getEiaNumber());
		} else {
			setDetails(detailstable, "is EIA Available :", "NO");
			setDetails(detailstable, "Please Enter your eIA Number :", "");
		}
		setDetails(detailstable, "", "");
		maincell.addElement(detailstable);
		table.addCell(maincell);

		maincell = new PdfPCell();
		maincell.setBorderWidthTop(0);
		maincell.setBorderWidthBottom(0);
		maincell.setBorderColorBottom(BaseColor.WHITE);
		maincell.setBorderColorTop(BaseColor.WHITE);
		PdfPTable inspasttable = createFullWidthTable();
		setDetails(inspasttable,
				"Do you have any other health insurance covering the persons proposed in the past or current?", "None");
		setDetails(inspasttable, "CKYC Identifier", "No");
		maincell.addElement(inspasttable);
		table.addCell(maincell);

		maincell = new PdfPCell();
		maincell.setBorderWidthTop(0);
		maincell.addElement(createHeading("Communication Address :"));

		PdfPTable addresstable = createTable();
		setDetails(addresstable, "Address Line 1 :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("address1").toString());
		setDetails(addresstable, "Address Line 2 :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("address2").toString());
		setDetails(addresstable, "Pincode :", proposalEtt.getJSONObject("objPolicyEntryETT").get("pincode").toString());
		setDetails(addresstable, "State Code :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("state").toString());
		setDetails(addresstable, "City/Village :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("city").toString());
		setDetails(addresstable, "Area :", "");
		setDetails(addresstable, "Mobile :", proposalEtt.getJSONObject("objPolicyEntryETT").get("mobileNo").toString());
		setDetails(addresstable, "Email :", proposalEtt.getJSONObject("objPolicyEntryETT").get("mailId").toString());
		setDetails(addresstable, "District :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("district").toString());
		setDetails(addresstable, "Sub District :", isNull(clientobject.getObjPolicyEntryETT().getSubDistrict()));
		maincell.addElement(addresstable);
		table.addCell(maincell);

		maincell = new PdfPCell();
		maincell.setBorderWidthBottom(0);
		maincell.addElement(createHeading("Residential Address :"));
		PdfPTable residentialAddtable = createTable();
		setDetails(residentialAddtable, "Address Line 1 :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("resiAddres1").toString());
		setDetails(residentialAddtable, "Address Line 2 :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("resiAddres2").toString());
		setDetails(residentialAddtable, "Pincode :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("resiPinCode").toString());
		setDetails(residentialAddtable, "State Code :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("resiState").toString());
		setDetails(residentialAddtable, "City/Village :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("resiCity").toString());
		setDetails(residentialAddtable, "Area :", "");
		setDetails(residentialAddtable, "Mobile :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("mobileNo").toString());
		setDetails(residentialAddtable, "Email :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("mailId").toString());
		setDetails(residentialAddtable, "District :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("resiDistrict").toString());
		setDetails(residentialAddtable, "Sub District :", "");

		maincell.addElement(residentialAddtable);
		table.addCell(maincell);

		Integer nomineeCount = 1;
		JSONArray nominee = proposalEtt.getJSONObject("objPolicyEntryETT").getJSONArray("proposerNominee");
		for (int i = 0; i < nominee.length(); i++) {
			maincell = new PdfPCell();
			maincell.setBorderWidthBottom(0);
			if (nomineeCount != 1)
				maincell.setBorderWidthTop(0);

			maincell.addElement(createHeading("Nominee Details " + nomineeCount + " :"));
			PdfPTable nomineetable = createTable();
			setDetails(nomineetable, "Nominee Name :", nominee.getJSONObject(i).get("nomineeName").toString());
			setDetails(nomineetable, "Nominee Age :", nominee.getJSONObject(i).get("nomineeAge").toString());
			setDetails(nomineetable, "Nominee Relation :",
					nominee.getJSONObject(i).getString("nomineeRelationship") != null
							? nomineerelationmap.get(nominee.getJSONObject(i).getString("nomineeRelationship"))
							: "");
			setDetails(nomineetable, "Nominee Claim % :", nominee.getJSONObject(i).getString("nomineePercentage"));
			maincell.addElement(nomineetable);
			table.addCell(maincell);

			maincell = new PdfPCell();
			maincell.setBorderWidthTop(0);
			maincell.setBorderWidthBottom(0);
			maincell.setBorderWidthTop(0);
			maincell.setBorderWidthBottom(0);
			maincell.addElement(createHeading("Appointee Details " + nomineeCount + " :"));
			PdfPTable appointeetable = createTable();
			setDetails(appointeetable, "Appointee Name :", nominee.getJSONObject(i).getString("appointeeName"));
			setDetails(appointeetable, "Appointee Age :", nominee.getJSONObject(i).getString("appointeeAge"));
			setDetails(appointeetable, "Appointee Relation :",
					nominee.getJSONObject(i).getString("appointeeRelationship") != null
							? appointeerelationmap.get(nominee.getJSONObject(i).getString("appointeeRelationship"))
							: "");
			setDetails(appointeetable, "", "");
			maincell.addElement(appointeetable);
			table.addCell(maincell);
		}
		/* INSURED DETAILS */

		maincell = new PdfPCell();
		maincell.setBorderWidthTop(0);
		maincell.setBorderWidthBottom(0);
		maincell.addElement(createHeading("Plan Details :"));

		PdfPTable plantable = createTable();
		setDetails(plantable, "Start Date :", proposalEtt.getJSONObject("objPolicyEntryETT").get("polFmDt").toString());
		setDetails(plantable, "End Date :", proposalEtt.getJSONObject("objPolicyEntryETT").get("polToDt").toString());
		setDetails(plantable, "Policy Period :", "1 Year");
		setDetails(plantable, "Scheme :", proposalEtt.getJSONObject("objPolicyEntryETT").get("scheme").toString());
		setDetails(plantable, "Sum Insured :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("sumInsured") != null
						? proposalEtt.getJSONObject("objPolicyEntryETT").get("sumInsured").toString()
						: "");
		setDetails(plantable, "Plan",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("plan") != null
						? proposalEtt.getJSONObject("objPolicyEntryETT").get("plan").toString()
						: "");

		maincell.addElement(plantable);
		table.addCell(maincell);

		maincell = new PdfPCell();
		maincell.setBorderWidthTop(0);
		maincell.addElement(createHeading("Bank Details :"));

		PdfPTable banktable = createTable();
		setDetails(banktable, "Account Number :", proposalEtt.getJSONObject("objPolicyEntryETT")
				.getJSONObject("proposerBank").get("accountNo").toString());
		setDetails(banktable, "Type of Account :", proposalEtt.getJSONObject("objPolicyEntryETT")
				.getJSONObject("proposerBank").get("accountType").toString());
		setDetails(banktable, "Bank Name :", proposalEtt.getJSONObject("objPolicyEntryETT")
				.getJSONObject("proposerBank").get("bankName").toString());
		setDetails(banktable, "Bank Branch :", proposalEtt.getJSONObject("objPolicyEntryETT")
				.getJSONObject("proposerBank").get("bankBranchName").toString());
		setDetails(banktable, "IFSC Code :",
				isNull(clientobject.getObjPolicyEntryETT().getProposerBank().getIfscCode()));
		maincell.addElement(banktable);
		table.addCell(maincell);

		JSONArray insureList = proposalEtt.getJSONObject("objPolicyEntryETT").getJSONArray("riskInfo");
		for (int i = 0; i < insureList.length(); i++) {
			maincell = new PdfPCell();
			maincell.addElement(createHeading("Insured " + (i + 1) + " :"));
			PdfPTable insurertable = createTable();
			String reName = "";

			if ("MED-PRD-091".equalsIgnoreCase(baseproduct) || "MED-PRD-113".equalsIgnoreCase(baseproduct)
					|| "MED-PRD-110".equalsIgnoreCase(baseproduct) || "MED-PRD-119".equalsIgnoreCase(baseproduct)
					|| "MED-PRD-108".equalsIgnoreCase(baseproduct) || "MED-PRD-083".equalsIgnoreCase(baseproduct)
					|| "MED-PRD-097".equalsIgnoreCase(baseproduct) || "MED-PRD-109".equalsIgnoreCase(baseproduct)
					|| "MED-PRD-088".equalsIgnoreCase(baseproduct) || "MED-PRD-098".equalsIgnoreCase(baseproduct)) {

				reName = Relationmap.get(insureList.getJSONObject(i).get("insRelation").toString());

			} else {
				if (insureList.getJSONObject(i).get("insRelation") != null
						&& insureList.getJSONObject(i).get("insRelation").equals("REL_01")) {
					reName = "Self";
				} else if (insureList.getJSONObject(i).get("insRelation") != null
						&& insureList.getJSONObject(i).get("insRelation").equals("REL_02")) {
					reName = "Spouse";
				} else if (insureList.getJSONObject(i).get("insRelation") != null
						&& insureList.getJSONObject(i).get("insRelation").equals("REL_04")) {
					reName = "Dependent Parent";
				} else if (insureList.getJSONObject(i).get("insRelation") != null
						&& insureList.getJSONObject(i).get("insRelation").equals("REL_05")) {
					reName = "Dependent Parent in law";
				} else {
					reName = "Other Member";
				}
			}

			setDetails(insurertable, "Relationship with Proposer :", reName);
			setDetails(insurertable, "Date Of Birth :", insureList.getJSONObject(i).get("dateOfBirth").toString());
			setDetails(insurertable, "Height :", insureList.getJSONObject(i).get("height").toString());
			setDetails(insurertable, "Name :", insureList.getJSONObject(i).get("insuredName").toString());
			logger.info("occupation isnisde pdf****" + insureList.getJSONObject(i).get("occupation"));
			setDetails(insurertable, "Occupation :",
					insureList.getJSONObject(i).get("occupation") != null
							? occupatimap.get(insureList.getJSONObject(i).get("occupation").toString())
							: "");

			setDetails(insurertable, "Gender :", insureList.getJSONObject(i).get("insGender").toString());
			setDetails(insurertable, "Weight :", insureList.getJSONObject(i).get("weight").toString());
			setDetails(insurertable, "Engage Manual Labour :", "No");

			if ("ACC-PRD-015".equalsIgnoreCase(proposalEtt.get("productCode").toString())) {
				String riskGroup = "";
				if (insureList.getJSONObject(i).get("riskGroup") != ""
						&& insureList.getJSONObject(i).get("riskGroup").equals("RG_1")) {
					riskGroup = "1";
				} else {
					riskGroup = "";
				}
				setDetails(insurertable, "Monthly Gainful Income", "");
				setDetails(insurertable, "Risk Group", riskGroup);
				setDetails(insurertable, "Proof of Income",
						insureList.getJSONObject(i).get("proofOfIncome").toString());
				setDetails(insurertable, "Table A", "0");
				setDetails(insurertable, "Table B", insureList.getJSONObject(i).get("table2CoverSI").toString());
				setDetails(insurertable, "Table C", "0");
			} else {
				setDetails(insurertable, "Engage Winter Sports :", "No");
			}

			setDetails(insurertable, "", "");
			maincell.addElement(insurertable);

			if ("ACC-PRD-015".equalsIgnoreCase(proposalEtt.get("productCode").toString())) {
				maincell.addElement(createHeading("ADD ON COVER"));
				PdfPTable addOnCoverTable = createTable();
				setDetails(addOnCoverTable, "Medical Expenses Extension", "No");
				setDetails(addOnCoverTable, "Home Convalenscence", "No");
				setDetails(addOnCoverTable, "Hospital Cash", "No");
				setDetails(addOnCoverTable, "Winter Sports", "No");
				maincell.addElement(addOnCoverTable);
			}
			
			if ("HSSSSTD1".equalsIgnoreCase(proposalEtt.get("productCode").toString())) {
				maincell.addElement(createHeading("ADD ON COVER"));
				PdfPTable addOnCoverTable = createTable();
				setDetails(addOnCoverTable, "Medical Expenses Extension", "No");
				setDetails(addOnCoverTable, "Home Convalenscence", "No");
				setDetails(addOnCoverTable, "Hospital Cash", "No");
				setDetails(addOnCoverTable, "Winter Sports", "No");
				maincell.addElement(addOnCoverTable);
			}
			

			maincell.addElement(createHeading("HEALTH HISTORY"));
			PdfPTable healthhistorytable = createFullWidthTable();
			if (!"".equals(insureList.getJSONObject(i).getString("preExstDisease"))
					&& !("NONE".equalsIgnoreCase(insureList.getJSONObject(i).getString("preExstDisease")))) {
				setDetails(healthhistorytable, "Do you have any health problems?", "Yes");
			} else {
				setDetails(healthhistorytable, "Do you have any health problems?", "NO");
			}

			maincell.addElement(healthhistorytable);
			table.addCell(maincell);
		}

		if (proposalEtt.getString("sourceSystem").equals("STAR_PURCHASE")) {
			maincell = new PdfPCell();
			PdfPTable coverdesctable = createTable();
			coverdesctable.addCell(createCell("Cover Description", bluefont));
			coverdesctable.addCell(createCell("Amount", bluefont));
			setDetails(coverdesctable, "", "");
			setDetails(coverdesctable, "TOTAL PREMIUM",
					proposalEtt.getJSONObject("objPolicyEntryETT").get("totalPremium") != null
							? proposalEtt.getJSONObject("objPolicyEntryETT").get("totalPremium").toString()
							: "");
			setDetails(coverdesctable, "", "");
			setDetails(coverdesctable, "GST",
					proposalEtt.getJSONObject("objPolicyEntryETT").get("totalGst") != null
							? proposalEtt.getJSONObject("objPolicyEntryETT").get("totalGst").toString()
							: "");
			setDetails(coverdesctable, "", "");
			setDetails(coverdesctable, "TOTAL AMOUNT",
					proposalEtt.getJSONObject("objPolicyEntryETT").get("totalAmount") != null
							? proposalEtt.getJSONObject("objPolicyEntryETT").get("totalAmount").toString()
							: "");
			setDetails(coverdesctable, "", "");
			maincell.addElement(coverdesctable);
			table.addCell(maincell);
		}

		maincell = new PdfPCell();
		maincell.addElement(createHeading("Medical Declaration:"));
		maincell.setBorder(Rectangle.NO_BORDER);
		PdfPTable secondarytable = createFullWidthTable();
		secondarytable.addCell(createCell(
				"Have you or any member of your family proposed to be insured, suffered or are suffering from any disease/ailment/adverse medical condition of any kind especially Heart/Stroke/Cancer/Renal disorder/Alzheimer's disease/Parkinsons's disease",
				bluefont));
		secondarytable.addCell(createCell("No", normalfont));
		maincell.addElement(secondarytable);
		secondarytable = createFullWidthTable();
		maincell.addElement(createHeading("Agent Declaration:"));
		secondarytable.addCell(createCell(
				"I / We confirm that the product‘s suitability has been explained to the proposer. The information furnished in the proposal is true to the best of my knowledge and recommend acceptance of the proposal. (Please Enclose Insurance Agent’s Confidential Report, If Any)",
				bluefont));
		secondarytable.addCell(createCell("No", normalfont));
		maincell.addElement(secondarytable);
		table.addCell(maincell);

		maincell = new PdfPCell();
		maincell.setBorder(Rectangle.NO_BORDER);
		maincell.addElement(createHeading("Declaration:"));
		PdfPTable declaretable = createFullWidthTable();
		declaretable.addCell(createCell(
				"I hereby declare, on behalf of all persons proposed to be insured, that the above statements, answers and/or particulars given by me are true and complete in all respects to the best of my knowledge and that I am authorised to propose on behalf of these persons. I understand that the information provided by me will form the basis of the insurance policy, is subject to the Board approved underwriting policy of the insurance company and that the policy will come into force only after full payment of the premium chargeable. I understand that acceptance of the proposal is subject to evaluation of the proposal by Company's medical team I further declare that I will notify in writing any change occurring in the occupation or general health of the person proposed for insurance after the proposal has been submitted but before communication of the risk acceptance by the company. I declare that I consent to the company seeking medical information from any doctor or hospital who/which at any time has attended on the person to be insured or from any past or present employer concerning anything which affects the physical or mental health of the person to be insured and seeking information from any insurer to whom an application for insurance on the person to be insured has been made for the purpose of underwriting the proposal and/or claim settlement. I authorize the company to share information pertaining to my proposal including the medical records of the person to be insured for the sole purpose of underwriting the proposal and/or claims settlement and with any Governmental and/or Regulatory authority. I confirm that the payment is made through my card / bank account. I also confirm that the source of funds for premium paid under this policy is legal. I hereby confirm that the features of the product have been understood by me. I hereby authorize Star Health and Allied Insurance Company to contact me. It will override my registry on the NCPR",
				bluefont));
		maincell.addElement(declaretable);
		table.addCell(maincell);

		maincell = new PdfPCell();
		maincell.setBorder(Rectangle.NO_BORDER);
		maincell.addElement(createHeading("Prohibition of rebates:"));
		
		PdfPTable ProhibitionTable = createFullWidthTable();
		ProhibitionTable.addCell(createCell(
				"Section 41 of the Insurance Act 1938: No person shall allow or offer to allow either directly or indirectly as an inducement to any person to take out or renew or continue an insurance in respect of any kind of risk relation to "
				+ "\\r\\n lives or property in India, any rebate of the whole or part of the commission payable or any rebate of the premium shown on the policy, nor shall any person taking out or renewing or continuing a policy accept any rebate, "
				+ "\\r\\n except such rebate as may be allowed in accordance with the published prospectuses or tables of the insurer.",
				bluefont));
		maincell.addElement(ProhibitionTable);
		
		PdfPTable declaretable2 = createFullWidthTable();
		declaretable2 = createFullWidthTable();
		declaretable2.addCell(createCell(
				"Any person making default in complying with the provision of this section shall be liable for a penalty which may extend to ten lakh rupees.",
				bluefont));
		maincell.addElement(declaretable2);

		declaretable2 = createFullWidthTable();
		declaretable2.addCell(createCell(
				"Please note that the Payment to be made only from Proposer’s Card / Bank Account.", bluefont));
		maincell.addElement(declaretable2);

		declaretable2 = createFullWidthTable();
		declaretable2.addCell(createCell(
				"I also confirm that the source of funds for premium paid under this policy is legal.", bluefont));
		maincell.addElement(declaretable2);
		table.addCell(maincell);

		maincell = new PdfPCell();
		maincell.setBorder(Rectangle.NO_BORDER);
		maincell.addElement(createHeading("Go Green Initiative:"));
		PdfPTable gogreenTable = createFullWidthTable();
		gogreenTable.addCell(createCell(
				"Please note that the policy document for this product will be delivered over email. If you require a physical\r\n"
						+ "copy of the policy document, kindly contact our customer care or consult your advisor. Join us in our\r\n"
						+ "efforts to promote a more sustainable, eco-friendly, and cleaner environment.",
				bluefont));
		maincell.addElement(gogreenTable);

		table.addCell(maincell);
	}

	public void uploadFileTos3bucket(String filePath, InputStream inputStream, String contentType) {
		
		logger.info("BancsProposalForm.uploadFileTos3bucket(), inputStream :{} - filePath:{} - webBucketName:{}",inputStream,filePath,webBucketName);		
		try {
			S3Client s3Client = authenticateS3.s3Config();
		    PutObjectRequest putObjectRequest = PutObjectRequest.builder()
		        .bucket(webBucketName)
		        .key(filePath)
		        .contentType(contentType)
		        .build();
		    s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(inputStream, inputStream.available()));
		    URL objectUrl = s3Client.utilities().getUrl(builder -> builder.bucket(webBucketName).key(filePath).build());
		    logger.info("BancsProposalForm.uploadFileTos3bucket(), File uploaded successful on S3 : filePath : {} - objectUrl : {}", filePath,objectUrl.toString());
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public String export(JSONObject proposalEtt, String proposalRequest) throws IOException {
		String filename = "";
		logger.info("proposal request==>{}", proposalEtt);
		if (proposalEtt.getString("sourceSystem").equals("STAR_PURCHASE")) {
			filename = proposalEtt.get("leadId") + "_p-purchaseAddOn.pdf";
		} else {
			filename = proposalEtt.get("leadId") + "_p-renewalAddOn.pdf";
		}

		ClientRequestRoot clientobject = null;
		try {

			clientobject = om.readValue(proposalRequest, ClientRequestRoot.class);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		File file = new File(filename);
		FileOutputStream inputStream = new FileOutputStream(file);
		try {
			Document document = new Document();
			PdfWriter.getInstance(document, inputStream);
			document.open();
			addTitlePage(document, proposalEtt);
			addSubSec(document);
			Font font = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
			font.setSize(18);
			font.setColor(BaseColor.BLUE);
			PdfPTable table = new PdfPTable(1);
			table.setWidthPercentage(100f);
			table.setSpacingBefore(10);
			pdfGen(table, proposalEtt, clientobject,document);
			document.add(table);
			document.close();
			InputStream inputStreams = new FileInputStream(file);
			if (proposalEtt.getString("sourceSystem").equals("STAR_PURCHASE")) {
				uploadFileTos3bucket("/purchaseAddOn/" + filename, inputStreams, MediaType.APPLICATION_PDF_VALUE);
			} else {
				uploadFileTos3bucket("/renewalAddonProposal/" + filename, inputStreams, MediaType.APPLICATION_PDF_VALUE);
			}

		} catch (DocumentException | ParseException e) {
			e.printStackTrace();
		} finally {
			try {
				inputStream.close();
				file.delete();
			} catch (Exception e) {
				logger.info("Pdf Generate operation Issue");
			}
		}
		if (proposalEtt.getString("sourceSystem").equals("STAR_PURCHASE")) {
			return "/purchaseAddOn/" + filename;
		} else {
			return "/renewalAddonProposal/" + filename;
		}

	}
	
	public String exportForRenewal(JSONObject proposalEtt, GenerateProposalEntity clientRequest) throws IOException {
		String filename = "";
		String imageBase64 = "";
		String proposalRequest = clientRequest.getClientRequest();
		logger.info("proposal request==>{}", proposalEtt);
		if (proposalEtt.getString("sourceSystem").equals("STAR_PURCHASE")) {
			filename = proposalEtt.get("leadId") + "_p-purchaseAddOn.pdf";
		} else {
			filename = proposalEtt.get("leadId") + "_p-renewalAddOn.pdf";
		}

		ClientRequestRoot clientobject = null;
		try {

			clientobject = om.readValue(proposalRequest, ClientRequestRoot.class);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		File file = new File(filename);
		FileOutputStream inputStream = new FileOutputStream(file);
		
		try {
			Document document = new Document();
			PdfWriter.getInstance(document, inputStream);
			document.open();
			addTitlePage(document, proposalEtt);
			addSubSec(document);
			Font font = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
			font.setSize(18);
			font.setColor(BaseColor.BLUE);
			PdfPTable table = new PdfPTable(1);
			table.setWidthPercentage(100f);
			table.setSpacingBefore(10);
			pdfGen(table, proposalEtt, clientobject,document);
			document.add(table);
			document.close();
			InputStream inputStreams = new FileInputStream(file);
			ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
			int len;
			byte[] buffer = new byte[4096];
 
			while ((len = inputStreams.read(buffer, 0, buffer.length)) != -1) {
				outputStream.write(buffer, 0, len);
			}
 
			 imageBase64 = org.apache.tomcat.util.codec.binary.Base64.encodeBase64String(outputStream.toByteArray());
			if (proposalEtt.getString("sourceSystem").equals("STAR_PURCHASE")) {
				uploadFileTos3bucket("/purchaseAddOn/" + filename, inputStreams, MediaType.APPLICATION_PDF_VALUE);
			} else {
				uploadFileTos3bucket("/renewalAddonProposal/" + filename, inputStreams, MediaType.APPLICATION_PDF_VALUE);
			}

		} catch (DocumentException | ParseException e) {
			e.printStackTrace();
		} finally {
			try {
				inputStream.close();
				file.delete();
			} catch (Exception e) {
				logger.info("Pdf Generate operation Issue");
			}
		}
		if (proposalEtt.getString("sourceSystem").equals("STAR_PURCHASE")) {
			return "/purchaseAddOn/" + filename;
		} else {
			
			restTemplate.fileUploadUtilproposal(imageBase64, filename, clientRequest);
			return "/renewalAddonProposal/" + filename;
		}

	}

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
		title.add(new Chunk("SHAI/PR0013", StarHeaderFontSpcNorm).setLineHeight(20f));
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

	public String filemerge(String image, String imageType, String leadId)
			throws DocumentException, MalformedURLException, IOException {

		byte[] bI = org.apache.commons.codec.binary.Base64
				.decodeBase64((image.substring(image.indexOf(",") + 1)).getBytes());
		java.io.InputStream fis = new ByteArrayInputStream(bI);
		String fileName = "";
		if (imageType != null && imageType.equalsIgnoreCase("pdf")) {
			fileName = leadId + "_" + new Date().getTime() + "_p-renewalckyc.pdf";
			uploadFileTos3bucket("/renewalAddonProposal/" + fileName, fis, MediaType.APPLICATION_PDF_VALUE);
		} else if (imageType != null && imageType.equalsIgnoreCase("jpeg")) {
			fileName = leadId + "_" + new Date().getTime() + "_p-renewalckyc.jpg";
			uploadFileTos3bucket("/renewalAddonProposal/" + fileName, fis, MediaType.IMAGE_JPEG_VALUE);
		} else {
			fileName = leadId + "_" + new Date().getTime() + "_p-renewalckyc.jpg";
			uploadFileTos3bucket("/renewalAddonProposal/" + fileName, fis, MediaType.IMAGE_JPEG_VALUE);
		}
		return "/renewalAddonProposal/" + fileName;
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

	public String pdfExport(JSONObject proposalEtt) throws IOException {
		String filename = "";
		if (proposalEtt.getString("sourceSystem").equals("STAR_PURCHASE")) {
			filename = proposalEtt.get("leadId") + "_p-purchaseAddOn.pdf";
		} else if (proposalEtt.getString("sourceSystem").equals("STAR_VENDOR_PURCHASE")) {
			filename = proposalEtt.get("leadId") + "_proposalcreate.pdf";
		} else {
			filename = proposalEtt.get("leadId") + "_p-renewalAddOn.pdf";
		}

		File file = new File(filename);
		FileOutputStream inputStream = new FileOutputStream(file);
		try {
			Document document = new Document();
			PdfWriter.getInstance(document, inputStream);
			document.open();
			addPdfTitlePage(document, proposalEtt);
			addSubSec(document);
			Font font = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
			font.setSize(18);
			font.setColor(BaseColor.BLUE);
			PdfPTable table = new PdfPTable(1);
			table.setWidthPercentage(100f);
			table.setSpacingBefore(10);
			pdfGeneration(table, proposalEtt);
			document.add(table);
			document.close();
			InputStream inputStreams = new FileInputStream(file);
			if (proposalEtt.getString("sourceSystem").equals("STAR_PURCHASE")) {
				uploadFileTos3bucket("/purchaseAddOn/" + filename, inputStreams, MediaType.APPLICATION_PDF_VALUE);
			} else if (proposalEtt.getString("sourceSystem").equals("STAR_VENDOR_PURCHASE")) {
				uploadFileTos3bucket("/TravelBaseProposal/" + filename, inputStreams, MediaType.APPLICATION_PDF_VALUE);
			} else {
				uploadFileTos3bucket("/renewalAddonProposal/" + filename, inputStreams, MediaType.APPLICATION_PDF_VALUE);
			}

		} catch (DocumentException | ParseException e) {
			e.printStackTrace();
		} finally {
			try {
				inputStream.close();
				file.delete();
			} catch (Exception e) {
				logger.info("Pdf Generate operation Issue");
			}
		}
		if (proposalEtt.getString("sourceSystem").equals("STAR_PURCHASE")) {
			return "/purchaseAddOn/" + filename;
		} else if (proposalEtt.getString("sourceSystem").equals("STAR_VENDOR_PURCHASE")) {
			return "/TravelBaseProposal/" + filename;
		} else {
			return "/renewalAddonProposal/" + filename;
		}

	}

	public void addPdfTitlePage(Document document, JSONObject proposalEtt) throws DocumentException, IOException {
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

	public void pdfGeneration(PdfPTable table, JSONObject proposalEtt) throws DocumentException, ParseException {

		Font bluefont = FontFactory.getFont(FontFactory.TIMES_ROMAN);
		BaseColor baseColor = new BaseColor(53, 72, 149);
		bluefont.setColor(baseColor);

		Font normalfont = FontFactory.getFont(FontFactory.TIMES_ROMAN);

		PdfPCell maincell = new PdfPCell();
		maincell.addElement(createHeading("Proposer Details :"));
		maincell.setBorderWidthBottom(0);

		String baseproduct = proposalEtt.getString("baseProductCode");

		PdfPTable detailstable = createTable();

		setDetails(detailstable, "Name :", proposalEtt.getJSONObject("objPolicyEntryETT").get("firstName").toString());
		setDetails(detailstable, "Date Of Birth :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("dateOfBirth").toString());

		setDetails(detailstable, "Occupation :",
				proposalEtt.getJSONObject("objPolicyEntryETT").optString("proposerOccupation") != null
						? occupationmap.get(proposalEtt.getJSONObject("objPolicyEntryETT")
								.optString("proposerOccupation").toString())
						: "");

		setDetails(detailstable, "Gender :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("gender") != null
						? proposalEtt.getJSONObject("objPolicyEntryETT").get("gender").toString()
						: "");
		setDetails(detailstable, "Nationality :", "Indian");
		setDetails(detailstable, "Annual Income :",
				proposalEtt.getJSONObject("objPolicyEntryETT").optString("proposerAnnualIncome").toString());
		setDetails(detailstable, "PAN Number :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("panNo") != null
						? proposalEtt.getJSONObject("objPolicyEntryETT").optString("panNo").toString()
						: "");
		setDetails(detailstable, "GST Type :", "");
		setDetails(detailstable, "GST IN Number :", "");
		setDetails(detailstable, "Last 4 digit of Aadhaar Number :",
				proposalEtt.getJSONObject("objPolicyEntryETT").optString("aadharCard").toString());
		setDetails(detailstable, "Social Sector :", "No");
		setDetails(detailstable, "is EIA Available :", "");
		setDetails(detailstable, "Please Enter your eIA Number :", "");
		setDetails(detailstable, "", "");
		maincell.addElement(detailstable);
		table.addCell(maincell);

		maincell = new PdfPCell();
		maincell.setBorderWidthTop(0);
		maincell.setBorderWidthBottom(0);
		maincell.setBorderColorBottom(BaseColor.WHITE);
		maincell.setBorderColorTop(BaseColor.WHITE);
		PdfPTable inspasttable = createFullWidthTable();
		setDetails(inspasttable,
				"Do you have any other health insurance covering the persons proposed in the past or current?", "None");
		setDetails(inspasttable, "CKYC Identifier", "No");
		maincell.addElement(inspasttable);
		table.addCell(maincell);

		maincell = new PdfPCell();
		maincell.setBorderWidthTop(0);
		maincell.addElement(createHeading("Communication Address :"));

		PdfPTable addresstable = createTable();
		setDetails(addresstable, "Address Line 1 :",
				proposalEtt.getJSONObject("objPolicyEntryETT").optString("address1").toString());
		setDetails(addresstable, "Address Line 2 :",
				proposalEtt.getJSONObject("objPolicyEntryETT").optString("address2").toString());
		setDetails(addresstable, "Pincode :",
				proposalEtt.getJSONObject("objPolicyEntryETT").optString("pincode").toString());
		setDetails(addresstable, "State Code :",
				proposalEtt.getJSONObject("objPolicyEntryETT").optString("state").toString());
		setDetails(addresstable, "City/Village :",
				proposalEtt.getJSONObject("objPolicyEntryETT").optString("city").toString());
		setDetails(addresstable, "Area :", "");
		setDetails(addresstable, "Mobile :",
				proposalEtt.getJSONObject("objPolicyEntryETT").optString("mobileNo").toString());
		setDetails(addresstable, "Email :",
				proposalEtt.getJSONObject("objPolicyEntryETT").optString("mailId").toString());
		setDetails(addresstable, "District :",
				proposalEtt.getJSONObject("objPolicyEntryETT").optString("district").toString());
		setDetails(addresstable, "Sub District :", "");
		maincell.addElement(addresstable);
		table.addCell(maincell);

		maincell = new PdfPCell();
		maincell.setBorderWidthBottom(0);
		maincell.addElement(createHeading("Residential Address :"));
		PdfPTable residentialAddtable = createTable();
		setDetails(residentialAddtable, "Address Line 1 :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("resiAddres1").toString());
		setDetails(residentialAddtable, "Address Line 2 :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("resiAddres2").toString());
		setDetails(residentialAddtable, "Pincode :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("resiPinCode").toString());
		setDetails(residentialAddtable, "State Code :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("resiState").toString());
		setDetails(residentialAddtable, "City/Village :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("resiCity").toString());
		setDetails(residentialAddtable, "Area :", "");
		setDetails(residentialAddtable, "Mobile :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("mobileNo").toString());
		setDetails(residentialAddtable, "Email :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("mailId").toString());
		setDetails(residentialAddtable, "District :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("resiDistrict").toString());
		setDetails(residentialAddtable, "Sub District :", "");

		maincell.addElement(residentialAddtable);
		table.addCell(maincell);

		/*
		 * Integer nomineeCount = 1; JSONArray nominee =
		 * proposalEtt.getJSONObject("objPolicyEntryETT").getJSONArray("proposerNominee"
		 * ); for (int i = 0; i < nominee.length(); i++) { maincell = new PdfPCell();
		 * maincell.setBorderWidthBottom(0); if (nomineeCount != 1)
		 * maincell.setBorderWidthTop(0);
		 * 
		 * maincell.addElement(createHeading("Nominee Details " + nomineeCount + " :"));
		 * PdfPTable nomineetable = createTable(); setDetails(nomineetable,
		 * "Nominee Name :", nominee.getJSONObject(i).get("nomineeName").toString());
		 * setDetails(nomineetable, "Nominee Age :",
		 * nominee.getJSONObject(i).get("nomineeAge").toString());
		 * setDetails(nomineetable, "Nominee Relation :",
		 * nominee.getJSONObject(i).getString("nomineeRelationship") != null ?
		 * nomineerelationmap.get(nominee.getJSONObject(i).getString(
		 * "nomineeRelationship")) : ""); setDetails(nomineetable, "Nominee Claim % :",
		 * nominee.getJSONObject(i).getString("nomineePercentage"));
		 * maincell.addElement(nomineetable); table.addCell(maincell);
		 * 
		 * maincell = new PdfPCell(); maincell.setBorderWidthTop(0);
		 * maincell.setBorderWidthBottom(0); maincell.setBorderWidthTop(0);
		 * maincell.setBorderWidthBottom(0);
		 * maincell.addElement(createHeading("Appointee Details " + nomineeCount +
		 * " :")); PdfPTable appointeetable = createTable(); setDetails(appointeetable,
		 * "Appointee Name :", nominee.getJSONObject(i).getString("appointeeName"));
		 * setDetails(appointeetable, "Appointee Age :",
		 * nominee.getJSONObject(i).getString("appointeeAge"));
		 * setDetails(appointeetable, "Appointee Relation :",
		 * nominee.getJSONObject(i).getString("appointeeRelationship") != null ?
		 * appointeerelationmap.get(nominee.getJSONObject(i).getString(
		 * "appointeeRelationship")) : ""); setDetails(appointeetable, "", "");
		 * maincell.addElement(appointeetable); table.addCell(maincell); }
		 */
		/* INSURED DETAILS */

		maincell = new PdfPCell();
		maincell.setBorderWidthTop(0);
		maincell.setBorderWidthBottom(0);
		maincell.addElement(createHeading("Plan Details :"));

		PdfPTable plantable = createTable();
		setDetails(plantable, "Start Date :", proposalEtt.getJSONObject("objPolicyEntryETT").get("polFmDt").toString());
		setDetails(plantable, "End Date :", proposalEtt.getJSONObject("objPolicyEntryETT").get("polToDt").toString());
		setDetails(plantable, "Policy Period :", "1 Year");
		setDetails(plantable, "Scheme :", proposalEtt.getJSONObject("objPolicyEntryETT").get("scheme").toString());
		setDetails(plantable, "Sum Insured :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("sumInsured") != null
						? proposalEtt.getJSONObject("objPolicyEntryETT").get("sumInsured").toString()
						: "");
		setDetails(plantable, "Plan",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("plan") != null
						? proposalEtt.getJSONObject("objPolicyEntryETT").get("plan").toString()
						: "");

		maincell.addElement(plantable);
		table.addCell(maincell);

		maincell = new PdfPCell();
		maincell.setBorderWidthTop(0);
		maincell.addElement(createHeading("Bank Details :"));

		PdfPTable banktable = createTable();
		setDetails(banktable, "Account Number :", proposalEtt.getJSONObject("objPolicyEntryETT")
				.getJSONObject("proposerBank").get("accountNo").toString());
		setDetails(banktable, "Type of Account :", proposalEtt.getJSONObject("objPolicyEntryETT")
				.getJSONObject("proposerBank").get("accountType").toString());
		setDetails(banktable, "Bank Name :", proposalEtt.getJSONObject("objPolicyEntryETT")
				.getJSONObject("proposerBank").get("bankName").toString());
		setDetails(banktable, "Bank Branch :", proposalEtt.getJSONObject("objPolicyEntryETT")
				.getJSONObject("proposerBank").get("bankBranchName").toString());
		setDetails(banktable, "IFSC Code :", proposalEtt.getJSONObject("objPolicyEntryETT")
				.getJSONObject("proposerBank").get("ifscCode").toString());
		maincell.addElement(banktable);
		table.addCell(maincell);

		JSONArray insureList = proposalEtt.getJSONObject("objPolicyEntryETT").getJSONArray("riskInfo");
		for (int i = 0; i < insureList.length(); i++) {
			maincell = new PdfPCell();
			maincell.addElement(createHeading("Insured " + (i + 1) + " :"));
			PdfPTable insurertable = createTable();
			String reName = "";

			if ("MED-PRD-091".equalsIgnoreCase(baseproduct) || "MED-PRD-113".equalsIgnoreCase(baseproduct)
					|| "MED-PRD-110".equalsIgnoreCase(baseproduct) || "MED-PRD-119".equalsIgnoreCase(baseproduct)
					|| "MED-PRD-108".equalsIgnoreCase(baseproduct) || "MED-PRD-083".equalsIgnoreCase(baseproduct)
					|| "MED-PRD-097".equalsIgnoreCase(baseproduct) || "MED-PRD-109".equalsIgnoreCase(baseproduct)
					|| "MED-PRD-088".equalsIgnoreCase(baseproduct) || "MED-PRD-098".equalsIgnoreCase(baseproduct)) {

				reName = Relationmap.get(insureList.getJSONObject(i).get("insRelation").toString());

			} else {
				if (insureList.getJSONObject(i).get("insRelation") != null
						&& insureList.getJSONObject(i).get("insRelation").equals("REL_01")) {
					reName = "Self";
				} else if (insureList.getJSONObject(i).get("insRelation") != null
						&& insureList.getJSONObject(i).get("insRelation").equals("REL_02")) {
					reName = "Spouse";
				} else if (insureList.getJSONObject(i).get("insRelation") != null
						&& insureList.getJSONObject(i).get("insRelation").equals("REL_04")) {
					reName = "Dependent Parent";
				} else if (insureList.getJSONObject(i).get("insRelation") != null
						&& insureList.getJSONObject(i).get("insRelation").equals("REL_05")) {
					reName = "Dependent Parent in law";
				} else {
					reName = "Other Member";
				}
			}

			setDetails(insurertable, "Relationship with Proposer :", reName);
			setDetails(insurertable, "Date Of Birth :", insureList.getJSONObject(i).get("dateOfBirth").toString());
			setDetails(insurertable, "Height :", insureList.getJSONObject(i).get("height").toString());
			setDetails(insurertable, "Name :", insureList.getJSONObject(i).get("insuredName").toString());

			setDetails(insurertable, "Occupation :",
					insureList.getJSONObject(i).optString("occupation") != null
							? occupationmap.get(insureList.getJSONObject(i).optString("occupation").toString())
							: "");

			setDetails(insurertable, "Gender :", insureList.getJSONObject(i).optString("insGender").toString());
			setDetails(insurertable, "Weight :", insureList.getJSONObject(i).optString("weight").toString());
			setDetails(insurertable, "Engage Manual Labour :", "No");
			setDetails(insurertable, "Engage Winter Sports :", "No");
			setDetails(insurertable, "", "");
			maincell.addElement(insurertable);
			maincell.addElement(createHeading("HEALTH HISTORY"));
			PdfPTable healthhistorytable = createFullWidthTable();
			if (!"".equals(insureList.getJSONObject(i).optString("preExstDisease"))
					&& !("NONE".equalsIgnoreCase(insureList.getJSONObject(i).optString("preExstDisease")))) {
				setDetails(healthhistorytable, "Do you have any health problems?", "Yes");
			} else {
				setDetails(healthhistorytable, "Do you have any health problems?", "NO");
			}

			maincell.addElement(healthhistorytable);
			table.addCell(maincell);
		}

		if (proposalEtt.getString("sourceSystem").equals("STAR_PURCHASE")) {
			maincell = new PdfPCell();
			PdfPTable coverdesctable = createTable();
			coverdesctable.addCell(createCell("Cover Description", bluefont));
			coverdesctable.addCell(createCell("Amount", bluefont));
			setDetails(coverdesctable, "", "");
			setDetails(coverdesctable, "TOTAL PREMIUM",
					proposalEtt.getJSONObject("objPolicyEntryETT").get("totalPremium") != null
							? proposalEtt.getJSONObject("objPolicyEntryETT").get("totalPremium").toString()
							: "");
			setDetails(coverdesctable, "", "");
			setDetails(coverdesctable, "GST",
					proposalEtt.getJSONObject("objPolicyEntryETT").get("totalGst") != null
							? proposalEtt.getJSONObject("objPolicyEntryETT").get("totalGst").toString()
							: "");
			setDetails(coverdesctable, "", "");
			setDetails(coverdesctable, "TOTAL AMOUNT",
					proposalEtt.getJSONObject("objPolicyEntryETT").get("totalAmount") != null
							? proposalEtt.getJSONObject("objPolicyEntryETT").get("totalAmount").toString()
							: "");
			setDetails(coverdesctable, "", "");
			maincell.addElement(coverdesctable);
			table.addCell(maincell);
		}

		maincell = new PdfPCell();
		maincell.addElement(createHeading("Medical Declaration:"));
		maincell.setBorder(Rectangle.NO_BORDER);
		PdfPTable secondarytable = createFullWidthTable();
		secondarytable.addCell(createCell(
				"Have you or any member of your family proposed to be insured, suffered or are suffering from any disease/ailment/adverse medical condition of any kind especially Heart/Stroke/Cancer/Renal disorder/Alzheimer's disease/Parkinsons's disease",
				bluefont));
		secondarytable.addCell(createCell("No", normalfont));
		maincell.addElement(secondarytable);
		secondarytable = createFullWidthTable();
		maincell.addElement(createHeading("Agent Declaration:"));
		secondarytable.addCell(createCell(
				"I / We confirm that the product‘s suitability has been explained to the proposer. The information furnished in the proposal is true to the best of my knowledge and recommend acceptance of the proposal. (Please Enclose Insurance Agent’s Confidential Report, If Any)",
				bluefont));
		secondarytable.addCell(createCell("No", normalfont));
		maincell.addElement(secondarytable);
		table.addCell(maincell);

		maincell = new PdfPCell();
		maincell.setBorder(Rectangle.NO_BORDER);
		maincell.addElement(createHeading("Declaration:"));
		PdfPTable declaretable = createFullWidthTable();
		declaretable.addCell(createCell(
				"I hereby declare, on behalf of all persons proposed to be insured, that the above statements, answers and/or particulars given by me are true and complete in all respects to the best of my knowledge and that I am authorised to propose on behalf of these persons. I understand that the information provided by me will form the basis of the insurance policy, is subject to the Board approved underwriting policy of the insurance company and that the policy will come into force only after full payment of the premium chargeable. I understand that acceptance of the proposal is subject to evaluation of the proposal by Company's medical team I further declare that I will notify in writing any change occurring in the occupation or general health of the person proposed for insurance after the proposal has been submitted but before communication of the risk acceptance by the company. I declare that I consent to the company seeking medical information from any doctor or hospital who/which at any time has attended on the person to be insured or from any past or present employer concerning anything which affects the physical or mental health of the person to be insured and seeking information from any insurer to whom an application for insurance on the person to be insured has been made for the purpose of underwriting the proposal and/or claim settlement. I authorize the company to share information pertaining to my proposal including the medical records of the person to be insured for the sole purpose of underwriting the proposal and/or claims settlement and with any Governmental and/or Regulatory authority. I confirm that the payment is made through my card / bank account. I also confirm that the source of funds for premium paid under this policy is legal. I hereby confirm that the features of the product have been understood by me. I hereby authorize Star Health and Allied Insurance Company to contact me. It will override my registry on the NCPR",
				bluefont));
		maincell.addElement(declaretable);
		table.addCell(maincell);

		maincell = new PdfPCell();
		maincell.setBorder(Rectangle.NO_BORDER);
		maincell.addElement(createHeading("Prohibition of rebates:"));
		PdfPTable declaretable2 = createFullWidthTable();
		declaretable2.addCell(createCell(
				"Section 41 of the Insurance Act 1938: No person shall allow or offer to allow either directly or indirectly as an inducement to any person to take out or renew or continue an insurance in respect of any kind of risk relation to lives or property in India, any rebate of the whole or part of the commission payable or any rebate of the premium shown on the policy, nor shall any person taking out or renewing or continuing a policy accept any rebate, except such rebate as may be allowed in accordance with the published prospectuses or tables of the insurer.",
				bluefont));
		maincell.addElement(declaretable2);

		declaretable2 = createFullWidthTable();
		declaretable2.addCell(createCell(
				"Any person making default in complying with the provision of this section shall be liable for a penalty which may extend to ten lakh rupees.",
				bluefont));
		maincell.addElement(declaretable2);

		declaretable2 = createFullWidthTable();
		declaretable2.addCell(createCell(
				"Please note that the Payment to be made only from Proposer’s Card / Bank Account.", bluefont));
		maincell.addElement(declaretable2);

		declaretable2 = createFullWidthTable();
		declaretable2.addCell(createCell(
				"I also confirm that the source of funds for premium paid under this policy is legal.", bluefont));
		maincell.addElement(declaretable2);

		table.addCell(maincell);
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

	public String isNull(String str) {

		if (StringUtils.isNotEmpty(str)) {
			return str;

		}
		if ("null".equals(str)) {
			return " ";
		}

		return " ";
	}
}
