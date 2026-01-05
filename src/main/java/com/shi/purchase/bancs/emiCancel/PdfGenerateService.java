package com.shi.purchase.bancs.emiCancel;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import org.apache.commons.codec.binary.Base64;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.emiCancel.dto.OrderAnswer;
import com.shi.purchase.bancs.entity.CancelEmiEntity;
import com.shi.purchase.controller.AppConstants;
import com.shi.purchase.renewal.service.ProposalForm;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;

@Service
public class PdfGenerateService {

	private static final Logger log = LoggerFactory.getLogger(PdfGenerateService.class);

	@Autowired
	ObjectMapper obj;

	@Autowired
	ProposalForm propForm;

	public Map<String, String> generatePdf(CancelEmiEntity ett) {
		Map<String, String> res = new HashMap<>();
		log.info("GHD form PDF generation starts...");

		String transid = Objects.toString(ett.getOriginalTransId(), AppConstants.DEFAULT_ERROR);
		String filename = getCurrentLocalDateTimeStamp() + "_ghdForm.pdf";
		log.info("GHD Form filename==>{}", filename);

		String content = getContent(Objects.toString(ett.getRequestPayload(), ""));
		if (!content.isEmpty() && transid != AppConstants.DEFAULT_ERROR) {
			try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
					InputStream reportStream = Thread.currentThread().getContextClassLoader()
							.getResourceAsStream("GhdForm.jrxml")) {

				if (reportStream == null) {
					log.error("Report template not found: GhdForm.jrxml");
					res.put("filename", "");
					res.put("base64String", "");
					return res;
				}

				Map<String, Object> parameters = new HashMap<>();
				parameters.put("title", "GHD FORM");
				parameters.put("policyNumber", "POLICY NUMBER - " + ett.getPolicyNo());
				parameters.put("content", content);

				JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);
				JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters,
						new JREmptyDataSource());
//				JasperExportManager.exportReportToPdfFile(jasperPrint, "D:\\" + filename);
				JasperExportManager.exportReportToPdfStream(jasperPrint, outputStream);
				propForm.uploadFileTos3bucket(filename, new ByteArrayInputStream(outputStream.toByteArray()));

				byte[] pdfBytes = outputStream.toByteArray();
				String base64String = Base64.encodeBase64String(pdfBytes);

				res.put("filename", filename);
				res.put("base64String", base64String);
				log.info("PDF generated successfully");
			} catch (Exception e) {
				log.error("Error generating GHD form PDF: {}", e.getMessage(), e);
				res.put("filename", "");
				res.put("base64String", "");
			}
		} else {
			log.warn("Content is empty, PDF generation aborted.");
			res.put("filename", "");
			res.put("base64String", "");
		}

		return res;
	}

	public String getCurrentLocalDateTimeStamp() {
		return LocalDateTime.now().format(DateTimeFormatter.ofPattern("ddMMyyyyhhmmssSSS"));
	}

	public String getContent(String req) {
		OrderAnswer orderAns = new OrderAnswer();
		String content = "";
		try {
			JSONObject json = new JSONObject(req);
			orderAns = obj.readValue(json.getJSONObject("orderAnswer").toString(), OrderAnswer.class);
			Map<String, Boolean> consentMap = orderAns.getConsent();
			for (Map.Entry<String, Boolean> entry : consentMap.entrySet()) {
				if (entry.getValue() && !entry.getKey().contains("emiConsent")) {
					content = entry.getKey();
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		String finalContent = content.replaceAll("<br>", "");
//		log.info("Content for GHD Form : {}", finalContent);
		return finalContent;
	}
}
