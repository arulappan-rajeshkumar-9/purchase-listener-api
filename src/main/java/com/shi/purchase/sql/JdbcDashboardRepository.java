package com.shi.purchase.sql;

import java.io.IOException;
import java.io.StringReader;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import java.util.List;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shi.purchase.controller.AppConstants;
import com.shi.purchase.model.GetApprovalDetails;
import com.shi.purchase.model.PropApprovalResp;
import com.shi.purchase.model.ReceiptInfoResponse;
import com.shi.purchase.model.WhatsAppRequest;
import com.shi.purchase.model.entity.RetryCountInfo;
import com.shi.purchase.repo.RetryCountRepo;
import com.shi.purchase.service.PurchaseJourneyService;

@Repository
public class JdbcDashboardRepository implements DashBoardRepo {

	private static final Logger logger = LoggerFactory.getLogger(JdbcDashboardRepository.class);

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	RetryCountRepo retryrepo;

	@Autowired
	PurchaseJourneyService purchaseService;

	@Value(value = "${spring.encryption.publicKey}")
	private String publicKeyString;

	@Value(value = "${spring.decryption.privateKey}")
	private String privateKeyString;

	@Override
	public int getprposaldet(String qry) {
		return jdbcTemplate.update(qry);
	}
	
	public int[] getprposaldetBatch(String[] qry) {
		return jdbcTemplate.batchUpdate(qry);
	}

	@Override
	public String getReceiptNumber(String leadid) {

		String qry = "select a.core_resp_payload,a.quote_id,c.custid,c.prop_number,c.polsysid from  payment_history_log a, payment_request_det b,proposal_history_log c where a.quote_id=b.quote_id and b.lead_id=c.lead_id  and c.err_description!='Time Out Exception' and c.err_description!='' and b.lead_id="
				+ leadid + " order by c.id asc limit 1";
		try {
			System.out.println("qry==>" + qry);

			ReceiptInfoResponse ResObj = new ReceiptInfoResponse();
			ResObj = jdbcTemplate.queryForObject(qry, BeanPropertyRowMapper.newInstance(ReceiptInfoResponse.class));
			System.out.println("ResObj==>" + ResObj.toString());
			String receiptRes = ResObj.getCore_resp_payload();
			String receiptnum = "0";
			if (!receiptRes.isEmpty() && null != receiptRes) {
				DocumentBuilder builder;
				try {
					builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
					InputSource src = new InputSource();
					src.setCharacterStream(new StringReader(receiptRes));
					Document doc = builder.parse(src);
					receiptnum = doc.getElementsByTagName("ReceiptNo").item(0).getTextContent();
					String updatepayhislogQry = "update payment_history_log set custid='" + ResObj.getCustid()
							+ "',err_description='Payment Details Captured',receipt_no='" + receiptnum
							+ "',kafka_retry_status='' where quote_id='" + ResObj.getQuote_id() + "'";
					jdbcTemplate.update(updatepayhislogQry);

					String updatepayreqDetQry = "update payment_request_det set receipt_doc_no='" + receiptnum
							+ "' where quote_id='" + ResObj.getQuote_id() + "'";
					jdbcTemplate.update(updatepayreqDetQry);

				} catch (ParserConfigurationException e) {
					e.printStackTrace();
					receiptnum = "0";
				} catch (SAXException e) {
					e.printStackTrace();
					receiptnum = "0";
				} catch (IOException e) {
					e.printStackTrace();
					receiptnum = "0";
				}

			}
			return receiptnum;
		} catch (IncorrectResultSizeDataAccessException e) {
			return "0";
		}

	}

	@Override
	public String getDuplicateReceiptToPolicyConvert(String leadid) {
		String response = "";
		String approvalQry = "SELECT aproval_reqid,request_payload FROM approval_history_log where lead_id="
				+ leadid + " order by aproval_reqid desc limit 1";
		GetApprovalDetails approvalObj = new GetApprovalDetails();
		approvalObj = jdbcTemplate.queryForObject(approvalQry,
				BeanPropertyRowMapper.newInstance(GetApprovalDetails.class));

		String approvalpayload = approvalObj.getRequest_payload();
		// String approvalpayload = jdbcTemplate.queryForObject(approvalQry,
		// String.class);

		// String approvalQry = "SELECT request_payload FROM
		// approval_history_log where lead_id="+leadid;
		// String approvalpayload = jdbcTemplate.queryForObject(approvalQry,
		// String.class);

		String qry = "select a.core_resp_payload,a.quote_id,c.custid,c.prop_number,c.polsysid from  payment_history_log a, payment_request_det b,proposal_history_log c where a.quote_id=b.quote_id and b.lead_id=c.lead_id and c.err_description!='Time Out Exception' and c.err_description!='' and b.lead_id="
				+ leadid + " order by c.id asc limit 1";

		ReceiptInfoResponse ResObj = new ReceiptInfoResponse();
		ResObj = jdbcTemplate.queryForObject(qry, BeanPropertyRowMapper.newInstance(ReceiptInfoResponse.class));
		System.out.println("ResObj==>" + ResObj.toString());

		ObjectMapper objectMapper = new ObjectMapper();
		JsonNode jsonNode;
		try {
			jsonNode = objectMapper.readTree(approvalpayload);
			((ObjectNode) jsonNode.get("objPolicyApprovalETT")).put("proposalNo", ResObj.getProp_number());
			((ObjectNode) jsonNode.get("objPolicyApprovalETT")).put("policySysId", ResObj.getPolsysid());
			String CurrentPayload = objectMapper.writeValueAsString(jsonNode);
			System.out.println("Current Payload=" + CurrentPayload);
			if (!CurrentPayload.isEmpty() && null != CurrentPayload) {
				CurrentPayload = CurrentPayload + AppConstants.SEGGREGATION_VALUE + approvalObj.getAproval_reqid();

				System.out.println("CurrentPayload===>" + CurrentPayload);

				purchaseService.receiveApprovalMessage(CurrentPayload);
				response = "Success";
			}

		} catch (JsonMappingException e) {
			e.printStackTrace();
			response = "Failed";
		} catch (JsonProcessingException e) {
			e.printStackTrace();
			response = "Failed";
		}

		return response;

	}

	public static void main(String[] args)
			throws ParserConfigurationException, SAXException, IOException, TransformerException {

		String jsonString = "{\"callBackUrl\":\"http://10.22.6.20:3004/api/v2/captureApprovalStatus\",\"productCode\":\"MED-PRD-088\",\"sourceSystem\":\"STAR_PURCHASE\",\"objPolicyApprovalETT\":{\"tranId\":\"STAR_WEB-1466161-17624\",\"approvPolicySysId\":\"\",\"errorDesc\":\"\",\"apprUid\":\"PORTAL\",\"cardType\":\"camspay\",\"approvPolicyNo\":\"\",\"bankName\":\"Citi Bank\",\"cardNo\":\"STAR_WEB-1466161-17624\",\"proposalNo\":\"R/700002/01/2024/000974\",\"additionalDiscount\":[{\"discountRate\":\"5\",\"discountCode\":\"MED-DIS-125\"}],\"cardValid\":\"\",\"merchantId\":\"vo8ca0f3b39380f4687e22dee\",\"createdBy\":\"Siva@gmail.com\",\"receiptDocNo\":\"1272000768\",\"policySysId\":\"149676501\",\"acntYear\":\"\",\"receiptAmt\":\"21926.00\",\"pmtInitDate\":\"06/05/2023 06:12:51\",\"pmtRecvdDate\":\"06/05/2023 06:12:51\"},\"productType\":\"MED-PRD-088\",\"quoteId\":\"STAR_WEB-1466161-17624\",\"leadId\":\"4160\"}";
		ObjectMapper objectMapper = new ObjectMapper();
		JsonNode jsonNode = objectMapper.readTree(jsonString);
		((ObjectNode) jsonNode.get("objPolicyApprovalETT")).put("proposalNo", "R/700002/01/2024/000001");
		((ObjectNode) jsonNode.get("objPolicyApprovalETT")).put("policySysId", "000001");
		String modifiedJsonString = objectMapper.writeValueAsString(jsonNode);
		System.out.println(modifiedJsonString);

		/*
		 * 
		 * String
		 * variable="<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"no\"?>" +
		 * "<soap:Envelope" +
		 * "    xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\"" +
		 * "    xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\"" +
		 * "    xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">" +
		 * "    <soap:Body>" + "        <CaptureInstantBuyPaymentResponse" +
		 * "            xmlns=\"http://starhealth.in/\">" +
		 * "            <CaptureInstantBuyPaymentResult>" + "                <CustId/>"
		 * + "                <ReceiptNo>1171041268</ReceiptNo>" +
		 * "                <AcntYear>19</AcntYear>" +
		 * "                <ERROR_DESC>DUPLICATE TRANSACTION DETAILS FOUND.</ERROR_DESC>"
		 * + "            </CaptureInstantBuyPaymentResult>" +
		 * "        </CaptureInstantBuyPaymentResponse>" + "    </soap:Body>" +
		 * "</soap:Envelope>";
		 * 
		 * 
		 * DocumentBuilder builder =
		 * DocumentBuilderFactory.newInstance().newDocumentBuilder(); InputSource src =
		 * new InputSource(); src.setCharacterStream(new StringReader(variable));
		 * Document doc = builder.parse(src); String receiptnum
		 * =doc.getElementsByTagName("ReceiptNo").item(0).getTextContent();
		 * doc.getElementsByTagName("ReceiptNo").item(0).setTextContent("12345");
		 * 
		 * 
		 * 
		 * System.out.println("receiptnum="+receiptnum);
		 * //doc.setTextContent("12345678");
		 * 
		 * System.out.println(doc);
		 * 
		 * TransformerFactory tf = TransformerFactory.newInstance(); Transformer
		 * transformer = tf.newTransformer();
		 * transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
		 * StringWriter writer = new StringWriter(); transformer.transform(new
		 * DOMSource(doc), new StreamResult(writer)); String output =
		 * writer.getBuffer().toString().replaceAll("\n|\r", "");
		 * System.out.println("output=====>"+output);
		 */

	}

	@Override
	public String numericErrFix(String leadid) {
		String response = "";
		String qry = "select a.aproval_reqid,a.request_payload,receipt_doc_no from approval_history_log a,payment_request_det b where a.lead_id='"
				+ leadid + "' order by aproval_reqid asc limit 1";
		PropApprovalResp ResObj = new PropApprovalResp();
		ResObj = jdbcTemplate.queryForObject(qry, BeanPropertyRowMapper.newInstance(PropApprovalResp.class));
		System.out.println("ResObj==>" + ResObj.toString());
		ObjectMapper objectMapper = new ObjectMapper();
		JsonNode jsonNode;
		try {
			jsonNode = objectMapper.readTree(ResObj.getRequest_payload());
			((ObjectNode) jsonNode.get("objPolicyApprovalETT")).put("receiptDocNo", ResObj.getReceipt_doc_no());
			String CurrentPayload = objectMapper.writeValueAsString(jsonNode);
			System.out.println("Current Payload=" + CurrentPayload);
			if (!CurrentPayload.isEmpty() && null != CurrentPayload) {
				CurrentPayload = CurrentPayload + AppConstants.SEGGREGATION_VALUE + ResObj.getAproval_reqid();

				System.out.println("CurrentPayload===>" + CurrentPayload);

				purchaseService.receiveApprovalMessage(CurrentPayload);
				response = "Success";
			}

		} catch (JsonMappingException e) {
			e.printStackTrace();
			response = "Failed";
		} catch (JsonProcessingException e) {
			e.printStackTrace();
			response = "Failed";
		}

		return response;
	}

	@Override
	public String dataEncryption(String toEncrypt) {
		logger.info("TO ENCRYPT DATA - " + toEncrypt);
		// Base64-encode the encrypted data
		String encryptedData = "";
		String urlencryptedData;
		try {

			logger.info("publicKeyString==>" + publicKeyString);

			byte[] publicKeyBytes = Base64.getDecoder().decode(publicKeyString.replaceAll("\\n", "")
					.replaceAll("-----BEGIN PUBLIC KEY-----", "").replaceAll("-----END PUBLIC KEY-----", ""));
			X509EncodedKeySpec spec = new X509EncodedKeySpec(publicKeyBytes);
			KeyFactory keyFactory = KeyFactory.getInstance("RSA");
			PublicKey publicKey = keyFactory.generatePublic(spec);

			// Encrypt data
			Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
			cipher.init(Cipher.ENCRYPT_MODE, publicKey);
			byte[] ciphertext = cipher.doFinal(toEncrypt.getBytes("UTF-8"));

			encryptedData = Base64.getEncoder().encodeToString(ciphertext);
			urlencryptedData = URLEncoder.encode(encryptedData, StandardCharsets.UTF_8.toString())
					.replaceAll("\\+", "%20").replaceAll("\\%21", "!").replaceAll("\\%27", "'").replaceAll("\\%28", "(")
					.replaceAll("\\%29", ")").replaceAll("\\%7E", "~");
			logger.info("ENCRYPTED DATA - " + urlencryptedData);
		} catch (InvalidKeyException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (NoSuchAlgorithmException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (InvalidKeySpecException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (NoSuchPaddingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IllegalBlockSizeException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (BadPaddingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (UnsupportedEncodingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return encryptedData;
	}

	@Override
	public String dataDecryption(String encryptData) {
		System.out.println("ENCRYPT DATA - " + encryptData);
		String decryptedString = "";
//      String privateKeyString = "MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQCPMJNU6oC42cupL36uLKrTDad/qbCh3NvwIk6mIKi6O0Z/80DQlovL10c+VW5ZmxpVgj+qJP2UBoz3F5GXK6OtrcBI/ovz1XfoC4+Suk96PZ8psntK80m3TC0K63571yGmQwagEstsddEQggF3KbbohJubkIpRaryaRAFAb20RNJWC+pIZ5lgPeoO9mis0Pa7Wmlg3Ik+pgpu1ik7TJAfMEVaF0f4/tNUySuOz3RgSb81+Qoi8k59JkOBoPTlozAQ6I5Q39E+olbzkcKMBfohJq/YFtPNPGhdWwQNaFzmU2Aix5SPcm186H3n+gTofJVyj2vwjm8K8pBIkIaCQnCCbAgMBAAECggEAIBW1XbiyITmEPiPLUgHmQSZ1GtEOKCbSDYvSbb0xsZEoqfD63AJvzrwtVZVVBbUQgIqP83MYcvvIyHE6iVIY+gjN5k1LVNbHaHJ2uF0RBAYczP4WTGQZZ34lNaYxEFTTUGsCaAnuFR6NOxK2e1oYhx93srL/m2C8ZCDK2wJcwRbcPk95SbpkDOH3yBe63Xgp2XqUI8yp8mZ6A2HzXUIdsDNYzMq88YFSoPfA5DiW87ejA13g+TfRFt96hsWpQ6a23XUjLGDQliX8VBKhaOU/6f7uJGExJhW8q4fbK0pRuzWuPAIZeK+7Ga9TLJWU93yybFXWJEXdV6P3oFqo1GZDAQKBgQDws3lrBu8v0T6EPYUf0RWLe/sLMzlc7nHLnUoJW0CfPXyCqnXRKlQ1ud5SCKUaKJaAxiqCB97jugL/9VU9gvGeGzhpgLcgsTPt9SFMYKoi9LDKBF+gM2QysJa1BdgPDqOSrf7JpgxA5ZGtPVjgrzipN5rI9jTnppjE0TPLtxBtgQKBgQCYSnZwQNYtpHom09roL+dsEn7ZAtmYJiXP58nj0uV3Z3YuRzUG2Wd0SM7/Lox3zEXJ1XzDn3n/ENfRzQw1Zy/lxyCR37NcWC0ZzrYdDl2YTRHDKMKnVqcUYBOPu/aO7Xyf9r/sGBm64vjbWOn7mHG237z+IKiIHWU3LcHlz5KUGwKBgQCXVuECsCt3j0KVdvDa3mWDfAKOOjjY+3tFILJKS7vH46sDpRXK26hy11i3j4PvfJGUigR0GWrFGFGGicR8lnZAiLDhdPKvdXtHJJc5JJYUwHDfs/xEB8v6Kxm22+PLI9MpCIloVCTkMPN1T1swejtP+gwySstc01y+cyLz9Tg5AQKBgFXSAJSZtRjbi4q98KrP9BZPBfS9SmoXdU+IS5l7i5ySTWMe9Z76fPZm4V+kl7wa/WkUSc7j3BgFIdo1NyARGkjewlfyPF1Zw3C7sJ0HL29YXx4fpjIu/tDYo61oOzWoV4a9wsIFgtpyddMGdDU4XzyzMQn01YR/LD7AJnifVPbpAoGAZXCs41ffDP4rqyt9J+XrZxsgKXRibKAxEWJI5FEagZQ85jl/hKtEPsVSCN9oKwRjZqinHSYq+qQeGj1/OcgfrAOPj6sPkvUZDe/h6pF7LMsNLxcER9kTu0DDPwOZ9u8L3RHa3w/rEqv6TU5XYehe2IyzoNKlLTvsqBFTi0R+oH0=";
		try {
			byte[] encryptedData = Base64.getDecoder().decode(encryptData);
			byte[] privateKeyBytes = Base64.getDecoder().decode(privateKeyString.replaceAll("\\n", "")
					.replaceAll("-----BEGIN RSA PRIVATE KEY-----", "").replaceAll("-----END RSA PRIVATE KEY-----", ""));

			// Get the private key object
			PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(privateKeyBytes);
			KeyFactory keyFactory = KeyFactory.getInstance("RSA");
			PrivateKey privateKey = keyFactory.generatePrivate(keySpec);

			// Decrypt the data
			Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
			cipher.init(Cipher.DECRYPT_MODE, privateKey);
			byte[] decryptedData = cipher.doFinal(encryptedData);

			// Convert the decrypted data to a string
			decryptedString = new String(decryptedData, "UTF-8");
		} catch (InvalidKeyException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (NoSuchAlgorithmException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (InvalidKeySpecException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (NoSuchPaddingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IllegalBlockSizeException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (BadPaddingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (UnsupportedEncodingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		System.out.println("DECRYPTED DATA - " + decryptedString);

		return decryptedString;
	}

	@Override
	public String getPolSysId(String polNumber) {
		String qry = "select appr_polsysid from approval_history_log where polnumber='" + polNumber
				+ "'";
		String ResObj = jdbcTemplate.queryForObject(qry, BeanPropertyRowMapper.newInstance(String.class));
		return ResObj;
	}

	@Override
	public List<WhatsAppRequest> getApprovedList() {
		RetryCountInfo retry = retryrepo.findByBatch(AppConstants.EMAIL_SEND);
		// String sql="SELECT
		// a.aproval_reqid,a.polnumber,b.polsysid,b.mobile_no,b.mail_id FROM
		// approval_history_log a inner join
		// proposal_history_log b on a.prop_number=b.prop_number where
		// a.err_description in('Proposal approved successfully ......','Online
		// Conversion') and a.aproval_reqid=7052 ";
		String sql = "SELECT a.aproval_reqid,a.polnumber,a.appr_polsysid,b.mobile_no,b.mail_id FROM approval_history_log a inner join proposal_history_log b on  a.prop_number=b.prop_number where  a.err_description in('Proposal approved successfully ......','Online Conversion') and a.source_system in('STAR_PURCHASE','STAR_VENDOR_PURCHASE') and a.whats_app_request is null and date(a.requested_date) = CURDATE() order by 1 asc limit "
				+ retry.getRetry_count();
		return jdbcTemplate.query(sql, new PropsalObjectMapper());
	}

	private static class PropsalObjectMapper implements RowMapper<WhatsAppRequest> {
		@Override
		public WhatsAppRequest mapRow(ResultSet rs, int rowNum) throws SQLException {
			WhatsAppRequest propDTO = new WhatsAppRequest();
			propDTO.setAprovalReqid(rs.getLong("aproval_reqid"));
			propDTO.setPolNumber(rs.getString("polnumber"));
			propDTO.setPolSysId(rs.getString("appr_polsysid"));
			propDTO.setMobNumber(rs.getString("mobile_no"));
			propDTO.setMailId(rs.getString("mail_id"));
			return propDTO;
		}
	}

}
