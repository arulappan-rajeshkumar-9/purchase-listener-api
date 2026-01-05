package com.shi.purchase.renewal.service;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.ParseException;
import java.util.Date;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.shi.purchase.model.entity.RenewalHistory;
import com.shi.purchase.repo.RenewalRepo;

@Component
public class CKYCTopUp {
	private static final Logger logger = LoggerFactory.getLogger(ProposalForm.class);

	@Autowired
	ProposalForm proposalPDF;

	@Autowired
	RenewalRepo renewalRepo;

	public JSONObject export(JSONObject proposalReq) {
		logger.info("CKYC topUp PDF create Start");
		String filename = "";
		filename = proposalReq.getString("leadId") + "_" + new Date().getTime() + "_p-renewalAddOn_ckyc.pdf";
		File file = new File(filename);
		FileOutputStream inputStream = null;
		JSONObject ckycPDF = new JSONObject();
		try {
			inputStream = new FileOutputStream(file);
			com.itextpdf.text.Document document = new com.itextpdf.text.Document();
			PdfWriter.getInstance(document, inputStream);
			document.open();
			proposalPDF.addTitlePage(document, proposalReq);
			proposalPDF.addSubSec(document);
			Font font = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
			font.setSize(18);
			font.setColor(BaseColor.BLUE);
			PdfPTable table = new PdfPTable(1);
			table.setWidthPercentage(100f);
			table.setSpacingBefore(10);
			pdfGenCKYC(table, proposalReq);
			document.add(table);
			document.close();
			InputStream inputStreams = new FileInputStream(file);
			proposalPDF.uploadFileTos3bucket("/renewalAddonProposal_ckyc/" + filename, inputStreams);
			ckycPDF.put("fileName", "/renewalAddonProposal_ckyc/" + filename);
			ckycPDF.put("status", "success");
		} catch (DocumentException | ParseException e) {
			logger.error("CKYC TopUp PDF Error on DocumentException!-> {}", e.getMessage());
			ckycPDF.put("status", "failure");
			ckycPDF.put("fileName", "");
		} catch (IOException e) {
			logger.error("CKYC TopUp PDF Create Error on IOException!-> {}", e.getMessage());
			ckycPDF.put("status", "failure");
			ckycPDF.put("fileName", "");
		} finally {
			try {
				inputStream.close();
				file.delete();
			} catch (Exception e) {
				logger.error("CKYC TopUp Image Delete Issue! -> {}", e.getMessage());
				ckycPDF.put("status", "failure");
				ckycPDF.put("fileName", "");
			}
		}
		logger.info("CKYC topUp PDF create End");
		return ckycPDF;
	}

	public void pdfGenCKYC(PdfPTable table, JSONObject proposalEtt) throws DocumentException, ParseException {
		Font bluefont = FontFactory.getFont(FontFactory.TIMES_ROMAN);
		BaseColor baseColor = new BaseColor(53, 72, 149);
		bluefont.setColor(baseColor);
		PdfPCell maincell = new PdfPCell();
		maincell.addElement(createHeading("Top Up Products :"));
		maincell.setBorderWidthBottom(0);
		PdfPTable detailstable = createTable();
		RenewalHistory renewalLead = renewalRepo.findByAllleadId(proposalEtt.getJSONObject("objPolicyEntryETT").getString("leadId1"));
		setDetails(detailstable, "Mobile No :",
				proposalEtt.getJSONObject("objPolicyEntryETT").get("mobileNo").toString());
		setDetails(detailstable, "Mail Id :", proposalEtt.getJSONObject("objPolicyEntryETT").get("mailId").toString());
		setDetails(detailstable, "Cutomer Id :", renewalLead.getCurrentCustId());
		setDetails(detailstable, "Proposal No", renewalLead.getProposalNumber());
		maincell.addElement(detailstable);
		table.addCell(maincell);
	}

	public PdfPTable createHeading(String text) throws DocumentException {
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

	public PdfPCell createCell(String text, Font font) {
		PdfPCell detailscell = new PdfPCell();
		detailscell.setBackgroundColor(BaseColor.WHITE);
		detailscell.setPaddingBottom(10);
		detailscell.setBorder(Rectangle.NO_BORDER);
		detailscell.setPhrase(new Phrase(text, font));
		return detailscell;
	}

	public PdfPTable createTable() throws DocumentException {
		PdfPTable detailstable = new PdfPTable(4);
		detailstable.setWidthPercentage(100f);
		detailstable.setWidths(new float[] { 2.5f, 3.5f, 2.5f, 3.5f });
		detailstable.setSpacingBefore(5);
		return detailstable;
	}

	public PdfPTable createFullWidthTable() throws DocumentException {
		PdfPTable detailstable = new PdfPTable(1);
		detailstable.setWidthPercentage(100f);
		detailstable.setSpacingBefore(5);
		return detailstable;
	}

	public void setDetails(PdfPTable detailstable, String title, String answer) {
		Font bluefont = FontFactory.getFont(FontFactory.TIMES_ROMAN);
		BaseColor baseColor = new BaseColor(53, 72, 149);
		bluefont.setColor(baseColor);
		Font normalfont = FontFactory.getFont(FontFactory.TIMES_ROMAN);
		detailstable.addCell(createCell(title, bluefont));
		detailstable.addCell(createCell(answer, normalfont));
	}
}
