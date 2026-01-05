package com.shi.purchase.bancs.proposalpdfcreation;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.aws.s3.AuthenticateS3;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.prosalreqestDto.RestTemplateFileUpload;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.constant.BancsConstant;

import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Component
public class PortabilityFormAPDFGeneration {
	
	private static final Logger logger = LoggerFactory.getLogger(PortabilityFormAPDFGeneration.class);
	
	@Autowired
	GenerateProposalRepo generateProsalRepo;
	@Autowired
	private AuthenticateS3 authenticateS3;

	@Value("${aws.s3.web.bucket.name}")
	private String webBucketName;
	@Autowired
	ProposalUtil proposalUtil;
	@Autowired
	RestTemplateFileUpload restTemplate;

	public void getFormAPDF(GenerateProposalEntity prosalEntity, ClientRequestRoot clientobject) {

		Map<String, Object> parameters = new HashMap<String, Object>();

		try {

			String base64String = null;

			PortabilityFormMappingReq formReq = new PortabilityFormMappingReq();
			PortabilityFormReq formRequestList = formReq.mappingReqToPojo(prosalEntity, clientobject);

			parameters.put("Title", "STAR HEALTH AND ALLIED INSURANCE COMPANY LTD");
			parameters.put("PortabilityForm", "PORTABILITY FORM");
			parameters.put("Part1", "PART1");
			parameters.put("logo", "classpath:star-new-logo.png");

			//System.out.println("port size *******" + formRequestList.getPortabilityInsureDetails().size());
			String previousCompanyName = "";
			
			List<PortabilityData> datalist = new ArrayList<PortabilityData>();
			for (PortabilityInsureDetails portInsureList : formRequestList.getPortabilityInsureDetails()) {
				PortabilityData portdata = new PortabilityData();
				// portdata.setNamePolicyHolder(portInsureList.getNameOfTheInsurer());
				portdata.setPolicyName(portInsureList.getNameOfThePolicyHolder());
				portdata.setAddressLine1(portInsureList.getAddressLine1());
				portdata.setAddressLine2(portInsureList.getAddressLine2());
				portdata.setPinCode(portInsureList.getPincode());
				portdata.setState(portInsureList.getState());
				portdata.setCity(portInsureList.getCity());
				portdata.setArea(portInsureList.getArea());
				portdata.setTelePhone(portInsureList.getTelephoneNo());
				portdata.setEmail(portInsureList.getEmailId());
				portdata.setAdrno(portInsureList.getAadhaarNo());
				portdata.setPanno(portInsureList.getPanNo());
				portdata.setNameOfInsure(portInsureList.getNameOfTheInsurer());
				portdata.setNameOfProduct(portInsureList.getNameOfTheProduct().toUpperCase());
				portdata.setPeriodInsure(portInsureList.getPeriodOfInsurance());
				portdata.setTypeOfFolater(portInsureList.getTypeOfPolicy());
				portdata.setInspectionDate(portInsureList.getPolicyInceptionDate());
				portdata.setNameOfProductTake(portInsureList.getNameOfTheProductProposed());
				portdata.setSumIns(portInsureList.getSumInsuredProposed());
				portdata.setPolicyNumber(portInsureList.getPolicyNumber());
				portdata.setResonPort(portInsureList.getReasonOfPortability());
				datalist.add(portdata);
				if(StringUtils.isBlank(previousCompanyName))
				{
					previousCompanyName = portInsureList.getNameOfTheInsurer();
				}

			}
			ObjectMapper objss = new ObjectMapper();
			//System.out.println("data final list*****" + objss.writeValueAsString(datalist));
			JRBeanCollectionDataSource nomineeBean = new JRBeanCollectionDataSource(datalist);
			parameters.put("PortabilityInsurancedatasource", nomineeBean);

			parameters.put("noOfFamily", "Number of family members to be included in the policy to be ported :"
					+ formRequestList.getPortabilityFamilyMemberDetails().size());

			List<PortabilityDataSetData> ssdataList = new ArrayList<>();

			for (PortabilityFamilyMemberDetails portabilityData : formRequestList.getPortabilityFamilyMemberDetails()) {

				// List<DetailsOfPrevPolicy> detailOfPreviousPolicy1 =new ArrayList<>();

				PortabilityDataSetData ssdata = new PortabilityDataSetData();

				// System.out.println("risk ssize****"+detailOfPreviousPolicy1.size());

				// String insureName = detailsOfPreviousData.getInsurerName();
				String insGender = portabilityData.getGender();
				ssdata.setNofFmValues(portabilityData.getNameOfClaimExperienceTheFamilyMember());
				if ("M".equals(insGender)) {
					ssdata.setGender("Male");
				} else if ("F".equals(insGender)) {
					ssdata.setGender("Female");
				} else {
					ssdata.setGender("Other");
				}
				ssdata.setMemberId("");
				ssdata.setDob(portabilityData.getDateOfBirth());

				ssdata.setAgcmpYears(portabilityData.getAgeInCompletedYears());

				ssdata.setNcv(portabilityData.getNoOfYearOfContinousCoverage());
				ssdata.setSumins(portabilityData.getSumInsured());
				ssdata.setCmvbonus(portabilityData.getCumulativeBonus());
				ssdata.setNoclims(portabilityData.getNoOfClaims());
				ssdata.setAmount(portabilityData.getAmount());
				ssdataList.add(ssdata);
			}

			JRBeanCollectionDataSource portdataList = new JRBeanCollectionDataSource(ssdataList);
			parameters.put("PortDataSet", portdataList);
			parameters.put("ss2",
					"I have understood the difference between the expiring policy with "+previousCompanyName+" and the proposed policy with M/S Star Health Insurance especially relating to pre-existing disease exclusions, time bound exclusions and other terms and conditions.I also give my consent to the proposed insurer to access my previous policy and claims details through my previous insurers / Insurance information Bureau of India.I understand in the event of my renewal of existing policy with the present insurer also the new policy now issued by the new Insurer will not be treated as a ported policy in case of any change in the information furnished in the proposal form(attached herewith) regarding member (s) details / health status and claims Subsequent to the date of this application, I shall communicate to the insurer before inception of this policy.\"");
			InputStream reportStream = Thread.currentThread().getContextClassLoader()
					.getResourceAsStream("FormA.jrxml");

			JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);

			JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, new JREmptyDataSource());

			ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
			JasperExportManager.exportReportToPdfStream(jasperPrint, outputStream);
			byte[] pdfBytes = outputStream.toByteArray();
			base64String = Base64.encodeBase64String(pdfBytes);
			
			String filename = BancsConstant.EMPTY_STR;
			String fileName = "/purchaseAddOn/" + clientobject.getLeadId() +"_p-Form-A.pdf";
			if("MED-PRD-098".equals(clientobject.getProductCode()) || "HSSPFLT4".equals(clientobject.getProductCode())) {
				
				filename = clientobject.getLeadId() + "_p-Super Surplus Floater_FormA.pdf";
			} else {
			
				filename = clientobject.getLeadId() + "_p-" + prosalEntity.getProductDesc() + "_FormA.pdf";
			}

			logger.info("PortabilityFormAPDFGeneration.getFormAPDF(), leadId :{} - fileName :{}",clientobject.getLeadId(),fileName);
			
			uploadFileTos3bucket(new ByteArrayInputStream(outputStream.toByteArray()), fileName);

			if (prosalEntity != null && StringUtils.isNotBlank(prosalEntity.getProposalNumber())) {
				restTemplate.fileUploadUtilFormA(base64String, filename, prosalEntity);
			}

			//JasperExportManager.exportReportToPdfFile(jasperPrint, "D:\\purchaseAddOn\\" + filename);

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			logger.info("portability PDF Create Successfully ");
		}
	}

	/*
	 * public static void main(String[] args) { PortabilityFormAPDFGeneration ss =
	 * new PortabilityFormAPDFGeneration(); ss.getFormAPDF("");
	 * 
	 * }
	 */

	public String getReasonValue(String data) {

		String reason = "";
		try {
			String jsonData = "{\r\n" + "    \"POR_RSN_001\": \"Service problem\",\r\n"
					+ "\"POR_RSN_002\": \"Price is better\",\r\n" + "\"POR_RSN_003\": \"Product is not suitable\",\r\n"
					+ "\"POR_RSN_004\": \"Dissatisfied with existing insurer\",\r\n"
					+ "\"POR_RSN_005\": \"Claim not handled properly\",\r\n"
					+ "\"POR_RSN_006\": \"Policy servicing by current insurer is not good\",\r\n"
					+ "\"POR_RSN_007\": \"Premium rates with existing insurer is high/costly\",\r\n"
					+ "\"POR_RSN_008\": \"Wider coverage available with new insurer\",\r\n"
					+ "\"POR_RSN_009\": \"Wrong repudiation of claims by current insurer\",\r\n"
					+ "\"POR_RSN_010\": \"Wrong deductions in claims/Claims settled for less amounts\",\r\n"
					+ "\"POR_RSN_011\": \"Delay in claim settlements\",\r\n"
					+ "\"POR_RSN_012\": \"Delay in policy issuance\",\r\n"
					+ "\"POR_RSN_013\": \"Renewal notices not received\",\r\n"
					+ "\"POR_RSN_014\": \"Existing agent not providing service\",\r\n"
					+ "\"POR_RSN_015\": \"Any Other\"\r\n" + "}";
			HashMap<String, String> hm = jsonTohasMap(jsonData);
			reason = hm.get(data);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return reason;
	}

	private void uploadFileTos3bucket(InputStream inputStream, String filePath) {

		logger.info("PortabilityFormAPDFGeneration.uploadFileTos3bucket(), inputStream :{} - filePath:{} - webBucketName:{}",inputStream,filePath,webBucketName);
		try {
			S3Client s3Client = authenticateS3.s3Config();
			PutObjectRequest putObjectRequest = PutObjectRequest.builder().bucket(webBucketName).key(filePath)
					.contentType(MediaType.APPLICATION_PDF_VALUE).build();
			s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(inputStream, inputStream.available()));
			URL objectUrl = s3Client.utilities().getUrl(builder -> builder.bucket(webBucketName).key(filePath).build());
			
			logger.info("PortabilityFormAPDFGeneration.uploadFileTos3bucket(), File uploaded successful on S3 : filePath : {} - objectUrl : {}",filePath,objectUrl.toString());
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public HashMap<String, String> jsonTohasMap(String str) {
		HashMap<String, String> hashMap = null;

		try {
			ObjectMapper objectMapper = new ObjectMapper();
			hashMap = objectMapper.readValue(str, new TypeReference<HashMap<String, String>>() {
			});
		} catch (Exception e) {
			e.printStackTrace();
		}
		return hashMap;
	}

	public static int calculateAge(LocalDate birthdate, LocalDate currentDate) {
		// Calculate period between birthdate and current date
		Period period = Period.between(birthdate, currentDate);

		return period.getYears();
	}
}
