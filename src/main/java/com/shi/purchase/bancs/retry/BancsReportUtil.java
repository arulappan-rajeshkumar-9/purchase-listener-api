package com.shi.purchase.bancs.retry;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.apache.commons.lang.StringUtils;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.CellStyle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.entity.PaymentLogttbEntity;
import com.shi.purchase.bancs.entity.ProsalHistoryEntity;
import com.shi.purchase.bancs.ploicypaymentdetails.ProccedPurchaseRequest;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.prosalreqestDto.FlexiAddons;
import com.shi.purchase.bancs.prosalreqestDto.RiskInfo;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;
import com.shi.purchase.bancs.repo.PaymentLogttbRepo;
import com.shi.purchase.bancs.repo.ProsalHistoryRepo;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.constant.BancsConstant;

@Component
public class BancsReportUtil {
	private static final Logger logger = LoggerFactory.getLogger(CheckThePolicyStatus.class);
	@Autowired
	PaymentLogttbRepo paymetlogttp;
	@Autowired
	GenerateProposalRepo generateProposalRepo;
	@Autowired
	ObjectMapper obj;
	int j = 1, k = 1, l=1, m=1, n=1;

	@Autowired
	MsgSendServiceUtil s3util;
	
	@Value("${spring.profiles.active:}")
    private String activeProfiles;
	
	@Value("${basic.auth.whatsapp.username}")
	private String whatsappbasicusername;

	@Value("${basic.auth.whatsapp.password}")
	private String whatsappbasicpassword;

	@Value("${Brochure.email.oauth2.url}")
	private String oauthurl;
	@Value("${Brochure.email.url}")
	private String emailurl;
	@Autowired
	ProposalUtil proposalUtil;
	@Autowired
	ProsalHistoryRepo proposalhistory;
	CellStyle dateStyle = null;
	
	private static ObjectMapper mapper = new ObjectMapper();

	public void getTheReport(String json) {
		ObjectMapper objectMapper = new ObjectMapper();
		JsonNode jsonNode = null;
		LocalDate startDate = null;
		LocalDate toDate = null;

		try {
			logger.info("BancsReportUtil.getTheReport(), inputs :{}",json);
			if (json != null) {
				
				jsonNode = objectMapper.readTree(json);
				String inputstartDate = jsonNode.get("startDate").asText();
				String inputTodate = jsonNode.get("endDate").asText();
				
				logger.info("BancsReportUtil.getTheReport(), startDate :{} - endDate :{}",inputstartDate,inputTodate);
				
				if (StringUtils.isNotBlank(inputstartDate) && StringUtils.isNotBlank(inputTodate)) {
					startDate = LocalDate.parse(inputstartDate);
					toDate = LocalDate.parse(inputTodate);
				} else {

					logger.info("BancsReportUtil.getTheReport(), Assignment the default Date");
					String noOfDays = "2";
					startDate = LocalDate.now().minusDays(Integer.parseInt(noOfDays));
					toDate = LocalDate.now();
				}
			} else {
				
				logger.info("BancsReportUtil.getTheReport(), Assignment the default Date");
				String noOfDays = "1";
				startDate = LocalDate.now().minusDays(Integer.parseInt(noOfDays));
				toDate = LocalDate.now().minusDays(Integer.parseInt(noOfDays));
			}
			
			logger.info("BancsReportUtil.getTheReport(), startDate :{} - toDate :{}",startDate,toDate);

			List<PaymentLogttbEntity> paymentLeadIdList = paymetlogttp.getDaysBetween(startDate, toDate);

			HSSFWorkbook workbook = new HSSFWorkbook();
			HSSFSheet sheet = workbook.createSheet("Classic details Info");
			HSSFRow row = sheet.createRow(0);

			row.createCell(0).setCellValue("Lead id");
			row.createCell(1).setCellValue("Optional CoverName");
			row.createCell(2).setCellValue("BranchCode");
			row.createCell(3).setCellValue("Created Date");
			row.createCell(4).setCellValue("Policy Status");
			row.createCell(5).setCellValue("Proposer number");
			row.createCell(6).setCellValue("Policy Number");
			
			dateStyle = workbook.createCellStyle();
			short dateFormat = workbook.createDataFormat().getFormat("MM/dd/yyyy");
			dateStyle.setDataFormat(dateFormat);
			
			HSSFWorkbook secureWorkbook = new HSSFWorkbook();
			HSSFSheet secureSheet = secureWorkbook.createSheet("Secure Addon details Info");
			HSSFRow secureRow = secureSheet.createRow(0);

			secureRow.createCell(0).setCellValue("Lead id");
			secureRow.createCell(1).setCellValue("Optional CoverName");
			secureRow.createCell(2).setCellValue("BranchCode");
			secureRow.createCell(3).setCellValue("Created Date");
			secureRow.createCell(4).setCellValue("Policy Status");
			secureRow.createCell(5).setCellValue("Proposer number");
			secureRow.createCell(6).setCellValue("Policy Number");
			
			HSSFWorkbook preferredWorkbook = new HSSFWorkbook();
			HSSFSheet preferredSheet = preferredWorkbook.createSheet("Preferred Addon details Info");
			HSSFRow preferredRow = preferredSheet.createRow(0);

			preferredRow.createCell(0).setCellValue("Lead id");
			preferredRow.createCell(1).setCellValue("Optional CoverName");
			preferredRow.createCell(2).setCellValue("BranchCode");
			preferredRow.createCell(3).setCellValue("Created Date");
			preferredRow.createCell(4).setCellValue("Policy Status");
			preferredRow.createCell(5).setCellValue("Proposer number");
			preferredRow.createCell(6).setCellValue("Policy Number");
			
			HSSFWorkbook maxWorkbook = new HSSFWorkbook();
			HSSFSheet maxSheet = maxWorkbook.createSheet("Max Addon details Info");
			HSSFRow maxRow = maxSheet.createRow(0);

			maxRow.createCell(0).setCellValue("Lead id");
			maxRow.createCell(1).setCellValue("Optional CoverName");
			maxRow.createCell(2).setCellValue("BranchCode");
			maxRow.createCell(3).setCellValue("Created Date");
			maxRow.createCell(4).setCellValue("Policy Status");
			maxRow.createCell(5).setCellValue("Proposer number");
			maxRow.createCell(6).setCellValue("Policy Number");
			
			HSSFWorkbook valueWorkbook = new HSSFWorkbook();
			HSSFSheet valueSheet = valueWorkbook.createSheet("Value Addon details Info");
			HSSFRow valueRow = valueSheet.createRow(0);

			valueRow.createCell(0).setCellValue("Lead id");
			valueRow.createCell(1).setCellValue("Optional CoverName");
			valueRow.createCell(2).setCellValue("BranchCode");
			valueRow.createCell(3).setCellValue("Created Date");
			valueRow.createCell(4).setCellValue("Policy Status");
			valueRow.createCell(5).setCellValue("Proposer number");
			valueRow.createCell(6).setCellValue("Policy Number");

			int i = 1;			
			paymentLeadIdList = paymentLeadIdList.stream().filter(distinctByKey(PaymentLogttbEntity::getLeadId)).collect(Collectors.toList());
			
			StringBuffer sb = new StringBuffer();
			ObjectMapper obj=new ObjectMapper();
			for (PaymentLogttbEntity paymentObject : paymentLeadIdList) {
				try {
					
					ProccedPurchaseRequest proccedPurchaseJsonReq = obj.readValue(paymentObject.getClientRequest(),
							ProccedPurchaseRequest.class);
					if(!BancsConstant.SUPERSTARPRODUCT.equals(proccedPurchaseJsonReq.getProductCode())){
						  continue;	
						}
					
					Boolean isNotOptedAnyaddon = true;
					GenerateProposalEntity proposaldata1 = generateProposalRepo
							.getProsalObject(paymentObject.getLeadId());
					String coreRequest = null;
					if (proposaldata1 != null && StringUtils.isNotBlank(proposaldata1.getClientRequest())) {
						coreRequest = proposaldata1.getClientRequest();
					} else {

						List<ProsalHistoryEntity> leadids = proposalhistory
								.getAllFailedLeadids(paymentObject.getLeadId());

						ProsalHistoryEntity proposaldata = null;

						if (leadids != null && leadids.size() != 0) {
							proposaldata = leadids.get(0);
							coreRequest = proposaldata.getClientRequest();
						}
					}
					if (StringUtils.isNotBlank(coreRequest)) {
						
						ClientRequestRoot coreRestObject = obj.readValue(coreRequest, ClientRequestRoot.class);
						if(StringUtils.isNotBlank(coreRestObject.getProductSubType()) && "Preferred".equalsIgnoreCase(coreRestObject.getProductSubType())) {
							
							generateSecureAndPreferredReport(coreRestObject, paymentObject, preferredSheet, l, proposaldata1.getPolicyStaus(), isNotOptedAnyaddon, proposaldata1.getProposalNumber(), proposaldata1.getPolicyNumber(), "PREFERRED");
						} else if(StringUtils.isNotBlank(coreRestObject.getProductSubType()) && "Max".equalsIgnoreCase(coreRestObject.getProductSubType())) {
							
							generateSecureAndPreferredReport(coreRestObject, paymentObject, maxSheet, m, proposaldata1.getPolicyStaus(), isNotOptedAnyaddon, proposaldata1.getProposalNumber(), proposaldata1.getPolicyNumber(), "MAX");
						} else if(StringUtils.isNotBlank(coreRestObject.getProductSubType()) && "Value".equalsIgnoreCase(coreRestObject.getProductSubType())) {
							
							generateSecureAndPreferredReport(coreRestObject, paymentObject, valueSheet, n, proposaldata1.getPolicyStaus(), isNotOptedAnyaddon, proposaldata1.getProposalNumber(), proposaldata1.getPolicyNumber(), "VALUE");
						} else if(StringUtils.isNotBlank(coreRestObject.getFlexiAddons())) {
							
							generateSecureAndPreferredReport(coreRestObject, paymentObject, secureSheet, j, proposaldata1.getPolicyStaus(), isNotOptedAnyaddon, proposaldata1.getProposalNumber(), proposaldata1.getPolicyNumber(), "SECURE");
						} else {
							
							generateclassicReport(coreRestObject, paymentObject, isNotOptedAnyaddon, sheet, i, proposaldata1.getPolicyStaus(), proposaldata1.getProposalNumber(), proposaldata1.getPolicyNumber() );
						}						
					} else {

						logger.info("BancsReportUtil.getTheReport(), proposal not submitted :{}",paymentObject.getLeadId());

						sb.append("not proposal submitted lead id***" + paymentObject.getLeadId());
					}
				} catch (Exception e) {

					e.printStackTrace();
					continue;
				}
			}

			 ByteArrayOutputStream zipOutputStream = new ByteArrayOutputStream();
			 
			 try (ZipOutputStream zos = new ZipOutputStream(zipOutputStream)) {
		           
				 ByteArrayOutputStream bos1 = new ByteArrayOutputStream();
		         workbook.write(bos1);
		         byte[] bytes1 = bos1.toByteArray();
		         zos.putNextEntry(new ZipEntry("ClassicReport.xlsx"));
		         zos.write(bytes1);
		         zos.closeEntry();
		            
		         ByteArrayOutputStream bos2 = new ByteArrayOutputStream();
		         secureWorkbook.write(bos2);
		         byte[] bytes2 = bos2.toByteArray();
		         zos.putNextEntry(new ZipEntry("SecureAddonReport.xlsx"));
		         zos.write(bytes2);
		         zos.closeEntry();
		         
		         ByteArrayOutputStream bos3 = new ByteArrayOutputStream();
		         preferredWorkbook.write(bos3);
		         byte[] bytes3 = bos3.toByteArray();
		         zos.putNextEntry(new ZipEntry("PreferredAddonReport.xlsx"));
		         zos.write(bytes3);
		         zos.closeEntry();
		         
		         ByteArrayOutputStream bos4 = new ByteArrayOutputStream();
		         maxWorkbook.write(bos4);
		         byte[] bytes4 = bos4.toByteArray();
		         zos.putNextEntry(new ZipEntry("MaxAddonReport.xlsx"));
		         zos.write(bytes4);
		         zos.closeEntry();
		         
		         ByteArrayOutputStream bos5 = new ByteArrayOutputStream();
		         valueWorkbook.write(bos5);
		         byte[] bytes5 = bos5.toByteArray();
		         zos.putNextEntry(new ZipEntry("ValueAddonReport.xlsx"));
		         zos.write(bytes5);
		         zos.closeEntry();
		     }
			 
			 String fileName = "AddOnReports.zip";
			 
			 MultipartFile filedStream = new MockMultipartFile(fileName, new ByteArrayInputStream(zipOutputStream.toByteArray()));

			HttpHeaders headers = new HttpHeaders();

			headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));

			headers.set("Content-Type", "application/json");

			headers.set("Authorization", "Bearer " + getToken());

			String url = s3util.uploadFileS3(fileName, filedStream, fileName);

			logger.info("BancsReportUtil.getTheReport(), uploaded url :{}",url);

			EmailDetails emaildata = new EmailDetails();
			if (StringUtils.isNotBlank(activeProfiles) && "PROD".equalsIgnoreCase(activeProfiles)) {
					
				 emaildata.setRecipient("dhamotharan.k@starhealth.in, sivaperumal.c@starhealth.in, rajeshkumar1@starhealth.in, RohitKumar.Singh@starhealth.in, ajay.pandit@starhealth.in, nebash.pradhan@starhealth.in, dineshkumar1.g@starhealth.in, deepak.h@starhealth.in, harsh.varma@starhealth.in");
			}else {
				
				 emaildata.setRecipient("rajeshkumar1@starhealth.in, sivaperumal.c@starhealth.in");
			}
			emaildata.setAttachment(url);
			emaildata.setMsgBody("Dear Customer," + "<BR>" + "Please find attached ");
			emaildata.setSubject("SuperStar Daily Addon Cover Report");
			emaildata.setAttachFileName(fileName);
			HttpEntity<EmailDetails> Emailentity = new HttpEntity<>(emaildata, headers);
			RestTemplate restTemplate = new RestTemplate();
			ResponseEntity<String> Emailresponse = restTemplate.postForEntity(emailurl, Emailentity, String.class);

			logger.info("start date****" + startDate);
			logger.info("start date****" + toDate);
			logger.info("payment not submitted" + sb.toString());
			logger.info("BancsReportUtil.getTheReport(), uploaded url :{}",url);

		} catch (Exception e) {

			e.printStackTrace();

		} finally {
			j = 1;
			k = 1;
			l = 1;
			m = 1;
			n = 1;
		}

	}

	public void createRow(HSSFSheet sheet, int i, ClientRequestRoot coreRestObject, String optionName, PaymentLogttbEntity paymentObject, String policyStatus, String proposerNumber, String policyNumber) {

		try {
			HSSFRow dataRow = sheet.createRow(j++);
			dataRow.createCell(0).setCellValue(coreRestObject.getLeadId());
			dataRow.createCell(1).setCellValue(optionName);
			dataRow.createCell(2).setCellValue(coreRestObject.getObjPolicyEntryETT().getDivnCode());
			// String date = proposaldata.getCreatedDate().toString();

			if (paymentObject.getCreatedDate() != null) {
				logger.info("i value***** " + paymentObject.getCreatedDate().toString());
				dataRow.createCell(3)
						.setCellValue(proposalUtil.getDDMMYYFormatDate(paymentObject.getCreatedDate().toString()));
			} else {
				logger.info("i value***** " + paymentObject.getUpdateDate().toString());
				dataRow.createCell(3)
						.setCellValue(proposalUtil.getDDMMYYFormatDate(paymentObject.getUpdateDate().toString()));
			}
			dataRow.createCell(4).setCellValue(policyStatus);
			dataRow.createCell(5).setCellValue(proposerNumber);
			dataRow.createCell(6).setCellValue(policyNumber);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			logger.error("BancsReportUtil.createRow(), message :{} - strackTrace :{}",e.getMessage(),e.getStackTrace());
			e.printStackTrace();
		}
	}

	public String getToken() {
		String token = "";
		try {
			String user = whatsappbasicusername, password = whatsappbasicpassword;
			String encoding = Base64.getEncoder().encodeToString((user + ":" + password).getBytes());
			RestTemplate restTemplate = new RestTemplate();
			HttpHeaders headers = new HttpHeaders();
			headers.add("Authorization", "Basic " + encoding);

			HttpEntity<String> request = new HttpEntity<String>(headers);
			ResponseEntity<OAuthResponse> response = restTemplate.exchange(oauthurl, HttpMethod.POST, request,
					OAuthResponse.class);

			token = response.getBody().getAccess_token();

		} catch (RestClientException e) {
			e.printStackTrace();
		}
		return token;
	}
	
	private <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
	    Set<Object> seen = ConcurrentHashMap.newKeySet();
	    return t -> seen.add(keyExtractor.apply(t));
	}
	
	private void generateclassicReport(ClientRequestRoot coreRestObject, PaymentLogttbEntity paymentObject, Boolean isNotOptedAnyaddon, HSSFSheet sheet, int i, String policyStatus, String proposerNumber, String policyNumber) {
		
		logger.info("BancsReportUtil.generateSuperStarReport(), start!...");
		// women care
		String isWomenCareOpted = coreRestObject.getObjPolicyEntryETT().getWomenCareOpted();
		if (StringUtils.isNotBlank(isWomenCareOpted) && !"N".equals(isWomenCareOpted)) {
			// isNotOptedAnyaddon = true;
			createRow(sheet, i, coreRestObject, "womenCare", paymentObject, policyStatus, proposerNumber, policyNumber);
		}

		String superStarOpted = coreRestObject.getObjPolicyEntryETT().getSuperStarBonus();

		if (StringUtils.isNotBlank(superStarOpted) && !"N".equals(superStarOpted)) {
			// isNotOptedAnyaddon = true;
			createRow(sheet, i, coreRestObject, "superStarBonus", paymentObject, policyStatus, proposerNumber, policyNumber);
		}

		String consumableCover = coreRestObject.getObjPolicyEntryETT().getConsumablesCover();

		if (StringUtils.isNotBlank(consumableCover) && !"N".equals(consumableCover)) {
			// isNotOptedAnyaddon = true;
			createRow(sheet, i, coreRestObject, "consumableCover", paymentObject, policyStatus, proposerNumber, policyNumber);
		}

		String annualHealthCheck = coreRestObject.getObjPolicyEntryETT().getAnnualHealthCheck();

		if (StringUtils.isNotBlank(annualHealthCheck) && !"N".equals(annualHealthCheck)) {
			// isNotOptedAnyaddon = true;
			createRow(sheet, i, coreRestObject, "annualHealthCheck", paymentObject, policyStatus, proposerNumber, policyNumber);
		}

		String futureShield = coreRestObject.getObjPolicyEntryETT().getFutureshield();

		if (StringUtils.isNotBlank(futureShield) && !"N".equals(futureShield)) {
			// isNotOptedAnyaddon = true;
			createRow(sheet, i, coreRestObject, "futureshield", paymentObject, policyStatus, proposerNumber, policyNumber);
		}

		String highEndDiagnostics = coreRestObject.getObjPolicyEntryETT().getHighEndDiagnostics();

		if (StringUtils.isNotBlank(highEndDiagnostics) && !"N".equals(highEndDiagnostics)) {
			// isNotOptedAnyaddon = true;
			createRow(sheet, i, coreRestObject, "highEndDiagnostics", paymentObject, policyStatus, proposerNumber, policyNumber);
		}

		String internationalScenod = coreRestObject.getObjPolicyEntryETT()
				.getInternationalSecondOpinion();

		if (StringUtils.isNotBlank(internationalScenod) && !"N".equals(internationalScenod)) {
			// isNotOptedAnyaddon = true;
			createRow(sheet, i, coreRestObject, "InternationalSecondOpinion", paymentObject, policyStatus, proposerNumber, policyNumber);
		}

		String maternityBenefitOpted = coreRestObject.getObjPolicyEntryETT().getMaternityBenefitOpted();

		if (StringUtils.isNotBlank(maternityBenefitOpted) && !"N".equals(maternityBenefitOpted)) {
			// isNotOptedAnyaddon = true;
			createRow(sheet, i, coreRestObject, "maternityBenefitOpted", paymentObject, policyStatus, proposerNumber, policyNumber);
		}

		String reductionSpecificDisease = coreRestObject.getObjPolicyEntryETT()
				.getReductionSpecificDisease();

		if (StringUtils.isNotBlank(reductionSpecificDisease) && !"N".equals(reductionSpecificDisease)) {
			// isNotOptedAnyaddon = true;
			createRow(sheet, i, coreRestObject, "reductionSpecificDisease", paymentObject, policyStatus, proposerNumber, policyNumber);
		}

		String voluntaryCoPayment = coreRestObject.getObjPolicyEntryETT().getVoluntaryCoPayment();
		if (StringUtils.isNotBlank(voluntaryCoPayment)) {
			// isNotOptedAnyaddon = true;
			createRow(sheet, i, coreRestObject, "VoluntaryCoPayment", paymentObject, policyStatus, proposerNumber, policyNumber);
		}
		String voluntaryDeductible = coreRestObject.getObjPolicyEntryETT().getVoluntaryDeductible();
		if (StringUtils.isNotBlank(voluntaryDeductible)) {
			// isNotOptedAnyaddon = true;
			createRow(sheet, i, coreRestObject, "voluntaryDeductible", paymentObject, policyStatus, proposerNumber, policyNumber);
		}

		String roomRentModification = coreRestObject.getObjPolicyEntryETT().getRoomRentModification();

		if (StringUtils.isNotBlank(roomRentModification) && !"N".equals(roomRentModification)) {
			// isNotOptedAnyaddon = true;
			createRow(sheet, i, coreRestObject, "RoomRentModification", paymentObject, policyStatus, proposerNumber, policyNumber);
		}

		String durableMedicalEquip = coreRestObject.getObjPolicyEntryETT().getDurableMedicalEquipment();

		if (StringUtils.isNotBlank(durableMedicalEquip) && !"N".equals(durableMedicalEquip)) {
			// isNotOptedAnyaddon = true;
			createRow(sheet, i, coreRestObject, "DurableMedicalEquipment", paymentObject, policyStatus, proposerNumber, policyNumber);
		}

		String compositVist = coreRestObject.getObjPolicyEntryETT().getCompassionateVisit();

		if (StringUtils.isNotBlank(compositVist) && !"N".equals(compositVist)) {
			// isNotOptedAnyaddon = true;
			createRow(sheet, i, coreRestObject, "compassionateVisit", paymentObject, policyStatus, proposerNumber, policyNumber);
		}

		String hospitalCash = coreRestObject.getObjPolicyEntryETT().getHospitalcashOpted();

		if (StringUtils.isNotBlank(hospitalCash) && !"N".equals(hospitalCash)) {
			// isNotOptedAnyaddon = true;
			createRow(sheet, i, coreRestObject, "HospitalcashOpted", paymentObject, policyStatus, proposerNumber, policyNumber);
		}

		String imitlessCare = coreRestObject.getObjPolicyEntryETT().getLimitlessCare();

		if (StringUtils.isNotBlank(imitlessCare) && !"N".equals(imitlessCare)) {
			// isNotOptedAnyaddon = true;
			createRow(sheet, i, coreRestObject, "LmitlessCare", paymentObject, policyStatus, proposerNumber, policyNumber);
		}
		String nRIDiscountOpted = coreRestObject.getObjPolicyEntryETT().getNRIDiscountOpted();

		if (StringUtils.isNotBlank(nRIDiscountOpted) && !"N".equals(nRIDiscountOpted)) {
			// isNotOptedAnyaddon = true;
			createRow(sheet, i, coreRestObject, "NRIDiscountOpted", paymentObject, policyStatus, proposerNumber, policyNumber);
		}

		ArrayList<RiskInfo> riskList = coreRestObject.getObjPolicyEntryETT().getRiskInfo();
		// quick Shield

		Boolean isQuickShiledPresent = riskList.stream().filter(
				s -> StringUtils.isNotBlank(s.getQuickShield()) && !"N".equals(s.getQuickShield()))
				.findAny().isPresent();
		if (isQuickShiledPresent) {
			// isNotOptedAnyaddon = true;
			createRow(sheet, i, coreRestObject, "QuickShield", paymentObject, policyStatus, proposerNumber, policyNumber);

		}
		String smartNetWorkDiscount = coreRestObject.getObjPolicyEntryETT().getSmartNetworkdiscount();
		if (StringUtils.isNotBlank(smartNetWorkDiscount) && !"N".equals(smartNetWorkDiscount)) {
			// isNotOptedAnyaddon = true;
			createRow(sheet, i, coreRestObject, "SmartNetworkdiscount", paymentObject, policyStatus, proposerNumber, policyNumber);
		}

		// PA Sum insured

		Boolean isPaSumInsured = riskList.stream()
				.filter(s -> StringUtils.isNotBlank(s.getPaSumInsured())).findAny().isPresent();
		if (isPaSumInsured) {
			// isNotOptedAnyaddon = true;
			createRow(sheet, i, coreRestObject, "PAOPted", paymentObject, policyStatus, proposerNumber, policyNumber);
		}

		Boolean reductionPedWaittingPeriod = riskList.stream()
				.filter(s -> StringUtils.isNotBlank(s.getReductionPedWaitPeriod())).findAny()
				.isPresent();
		if (reductionPedWaittingPeriod) {
			// isNotOptedAnyaddon = true;
			createRow(sheet, i, coreRestObject, "reductionPedWaittingPeriod", paymentObject, policyStatus, proposerNumber, policyNumber);

		}

		Boolean modernTreatMent = riskList.stream()
				.filter(s -> StringUtils.isNotBlank(s.getModernTreatmentOpted())
						&& !"N".equals(s.getModernTreatmentOpted()))
				.findAny().isPresent();
		if (modernTreatMent) {
			// isNotOptedAnyaddon = true;
			createRow(sheet, i, coreRestObject, "ModernTreatmentOpted", paymentObject, policyStatus, proposerNumber, policyNumber);
		}
//		if (isNotOptedAnyaddon) {
			createRow(sheet, i, coreRestObject, "NotOptedAnyAddon", paymentObject, policyStatus, proposerNumber, policyNumber);
//		}
		
		logger.info("BancsReportUtil.generateSuperStarReport(), end!...");
	}
	
	private void generateSecureAndPreferredReport(ClientRequestRoot coreRestObject, PaymentLogttbEntity paymentObject, HSSFSheet sheet, int i, String policyStatus, Boolean isNotOptedAnyaddon, String proposerNumber, String policyNumber , String report) throws Exception {
		
		logger.info("BancsReportUtil.generateSuperStarFlexiReport(), start!...");
		// women care
		String isWomenCareOpted = coreRestObject.getObjPolicyEntryETT().getWomenCareOpted();
		if (StringUtils.isNotBlank(isWomenCareOpted) && !"N".equals(isWomenCareOpted)) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "womenCare", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}

		String superStarOpted = coreRestObject.getObjPolicyEntryETT().getSuperStarBonus();
		if (StringUtils.isNotBlank(superStarOpted) && !"N".equals(superStarOpted)) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "superStarBonus", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}

		String annualHealthCheck = coreRestObject.getObjPolicyEntryETT().getAnnualHealthCheck();
		if (StringUtils.isNotBlank(annualHealthCheck) && !"N".equals(annualHealthCheck)) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "annualHealthCheck", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}

		String highEndDiagnostics = coreRestObject.getObjPolicyEntryETT().getHighEndDiagnostics();
		if (StringUtils.isNotBlank(highEndDiagnostics) && !"N".equals(highEndDiagnostics)) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "highEndDiagnostics", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}

		String internationalScenod = coreRestObject.getObjPolicyEntryETT().getInternationalSecondOpinion();
		if (StringUtils.isNotBlank(internationalScenod) && !"N".equals(internationalScenod)) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "InternationalSecondOpinion", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}
		
		String reductionSpecificDisease = coreRestObject.getObjPolicyEntryETT().getReductionSpecificDisease();
		if (StringUtils.isNotBlank(reductionSpecificDisease) && !"N".equals(reductionSpecificDisease)) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "reductionSpecificDisease", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}

		String roomRentModification = coreRestObject.getObjPolicyEntryETT().getRoomRentModification();
		if (StringUtils.isNotBlank(roomRentModification) && !"N".equals(roomRentModification)) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "RoomRentModification", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}

		String durableMedicalEquip = coreRestObject.getObjPolicyEntryETT().getDurableMedicalEquipment();

		if (StringUtils.isNotBlank(durableMedicalEquip) && !"N".equals(durableMedicalEquip)) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "DurableMedicalEquipment", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}

		String compositVist = coreRestObject.getObjPolicyEntryETT().getCompassionateVisit();
		if (StringUtils.isNotBlank(compositVist) && !"N".equals(compositVist)) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "compassionateVisit", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}

		String hospitalCash = coreRestObject.getObjPolicyEntryETT().getHospitalcashOpted();
		if (StringUtils.isNotBlank(hospitalCash) && !"N".equals(hospitalCash)) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "HospitalcashOpted", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}
		
		String nRIDiscountOpted = coreRestObject.getObjPolicyEntryETT().getNRIDiscountOpted();
		if (StringUtils.isNotBlank(nRIDiscountOpted) && !"N".equals(nRIDiscountOpted)) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "NRIDiscountOpted", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}

		ArrayList<RiskInfo> riskList = coreRestObject.getObjPolicyEntryETT().getRiskInfo();
		
		String smartNetWorkDiscount = coreRestObject.getObjPolicyEntryETT().getSmartNetworkdiscount();
		if (StringUtils.isNotBlank(smartNetWorkDiscount) && !"N".equals(smartNetWorkDiscount)) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "SmartNetworkdiscount", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}

		// PA Sum insured
		Boolean isPaSumInsured = riskList.stream().filter(s -> StringUtils.isNotBlank(s.getPaSumInsured())).findAny().isPresent();
		if (isPaSumInsured) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "PAOPted", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}

		Boolean reductionPedWaittingPeriod = riskList.stream().filter(s -> StringUtils.isNotBlank(s.getReductionPedWaitPeriod())).findAny().isPresent();
		if (reductionPedWaittingPeriod) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "reductionPedWaittingPeriod", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}

		Boolean modernTreatMent = riskList.stream().filter(s -> StringUtils.isNotBlank(s.getModernTreatmentOpted()) && !"N".equals(s.getModernTreatmentOpted())).findAny().isPresent();
		if (modernTreatMent) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "ModernTreatmentOpted", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}
		
		FlexiAddons flexiAddons = mapper.readValue(coreRestObject.getFlexiAddons(), FlexiAddons.class);			
		if (StringUtils.isNotBlank(flexiAddons.getFmaternityExpensesYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFmaternityExpensesYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFmaternityExpensesYN()))) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "maternityBenefitOpted", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		} 
		
		if (StringUtils.isNotBlank(flexiAddons.getFfutureShieldYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFfutureShieldYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFfutureShieldYN()))) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "FutureShieldCoverOpted", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}
			
		Boolean isQuickShiledPresent = riskList.stream().filter(s -> StringUtils.isNotBlank(s.getQuickShield()) && !"N".equals(s.getFQuickShield())).findAny().isPresent();
		if (isQuickShiledPresent) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "QuickShieldCoverOpted", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}
		
		if(StringUtils.isNotBlank(flexiAddons.getFcoPaymentYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFcoPaymentYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFcoPaymentYN())) && StringUtils.isNotBlank(flexiAddons.getFcoPayment())) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "VoluntaryCopaymentOpted", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}
		
		if(StringUtils.isNotBlank(flexiAddons.getFvoluntaryDeductibleYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFvoluntaryDeductibleYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFvoluntaryDeductibleYN())) && StringUtils.isNotBlank(flexiAddons.getFvoluntaryDeductible())) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "VoluntaryDeductibleOpted", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}
		
		if(StringUtils.isNotBlank(flexiAddons.getFlimitlesscareCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFlimitlesscareCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFlimitlesscareCoverYN()))) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "LimitlessCareOpted", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}
		
		if(StringUtils.isNotBlank(flexiAddons.getFconsumablesCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFconsumablesCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFconsumablesCoverYN()))) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "Consumablescoveropted", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}
		
		if(StringUtils.isNotBlank(flexiAddons.getFgracePeriodCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFgracePeriodCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFgracePeriodCoverYN()))) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "FlexiGracePeriodCover", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}
		
		if(StringUtils.isNotBlank(flexiAddons.getFlimitLoyaltyBonusCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFlimitLoyaltyBonusCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFlimitLoyaltyBonusCoverYN()))) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "FlexiLimitlessLoyaltyBonus", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}
		
		if(StringUtils.isNotBlank(flexiAddons.getFlongtermDeductibleCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFlongtermDeductibleCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFlongtermDeductibleCoverYN()))) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "FlexiLongTermDeductible", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}
		
		if(StringUtils.isNotBlank(flexiAddons.getFroomrentModificationYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFroomrentModificationYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFroomrentModificationYN()))) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "FlexiRoomRentModification", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}
		
		if(StringUtils.isNotBlank(flexiAddons.getFvalueNetworkCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFvalueNetworkCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFvalueNetworkCoverYN()))) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "FlexiValueNetwork", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}
		
		if(StringUtils.isNotBlank(flexiAddons.getFsumInsuredMultiplierCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFsumInsuredMultiplierCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFsumInsuredMultiplierCoverYN()))) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "FlexiSumInsuredMultiplier", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}
		
		ArrayList<RiskInfo> riskInfoList = coreRestObject.getObjPolicyEntryETT().getRiskInfo();
		Boolean preventHealthCheckUp = riskInfoList.stream().filter(s -> StringUtils.isNotBlank(flexiAddons.getFpreventiveHealthCheckupYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFpreventiveHealthCheckupYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFpreventiveHealthCheckupYN()))).findAny().isPresent();
		
		if (preventHealthCheckUp) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "FlexiPreventiveHealthCheckup", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}
		
		if(StringUtils.isNotBlank(flexiAddons.getFdurableMedicalEquipmentYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFdurableMedicalEquipmentYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFdurableMedicalEquipmentYN()))) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "FlexiDurableMedicalEquimentCover", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}
		
		if(StringUtils.isNotBlank(flexiAddons.getFeConnect()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFeConnect()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFeConnect()))) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "FlexiEConnect", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}
		
		if(StringUtils.isNotBlank(flexiAddons.getFmamtaYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFmamtaYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFmamtaYN()))) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "FlexiMamta", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}
		
		if(StringUtils.isNotBlank(flexiAddons.getFnursingatHomeYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFnursingatHomeYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFnursingatHomeYN()))) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "FlexiNursingAtHome", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}
		
		if(StringUtils.isNotBlank(flexiAddons.getFparamSevaYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFparamSevaYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFparamSevaYN()))) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "FlexiParamSeva", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}
		
		if(StringUtils.isNotBlank(flexiAddons.getFinClinicConsultationYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFinClinicConsultationYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFinClinicConsultationYN()))) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "FlexiPhysicalConsultation", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}
		
		if(StringUtils.isNotBlank(flexiAddons.getFstayFitYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFstayFitYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFstayFitYN()))) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "FlexiStayFit", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}
		
		if(StringUtils.isNotBlank(flexiAddons.getFhealthBoosterCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFhealthBoosterCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFhealthBoosterCoverYN()))) {
			
			// isNotOptedAnyaddon = true;
			createFlexiRow(sheet, i, coreRestObject, "FlexiHealthBooster", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}
		
		if(report.equalsIgnoreCase("PREFERRED") && StringUtils.isNotBlank(flexiAddons.getFpremiumReturnCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFpremiumReturnCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFpremiumReturnCoverYN())))
		{
			createFlexiRow(sheet, i, coreRestObject, "FlexipremiumReturn", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}
		
		if(StringUtils.isNotBlank(flexiAddons.getFprePostHospitalisationYN()) && BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFprePostHospitalisationYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFprePostHospitalisationYN())) {
			
			createFlexiRow(sheet, i, coreRestObject, "FlexiPre-PostHospitalisation", paymentObject, policyStatus, proposerNumber, policyNumber, report);
		}
		
//		if (isNotOptedAnyaddon) {
			createFlexiRow(sheet, i, coreRestObject, "NotOptedAnyAddon", paymentObject, policyStatus, proposerNumber, policyNumber, report);
//		}
		
		logger.info("BancsReportUtil.generateSuperStarFlexiReport(), end!...");
	}
	
	public void createFlexiRow(HSSFSheet sheet, int i, ClientRequestRoot coreRestObject, String optionName, PaymentLogttbEntity paymentObject, String policyStatus, String proposerNumber, String policyNumber, String report) {

		logger.info("BancsReportUtil.createFlexiRow(), start!...");
		try {
			HSSFRow dataRow = null;
			if("PREFERRED".equalsIgnoreCase(report)) {
				
				dataRow = sheet.createRow(l++);
			} else if("MAX".equalsIgnoreCase(report)) {
				
				dataRow = sheet.createRow(m++);
			} else if("VALUE".equalsIgnoreCase(report)) {
				
				dataRow = sheet.createRow(n++);
			} else {
				
				dataRow = sheet.createRow(k++);
			}
			dataRow.createCell(0).setCellValue(coreRestObject.getLeadId());
			dataRow.createCell(1).setCellValue(optionName);
			dataRow.createCell(2).setCellValue(coreRestObject.getObjPolicyEntryETT().getDivnCode());
			// String date = proposaldata.getCreatedDate().toString();

			if (paymentObject.getCreatedDate() != null) {
				logger.info("i value***** " + paymentObject.getCreatedDate().toString());
				dataRow.createCell(3).setCellValue(proposalUtil.getDDMMYYFormatDate(paymentObject.getCreatedDate().toString()));
			} else {
				logger.info("i value***** " + paymentObject.getUpdateDate().toString());
				dataRow.createCell(3).setCellValue(proposalUtil.getDDMMYYFormatDate(paymentObject.getUpdateDate().toString()));
			}
			dataRow.createCell(4).setCellValue(policyStatus);
			dataRow.createCell(5).setCellValue(proposerNumber);
			dataRow.createCell(6).setCellValue(policyNumber);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			logger.error("BancsReportUtil.createFlexiRow(), message :{} - strackTrace :{}",e.getMessage(),e.getStackTrace());
			e.printStackTrace();
		}
	}
}