package com.shi.purchase.bancs.superstar;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.apache.tomcat.util.codec.binary.Base64;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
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
import com.shi.purchase.bancs.prosalreqestDto.RestTemplateFileUpload;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;
import com.shi.purchase.bancs.retry.BancsRetryUtil;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.constant.BancsConstant;

import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Component
public class SuperStarProposalPdfForm {

	@Autowired
	GenerateProposalRepo generateProsalRepo;
	private static final Logger logger = LoggerFactory.getLogger(SuperStarProposalPdfForm.class);
	private static Font StarHeaderFont = new Font(Font.FontFamily.TIMES_ROMAN, 14, Font.NORMAL);
	private static Font StarHeaderFontSmall = new Font(Font.FontFamily.TIMES_ROMAN, 12, Font.NORMAL);
	private static Font StarHeaderFontSpcNorm = new Font(Font.FontFamily.TIMES_ROMAN, 13, Font.NORMAL);
	@Autowired
	RestTemplateFileUpload restTemplate;

	@Autowired
	private AuthenticateS3 authenticateS3;

	@Value("${aws.s3.web.bucket.name}")
	private String webBucketName;

	@Value("${shi.star.logo}")
	private String starLogoUrl;
	@Autowired
	private ProposalUtil proposalutil;
	@Autowired
	BancsRetryUtil bancsRetry;

	// test method
	public String pdfExport(String leadid) throws IOException {
		GenerateProposalEntity generateProposal = generateProsalRepo.getProsalObject(leadid);
		JSONObject proposalEtt = new JSONObject(generateProposal.getClientRequest());
		String filename = proposalEtt.get("leadId") + "_p-SuperStar.pdf";
		try {
			File file = new File(filename);
			logger.info("entering the pdf generation ****" + filename);
			// FileOutputStream OutputStream = new FileOutputStream("D:\\ss2\\" + file);
			FileOutputStream OutputStream = new FileOutputStream(file);
			Document document = new Document();
			PdfWriter.getInstance(document, OutputStream);
			document.open();
			addPdfTitlePage(document, proposalEtt, generateProposal);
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
			InputStream is = new FileInputStream(file);
			ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
			int len;
			byte[] buffer = new byte[4096];

			while ((len = is.read(buffer, 0, buffer.length)) != -1) {
				outputStream.write(buffer, 0, len);
			}

			String imageBase64 = Base64.encodeBase64String(outputStream.toByteArray());

			InputStream inputStreams = new FileInputStream(file);
			String fileName = "/purchaseAddOn/" + generateProposal.getLeadId() + "_p-purchaseAddOn.pdf";

			uploadFileTos3bucket(inputStreams, fileName);

			if (generateProposal != null && StringUtils.isNotBlank(generateProposal.getProposalNumber())) {

				restTemplate.fileUploadUtilproposal(imageBase64, filename, generateProposal);

			}

		} catch (Exception e) {

			e.printStackTrace();
		} finally {

		}

		return "";

	}

	public String SuperStarpdfExport(String leadid) throws IOException {

		GenerateProposalEntity generateProposal = generateProsalRepo.getProsalObject(leadid);
		JSONObject proposalEtt = new JSONObject(generateProposal.getClientRequest());

		String filename = proposalEtt.get("leadId") + "_p-purchaseAddOn.pdf";

		try {
			File file = new File(filename);
			logger.info("entering the pdf generation ****" + filename);
			FileOutputStream OutputStream = new FileOutputStream(file);

			Document document = new Document();
			PdfWriter.getInstance(document, OutputStream);
			document.open();
			addPdfTitlePage(document, proposalEtt, generateProposal);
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
			InputStream is = new FileInputStream(file);
			ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
			int len;
			byte[] buffer = new byte[4096];

			while ((len = is.read(buffer, 0, buffer.length)) != -1) {
				outputStream.write(buffer, 0, len);
			}

			String imageBase64 = Base64.encodeBase64String(outputStream.toByteArray());

			InputStream inputStreams = new FileInputStream(file);
			String fileName = "/purchaseAddOn/" + generateProposal.getLeadId() + "_p-purchaseAddOn.pdf";

			uploadFileTos3bucket(inputStreams, fileName);

			if (generateProposal != null && StringUtils.isNotBlank(generateProposal.getProposalNumber())) {

				restTemplate.fileUploadUtilproposal(imageBase64, filename, generateProposal);

			}
			// uploadFileTos3bucket("/purchaseAddOn/" + filename, is);

		} catch (Exception e) {
			bancsRetry.insertRetry(BancsConstant.GENRATE_PROPOSAL, "PDF Failed" + e.getMessage(),
					generateProposal.getLeadId(), generateProposal.getRequestId());
			e.printStackTrace();
		} finally {

		}

		return "";

	}

	public void addPdfTitlePage(Document document, JSONObject proposalEtt, GenerateProposalEntity generateProposal) {
		// Image image = Image.getInstance(getAbsolutePath("star-logo.png"));

//		Resource resource = resourceLoader.getResource("classpath:star-logo.png");
//		Image image1=null;
//		try (InputStream inputStream = resource.getInputStream()) {
//			 image1 = Image.getInstance(inputStream.readAllBytes());
//			image1.setAlignment(Element.ALIGN_CENTER);
//			float preferredImageHeight = 60;
//			float widthScale = image1.getScaledHeight() / preferredImageHeight;
//			image1.scaleAbsolute(image1.getScaledWidth() / widthScale, preferredImageHeight);
//			image1.scaleAbsolute(120f, 50f);
//
//			//document.add(image1); // Add the image to the document
//		}

		try {
			logger.info("starting the titlepage********");
			Image image = Image.getInstance(new URL(starLogoUrl));
			image.setAlignment(Element.ALIGN_CENTER);
			float preferredImageHeight = 60;
			float widthScale = image.getScaledHeight() / preferredImageHeight;
			image.scaleAbsolute(image.getScaledWidth() / widthScale, preferredImageHeight);
			image.scaleAbsolute(120f, 50f);

			Paragraph title = new Paragraph();
			Chunk headerTitle = new Chunk("STAR HEALTH ALLIED INSURANCE AND COMPANY LTD", StarHeaderFont);

			Chunk headerSubTitle = new Chunk(generateProposal.getProductDesc(), StarHeaderFontSmall).setLineHeight(28f);
			PdfPTable table = new PdfPTable(new float[] { 20, 85 });
			headerTitle.setUnderline(1f, -9f);
			title.add(headerTitle);
			title.add(Chunk.NEWLINE);
			title.add(headerSubTitle);
			title.add(Chunk.NEWLINE);
			title.add(new Chunk("SHAHLIP25036V012425", StarHeaderFontSmall).setLineHeight(20f));
			title.add(Chunk.NEWLINE);
			title.add(new Chunk("Unique Reference No. ", StarHeaderFontSmall).setLineHeight(20f));
			title.add(new Chunk("SHAI/PR0081", StarHeaderFontSpcNorm).setLineHeight(20f));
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
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void addSubSec(Document document) throws DocumentException, IOException {
		Paragraph subTitle = new Paragraph();
		Chunk headerSubTitle = new Chunk("Following are the details entered to obtain your policy", StarHeaderFontSmall)
				.setLineHeight(28f);
		subTitle.add(headerSubTitle);
		document.add((subTitle));

	}

	public void pdfGeneration(PdfPTable table, JSONObject proposalEtt) {
		try {
			Font bluefont = FontFactory.getFont(FontFactory.TIMES_ROMAN);
			BaseColor baseColor = new BaseColor(53, 72, 149);
			bluefont.setColor(baseColor);

			Font normalfont = FontFactory.getFont(FontFactory.TIMES_ROMAN);

			PdfPCell maincell = new PdfPCell();
			maincell.addElement(createHeading("Proposer Details :"));
			maincell.setBorderWidthBottom(0);

			PdfPTable detailstable = createTable();
			setDetails(detailstable, "Name :",
					proposalEtt.getJSONObject("objPolicyEntryETT").get("firstName").toString());
			setDetails(detailstable, "Date Of Birth :",
					proposalEtt.getJSONObject("objPolicyEntryETT").get("dateOfBirth").toString());
			String occ = proposalEtt.getJSONObject("objPolicyEntryETT").get("proposerOccupation").toString();
			if (StringUtils.isNotBlank(occ)) {

				setDetails(detailstable, "Occupation :", occupatimap.get(occ));

			} else {
				setDetails(detailstable, "Occupation :", "");
			}

			setDetails(detailstable, "Gender :",
					proposalEtt.getJSONObject("objPolicyEntryETT").get("gender") != null
							? proposalEtt.getJSONObject("objPolicyEntryETT").get("gender").toString()
							: "");
			setDetails(detailstable, "Nationality :",
					proposalEtt.getJSONObject("objPolicyEntryETT").get("nationality") != null
							? proposalEtt.getJSONObject("objPolicyEntryETT").get("nationality").toString()
							: "");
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
					"Do you have any other health insurance covering the persons proposed in the past or current?",
					"None");
			if (proposalEtt.getJSONObject("objPolicyEntryETT").get("ckycNumber") != null) {
				String ckycNumber = proposalEtt.getJSONObject("objPolicyEntryETT").get("ckycNumber").toString();
				setDetails(inspasttable, "CKYC Identifier", ckycNumber);
			} else {
				setDetails(inspasttable, "CKYC Identifier", "No");
			}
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
				String nomineRelation = nominee.getJSONObject(i).getString("nomineeRelationship").toString();
				if (StringUtils.isNotBlank(nomineRelation)) {
					setDetails(nomineetable, "Nominee Relation :", getappointieeRelation(nomineRelation));
				} else {
					setDetails(nomineetable, "Nominee Relation :", "");
				}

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

				String appointee = nominee.getJSONObject(i).getString("appointeeRelationship").toString();
				if (StringUtils.isNotBlank(appointee)) {
					setDetails(appointeetable, "AppointeeRelation :", getappointieeRelation(appointee));
				} else {
					setDetails(appointeetable, "AppointeeRelation:", "");
				}

				setDetails(appointeetable, "", "");
				maincell.addElement(appointeetable);
				table.addCell(maincell);
			}

			maincell = new PdfPCell();
			maincell.setBorderWidthTop(0);
			maincell.setBorderWidthBottom(0);
			maincell.addElement(createHeading("Plan Details :"));

			PdfPTable plantable = createTable();
			setDetails(plantable, "Start Date :",
					proposalEtt.getJSONObject("objPolicyEntryETT").get("polFmDt").toString());
			setDetails(plantable, "End Date :",
					proposalEtt.getJSONObject("objPolicyEntryETT").get("polToDt").toString());
			setDetails(plantable, "Policy Period :",
					proposalEtt.getJSONObject("objPolicyEntryETT").get("period").toString());
			setDetails(plantable, "Scheme :", proposalEtt.getJSONObject("objPolicyEntryETT").get("scheme").toString());
			setDetails(plantable, "Sum Insured :",
					proposalEtt.getJSONObject("objPolicyEntryETT").get("sumInsured") != null
							? proposalEtt.getJSONObject("objPolicyEntryETT").get("sumInsured").toString()
							: "");
			setDetails(plantable, "Plan",
					proposalEtt.getJSONObject("objPolicyEntryETT").get("plan") != null
							? proposalEtt.getJSONObject("objPolicyEntryETT").get("installMethod").toString()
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
				String reName = insureList.getJSONObject(i).get("insRelation").toString();
				if (StringUtils.isNotBlank(reName)) {

					setDetails(insurertable, "Relationship with Proposer :", getappointieeRelation(reName));
				} else {
					setDetails(insurertable, "Relationship with Proposer :", "");
				}

				setDetails(insurertable, "Date Of Birth :", insureList.getJSONObject(i).get("dateOfBirth").toString());
				setDetails(insurertable, "Height :", insureList.getJSONObject(i).get("height").toString());
				setDetails(insurertable, "Name :", insureList.getJSONObject(i).get("insuredName").toString());
				String insOccupation = insureList.getJSONObject(i).optString("occupation");

				if (StringUtils.isNotBlank(insOccupation)) {

					setDetails(insurertable, "Occupation :", occupatimap.get(insOccupation));
				}

				setDetails(insurertable, "Gender :", insureList.getJSONObject(i).optString("insGender").toString());
				setDetails(insurertable, "Weight :", insureList.getJSONObject(i).optString("weight").toString());
				setDetails(insurertable, "Engage Manual Labour :", "No");
				setDetails(insurertable, "Engage Winter Sports :", "No");
				setDetails(insurertable, "", "");
				maincell.addElement(insurertable);
//				maincell.addElement(createHeading("HEALTH HISTORY"));
//				PdfPTable healthhistorytable = createFullWidthTable();
//				if (!"".equals(insureList.getJSONObject(i).optString("preExstDisease"))
//						&& !("NONE".equalsIgnoreCase(insureList.getJSONObject(i).optString("preExstDisease")))) {
//					setDetails(healthhistorytable, "Do you have any health problems?", "Yes");
//				} else {
//					setDetails(healthhistorytable, "Do you have any health problems?", "No");
//				}
//
//				maincell.addElement(healthhistorytable);
				// table.addCell(maincell);

				// medical Questions

				maincell.addElement(createHeading("Reflex Medical questions:"));
				PdfPTable medicalQuestions = createFullWidthTable();

				String diabetesQuestions = insureList.getJSONObject(i).optString("diabetesQuestions").toString()
						.toString();
				if (StringUtils.isNotBlank(diabetesQuestions) && diabetesQuestions.equals("Y")) {
					setDetails(medicalQuestions, "Diabetes Mellitus", "Yes");

					// setDetails(medicalQuestions, "Diabetes Mellitus", "Y");
					String durationDiabetes = insureList.getJSONObject(i).optString("durationDiabetes").toString()
							.toString();

					setDetails(medicalQuestions, "Duration of Diabetes", answerMap.get(durationDiabetes));
					String typeOfDiabetes = insureList.getJSONObject(i).optString("typeOfDiabetes").toString()
							.toString();
					setDetails(medicalQuestions, "Type of Diabetes", answerMap.get(typeOfDiabetes));
					setDetails(medicalQuestions,
							"Diagnosis or treatment or hospitalization related to Retina, Heart, Brain or Neuro, Kidney related diagnosis.\r\n"
									+ "Complications related to Diabetes, Chronic non healing ulcers",
							getValueOfRiskMeber(insureList.getJSONObject(i), "diabetesdisease").replace("Y", "Yes")
									.replace("N", "No"));

					setDetails(medicalQuestions, "HbA1C",
							getValueOfRiskMeber(insureList.getJSONObject(i), "precentageHbA1C"));
					setDetails(medicalQuestions,
							"Was your age between 30 to 65 years when you were first diagnosed with Diabetes?",
							getValueOfRiskMeber(insureList.getJSONObject(i), "diabetesFindAge").replace("Y", "Yes")
									.replace("N", "No"));

				} else {
					setDetails(medicalQuestions, "Diabetes Mellitus", "No");
				}
				String hypertensionQuestions = getValueOfRiskMeber(insureList.getJSONObject(i),
						"hypertensionQuestions");

				if (StringUtils.isNotBlank(hypertensionQuestions) && hypertensionQuestions.equals("Y")) {
					setDetails(medicalQuestions, "Hypertension (High BP)", "Yes");
					setDetails(medicalQuestions, "Duration",
							getValueOfRiskMeber(insureList.getJSONObject(i), "durationHypertension"));
					setDetails(medicalQuestions,
							"Diagnosis/treatment/ Hospitalization related to Retina, Heart, Brain or Neuro, Kidney related conditions and\r\n"
									+ "complications related to Hypertension",
							getValueOfRiskMeber(insureList.getJSONObject(i), "hypertensionDiseas").replace("Y", "Yes")
									.replace("N", "No"));
					setDetails(medicalQuestions,
							" Was your age between 30 to 65 years when you were first diagnosed with Hypertension?",
							getValueOfRiskMeber(insureList.getJSONObject(i), "hypertensionFindAge").replace("Y", "Yes")
									.replace("N", "No"));

				} else {
					setDetails(medicalQuestions, "Hypertension (High BP)", "No");
				}

				String cardiacInterventionQuestions = getValueOfRiskMeber(insureList.getJSONObject(i),
						"cardiacInterventionQuestions");

				if (StringUtils.isNotBlank(cardiacInterventionQuestions) && cardiacInterventionQuestions.equals("Y")) {
					setDetails(medicalQuestions, "Heart disease", "Yes");
					setDetails(medicalQuestions, "Date of Cardiac Intervention",
							getValueOfRiskMeber(insureList.getJSONObject(i), "dateOfCardiacIntervention"));
					setDetails(medicalQuestions, "Have you undergone CAG (Coronary Angiography)",
							getValueOfRiskMeber(insureList.getJSONObject(i), "coronaryCAG").replace("Y", "Yes")
									.replace("N", "No"));
					setDetails(medicalQuestions, "Have you undergone PTCA (Angioplasty)",
							getValueOfRiskMeber(insureList.getJSONObject(i), "angioplastyPTCA").replace("Y", "Yes")
									.replace("N", "No"));
					setDetails(medicalQuestions,
							"c4. Have you undergone CABG (Coronary Artery Bypass Grafting) Surgery",
							getValueOfRiskMeber(insureList.getJSONObject(i), "coronaryCABG").replace("Y", "Yes")
									.replace("N", "No"));
					setDetails(medicalQuestions,
							"Any Diagnosis/treatment/ Hospitalization related to Retina, Brain or Neuro, Kidney related conditions.",
							getValueOfRiskMeber(insureList.getJSONObject(i), "cardiacDiagnosis").replace("Y", "Yes")
									.replace("N", "No"));
					setDetails(medicalQuestions, "Update Treatment details",
							getValueOfRiskMeber(insureList.getJSONObject(i), "treatmentDetails"));
				} else {
					setDetails(medicalQuestions, "Heart disease", "No");
				}

				String asthmaQuestions = getValueOfRiskMeber(insureList.getJSONObject(i), "asthmaQuestions");

				if (StringUtils.isNotBlank(asthmaQuestions) && asthmaQuestions.equals("Y")) {
					setDetails(medicalQuestions, "Asthma", "Yes");
					setDetails(medicalQuestions, "Duration",
							getValueOfRiskMeber(insureList.getJSONObject(i), "durationAsthma"));
					setDetails(medicalQuestions, "Symptoms",
							getValueOfRiskMeber(insureList.getJSONObject(i), "asthmaSymptoms").replace("Y", "Yes")
									.replace("N", "No"));
					setDetails(medicalQuestions, "Under Oral Steroids or Immune modulatory drugs",
							getValueOfRiskMeber(insureList.getJSONObject(i), "asthmaDrugs").replace("Y", "Yes")
									.replace("N", "No"));
					setDetails(medicalQuestions, "Hospitalization for complications related to Asthma",
							getValueOfRiskMeber(insureList.getJSONObject(i), "asthmaComplications").replace("Y", "Yes")
									.replace("N", "No"));
					setDetails(medicalQuestions, "Hospitalization for complications related to Asthma",
							getValueOfRiskMeber(insureList.getJSONObject(i), "asthmaComplications").replace("Y", "Yes")
									.replace("N", "No"));
					setDetails(medicalQuestions, "Have you ever been diagnosed to have respiratory or cardiac failure",
							getValueOfRiskMeber(insureList.getJSONObject(i), "asthmaCardiacFailure").replace("Y", "Yes")
									.replace("N", "No"));

//					setDetails(medicalQuestions,
//							"Have you undergone pulmonary function test, in last one year. Value FEV1/FVC",
//							getValueOfRiskMeber(insureList.getJSONObject(i), "asthmaUndergoneFbv1").replace("Y", "Yes")
//									.replace("N", "No"));

					setDetails(medicalQuestions,
							"Have you undergone pulmonary function test, in last one year. Value FEV1/FVC",
							getValueOfRiskMeber(insureList.getJSONObject(i), "asthmaUndergoneFbv1").replace("Y", "Yes")
									.replace("N", "No"));

				} else {
					setDetails(medicalQuestions, "Asthma", "No");
				}

				String bmiQuestions = getValueOfRiskMeber(insureList.getJSONObject(i), "bmiQuestions");

				if (StringUtils.isNotBlank(bmiQuestions) && bmiQuestions.equals("Y")) {
					setDetails(medicalQuestions, "BMI (Obesity & Its Complications) ", "Yes");
					setDetails(medicalQuestions,
							"Have you Been Diagnosed to Have, Hypertension, Hyperlipidaemia, Diabetes, advised for any surgery",
							getValueOfRiskMeber(insureList.getJSONObject(i), "bmiDisease").replace("Y", "Yes")
									.replace("N", "No"));
					setDetails(medicalQuestions, "Symptoms",
							getValueOfRiskMeber(insureList.getJSONObject(i), "asthmaSymptoms").replace("Y", "Yes")
									.replace("N", "No"));
					setDetails(medicalQuestions, "Under Oral Steroids or Immune modulatory drugs",
							getValueOfRiskMeber(insureList.getJSONObject(i), "asthmaDrugs").replace("Y", "Yes")
									.replace("N", "No"));
					setDetails(medicalQuestions, "Hospitalization for complications related to Asthma",
							getValueOfRiskMeber(insureList.getJSONObject(i), "asthmaComplications").replace("Y", "Yes")
									.replace("N", "No"));
					setDetails(medicalQuestions, "Hospitalization for complications related to Asthma",
							getValueOfRiskMeber(insureList.getJSONObject(i), "asthmaComplications").replace("Y", "Yes")
									.replace("N", "No"));
					setDetails(medicalQuestions, "Have you ever been diagnosed to have respiratory or cardiac failure",
							getValueOfRiskMeber(insureList.getJSONObject(i), "asthmaCardiacFailure").replace("Y", "Yes")
									.replace("N", "No"));

					setDetails(medicalQuestions,
							"Have you undergone pulmonary function test, in last one year. Value FEV1/FVC",
							getValueOfRiskMeber(insureList.getJSONObject(i), "asthmaUndergoneFbv1").replace("Y", "Yes")
									.replace("N", "No"));

					setDetails(medicalQuestions,
							"Have you undergone pulmonary function test, in last one year. Value FEV1/FVC",
							getValueOfRiskMeber(insureList.getJSONObject(i), "asthmaUndergoneFbv1").replace("Y", "Yes")
									.replace("N", "No"));

				} else {
					setDetails(medicalQuestions, "BMI (Obesity & Its Complications) ", "No");
				}

				String Hyperlipidaemia = getValueOfRiskMeber(insureList.getJSONObject(i), "hyperlipidaemiaQuestions");

				if (StringUtils.isNotBlank(Hyperlipidaemia) && Hyperlipidaemia.equals("Y")) {
					setDetails(medicalQuestions, "Hyperlipidaemia", "Yes");
					setDetails(medicalQuestions, "Duration since detection",
							getValueOfRiskMeber(insureList.getJSONObject(i), "detectionHyperlipidaemia")
									.replace("Y", "Yes").replace("N", "No"));
					setDetails(medicalQuestions, " Number of oral medicines components",
							getValueOfRiskMeber(insureList.getJSONObject(i), "numberMedicines").replace("Y", "Yes")
									.replace("N", "No"));

					setDetails(medicalQuestions, " Cholesterol level",
							getValueOfRiskMeber(insureList.getJSONObject(i), "cholesterolHyperlipidaemiaLevel")
									.replace("Y", "Yes").replace("N", "No"));

					setDetails(medicalQuestions,
							"f4. Diagnosis/treatment/ Hospitalization related to Retina, Heart, Brain or Neuro, Kidney related conditions",
							getValueOfRiskMeber(insureList.getJSONObject(i), "hyperlipidaemiaDiagnosis")
									.replace("Y", "Yes").replace("N", "No"));

				} else {
					setDetails(medicalQuestions, "Hyperlipidaemia", "No");
				}

				setDetails1(medicalQuestions, "Intervertebral disc disorders",
						getValueOfRiskMeber(insureList.getJSONObject(i), "intervertebraliDisc").replace("Y", "Yes")
								.replace("N", "No"));

				setDetails1(medicalQuestions, "Nephro and urolithiasis",
						getValueOfRiskMeber(insureList.getJSONObject(i), "intervertebraliDisc").replace("Y", "Yes")
								.replace("N", "No"));

				setDetails1(medicalQuestions, "Osteoarthritis",
						getValueOfRiskMeber(insureList.getJSONObject(i), "nephroAndUrolithi").replace("Y", "Yes")
								.replace("N", "No"));

				setDetails1(medicalQuestions, "Thyroid disorders",
						getValueOfRiskMeber(insureList.getJSONObject(i), "trhyroidDisorders").replace("Y", "Yes")
								.replace("N", "No"));
				setDetails1(medicalQuestions, "Uterine disorders",
						getValueOfRiskMeber(insureList.getJSONObject(i), "uterineDisorders").replace("Y", "Yes")
								.replace("N", "No"));

				setDetails1(medicalQuestions,
						"Stroke, epilepsy, fainting attack, chronic head ache, Parkinson’s disease, Alzheimer’s disease",
						getValueOfRiskMeber(insureList.getJSONObject(i), "strokeEpilepsy").replace("Y", "Yes")
								.replace("N", "No"));
				setDetails1(medicalQuestions, "Tuberculosis other respiratory infections",
						getValueOfRiskMeber(insureList.getJSONObject(i), "tuberculosisInfections").replace("Y", "Yes")
								.replace("N", "No"));

				setDetails1(medicalQuestions,
						"Disease of bones/joints, slipped disc, spinal disorder, injury to ligaments",
						getValueOfRiskMeber(insureList.getJSONObject(i), "diseaseOfBones").replace("Y", "Yes")
								.replace("N", "No"));

				setDetails1(medicalQuestions, "Cancer, pre cancerous lesions",
						getValueOfRiskMeber(insureList.getJSONObject(i), "cancerPreCancerous").replace("Y", "Yes")
								.replace("N", "No"));

				setDetails1(medicalQuestions,
						"Gynecological disorder such as DUB, fibroid uterus, ovarian cyst- or have undergone caesarian / hysterectomy",
						getValueOfRiskMeber(insureList.getJSONObject(i), "gynecologicalDisorder").replace("Y", "Yes")
								.replace("N", "No"));

				setDetails1(medicalQuestions,
						"Treatment for sub fertility or has been advised for? (answer if applicable)",
						getValueOfRiskMeber(insureList.getJSONObject(i), "treatmentForSubFertility").replace("Y", "Yes")
								.replace("N", "No"));

				setDetails1(medicalQuestions,
						"Disease of stomach, intestine , liver, gall bladder/pancreas, kidney, urinary bladder, urinary tract diseases",
						getValueOfRiskMeber(insureList.getJSONObject(i), "diseaseOfStomach").replace("Y", "Yes")
								.replace("N", "No"));

				setDetails1(medicalQuestions, "Disease of prostrate / fistula / piles / genital disease",
						getValueOfRiskMeber(insureList.getJSONObject(i), "diseaseOfProstrate").replace("Y", "Yes")
								.replace("N", "No"));
				setDetails1(medicalQuestions, "Cataract and other diseases of the eye and ENT disease",
						getValueOfRiskMeber(insureList.getJSONObject(i), "eyeAndENTDisease").replace("Y", "Yes")
								.replace("N", "No"));
				String anyotherProblem = getValueOfRiskMeber(insureList.getJSONObject(i), "anyOtherProblem");
				if (StringUtils.isNotBlank(anyotherProblem)) {
					setDetails1(medicalQuestions, "Any other problem",
							getValueOfRiskMeber(insureList.getJSONObject(i), "anyOtherProblem"));
				} else {
					setDetails1(medicalQuestions, "Any other problem",
							getValueOfRiskMeber(insureList.getJSONObject(i), "anyOtherProblem").replace("Y", "Yes")
									.replace("N", "No"));

				}
				maincell.addElement(medicalQuestions);
				// table.addCell(maincell);

				PdfPTable medicalHistory = createFullWidthTable();

				maincell.addElement(createHeading("Medical History"));

//				setDetails1(medicalHistory,
//						"Has the person proposed for insurance consulted / diagnosed / taken treatment / been admitted for any illness/injury.",
//						getValueOfRiskMeber(insureList.getJSONObject(i), "admittedIllnessInjury").replace("Y", "Yes")
//								.replace("N", "No"));

//				setDetails1(medicalHistory,
//						"Does the person proposed for insurance have any complications during /following birth.",
//						getValueOfRiskMeber(insureList.getJSONObject(i), "complicationsBirth").replace("Y", "Yes")
//								.replace("N", "No"));

//				setDetails1(medicalHistory, "Undergone any medical test?",
//						getValueOfRiskMeber(insureList.getJSONObject(i), "complicationsBirth").replace("Y", "Yes")
//								.replace("N", "No"));

//				setDetails1(medicalHistory, "Prescribed any medicines? (If Yes open the following)",
//						getValueOfRiskMeber(insureList.getJSONObject(i), "prescribedAnyMedicines").replace("Y", "Yes")
//								.replace("N", "No"));

//				setDetails1(medicalHistory, "Name the illness for which medicines have been prescribed",
//						getValueOfRiskMeber(insureList.getJSONObject(i), "nameIllnessPrescribed").replace("Y", "Yes")
//								.replace("N", "No"));

//				setDetails1(medicalHistory, "Details of medicines and drugs prescribed",
//						getValueOfRiskMeber(insureList.getJSONObject(i), "detailsOfDurgs").replace("Y", "Yes")
//								.replace("N", "No"));

//				setDetails1(medicalHistory, "Period for which these drugs where taken",
//						getValueOfRiskMeber(insureList.getJSONObject(i), "detailsOfDurgs").replace("Y", "Yes")
//								.replace("N", "No"));

//				setDetails1(medicalHistory, "Been advised for any surgery/treatment?",
//						getValueOfRiskMeber(insureList.getJSONObject(i), "anySurgeryTreatment").replace("Y", "Yes")
//								.replace("N", "No"));
//
//				setDetails1(medicalHistory, "Received/receiving any payment for any disability/injury/illness/diseases",
//						getValueOfRiskMeber(insureList.getJSONObject(i), "paymentForAnyDisability").replace("Y", "Yes")
//								.replace("N", "No"));
//
//				setDetails1(medicalHistory, "Received/receiving any payment for any disability/injury/illness/diseases",
//						getValueOfRiskMeber(insureList.getJSONObject(i), "paymentForAnyDisability").replace("Y", "Yes")
//								.replace("N", "No"));

//				setDetails1(medicalHistory, "Payment details",
//						getValueOfRiskMeber(insureList.getJSONObject(i), "paymentForAnyDetails").replace("Y", "Yes")
//								.replace("N", "No"));

				setDetails1(medicalHistory, "Chew Tobacco",
						getValueOfRiskMeber(insureList.getJSONObject(i), "chewTobacco").replace("Y", "Yes").replace("N",
								"No"));

				setDetails1(medicalHistory, "Smoke", getValueOfRiskMeber(insureList.getJSONObject(i), "smoke")
						.replace("Y", "Yes").replace("N", "No"));

				setDetails1(medicalHistory, "Consume Alcohol",
						getValueOfRiskMeber(insureList.getJSONObject(i), "consumeAlcohol").replace("Y", "Yes")
								.replace("N", "No"));

//				setDetails1(medicalHistory,
//						"Is the person proposed for insurance positive for HIV If Yes , please mention your CD4 count",
//						getValueOfRiskMeber(insureList.getJSONObject(i), "isHiv").replace("Y", "Yes").replace("N",
//								"No"));

				maincell.addElement(medicalHistory);
				PdfPTable activityQuestion = createFullWidthTable();

				maincell.addElement(createHeading("Activity Related  questions"));

				setDetails2(activityQuestion,
						"How many days in a week you do physical exercise for at least 20 minutes?",
						getValueOfRiskMeber(insureList.getJSONObject(i).getJSONObject("hlthInfo"),
								"daysOfExerciseInWeek"));

				setDetails2(activityQuestion, "How many hours do you sleep at night on daily basis ?",
						getValueOfRiskMeber(insureList.getJSONObject(i).getJSONObject("hlthInfo"),
								"hoursOfSleepPerDay"));
//				setDetails1(activityQuestion, "How many hours do you sleep at night on daily basis ?",
//						getValueOfRiskMeber(insureList.getJSONObject(i).getJSONObject("hlthInfo"),
//								"hoursOfSleepPerDay"));

//				setDetails1(activityQuestion, "Do you walk at least half an hour daily ?", getValueOfRiskMeber(
//						insureList.getJSONObject(i).getJSONObject("hlthInfo"), "walkAtleastHalfAnHourPerDay"));

				setDetails2(activityQuestion, "Do you walk at least half an hour daily ?", getValueOfRiskMeber(
						insureList.getJSONObject(i).getJSONObject("hlthInfo"), "walkAtleastHalfAnHourPerDay"));

				maincell.addElement(activityQuestion);
				//
				PdfPTable LifeStylueQuestion = createFullWidthTable();
				maincell.addElement(createHeading("Life Style related  questions"));

				setDetails2(LifeStylueQuestion, "Are you able to spend quality time with your family on daily basis ?",
						getValueOfRiskMeber(insureList.getJSONObject(i).getJSONObject("hlthInfo"),
								"ableToSpendTimeWithFamily"));
				setDetails2(LifeStylueQuestion, "How often do you feel stressed out due to work pressure ?",
						getValueOfRiskMeber(insureList.getJSONObject(i).getJSONObject("hlthInfo"),
								"feelStressedDueToWorkPressure"));

				maincell.addElement(LifeStylueQuestion);

				PdfPTable nutritionQuestion = createFullWidthTable();

				maincell.addElement(createHeading("Nutrition related questions"));

				setDetails2(nutritionQuestion, "How many glasses of water do you drink on daily basis ?",
						getValueOfRiskMeber(insureList.getJSONObject(i).getJSONObject("hlthInfo"),
								"glassesOfWaterPerDay"));
				setDetails2(nutritionQuestion,
						"Do you eat protein (Green vegetable (or) Dairy Products, Chicken, Pulses, Eggs) two or more times a week ?",
						getValueOfRiskMeber(insureList.getJSONObject(i).getJSONObject("hlthInfo"),

								"eatProteanTwoOrMoreAWeek"));

				maincell.addElement(nutritionQuestion);
				// table.addCell(maincell);

				// optional covers..
				maincell.addElement(createHeading("Optional Covers:"));
				PdfPTable optionalCovertable = createFullWidthTable();

				String isSuperBonusOpted = getValueOfOptionalCover(proposalEtt, "superStarBonus");
				logger.info("isSuperBonusOpted care is opted in PDF****" + isSuperBonusOpted);
				if (StringUtils.isNotBlank(isSuperBonusOpted) && isSuperBonusOpted.equals("Y")) {
					setDetails(optionalCovertable, "Super Star Bonus Opted", "Yes");
				} else {
					setDetails(optionalCovertable, "Super Star Bonus Opted", "No");
				}

				String consumablesCover = getValueOfOptionalCover(proposalEtt, "consumablesCover");

				if (StringUtils.isNotBlank(consumablesCover) && consumablesCover.equals("Y")) {
					setDetails(optionalCovertable, "Consumables cover opted", "Yes");
				} else {
					setDetails(optionalCovertable, "Consumables cover opted", "No");
				}

				String futureShield = getValueOfOptionalCover(proposalEtt, "futureshield");
				if (StringUtils.isNotBlank(futureShield) && futureShield.equals("Y")) {
					setDetails(optionalCovertable, "Future Shield Cover Opted", "Yes");
				} else {
					setDetails(optionalCovertable, "Future Shield Cover Opted", "No");
				}

				String maternityBenefitOpted = getValueOfOptionalCover(proposalEtt, "maternityBenefitOpted");

				if (StringUtils.isNotBlank(maternityBenefitOpted)) {
					String answer = answerMap.get(maternityBenefitOpted);
					if (StringUtils.isNotBlank(answer)) {
						String insRelation = insureList.getJSONObject(i).get("insRelation").toString();
						// String gender =
						// insureList.getJSONObject(i).optString("insGender").toString();

						if ((insRelation.equals("S") || insRelation.equals("SPOUSE"))) {
							setDetails(optionalCovertable, "Maternity Benefit Opted", answer);
							String submetirityLimt = getValueOfOptionalCover(proposalEtt, "subLimitForMaternity");

							if (StringUtils.isNotBlank(maternityBenefitOpted) && ("OPTB".equals(maternityBenefitOpted)
									|| "OPTBC".equals(maternityBenefitOpted))) {
								submetirityLimt = "30000";
							}
							setDetails(optionalCovertable, "Sub Limit for Maternity", submetirityLimt);
						} else {
							setDetails(optionalCovertable, "Maternity Benefit Opted", "No");
						}
					} else {
						setDetails(optionalCovertable, "Maternity Benefit Opted", "No");
					}
				} else {
					setDetails(optionalCovertable, "Maternity Benefit Opted", "No");
				}

				String womenCareOpted = getValueOfOptionalCover(proposalEtt, "womenCareOpted");

				String insRelation = insureList.getJSONObject(i).get("insRelation").toString();
				String insGender = insureList.getJSONObject(i).get("insGender").toString();
				if (StringUtils.isNotBlank(womenCareOpted) && BancsConstant.Y.equals(womenCareOpted)
						&& !insRelation.equals("D") && "F".equals(insGender)) {
					setDetails(optionalCovertable, "Women care Opted", "Yes");
				} else {
					setDetails(optionalCovertable, "Women care Opted", "No");
				}

				String highEndDiagnostics = getValueOfOptionalCover(proposalEtt, "highEndDiagnostics");
				if (StringUtils.isNotBlank(highEndDiagnostics) && BancsConstant.Y.equals(highEndDiagnostics)) {
					setDetails(optionalCovertable, "High end Diagnostics Opted", "Yes");
				} else {
					setDetails(optionalCovertable, "High end Diagnostics Opted", "No");
				}

				String annualHealthCheck = getValueOfOptionalCover(proposalEtt, "annualHealthCheck");
				if (StringUtils.isNotBlank(annualHealthCheck) && BancsConstant.Y.equals(annualHealthCheck)) {
					setDetails(optionalCovertable, "Annual HealthCheckUp  Opted", "Yes");
				} else {
					setDetails(optionalCovertable, "Annual HealthCheckUp  Opted", "No");
				}

				String limitlessCare = getValueOfOptionalCover(proposalEtt, "limitlessCare");
				logger.info("limitness care is opted in PDF****" + limitlessCare);
				if (StringUtils.isNotBlank(limitlessCare) && BancsConstant.Y.equals(limitlessCare)) {
					setDetails(optionalCovertable, "Limitless Care Opted", "Yes");
				} else {
					setDetails(optionalCovertable, "Limitless Care Opted", "No");
				}

				String reductionSpecificDisease = getValueOfOptionalCover(proposalEtt, "reductionSpecificDisease");
				if (StringUtils.isNotBlank(reductionSpecificDisease)
						&& BancsConstant.Y.equals(reductionSpecificDisease)) {
					setDetails(optionalCovertable, "Reduction of Specific disease waiting period Opted", "Yes");
				} else {
					setDetails(optionalCovertable, "Reduction of Specific disease waiting period Opted", "No");
				}
				String internationalSecondOpinion = getValueOfOptionalCover(proposalEtt, "internationalSecondOpinion");
				if (StringUtils.isNotBlank(internationalSecondOpinion)
						&& BancsConstant.Y.equals(internationalSecondOpinion)) {
					setDetails(optionalCovertable, "International Second Opinion", "Yes");
				} else {
					setDetails(optionalCovertable, "International Second Opinion", "No");
				}

				String durableMedicalEquipment = getValueOfOptionalCover(proposalEtt, "durableMedicalEquipment");
				if (StringUtils.isNotBlank(durableMedicalEquipment)
						&& BancsConstant.Y.equals(durableMedicalEquipment)) {
					setDetails(optionalCovertable, "Durable Medical Equipment Cover", "Yes");

				} else {
					setDetails(optionalCovertable, "Durable Medical Equipment Cover", "No");
				}

				String compassionateVisit = getValueOfOptionalCover(proposalEtt, "compassionateVisit");
				if (StringUtils.isNotBlank(compassionateVisit) && BancsConstant.Y.equals(compassionateVisit)) {
					setDetails(optionalCovertable, "Compassionate Visit Opted", "Yes");
				} else {
					setDetails(optionalCovertable, "Compassionate Visit Opted", "No");
				}

				String hospitalcashOpted = getValueOfOptionalCover(proposalEtt, "hospitalcashOpted");
				if (StringUtils.isNotBlank(hospitalcashOpted) && BancsConstant.Y.equals(hospitalcashOpted)) {
					setDetails(optionalCovertable, "Hospital Cash Opted", "Y");
					String noOfDays = proposalEtt.getJSONObject("objPolicyEntryETT").getString("hospitalCashDays");
					String hospitalCashBenefitPerDay = getValueOfOptionalCover(proposalEtt,
							"hospitalCashBenefitPerDay");
					setDetails(optionalCovertable, "No of Days HOSPCASH", noOfDays);
					setDetails(optionalCovertable, "Cash Limit Per Day", hospitalCashBenefitPerDay);

				} else {
					setDetails(optionalCovertable, "Hospital Cash Opted", "N");
				}

				String voluntaryCoPayment = getValueOfOptionalCover(proposalEtt, "voluntaryCoPayment");
				if (StringUtils.isNotBlank(voluntaryCoPayment)) {
					setDetails(optionalCovertable, "Voluntary co-payment Opted", voluntaryCoPayment);
				} else {
					setDetails(optionalCovertable, "Voluntary co-payment Opted", "N");
				}

				String roomRentModification = getValueOfOptionalCover(proposalEtt, "roomRentModification");
				if (StringUtils.isNotBlank(roomRentModification)) {
					setDetails(optionalCovertable, "Room Rent Modification Opted", roomRentModification);
				} else {
					setDetails(optionalCovertable, "Room Rent Modification Opted", "N");
				}

				String voluntaryDeductible = getValueOfOptionalCover(proposalEtt, "voluntaryDeductible");

				if (StringUtils.isNotBlank(voluntaryDeductible)) {
					setDetails(optionalCovertable, "Voluntary Deductible Opted", voluntaryDeductible);
				} else {
					setDetails(optionalCovertable, "Voluntary Deductible Opted", "N");
				}

				String nRIDiscountOpted = getValueOfOptionalCover(proposalEtt, "nRIDiscountOpted");
				if (StringUtils.isNotBlank(nRIDiscountOpted) && BancsConstant.Y.equals(nRIDiscountOpted)) {
					setDetails(optionalCovertable, "NRI Discount Opted", "Yes");
				}

				String quickShield = insureList.getJSONObject(i).optString("quickShield");

				if (StringUtils.isNotBlank(quickShield)) {

					setDetails(optionalCovertable, "Quick Shield Cover Opted", answerMap.get(quickShield));
				} else {
					setDetails(optionalCovertable, "Quick Shield Cover Opted", "No");
				}

				String paCoverOpted = insureList.getJSONObject(i).optString("paCoverOpted");

				if (StringUtils.isNotBlank(paCoverOpted)) {
					String paSumInsured = insureList.getJSONObject(i).optString("paSumInsured");
					setDetails(optionalCovertable, "PA Cover Opted", paCoverOpted);
					setDetails(optionalCovertable, "PA Sum Insured", paSumInsured);
				} else {
					setDetails(optionalCovertable, "PA Cover Opted", "No");
				}

				String smartNetWorkDiscount = getValueOfOptionalCover(proposalEtt, "smartNetworkdiscount");
				if (StringUtils.isNotBlank(smartNetWorkDiscount)) {

					setDetails(optionalCovertable, "Smart NetWork Discount", smartNetWorkDiscount);

				} else {
					setDetails(optionalCovertable, "Smart NetWork Discount", "No");
				}

				String reductionPedWaitPeriod = insureList.getJSONObject(i).optString("reductionPedWaitPeriod");

				if (StringUtils.isNotBlank(reductionPedWaitPeriod)) {
					setDetails(optionalCovertable, "Reduction of PED waiting period Opted",
							answerMap.get(reductionPedWaitPeriod));
				} else {
					setDetails(optionalCovertable, "Reduction of PED waiting period Opted", "No");
				}

				maincell.addElement(optionalCovertable);
				table.addCell(maincell);
				if (i == insureList.length() - 1) {
					maincell = new PdfPCell();
					PdfPTable coverdesctable = createTable();
					coverdesctable.addCell(createCell("Cover Description", bluefont));
					coverdesctable.addCell(createCell("Amount", bluefont));
					setDetails(coverdesctable, "", "");
					setDetails(coverdesctable, "TOTAL PREMIUM",
							proposalEtt.getJSONObject("objPolicyEntryETT").get("grossPremium") != null
									? proposalEtt.getJSONObject("objPolicyEntryETT").get("grossPremium").toString()
									: "");
					setDetails(coverdesctable, "", "");
					setDetails(coverdesctable, "GST",
							proposalEtt.getJSONObject("objPolicyEntryETT").get("gst") != null
									? proposalEtt.getJSONObject("objPolicyEntryETT").get("gst").toString()
									: "");
					setDetails(coverdesctable, "", "");
					setDetails(coverdesctable, "TOTAL AMOUNT",
							proposalEtt.getJSONObject("objPolicyEntryETT").get("totalPremium") != null
									? proposalEtt.getJSONObject("objPolicyEntryETT").get("totalPremium").toString()
									: "");
					setDetails(coverdesctable, "", "");
					maincell.addElement(coverdesctable);
					table.addCell(maincell);
				}

			}

			if (proposalEtt.getString("sourceSystem").equals("STAR_PURCHASE")) {
//			maincell = new PdfPCell();
//			PdfPTable coverdesctable = createTable();
//			coverdesctable.addCell(createCell("Cover Description", bluefont));
//			coverdesctable.addCell(createCell("Amount", bluefont));
//			setDetails(coverdesctable, "", "");
//			setDetails(coverdesctable, "TOTAL PREMIUM",
//					proposalEtt.getJSONObject("objPolicyEntryETT").get("totalPremium") != null
//							? proposalEtt.getJSONObject("objPolicyEntryETT").get("totalPremium").toString()
//							: "");
//			setDetails(coverdesctable, "", "");
//			setDetails(coverdesctable, "GST",
//					proposalEtt.getJSONObject("objPolicyEntryETT").get("totalGst") != null
//							? proposalEtt.getJSONObject("objPolicyEntryETT").get("totalGst").toString()
//							: "");
//			setDetails(coverdesctable, "", "");
//			setDetails(coverdesctable, "TOTAL AMOUNT",
//					proposalEtt.getJSONObject("objPolicyEntryETT").get("totalAmount") != null
//							? proposalEtt.getJSONObject("objPolicyEntryETT").get("totalAmount").toString()
//							: "");
//			setDetails(coverdesctable, "", "");
//			maincell.addElement(coverdesctable);
//			table.addCell(maincell);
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
			secondarytable.addCell(createCell("Yes", normalfont));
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

			declaretable2 = createFullWidthTable();
			DateTimeFormatter format = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
			String formatDateTime = LocalDateTime.now().format(format);
			declaretable2.addCell(createCell("Authenticated through OTP at " + formatDateTime, bluefont));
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

		} catch (Exception e) {

			e.printStackTrace();
		}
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

	private PdfPTable createFullWidthTable() throws DocumentException {
		PdfPTable detailstable = new PdfPTable(1);
		detailstable.setWidthPercentage(100f);
		detailstable.setSpacingBefore(5);

		return detailstable;
	}

	private void setDetails(PdfPTable detailstable, String title, String answer) {

		if (StringUtils.isNotBlank(answer)) {
			if (answer.equals("N") || "Y".equals(answer)) {
				answer = answer.replace("N", "No").replace("Y", "Yes");
			}
		}
		Font bluefont = FontFactory.getFont(FontFactory.TIMES_ROMAN);
		BaseColor baseColor = new BaseColor(53, 72, 149);
		bluefont.setColor(baseColor);

		Font normalfont = FontFactory.getFont(FontFactory.TIMES_ROMAN);
		detailstable.addCell(createCell(title, bluefont));
		detailstable.addCell(createCell(answer, normalfont));

	}

	private void setDetails1(PdfPTable detailstable, String title, String answer) {

		if (StringUtils.isNotBlank(answer)) {
			Font bluefont = FontFactory.getFont(FontFactory.TIMES_ROMAN);
			BaseColor baseColor = new BaseColor(53, 72, 149);
			bluefont.setColor(baseColor);

			Font normalfont = FontFactory.getFont(FontFactory.TIMES_ROMAN);
			detailstable.addCell(createCell(title, bluefont));
			detailstable.addCell(createCell(answer, normalfont));
		} else {
			Font bluefont = FontFactory.getFont(FontFactory.TIMES_ROMAN);
			BaseColor baseColor = new BaseColor(53, 72, 149);
			bluefont.setColor(baseColor);

			Font normalfont = FontFactory.getFont(FontFactory.TIMES_ROMAN);
			detailstable.addCell(createCell(title, bluefont));
			detailstable.addCell(createCell("No", normalfont));
		}
	}

	private void setDetails2(PdfPTable detailstable, String title, String answer) {

		if (StringUtils.isNotBlank(answer)) {
			Font bluefont = FontFactory.getFont(FontFactory.TIMES_ROMAN);
			BaseColor baseColor = new BaseColor(53, 72, 149);
			bluefont.setColor(baseColor);

			Font normalfont = FontFactory.getFont(FontFactory.TIMES_ROMAN);
			detailstable.addCell(createCell(title, bluefont));
			detailstable.addCell(createCell(answer, normalfont));
		} else {
			Font bluefont = FontFactory.getFont(FontFactory.TIMES_ROMAN);
			BaseColor baseColor = new BaseColor(53, 72, 149);
			bluefont.setColor(baseColor);

			Font normalfont = FontFactory.getFont(FontFactory.TIMES_ROMAN);
			detailstable.addCell(createCell(title, bluefont));
			detailstable.addCell(createCell("Not Answered", normalfont));
		}
	}

	private PdfPCell createCell(String text, Font font) {
		PdfPCell detailscell = new PdfPCell();
		detailscell.setBackgroundColor(BaseColor.WHITE);
		detailscell.setPaddingBottom(10);
		detailscell.setBorder(Rectangle.NO_BORDER);
		detailscell.setPhrase(new Phrase(text, font));

		return detailscell;
	}

	private PdfPTable createTable() throws DocumentException {
		PdfPTable detailstable = new PdfPTable(4);
		detailstable.setWidthPercentage(100f);
		detailstable.setWidths(new float[] { 2.5f, 3.5f, 2.5f, 3.5f });
		detailstable.setSpacingBefore(5);

		return detailstable;
	}

	public String getAbsolutePath(String fileName) {

		Resource resource = new ClassPathResource(fileName);
		File file = null;
		try {
			file = resource.getFile();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		String filePath = file.getAbsolutePath();

		return filePath;

	}

	public String isNotBlank(String str) {

		if (StringUtils.isNotBlank(str)) {
			return str;
		} else {
			return "";
		}
	}

	public String getValueOfRiskMeber(JSONObject insureList, String strvalue) {

		try {
			String str = insureList.optString(strvalue).toString();
			if (StringUtils.isNotBlank(str)) {
				String convertedAnswer = answerMap.get(str);
				if (StringUtils.isNotBlank(convertedAnswer)) {
					return convertedAnswer;
				}
				return str;
			} else {
				return "";
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return strvalue;
	}

	public String getValueOfOptionalCover(JSONObject proposalEtt, String strvalue) {

		ObjectMapper objectMapper = new ObjectMapper();
		try {
			JsonNode node = objectMapper.readTree(proposalEtt.getJSONObject("objPolicyEntryETT").toString());
			String str = node.get(strvalue).asText();
			if (StringUtils.isNotBlank(str) && !"null".equals(str)) {
				return str;
			} else {
				return "";
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return "";
		}

	}

	public static Map<String, String> answerMap = new HashMap<String, String>() {
		{
//			put("Less than 6 hours a day", "LTSIX");
//			put("6 – 7 hours a day", "SIZSEV");
//			put("6 to 7 hours a day", "SIZSEV");
//			put("More than 8 hours a day", "MTEIT");
//			put("6 – 7 glasses", "SIXTSEV");
//			put("6 to 7 glasses", "SIXTSEV");
//			put("More than 7 glasses", "MTSEV");
//
//			put("Never or Rarely", "NR");
//			put("1 – 2 times a week", "OTWK");
//			put("1 to 2 times a week", "OTWK");
//			put("More than 3 times a week", "MTHTHREE");
//			put("Rarely", "R");
//			put("Frequency", "F");
//			put("Frequently", "F");
//			
			put("L10Y", "Less than 10years");
			put("M10Y", "More than 10years");

			put("TYPE1", "Type -1 Insulin Dependent");
			put("TYPE2", "Type -2 Non Insulin Dependent");
			put("L7P", "Less than 7%");
			put("M71", "More than 7%,");

			put("L15Y", "Less than 15Years");
			put("M15Y", "More than 15%,");

			put("L15Y", "Less than 15Years");
			put("M15Y", "More than 15%,");

			// L2WK

			put("L2WK", "Less than twice a week");
			put("CSYMP", "Continous symptoms during waking hours and frequent symptoms at night");

			put("L70", "Less than 70");
			put("M70", "More than 70");

			put("L70", "Less than 70");
			put("M70", "More than 70");

			put("L240MGDI", "Less than 240mg/dl");
			put("M240MGDI", "More than 240mg/dl");

			put("L240MGDI", "Less than 240mg/dl");
			put("M240MGDI", "More than 240mg/dl");

			put("PECA", "Coronary Artery Disease not a PED");
			put("PICA", "Coronary Artery Disease is a PED");

			put("OPTA", "Option A");
			put("OPTB", "Option B");
			put("OPTC", "Option C");
			put("OPTAC", "Option AC");
			put("OPTBC", "Option BC");

			put("3Y1R", "3 years To 1 Years");
			put("3Y2R", "3 years To 2 Years");
			put("N", "N");
		}
	};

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

	public String getappointieeRelation(String relation) {
		String relationMap = proposalutil.getCommonMessage("APPOIREL", BancsConstant.COMMON);
		HashMap<String, String> appMap = proposalutil.jsonTohasMap(relationMap);
		logger.info("apponite relation map****" + relationMap);
		String finalRelation = appMap.get(relation);
		if (StringUtils.isNotBlank(finalRelation)) {
			return finalRelation;
		} else {
			return relation;
		}
	}

	private void uploadFileTos3bucket(InputStream inputStream, String filePath) {
		
		logger.info("SuperStarProposalPdfForm.uploadFileTos3bucket(), inputStream :{} - filePath:{} - webBucketName:{}",inputStream,filePath,webBucketName);
		try {
			S3Client s3Client = authenticateS3.s3Config();
		    PutObjectRequest putObjectRequest = PutObjectRequest.builder()
		        .bucket(webBucketName)
		        .key(filePath)
		        .contentType(MediaType.APPLICATION_PDF_VALUE)
		        .build();
		    s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(inputStream, inputStream.available()));
		    URL objectUrl = s3Client.utilities().getUrl(builder -> builder.bucket(webBucketName).key(filePath).build());
		    logger.info("SuperStarProposalPdfForm.uploadFileTos3bucket(), File uploaded successful on S3 : filePath : {} - objectUrl : {}", filePath,objectUrl.toString());
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
