package com.shi.purchase.bancs.proposalpdfcreation;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.aws.s3.AuthenticateS3;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.prosalreqestDto.AddOnProduct;
import com.shi.purchase.bancs.prosalreqestDto.Address;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.prosalreqestDto.ProductCodeUtil;
import com.shi.purchase.bancs.prosalreqestDto.ProposalAnswers;
import com.shi.purchase.bancs.prosalreqestDto.ProposerNominee;
import com.shi.purchase.bancs.prosalreqestDto.RestTemplateFileUpload;
import com.shi.purchase.bancs.prosalreqestDto.RiskInfo;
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
public class OtherProductsJasperPdfForm {

	private static final Logger logger = LoggerFactory.getLogger(OtherProductsJasperPdfForm.class);

	@Value("${aws.s3.web.bucket.name}")
	private String webBucketName;

	@Autowired
	private AuthenticateS3 authenticateS3;

	private ObjectMapper mapper = new ObjectMapper();

	@Autowired
	private ProposalUtil proposalUtil;

	@Autowired
	private RestTemplateFileUpload restTemplate;

	@Autowired
	private ProductCodeUtil productUtil;

	public String getProposalPDF(GenerateProposalEntity prosalEntity, ClientRequestRoot clientobject) throws IOException {
		
		logger.info("OtherProductsJasperPdfForm.getProposalPDF(), clientRequest :{}" + prosalEntity.getClientRequest());

		String base64String = null;

		
		try(ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

			Map<String, Object> parameters = new HashMap<String, Object>();

			parameters.put("Title", "STAR HEALTH AND ALLIED INSURANCE COMPANY LTD");
			
			if(BancsConstant.YNGSTAR1.equals(clientobject.getProductCode())) {
				
				parameters.put("policyname", "Young Star Insurance Policy-Revised");
				parameters.put("QuotId", "SHAHLIP25035V052425");
				parameters.put("sysid", "Unique Reference No. SHAI/PR0002");
			} else if(BancsConstant.YNGSTAR3.equals(clientobject.getProductCode())) {
				
				parameters.put("policyname", "Young Star Insurance Policy");
				parameters.put("QuotId", "SHAHLIP26043V062526");
				parameters.put("sysid", "Unique Reference No. SHAI/PR0049");
			} else if("MED-PRD-088".equals(clientobject.getProductCode()) || "HCMPIND4".equals(clientobject.getProductCode())) {
				
				parameters.put("policyname", "Star Comprehensive Insurance Policy-2024");
				parameters.put("QuotId", "SHAHLIP25037V082425");
				parameters.put("sysid", "Unique Reference No. SHAI/PR0001C");
			} else if("HCMPIND5".equals(clientobject.getProductCode())) { 
				
				parameters.put("policyname", "Star Comprehensive Insurance Policy");
				
				if((StringUtils.isNotBlank(clientobject.getObjPolicyEntryETT().getAddOnCvrSec1YN()) && "Y".equalsIgnoreCase(clientobject.getObjPolicyEntryETT().getAddOnCvrSec1YN())) || StringUtils.isNotBlank(clientobject.getObjPolicyEntryETT().getDeduction())) {
					
					parameters.put("QuotId", "UIN: SHAHLIP26044V092526/Star Extra Protect - Add on Cover UIN: SHAHLIA23061V012223");
				} else {
					
					parameters.put("QuotId", "SHAHLIP26044V092526");
				}				
				parameters.put("sysid", "Unique Reference No. SHAI/PR0001C");
			} else if ("HMCLIND5".equals(clientobject.getProductCode())) {
				
				parameters.put("policyname", "Medi classic Insurance Policy (Individual)-2024");
				parameters.put("QuotId", "SHAHLIP25038V082425");
				parameters.put("sysid", "Unique Reference No. SHAI/PR0001B");
			} else if ("MED-PRD-104".equals(clientobject.getProductCode()) || "HCRPIND1".equals(clientobject.getProductCode())) {
				
				parameters.put("policyname", "Star Cardiac Care Insurance Policy - Platinum");
				parameters.put("QuotId", "SHAHLIP22033V022122");
				parameters.put("sysid", "Unique Reference No. SHAI/PR0076");
			} else if ("HSCRIND4".equals(clientobject.getProductCode())) {
				
				parameters.put("policyname", "Star Senior Citizen Insurance Policy-2024");
				parameters.put("QuotId", "SHAHLIP25027V072425");
				parameters.put("sysid", "Unique Reference No. SHAI/PR0002");
			} else if(BancsConstant.HSCRIND5.equals(clientobject.getProductCode())) {
				
				parameters.put("policyname", "Senior Citizens Red Carpet Health Insurance Policy");
				parameters.put("QuotId", "SHAHLIP26041V082526");
				parameters.put("sysid", "Unique Reference No. SHAI/PR0001D");
			} else if ("DTP-PRD-003".equals(clientobject.getProductCode()) || "TDTRIND1".equals(clientobject.getProductCode())) { 
				
				parameters.put("policyname", "Star Domestic Travel Insurance Policy - Retail");
				parameters.put("QuotId", "SHATIDP23122V012223");
				parameters.put("sysid", "Unique Reference No. SHAI/PR0076");
			} else if ("MED-PRD-118".equals(clientobject.getProductCode()) || "HDIAFLT4".equals(clientobject.getProductCode())) {
				
				parameters.put("policyname", "Diabetes Safe Insurance Floater - 2022");
				parameters.put("QuotId", "SHAHLIP23081V082223");
				parameters.put("sysid", "Unique Reference No. SHAI/PR0009");
			} else if ("MED-PRD-117".equals(clientobject.getProductCode()) || "HDIAIND4".equals(clientobject.getProductCode())) {
				
				parameters.put("policyname", "Diabetes Safe Insurance Individual - 2022");
				parameters.put("QuotId", "SHAHLIP23081V082223");
				parameters.put("sysid", "Unique Reference No. SHAI/PR0009");
			} else if ("MED-PRD-044".equals(clientobject.getProductCode()) || "HGAIIND2".equals(clientobject.getProductCode())) {
				
				parameters.put("policyname", "Star Health Gain Insurance Policy");
				parameters.put("QuotId", "SHAHLIP21262V032021");
				parameters.put("sysid", "Unique Reference No. SHAI/PR0001B");
			} else if ("MED-PRD-083".equals(clientobject.getProductCode()) || "HASPSTD1".equals(clientobject.getProductCode())) {
				
				parameters.put("policyname", "Arogya Sanjeevani Policy, Star Health and Allied Insurance Co Ltd");
				parameters.put("QuotId", "SHAHLIP22027V032122");
				parameters.put("sysid", "Unique Reference No. SHAI/PR0052");
			} else if("MED-PRD-097".equals(clientobject.getProductCode()) || "HSSPIND4".equals(clientobject.getProductCode())) {
				
				parameters.put("policyname", "Super Surplus Insurance Policy");
				parameters.put("QuotId", "SHAHLIP22035V062122");
				parameters.put("sysid", "Unique Reference No. SHAI/PR0009");
			} else if("MED-PRD-098".equals(clientobject.getProductCode()) || "HSSPFLT4".equals(clientobject.getProductCode())) {
				
				parameters.put("policyname", "Star Super Surplus (Floater) Insurance Policy");
				parameters.put("QuotId", "SHAHLIP22034V062122");
				parameters.put("sysid", "Unique Reference No. SHAI/PR0009");
			} else if ("MED-PRD-108".equals(clientobject.getProductCode()) || "HWCISTD1".equals(clientobject.getProductCode())) {
				
				parameters.put("policyname", "Star Women Care Insurance Policy");
				parameters.put("QuotId", "SHAHLIP23132V022223");
				parameters.put("sysid", "Unique Reference No. SHAI/PR0069");
			} else if ("MED-PRD-076".equals(clientobject.getProductCode()) || "HCSHIND1".equals(clientobject.getProductCode())) {
				
				parameters.put("policyname", "Star Hospital Cash Insurance Policy");
				parameters.put("QuotId", "SHAHLIP20046V011920");
				parameters.put("sysid", "Unique Reference No. SHAI/PR0043");
			} else if ("MED-PRD-077".equals(clientobject.getProductCode()) || "OUTPIND1".equals(clientobject.getProductCode())) {
				
				parameters.put("policyname", "Star Outpatientcare Insurance Policy");
				parameters.put("QuotId", "SHAHLIP22231V012122");
				parameters.put("sysid", "Unique Reference No. SHAI/PR0047");
			} else if ("ACC-PRD-015".equals(clientobject.getProductCode()) || "AACCIND2".equals(clientobject.getProductCode())) {
				
				parameters.put("policyname", "Accident Care Individual Revised - 2015");
				parameters.put("QuotId", "IRDAI/HLT/SHAI/P-P/V.III/134/2017-18");
				parameters.put("sysid", "Unique Reference No. SHAI/PR0013");
			} else if ("ACC-PRD-020".equals(clientobject.getProductCode()) || "AACCFLT1".equals(clientobject.getProductCode())) {
				
				parameters.put("policyname", "Family Accident Care Insurance");
				parameters.put("QuotId", "SHAHLIP21042V012021");
				parameters.put("sysid", "Unique Reference No. SHAI/PR0013");
			} else if ("MED-PRD-119".equals(clientobject.getProductCode()) || "HFHOSTD6".equals(clientobject.getProductCode())) {
				
				parameters.put("policyname", "Family Health Optima Insurance Plan");
				parameters.put("QuotId", "SHAHLIP23164V072223");
				parameters.put("sysid", "Unique Reference No. SHAI/PR0002");
			} else if("MED-PRD-110".equals(clientobject.getProductCode()) || "HASISTD1".equals(clientobject.getProductCode())) {
				
				parameters.put("policyname", "Star Health Assure Insurance Policy");
				parameters.put("QuotId", "SHAHLIP23131V022223");
				parameters.put("sysid", "Unique Reference No. SHAI/PR0075");
			} else if ("MED-PRD-107".equals(clientobject.getProductCode()) || "HCIMIND1".equals(clientobject.getProductCode())) {
				
				parameters.put("policyname", "Star Critical Illness Multipay Insurance Policy");
				parameters.put("QuotId", "SHAHLIP22140V012122");
				parameters.put("sysid", "Unique Reference No. SHAI/PR0064");
			} else if ("MED-PRD-109".equals(clientobject.getProductCode()) || "HPRMSTD1".equals(clientobject.getProductCode())) {
				
				parameters.put("policyname", "Star Health Premier Insurance Policy");
				parameters.put("QuotId", "SHAHLIP22199V062122");
				parameters.put("sysid", "Unique Reference No. SHAI/PR0069");
			} else if ("HSHPSTD1".equals(clientobject.getProductCode()) || "MED-PRD-121".equals(clientobject.getProductCode())) {
				
				parameters.put("policyname", "Smart Health Pro");
				parameters.put("QuotId", "SHAHLIP23172V012223");
				parameters.put("sysid", "Unique Reference No. SHAI/PR0078");
			} else if ("HCRCIND3".equals(clientobject.getProductCode()) || "MED-PRD-063".equals(clientobject.getProductCode())) {
				
				parameters.put("policyname", "Star Cardiac Care Insurance Policy");
				parameters.put("QuotId", "SHAHLIP22032V052122");
				parameters.put("sysid", "Unique Reference No. SHAI/PR0009");
			}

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
			
			String occ = "";
			String occMessageCod = BancsConstant.OCCUPATION;
			String productCode = productUtil.getProductDetails(clientobject.getProductCode()).getProductId();
			if(prosalEntity.getSourceSystem().equalsIgnoreCase("STAR_RENEWAL") || "AACCIND2".equals(clientobject.getProductCode()))
			{
				occ = occupation;
			} 
			else
			{
				occ = proposalUtil.getOccupationCode(clientobject.getObjPolicyEntryETT().getProposerOccupation(),
					productCode, occMessageCod);
			}
			logger.info("is addon product**** "+prosalEntity.getLeadId()+"  "+clientobject.getObjPolicyEntryETT().getIsAddonProduct2());
			logger.info("proposal answer ***"+prosalEntity.getLeadId() +" "+clientobject.getProposalAnswers());					
			if("YES".equals(clientobject.getObjPolicyEntryETT().getIsAddonProduct2())) {
				ProposalAnswers proposalAnswer = mapper.readValue(clientobject.getProposalAnswers(), ProposalAnswers.class);
			parameters.put("occupation", proposalAnswer.getOccupation_label());
			} else if("AACCIND2".equals(clientobject.getProductCode())) {
				
				parameters.put("occupation", occupationMap.get(occ));	
			} else {
				parameters.put("occupation", occupatimap.get(occ));	
			}
			logger.info("OtherProductsJasperPdfForm.getProposalPDF(), occupation = " + occupation);

			parameters.put("nationality", isNull(clientobject.getObjPolicyEntryETT().getNationality()));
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

			parameters.put("AnnuIncome", clientobject.getObjPolicyEntryETT().getProposerAnnualIncome());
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
			
			if(BancsConstant.N.equalsIgnoreCase(clientobject.getObjPolicyEntryETT().getCkycYN())) {
				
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
				if(Objects.nonNull(clientobject.getObjPolicyEntryETT().getCkycDetails())
						&& Objects.nonNull(clientobject.getObjPolicyEntryETT().getCkycDetails().getRequestData()) && Objects.nonNull(clientobject.getObjPolicyEntryETT().getCkycDetails().getRequestData().getPermanentAddr())) {
					
					parameters.put("commAddr1", isNull(clientobject.getObjPolicyEntryETT().getCkycDetails().getRequestData().getPermanentAddr().getLine1()));
					parameters.put("commPincode", isNull(clientobject.getObjPolicyEntryETT().getCkycDetails().getRequestData().getPermanentAddr().getPincode()));
					parameters.put("commCityOrVillage", isNull(clientobject.getObjPolicyEntryETT().getCkycDetails().getRequestData().getPermanentAddr().getVtc()));
					parameters.put("mobileNumber", isNull(clientobject.getObjPolicyEntryETT().getMobileNo()));
					parameters.put("commDist", isNull(clientobject.getObjPolicyEntryETT().getCkycDetails().getRequestData().getPermanentAddr().getDistrict()));

					parameters.put("commAddr2", isNull(clientobject.getObjPolicyEntryETT().getCkycDetails().getRequestData().getPermanentAddr().getLine2()));
					parameters.put("commStateCode", isNull(clientobject.getObjPolicyEntryETT().getCkycDetails().getRequestData().getPermanentAddr().getState()));
					parameters.put("commArea", BancsConstant.EMPTY_STR);
					parameters.put("commSubDist", BancsConstant.EMPTY_STR);
				} else {
					
					parameters.put("commAddr1", BancsConstant.EMPTY_STR);
					parameters.put("commPincode", BancsConstant.EMPTY_STR);
					parameters.put("commCityOrVillage", BancsConstant.EMPTY_STR);
					parameters.put("mobileNumber", BancsConstant.EMPTY_STR);
					parameters.put("commDist", BancsConstant.EMPTY_STR);

					parameters.put("commAddr2", BancsConstant.EMPTY_STR);
					parameters.put("commStateCode", BancsConstant.EMPTY_STR);
					parameters.put("commArea", BancsConstant.EMPTY_STR);
					parameters.put("commSubDist", BancsConstant.EMPTY_STR);
				}				
			} else {
				
				// Residential Address
				if(StringUtils.isNotBlank(clientobject.getProposalAnswers())) {
					
					ProposalAnswers proposalAnswer = mapper.readValue(clientobject.getProposalAnswers(), ProposalAnswers.class);
					
					if(StringUtils.isNotBlank(proposalAnswer.getAddress())) {
						
						Address address = mapper.readValue(proposalAnswer.getAddress(), Address.class);
						
						parameters.put("Address1", StringUtils.isNotBlank(address.getAddress1()) ? address.getAddress1() : BancsConstant.EMPTY_STR);
						parameters.put("pincode", StringUtils.isNotBlank(address.getZipcode()) ? address.getZipcode() : BancsConstant.EMPTY_STR);
						parameters.put("cityorvillage", StringUtils.isNotBlank(address.getCity()) ? address.getCity() : BancsConstant.EMPTY_STR);
						parameters.put("mobileNumber", StringUtils.isNotBlank(clientobject.getObjPolicyEntryETT().getMobileNo()) ? clientobject.getObjPolicyEntryETT().getMobileNo() : BancsConstant.EMPTY_STR);
						parameters.put("distric", StringUtils.isNotBlank(address.getDistrict()) ? address.getDistrict() : BancsConstant.EMPTY_STR);

						parameters.put("AddressLine2", StringUtils.isNotBlank(address.getAddress2()) ? address.getAddress2() : BancsConstant.EMPTY_STR);
						parameters.put("StateCode", StringUtils.isNotBlank(address.getStateCode()) ? address.getStateCode() : BancsConstant.EMPTY_STR);
						parameters.put("Area", BancsConstant.EMPTY_STR);
						parameters.put("Email", BancsConstant.EMPTY_STR);
						parameters.put("subDistric", BancsConstant.EMPTY_STR);
					}
				}
				
				// Communication Address 
				parameters.put("commAddr1", isNull(clientobject.getObjPolicyEntryETT().getResiAddres1()));
				parameters.put("commPincode", isNull(clientobject.getObjPolicyEntryETT().getResiPinCode()));
				parameters.put("commCityOrVillage", isNull(clientobject.getObjPolicyEntryETT().getResiCity()));
				parameters.put("mobileNumber", isNull(clientobject.getObjPolicyEntryETT().getMobileNo()));
				parameters.put("commDist", isNull(clientobject.getObjPolicyEntryETT().getResiDistrict()));

				parameters.put("commAddr2", clientobject.getObjPolicyEntryETT().getResiAddres2());
				parameters.put("commStateCode", isNull(clientobject.getObjPolicyEntryETT().getResiState()));
				parameters.put("commArea", isNull(clientobject.getObjPolicyEntryETT().getResiArea()));
				parameters.put("commSubDist", isNull(clientobject.getObjPolicyEntryETT().getResiSubDistrict()));
			}

			ArrayList<ProposerNominee> propposeNomineList = clientobject.getObjPolicyEntryETT().getProposerNominee();
			List<Datasss> nomineDetails = new ArrayList<Datasss>();

			int i = 1;
			for (ProposerNominee proposerNominee : propposeNomineList) {
				Datasss nomineData = new Datasss();
				nomineData.setLeftlabel("<u>Nominee Details " + i + " :<u><br><br>");
				nomineData.setLeftparamValue(null);
				nomineData.setRightLable(null);
				nomineData.setRightLableValue(null);
				nomineDetails.add(nomineData);

				// this param will be print black color text
				Datasss nomineData1 = new Datasss();
				nomineData1.setLeftlabel("Nominee Name : ");
				nomineData1.setLeftparamValue(proposerNominee.getNomineeName());
				nomineData1.setRightLable("Nominee Age :");
				nomineData1.setRightLableValue(proposerNominee.getNomineeAge());
				nomineDetails.add(nomineData1);
				Datasss nomineData2 = new Datasss();

				nomineData2.setLeftlabel("Nominee Relation : ");
				String nomineeRelation= "";
				if(prosalEntity.getSourceSystem().equalsIgnoreCase("STAR_RENEWAL"))
				{
					nomineeRelation= proposerNominee.getNomineeRelationship();
				}
				else 
				{
					if("HSSSSTD1HCIMIND1".equals(clientobject.getObjPolicyEntryETT().getBaseProductcode())) {
						
						nomineeRelation=proposerNominee.getNomineeRelationship();
					} else {
						
						nomineeRelation=proposalUtil.getNonimiRelatoin(proposerNominee.getNomineeRelationship(), "");
					}
				}
				logger.info(prosalEntity.getLeadId()+ "other product Nominee Relation ****"+prosalEntity.getLeadId() +nomineeRelation);
				nomineData2.setLeftparamValue(getappointieeRelation(nomineeRelation));

				nomineData2.setRightLable("Nominee Claim % :");
				nomineData2.setRightLableValue(proposerNominee.getNomineePercentage());
				nomineDetails.add(nomineData2);

				// appointee details
				Datasss nomineDataAppointee = new Datasss();

				nomineDataAppointee.setLeftlabel("<u>Appointee Details " + i + ":<u><br><br>");
				nomineDataAppointee.setLeftparamValue(null);
				nomineDataAppointee.setRightLable(null);
				nomineDataAppointee.setRightLableValue(null);
				nomineDetails.add(nomineDataAppointee);

				// this param will be print black color text
				Datasss nomineDataAppointee1 = new Datasss();
				nomineDataAppointee1.setLeftlabel("Appointee Name :");
				nomineDataAppointee1.setLeftparamValue(proposerNominee.getAppointeeName());
				nomineDataAppointee1.setRightLable("Appointee Age:");
				nomineDataAppointee1.setRightLableValue(proposerNominee.getAppointeeAge());
				nomineDetails.add(nomineDataAppointee1);
				Datasss nomineDataAppointee2 = new Datasss();

				nomineDataAppointee2.setLeftlabel("AppointeeRelation:");
				
				String appointeeRelation="";
				
				if(prosalEntity.getSourceSystem().equalsIgnoreCase("STAR_RENEWAL")) {
					
					nomineeRelation= proposerNominee.getAppointeeRelationship();
				} else {
					
					if("HSSSSTD1HCIMIND1".equals(clientobject.getObjPolicyEntryETT().getBaseProductcode())) {
						
						appointeeRelation = getappointieeRelation(proposerNominee.getAppointeeRelationship());
					} else {
						
						appointeeRelation=proposalUtil.getAPPORelation(proposerNominee.getAppointeeRelationship(), null);
					}
				}
				logger.info(prosalEntity.getLeadId()+"other product appointeeRelation  ****"+appointeeRelation+prosalEntity.getLeadId());
				nomineDataAppointee2.setLeftparamValue(appointeeRelation);

				nomineDataAppointee2.setRightLable(null);
				nomineDataAppointee2.setRightLableValue(null);
				nomineDetails.add(nomineDataAppointee2);
				i++;

			}
			// Plan Details;

			Datasss PlanDetils = new Datasss();
			PlanDetils.setLeftlabel("<u>Plan Details :<u><br><br>");
			PlanDetils.setLeftparamValue(null);
			PlanDetils.setRightLable(null);
			PlanDetils.setRightLableValue(null);
			nomineDetails.add(PlanDetils);

			Datasss PlanDetils1 = new Datasss();
			PlanDetils1.setLeftlabel("Start Date :");
			PlanDetils1.setLeftparamValue(clientobject.getObjPolicyEntryETT().getPolFmDt());
			PlanDetils1.setRightLable("End Date :");
			PlanDetils1.setRightLableValue(clientobject.getObjPolicyEntryETT().getPolToDt());
			nomineDetails.add(PlanDetils1);

			Datasss PlanDetils3 = new Datasss();
			PlanDetils3.setLeftlabel("Policy Period :");
			if("TDTRIND1".equals(clientobject.getProductCode()) || "DTP-PRD-003".equals(clientobject.getProductCode())) {
				PlanDetils3.setLeftparamValue(clientobject.getObjPolicyEntryETT().getPeriod() + " days");
			} else {
				PlanDetils3.setLeftparamValue(clientobject.getObjPolicyEntryETT().getPeriod());
			}
			PlanDetils3.setRightLable("Scheme :");
			PlanDetils3.setRightLableValue(clientobject.getObjPolicyEntryETT().getScheme());
			nomineDetails.add(PlanDetils3);

			if (!("ACC-PRD-015".equals(clientobject.getProductCode()) || "AACCIND2".equals(clientobject.getProductCode()))) {
				Datasss PlanDetils4 = new Datasss();
				PlanDetils4.setLeftlabel("Sum Insured :");
				PlanDetils4.setLeftparamValue(clientobject.getObjPolicyEntryETT().getSumInsured());
				PlanDetils4.setRightLable("Installment Plan :");
				PlanDetils4.setRightLableValue(clientobject.getObjPolicyEntryETT().getInstallMethod());
				nomineDetails.add(PlanDetils4);
			}
			
			if("YNGSTAR2".equals(clientobject.getProductCode())) {
				Datasss PlanDetils5 = new Datasss();
				PlanDetils5.setLeftlabel("Section 1 :");
				PlanDetils5.setLeftparamValue(clientobject.getObjPolicyEntryETT().getAddOnCvrSec1YN());		
				nomineDetails.add(PlanDetils5);
			} else if("YNGSTAR3".equals(clientobject.getProductCode())) {

				Datasss PlanDetils5 = new Datasss();
				PlanDetils5.setLeftlabel("Do you want Young Star Extra Protect-Add on Cover :");
				PlanDetils5.setLeftparamValue("<br><br>" + ("Y".equalsIgnoreCase(clientobject.getObjPolicyEntryETT().getAddOnCvrSec1YN())  ? "Yes" : "No"));		
				nomineDetails.add(PlanDetils5);
			} else if ("HCMPIND4".equals(clientobject.getProductCode()) || "HCMPIND5".equals(clientobject.getProductCode())) {
				
				if(StringUtils.isNotBlank(clientobject.getObjPolicyEntryETT().getDeduction())) {
					
					Datasss PlanDetils5 = new Datasss();
					PlanDetils5.setLeftlabel("Section 2 :");
					PlanDetils5.setLeftparamValue("Yes");
					PlanDetils5.setRightLable("Aggregate Deductible :");
					PlanDetils5.setRightLableValue(clientobject.getObjPolicyEntryETT().getDeduction());
					nomineDetails.add(PlanDetils5);
				}
				
				if(StringUtils.isNotBlank(clientobject.getObjPolicyEntryETT().getAddOnCvrSec1YN()) && "Y".equalsIgnoreCase(clientobject.getObjPolicyEntryETT().getAddOnCvrSec1YN())) {
					
					Datasss PlanDetils6 = new Datasss();
					PlanDetils6.setLeftlabel("Section 1 :");
					PlanDetils6.setLeftparamValue("Yes");		
					nomineDetails.add(PlanDetils6);		
				}
			} else if("HMCLIND5".equals(clientobject.getProductCode())) {
				
				if(StringUtils.isNotBlank(clientobject.getObjPolicyEntryETT().getDeduction())) {
					
					Datasss PlanDetils5 = new Datasss();
					PlanDetils5.setLeftlabel("Section 2 :");
					PlanDetils5.setLeftparamValue("Yes");
					PlanDetils5.setRightLable("Deduction :");
					PlanDetils5.setRightLableValue(clientobject.getObjPolicyEntryETT().getDeduction());
					nomineDetails.add(PlanDetils5);
				}
				
				if(StringUtils.isNotBlank(clientobject.getObjPolicyEntryETT().getAddOnCvrSec1YN()) && "Y".equalsIgnoreCase(clientobject.getObjPolicyEntryETT().getAddOnCvrSec1YN())) {
					
					Datasss PlanDetils6 = new Datasss();
					PlanDetils6.setLeftlabel("Section 1 :");
					PlanDetils6.setLeftparamValue("Yes");		
					nomineDetails.add(PlanDetils6);		
				}
			} else if("HFHOSTD6".equals(clientobject.getProductCode()) || "MED-PRD-119".equals(clientobject.getProductCode())) {	
				
				if(StringUtils.isNotBlank(clientobject.getObjPolicyEntryETT().getDeduction())) {
					
					Datasss PlanDetils5 = new Datasss();
					PlanDetils5.setLeftlabel("Section 2 :");
					PlanDetils5.setLeftparamValue("Yes");
					PlanDetils5.setRightLable("Deduction :");
					PlanDetils5.setRightLableValue(clientobject.getObjPolicyEntryETT().getDeduction());
					nomineDetails.add(PlanDetils5);
				}
				
				if(StringUtils.isNotBlank(clientobject.getObjPolicyEntryETT().getAddOnCvrSec1YN()) && "Y".equalsIgnoreCase(clientobject.getObjPolicyEntryETT().getAddOnCvrSec1YN())) {
					
					Datasss PlanDetils6 = new Datasss();
					PlanDetils6.setLeftlabel("Section 1 :");
					PlanDetils6.setLeftparamValue("Yes");		
					nomineDetails.add(PlanDetils6);		
				}
			} else if ("HASISTD1".equals(clientobject.getProductCode()) || "MED-PRD-110".equals(clientobject.getProductCode())) {
				
				if(StringUtils.isNotBlank(clientobject.getObjPolicyEntryETT().getDeduction())) {
					
					Datasss PlanDetils5 = new Datasss();
					PlanDetils5.setLeftlabel("Aggregate Deductible :");
					PlanDetils5.setLeftparamValue(clientobject.getObjPolicyEntryETT().getDeduction());					
					nomineDetails.add(PlanDetils5);
				}
			}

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
			bankDetails1.setRightLableValue(typeOfAccount.get(clientobject.getObjPolicyEntryETT().getProposerBank().getAccountType().trim()));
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
			ArrayList<RiskInfo> riskInfo = clientobject.getObjPolicyEntryETT().getRiskInfo();
			int riskSerialNo = 1;
			for (RiskInfo riskInfoReq : riskInfo) {

				Datasss insureDetails = new Datasss();
				insureDetails.setLeftlabel("<u>Insured " + riskSerialNo + " :<u><br><br>");
				insureDetails.setLeftparamValue(null);
				insureDetails.setRightLable(null);
				insureDetails.setRightLableValue(null);
				nomineDetails.add(insureDetails);

				Datasss insureDetails1 = new Datasss();
				insureDetails1.setLeftlabel("Relationship with Proposer :<br><br>");
			//	insureDetails1.setLeftparamValue(riskInfoReq.getInsRelation());
//				System.out.println("riskInfoReq.getInsRelation(): "+riskInfoReq.getInsRelation());
				String relation = BancsConstant.EMPTY_STR;
				if("HSSSSTD1HCIMIND1".equals(clientobject.getObjPolicyEntryETT().getBaseProductcode())) {

					relation = riskInfoReq.getInsRelation();
				} else {
					
					relation = proposalUtil.getRelation(riskInfoReq.getInsRelation(), riskInfoReq.getInsGender());
				}
			
				insureDetails1.setLeftparamValue(getappointieeRelation(relation));
				insureDetails1.setRightLable("Date Of Birth : ");
				insureDetails1.setRightLableValue(riskInfoReq.getDateOfBirth());
				nomineDetails.add(insureDetails1);

				Datasss insureDetails2 = new Datasss();
				insureDetails2.setLeftlabel("Height :");
				insureDetails2.setLeftparamValue(StringUtils.isNotBlank(riskInfoReq.getHeight()) ? (riskInfoReq.getHeight() + " mts") : "0 mts");
				insureDetails2.setRightLable("Name :");
				insureDetails2.setRightLableValue(riskInfoReq.getInsuredName());
				nomineDetails.add(insureDetails2);

				Datasss insureDetails3 = new Datasss();
				insureDetails3.setLeftlabel("Occupation :");
				
				String riskInfoOccupation = "";
				if(prosalEntity.getSourceSystem().equalsIgnoreCase("STAR_RENEWAL") || "AACCIND2".equals(clientobject.getProductCode()))
				{
					riskInfoOccupation = riskInfoReq.getOccupation();
				}
				else
				{
					riskInfoOccupation = proposalUtil.getOccupationCode(riskInfoReq.getOccupation(), productCode, occMessageCod);
				}
				
				if("YES".equals(clientobject.getObjPolicyEntryETT().getIsAddonProduct2())) {
					ProposalAnswers proposalAnswer = mapper.readValue(clientobject.getProposalAnswers(), ProposalAnswers.class);
				insureDetails3.setLeftparamValue(proposalAnswer.getOccupation_label());
				} else if("AACCIND2".equals(clientobject.getProductCode())) {
					insureDetails3.setLeftparamValue(occupationMap.get(riskInfoOccupation));
				} else {
					insureDetails3.setLeftparamValue(occupatimap.get(riskInfoOccupation));	
				}
				
				insureDetails3.setRightLable("Gender :");
				insureDetails3.setRightLableValue(riskInfoReq.getInsGender());
				nomineDetails.add(insureDetails3);

				Datasss insureDetails4 = new Datasss();
				insureDetails4.setLeftlabel("Weight :");
				insureDetails4.setLeftparamValue(StringUtils.isNotBlank(riskInfoReq.getWeight()) ? (riskInfoReq.getWeight() + " kg") : "0 kg");
				insureDetails4.setRightLable("Engage Manual Labour :");
				insureDetails4.setRightLableValue("No");
				nomineDetails.add(insureDetails4);
				
				if ("ACC-PRD-015".equals(clientobject.getProductCode()) || "AACCIND2".equals(clientobject.getProductCode())) {
					
					Datasss insureDetails5 = new Datasss();
					insureDetails5.setLeftlabel("Plan :<br><br>");
					insureDetails5.setLeftparamValue("No");												
					insureDetails5.setRightLable("Monthly Gainful Income :<br><br>");
					insureDetails5.setRightLableValue(riskInfoReq.getPlan());				
					nomineDetails.add(insureDetails5);
					
					Datasss insureDetails8 = new Datasss();
					insureDetails8.setLeftlabel("Risk Group :<br><br>");
					insureDetails8.setLeftparamValue(riskInfoReq.getRiskGroup());												
					insureDetails8.setRightLable("Proof of Income :<br><br>");
					insureDetails8.setRightLableValue(riskInfoReq.getProofOfIncome().toString());				
					nomineDetails.add(insureDetails8);
					
					Datasss insureDetails9 = new Datasss();
					insureDetails9.setLeftlabel("Table A :<br><br>");
					if(StringUtils.isNotBlank(riskInfoReq.getTable1CoverSI())) {
						insureDetails9.setLeftparamValue(riskInfoReq.getTable1CoverSI());
					} else {
						insureDetails9.setLeftparamValue("0");
					}												
					insureDetails9.setRightLable("Table B :<br><br>");
					if (StringUtils.isNotBlank(riskInfoReq.getTable2CoverSI())) {
						insureDetails9.setRightLableValue(riskInfoReq.getTable2CoverSI());	
					} else {
						insureDetails9.setRightLableValue("0");
					}				
					nomineDetails.add(insureDetails9);
					
					Datasss insureDetails10 = new Datasss();
					insureDetails10.setLeftlabel("Table C :<br><br>");
					if (StringUtils.isNotBlank(riskInfoReq.getTable3CoverSI())) {
						insureDetails10.setLeftparamValue(riskInfoReq.getTable3CoverSI());
					} else {
						insureDetails10.setLeftparamValue("0");
					}															
					nomineDetails.add(insureDetails10);
					
					pdfUtil.addQuestionHeader(nomineDetails, "<u>Add On Cover :<u><br><br>");
					Datasss insureDetails11 = new Datasss();
					insureDetails11.setLeftlabel("Medical Expenses Extension :<br><br>");
					if(StringUtils.isNotBlank(clientobject.getObjPolicyEntryETT().getPaMedicalExtension()) && "Y".equalsIgnoreCase(clientobject.getObjPolicyEntryETT().getPaMedicalExtension().trim())) {
						insureDetails11.setLeftparamValue("Yes");	
					} else {
						insureDetails11.setLeftparamValue("No");
					}												
					insureDetails11.setRightLable("Home Convalescence :<br><br>");
					if(StringUtils.isNotBlank(clientobject.getObjPolicyEntryETT().getPaconvalescenceYN()) && "Y".equalsIgnoreCase(clientobject.getObjPolicyEntryETT().getPaconvalescenceYN().trim())) {
						insureDetails11.setRightLableValue("Yes");	
					} else {
						insureDetails11.setRightLableValue("No");
					}
					nomineDetails.add(insureDetails11);
					
					Datasss insureDetails12 = new Datasss();
					insureDetails12.setLeftlabel("Hospital Cash :<br><br>");
					if(StringUtils.isNotBlank(clientobject.getObjPolicyEntryETT().getPaHospitalCashCoverYN()) && "Y".equalsIgnoreCase(clientobject.getObjPolicyEntryETT().getPaHospitalCashCoverYN().trim())) {
						insureDetails12.setLeftparamValue("Yes");	
					} else {
						insureDetails12.setLeftparamValue("No");
					}
					insureDetails12.setRightLable("Winter Sports : <br><br>");
					insureDetails11.setRightLableValue("No");				
					nomineDetails.add(insureDetails12);
					
				} else {

					Datasss insureDetails5 = new Datasss();
					insureDetails5.setLeftlabel("Engage WinterSports :<br><br>");
					insureDetails5.setLeftparamValue("No");												
					insureDetails5.setRightLable("Plan :<br><br>");
					insureDetails5.setRightLableValue(riskInfoReq.getPlan());				
					nomineDetails.add(insureDetails5);
					
					if ("HMCLIND5".equals(clientobject.getProductCode())) {
						
						Datasss insureDetails7 = new Datasss();
						insureDetails7.setLeftlabel("Hospital Cash :<br><br>");
						if( StringUtils.isNotBlank(riskInfoReq.getHospitalCashYN()) && "Y".equalsIgnoreCase(riskInfoReq.getHospitalCashYN()) ) {
							insureDetails7.setLeftparamValue("Yes");
						} else {
							insureDetails7.setLeftparamValue("No");
						}
						insureDetails7.setRightLable("Patient Care :<br><br>");
						if( StringUtils.isNotBlank(riskInfoReq.getPatientCareYN()) && "Y".equalsIgnoreCase(riskInfoReq.getPatientCareYN()) ) {
							insureDetails7.setRightLableValue("Yes");
						} else {
							insureDetails7.setRightLableValue("No");
						}				
						nomineDetails.add(insureDetails7);
						
					} else if("HSCRIND4".equals(clientobject.getProductCode()) &&  StringUtils.isNotBlank(riskInfoReq.getAddDiscnt()) && "Y".equalsIgnoreCase(riskInfoReq.getAddDiscnt()) ) {
						
						Datasss insureDetails6 = new Datasss();
						insureDetails6.setLeftlabel("Health Discount :<br><br>");
						insureDetails6.setLeftparamValue("Yes");																					
						nomineDetails.add(insureDetails6);
					} else if (("HWCISTD1".equals(clientobject.getProductCode()) || "MED-PRD-108".equals(clientobject.getProductCode())) && "F".equalsIgnoreCase(riskInfoReq.getInsGender())) {
						
						Datasss insureDetails6 = new Datasss();
						insureDetails6.setLeftlabel("Do you want\r\nLumpsum coverage\r\n(Optional) :<br><br>");
						if(StringUtils.isNotBlank(riskInfoReq.getLumpSumSI())) {
							insureDetails6.setLeftparamValue("Yes");	
						} else {
							insureDetails6.setLeftparamValue("No");
						}
						if(StringUtils.isNotBlank(riskInfoReq.getLumpSumSI())) {
							insureDetails6.setRightLable("Lumpsum Coverage :<br><br>");
							insureDetails6.setRightLableValue(riskInfoReq.getLumpSumSI());
						}
						nomineDetails.add(insureDetails6);
					} else if ("MED-PRD-107".equals(clientobject.getProductCode()) || "HCIMIND1".equals(clientobject.getProductCode())) {
						
						Datasss insureDetails6 = new Datasss();
						insureDetails6.setLeftlabel("Annual Income :<br><br>");
						
						if("HSSSSTD1HCIMIND1".equals(clientobject.getObjPolicyEntryETT().getBaseProductcode()) && StringUtils.isNotBlank(clientobject.getObjPolicyEntryETT().getProposerAnnualIncome())) {
							
							insureDetails6.setLeftparamValue(clientobject.getObjPolicyEntryETT().getProposerAnnualIncome());	
						} else if(StringUtils.isNotBlank(riskInfoReq.getAnnualIncome())) {
							insureDetails6.setLeftparamValue(riskInfoReq.getAnnualIncome().trim());	
						} else {
							insureDetails6.setLeftparamValue("0");
						}
						insureDetails6.setRightLable("Sum Insured :<br><br>");						
						if(StringUtils.isNotBlank(riskInfoReq.getSumInsured())) {							
							insureDetails6.setRightLableValue(riskInfoReq.getSumInsured().trim());
						} else {
							insureDetails6.setRightLableValue("0");
						}
						nomineDetails.add(insureDetails6);
					}
				}
				
				if("DTP-PRD-003".equals(clientobject.getProductCode()) || "TDTRIND1".equals(clientobject.getProductCode())) {  // star domestic travel
					
					Datasss insureDetails6 = new Datasss();
					insureDetails6.setLeftlabel("Mode of Travel :<br><br>");
					insureDetails6.setLeftparamValue(getTravelMode(clientobject));												
					insureDetails6.setRightLable("Place of Origin :<br><br>");
					insureDetails6.setRightLableValue(riskInfoReq.getDeparturePlace());				
					nomineDetails.add(insureDetails6);
					
					Datasss insureDetails7 = new Datasss();
					insureDetails7.setLeftlabel("Place of Visit :<br><br>");
					insureDetails7.setLeftparamValue(riskInfoReq.getArrivalPlace());												
					insureDetails7.setRightLable("Number of days :<br><br>");
					insureDetails7.setRightLableValue(riskInfoReq.getDays());				
					nomineDetails.add(insureDetails7);
				} else {
				
					if (("MED-PRD-118".equals(clientobject.getProductCode()) || "HDIAFLT4".equals(clientobject.getProductCode())) || ("MED-PRD-117".equals(clientobject.getProductCode()) || "HDIAIND4".equals(clientobject.getProductCode()))) { //Diabetes Safe Insurance Floater || //Diabetes Safe Insurance Individual
						
						if(StringUtils.isNotBlank(riskInfoReq.getDiabeticType()) || StringUtils.isNotBlank(riskInfoReq.getDiabeticType()) || StringUtils.isNotBlank(riskInfoReq.getInsulin())) {
							
							pdfUtil.addQuestionHeader(nomineDetails, "<u>Details Of Diabetes Mellitus<u><br><br>");
							
							if( StringUtils.isNotBlank(riskInfoReq.getDiabeticType())) {
							
								pdfUtil.setOptionData(nomineDetails, "Are you suffering from diabetes mellitus?", riskInfoReq.getDiabeticType());
							}
							
							if( StringUtils.isNotBlank(riskInfoReq.getDiabeticsDuration())) {
								
								pdfUtil.setOptionData(nomineDetails, "How long are you suffering from diabetes mellitus ?", riskInfoReq.getDiabeticsDuration() );  //TODO
							}
							
							if( StringUtils.isNotBlank(riskInfoReq.getInsulin())) {
								
								pdfUtil.setOptionData(nomineDetails, "Are you on insulin?", riskInfoReq.getInsulin() ); 
							}
						}
						
						if(StringUtils.isNotBlank(riskInfoReq.getFastingBloodSugar()) || StringUtils.isNotBlank(riskInfoReq.getSerumCreatine()) || StringUtils.isNotBlank(riskInfoReq.getHBA1c())) {
					
							pdfUtil.addQuestionHeader(nomineDetails, "<u>Please enter The recent report findings against the questions given below<u><br><br>");
							
							if(StringUtils.isNotBlank(riskInfoReq.getFastingBloodSugar())) {
								
								pdfUtil.setOptionData(nomineDetails, "Fasting Blood Sugar", riskInfoReq.getFastingBloodSugar() );
							}
							
							if(StringUtils.isNotBlank(riskInfoReq.getSerumCreatine())) {
								
								pdfUtil.setOptionData(nomineDetails, "Serum Creatinine", riskInfoReq.getSerumCreatine() );
							}
							
							if(StringUtils.isNotBlank(riskInfoReq.getHBA1c())) {
							pdfUtil.setOptionData(nomineDetails, "HBA1C", riskInfoReq.getHBA1c() );
							}
						}
						
						if((StringUtils.isNotBlank(riskInfoReq.getEyeDisease())&& BancsConstant.YES.equalsIgnoreCase(riskInfoReq.getEyeDisease())) || (StringUtils.isNotBlank(riskInfoReq.getKidneyDisease())&& BancsConstant.YES.equalsIgnoreCase(riskInfoReq.getKidneyDisease()))
								|| (StringUtils.isNotBlank(riskInfoReq.getNonHealingWound()) && BancsConstant.YES.equalsIgnoreCase(riskInfoReq.getNonHealingWound()))) {
						
							pdfUtil.addQuestionHeader(nomineDetails, "<u>Have you taken or taking any treatment for<u><br><br>");
							
							if (StringUtils.isNotBlank(riskInfoReq.getEyeDisease())&& BancsConstant.YES.equalsIgnoreCase(riskInfoReq.getEyeDisease())) {
								
								pdfUtil.setOptionData(nomineDetails, "Any problems relating to eyes?", "Yes" );
							} else {
								
								pdfUtil.setOptionData(nomineDetails, "Any problems relating to eyes?", "NO" );
							}
							
							if (StringUtils.isNotBlank(riskInfoReq.getKidneyDisease())&& BancsConstant.YES.equalsIgnoreCase(riskInfoReq.getKidneyDisease())) {
								
								pdfUtil.setOptionData(nomineDetails, "Any problems relating to Kidneys?", "Yes" );
							} else {
								
								pdfUtil.setOptionData(nomineDetails, "Any problems relating to Kidneys?", "No" );
							}
							
							if (StringUtils.isNotBlank(riskInfoReq.getNonHealingWound()) && BancsConstant.YES.equalsIgnoreCase(riskInfoReq.getNonHealingWound())) {
								
								pdfUtil.setOptionData(nomineDetails, "Any non-healing wound anywhere in the body?", "Yes" );
							} else {
								
								pdfUtil.setOptionData(nomineDetails, "Any non-healing wound anywhere in the body?", "No" );
							}
						}
					}
				}
				
				pdfUtil.addQuestionHeader(nomineDetails, "<u>Health History<u><br><br>");
				
				if( "MED-PRD-104".equals(clientobject.getProductCode()) || "HCRPIND1".equals(clientobject.getProductCode()) ) { //Star Cardiac Care Insurance Policy - Platinum

					ProposalAnswers proposalAnswer = mapper.readValue(riskInfoReq.getProposalAnswers(), ProposalAnswers.class);
					
					if(Objects.nonNull(proposalAnswer) && StringUtils.isNotBlank(proposalAnswer.getInsHaveHealthHistory()) && "Yes".equals(proposalAnswer.getInsHaveHealthHistory())) {
										
						String str = "Has the person proposed for insurance undergone any surgery/PTCA/CABG/- Atrial Septal Defect Closure(ASD) /Ventricular Septal Defect Closure (VSD) /Patent Ductus Arteriosus (PDA) /RF Ablation /Conventional Angiogram";
					
						pdfUtil.setOptionData(nomineDetails, str, "Yes" );
					
						pdfUtil.setOptionData(nomineDetails, "Surgery Details :", (StringUtils.isNotBlank(proposalAnswer.getInsHealthDetails())) ? proposalAnswer.getInsHealthDetails() : "");
					
						pdfUtil.setOptionData(nomineDetails, "Surgery Date :", (StringUtils.isNotBlank(proposalAnswer.getInsSurgeryDate())) ? proposalAnswer.getInsSurgeryDate() : "");						
					} else {
						
						pdfUtil.setOptionData(nomineDetails, "Has the person proposed for insurance undergone any surgery/PTCA/CABG/- Atrial Septal Defect Closure(ASD) /Ventricular Septal Defect Closure (VSD) /Patent Ductus Arteriosus (PDA) /RF Ablation / Conventional Angiogram", "No" );
					}
					
					pdfUtil.setOptionData(nomineDetails, "Is the person proposed for insurance in good health (apart from cardiac ailments as disclosed)and free from physical and mental disease or infirmity. If not give details :", (StringUtils.isNotBlank(proposalAnswer.getInsHealthCondition()) && "No".equals(proposalAnswer.getInsHealthCondition())) ? proposalAnswer.getInsHealthConditionDetails() : "Yes");
				} else if ("HCRCIND3".equals(clientobject.getProductCode()) || "MED-PRD-063".equals(clientobject.getProductCode())) { //Star Cardiac Care - Normal
					
					ProposalAnswers proposalAnswer = mapper.readValue(riskInfoReq.getProposalAnswers(), ProposalAnswers.class);
					
					if(Objects.nonNull(proposalAnswer) && StringUtils.isNotBlank(proposalAnswer.getInsHaveHealthHistory()) && "Yes".equals(proposalAnswer.getInsHaveHealthHistory())) {
					
						String str = "Has the person proposed for insurance undergone any surgery/PTCA/CABG/- Atrial Septal Defect Closure(ASD) /Ventricular Septal Defect Closure (VSD) /Patent Ductus Arteriosus (PDA) /RF Ablation /Conventional Angiogram";
					
						pdfUtil.setOptionData(nomineDetails, str, "Yes" );				
					
						if(StringUtils.isNotBlank(riskInfoReq.getAsdYN()) && "Y".equalsIgnoreCase(riskInfoReq.getAsdYN())) {
					
							pdfUtil.setOptionData(nomineDetails, "ASD :", "Yes" );
						} else {
						
							pdfUtil.setOptionData(nomineDetails, "ASD :", "No" );
						}
				
						if (StringUtils.isNotBlank(riskInfoReq.getVsdYN()) && "Y".equalsIgnoreCase(riskInfoReq.getVsdYN())) {
						
							pdfUtil.setOptionData(nomineDetails, "VSD :", "Yes" );
						} else {
						
							pdfUtil.setOptionData(nomineDetails, "VSD :", "No" );
						}
					
						if (StringUtils.isNotBlank(riskInfoReq.getPdaYN()) && "Y".equalsIgnoreCase(riskInfoReq.getPdaYN())) {
						
							pdfUtil.setOptionData(nomineDetails, "PDA :", "Yes" );
						} else {
						
							pdfUtil.setOptionData(nomineDetails, "PDA :", "No" );
						}
					
						if (StringUtils.isNotBlank(riskInfoReq.getRfaYN()) && "Y".equalsIgnoreCase(riskInfoReq.getRfaYN())) {
						
							pdfUtil.setOptionData(nomineDetails, "RFA :", "Yes" );
						} else {
						
							pdfUtil.setOptionData(nomineDetails, "RFA :", "No" );
						}
					
						if (StringUtils.isNotBlank(riskInfoReq.getCaYN()) && "Y".equalsIgnoreCase(riskInfoReq.getCaYN())) {
						
							pdfUtil.setOptionData(nomineDetails, "CAG :", "Yes" );
						} else {
						
							pdfUtil.setOptionData(nomineDetails, "CAG :", "No" );
						}
						
						if(StringUtils.isNotBlank(riskInfoReq.getPtcaYN()) && "Y".equalsIgnoreCase(riskInfoReq.getPtcaYN())) {
							
							pdfUtil.setOptionData(nomineDetails, "PTCA :", "Yes" );
						} else {
						
							pdfUtil.setOptionData(nomineDetails, "PTCA :", "No" );
						}
						
						if(StringUtils.isNotBlank(riskInfoReq.getCabgYN()) && "Y".equalsIgnoreCase(riskInfoReq.getCabgYN())) {
							
							pdfUtil.setOptionData(nomineDetails, "CABG :", "Yes" );
						} else {
							
							pdfUtil.setOptionData(nomineDetails, "CABG :", "No" );
						}
						
						if(StringUtils.isNotBlank(riskInfoReq.getPtcaYN()) && "Y".equalsIgnoreCase(riskInfoReq.getPtcaYN())) {
							
							pdfUtil.setOptionData(nomineDetails, "PTCA Date Of Surgery :", riskInfoReq.getPtcaDate() );
						}
						
						if(StringUtils.isNotBlank(riskInfoReq.getCabgYN()) && "Y".equalsIgnoreCase(riskInfoReq.getCabgYN())) {
							
							pdfUtil.setOptionData(nomineDetails, "CABG Date Of Surgery :", riskInfoReq.getCabgDate() );
						}
					} else {
						
						String str = "Has the person proposed for insurance undergone any surgery/PTCA/CABG/- Atrial Septal Defect Closure(ASD) /Ventricular Septal Defect Closure (VSD) /Patent Ductus Arteriosus (PDA) /RF Ablation /Conventional Angiogram";
						
						pdfUtil.setOptionData(nomineDetails, str, "No" );
					}
					
					pdfUtil.setOptionData(nomineDetails, "Is the person proposed for insurance in good health (apart from cardiac ailments as disclosed)and free from physical and mental disease or infirmity. If not give details :", (StringUtils.isNotBlank(proposalAnswer.getInsHealthCondition()) && "No".equals(proposalAnswer.getInsHealthCondition())) ? proposalAnswer.getInsHealthConditionDetails() : "Yes");
				} else if ("MED-PRD-119".equals(clientobject.getProductCode()) || "HFHOSTD6".equals(clientobject.getProductCode())) {
					
					setFamilyHealthOptimaInsurance(pdfUtil, nomineDetails, riskInfoReq, clientobject.getProductCode());
				} else if ("MED-PRD-110".equals(clientobject.getProductCode()) || "HASISTD1".equals(clientobject.getProductCode())) {
					
					setStarHealthAssureInsurancePolicy(pdfUtil, nomineDetails, riskInfoReq, clientobject.getProductCode());
				} else if ("MED-PRD-107".equals(clientobject.getProductCode()) || "HCIMIND1".equals(clientobject.getProductCode())) {
					
					setStarCriticalIllnessMultipayInsurancePolicy(pdfUtil, nomineDetails, riskInfoReq, clientobject.getProductCode());
				} else if ("MED-PRD-088".equals(clientobject.getProductCode()) || "HCMPIND4".equals(clientobject.getProductCode()) || "HCMPIND5".equals(clientobject.getProductCode())) {
					
//					String pedNameport = proposalUtil.diseaseName(riskInfoReq.getPreExstDisease(), isPed(riskInfoReq), clientobject.getProductCode(), riskInfoReq);
					
					String pedNameport = proposalUtil.diseaseName(riskInfoReq.getPreExstDisease(), isPed(riskInfoReq));
					
					pdfUtil.setOptionData(nomineDetails, "Do you have any health problems?", StringUtils.isNotBlank(pedNameport) ? pedNameport : "" );
											
					pdfUtil.setOptionData(nomineDetails, "Buy Back PED Cover", StringUtils.isNotBlank( riskInfoReq.getBuyBackPedyn() ) ? riskInfoReq.getBuyBackPedyn() : "No" );
						
					pdfUtil.setOptionData(nomineDetails, "Personal Accident Cover", (riskInfoReq.getPaReqYN() == 1 ) ? "Yes" : "No" );
				} else if ( "HSHPSTD1".equals(clientobject.getProductCode()) || "MED-PRD-121".equals(clientobject.getProductCode())) {
					
					setSmartHealthPro(clientobject, pdfUtil, nomineDetails, riskInfoReq, clientobject.getProductCode());
				} else {
					
					String pedNameport = proposalUtil.diseaseName(riskInfoReq.getPreExstDisease(), isPed(riskInfoReq), clientobject.getProductCode(), riskInfoReq);
			
					pdfUtil.setOptionData(nomineDetails, "Do you have any health problems?", StringUtils.isNotBlank(pedNameport) ? pedNameport : "" );
				}	
				
				if(riskSerialNo == riskInfo.size()) {
					
					if("HSSSSTD1HCIMIND1".equals(clientobject.getObjPolicyEntryETT().getBaseProductcode())) {
					
						AddOnProduct addOnProduct = clientobject.getObjPolicyEntryETT().getAddOnProduct().get(0);
						
						Datasss underLine = new Datasss();
						// reflexQuestion.setMediQuestions("<u>Reflex Medical questions: <u><br><br>");
						underLine.setMediQuestions(null);
						underLine.setColorText(null);
						underLine.setLeftparamValue(null);
						underLine.setRightLable(null);
						underLine.setRightLableValue(null);
						underLine.setLine("Y");
						nomineDetails.add(underLine);
						Datasss totalAmountData = new Datasss();
						// reflexQuestion.setMediQuestions("<u>Reflex Medical questions: <u><br><br>");
						totalAmountData.setMediQuestions("Cover Description" + getSpace() + "Amount");
						totalAmountData.setColorText("Y");
						totalAmountData.setLeftparamValue(null);
						totalAmountData.setRightLable(null);
						totalAmountData.setRightLableValue(null);
						nomineDetails.add(totalAmountData);

						Datasss totalAmountData1 = new Datasss();

						String coreespreium = clientobject.getObjPolicyEntryETT().getGrossPremium();

						totalAmountData1.setMediQuestions(
								"<font color='#354BA0'>TOTAL PREMIUM &nbsp; &nbsp; &nbsp;</font>" + addOnProduct.getTotalPremium());
						totalAmountData1.setColorText("N");
						totalAmountData1.setLeftparamValue(null);
						totalAmountData1.setRightLable(null);
						totalAmountData1.setRightLableValue(null);
						nomineDetails.add(totalAmountData1);
						Datasss totalAmountData2 = new Datasss();
						totalAmountData2.setMediQuestions(
								"<font color='#354BA0'>GST &nbsp;  &nbsp; &nbsp; &nbsp;&nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; </font>"
										+ addOnProduct.getTotalGst());
						totalAmountData2.setColorText("N");
						totalAmountData2.setLeftparamValue(null);
						totalAmountData2.setRightLable(null);
						totalAmountData2.setRightLableValue(null);
						nomineDetails.add(totalAmountData2);

						Datasss totalAmountData3 = new Datasss();
						totalAmountData3.setMediQuestions(
								"<font color='#354BA0'>TOTAL AMOUNT &nbsp; &nbsp; &nbsp;</font>" + addOnProduct.getTotalAmount());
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
					} else {
						

						Datasss underLine = new Datasss();
						// reflexQuestion.setMediQuestions("<u>Reflex Medical questions: <u><br><br>");
						underLine.setMediQuestions(null);
						underLine.setColorText(null);
						underLine.setLeftparamValue(null);
						underLine.setRightLable(null);
						underLine.setRightLableValue(null);
						underLine.setLine("Y");
						nomineDetails.add(underLine);
						Datasss totalAmountData = new Datasss();
						// reflexQuestion.setMediQuestions("<u>Reflex Medical questions: <u><br><br>");
						totalAmountData.setMediQuestions("Cover Description" + getSpace() + "Amount");
						totalAmountData.setColorText("Y");
						totalAmountData.setLeftparamValue(null);
						totalAmountData.setRightLable(null);
						totalAmountData.setRightLableValue(null);
						nomineDetails.add(totalAmountData);

						Datasss totalAmountData1 = new Datasss();

						String coreespreium = clientobject.getObjPolicyEntryETT().getGrossPremium();

						totalAmountData1.setMediQuestions(
								"<font color='#354BA0'>TOTAL PREMIUM &nbsp; &nbsp; &nbsp;</font>" + coreespreium);
						totalAmountData1.setColorText("N");
						totalAmountData1.setLeftparamValue(null);
						totalAmountData1.setRightLable(null);
						totalAmountData1.setRightLableValue(null);
						nomineDetails.add(totalAmountData1);
						
//						Datasss totalAmountData2 = new Datasss();
//						String gst = clientobject.getObjPolicyEntryETT().getGst();
//						totalAmountData2.setMediQuestions(
//								"<font color='#354BA0'>GST &nbsp;  &nbsp; &nbsp; &nbsp;&nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; </font>"
//										+ gst);
//						totalAmountData2.setColorText("N");
//						totalAmountData2.setLeftparamValue(null);
//						totalAmountData2.setRightLable(null);
//						totalAmountData2.setRightLableValue(null);
//						nomineDetails.add(totalAmountData2);

						Datasss totalAmountData3 = new Datasss();
						String totalPreium = clientobject.getObjPolicyEntryETT().getTotalPremium();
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
			if("ACC-PRD-020".equals(clientobject.getProductCode()) || "AACCFLT1".equals(clientobject.getProductCode()) || "ACC-PRD-015".equals(clientobject.getProductCode()) || "AACCIND2".equals(clientobject.getProductCode())) {
				medicalDecalrations1.setMediQuestions(
						"I declare that none of the proposed insured members, including myself, have been diagnosed with or treated for any of the following: heart disease, stroke, cancer, neurological disorders (such as epilepsy or paralysis), chronic lung disease, kidney or liver diseases, severe mental health conditions, autoimmune disorders, HIV/AIDS, Genetic disorders, or any physical disability or chronic illness.I understand that if any proposed insured member has any of these diseases, the policy will be declined.");
			} else {
				medicalDecalrations1.setMediQuestions(
						"Have you or any member of your family proposed to be insured, suffered or are suffering from any\r\n"
							+ "disease/ailment/adverse medical condition of any kind especially Heart/Stroke/Cancer/Renal\r\n"
							+ "disorder/Alzheimer's disease/Parkinsons's disease");
			}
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

			parameters.put("StartDate", clientobject.getObjPolicyEntryETT().getPolFmDt());
			parameters.put("PolicyPeriod", clientobject.getObjPolicyEntryETT().getPeriod());
			parameters.put("sumInsured", isNull(clientobject.getObjPolicyEntryETT().getSumInsured()));
			parameters.put("EndDate", clientobject.getObjPolicyEntryETT().getPolToDt());
			parameters.put("Scheme", clientobject.getObjPolicyEntryETT().getScheme());
			parameters.put("InstallmentPlan", " ");

			parameters.put("AccNo", isNull(clientobject.getObjPolicyEntryETT().getProposerBank().getAccountNo()));
			parameters.put("bankname", isNull(clientobject.getObjPolicyEntryETT().getProposerBank().getBankName()));
			parameters.put("ifsc", isNull(clientobject.getObjPolicyEntryETT().getProposerBank().getIfscCode()));
			parameters.put("AccType", isNull(clientobject.getObjPolicyEntryETT().getProposerBank().getAccountType()));
			parameters.put("BankBranch",
					isNull(clientobject.getObjPolicyEntryETT().getProposerBank().getBankBranchName()));

			JRBeanCollectionDataSource declationQuestions = new JRBeanCollectionDataSource(QuestionList.getQuestion());
			parameters.put("DeclartionCovers", declationQuestions);
			
			InputStream reportStream = Thread.currentThread().getContextClassLoader().getResourceAsStream("OtherProducts.jrxml");
			
			JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);

			JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, new JREmptyDataSource());

			JasperExportManager.exportReportToPdfStream(jasperPrint, outputStream);

			byte[] pdfBytes = outputStream.toByteArray();
			base64String = Base64.encodeBase64String(pdfBytes);
			String filename = BancsConstant.EMPTY_STR;
			String fileName = "";
			if("MED-PRD-098".equals(clientobject.getProductCode()) || "HSSPFLT4".equals(clientobject.getProductCode())) {
				
				filename = clientobject.getLeadId() + "_p-Super Surplus Floater.pdf";
			} else {
			
				filename = clientobject.getLeadId() + "_p-"+prosalEntity.getProductDesc()+".pdf";
			}
			
			if(prosalEntity.getSourceSystem().equalsIgnoreCase("STAR_RENEWAL")){
				fileName = "/renewalAddOnProposal/" + clientobject.getLeadId() + "_p-renewalAddOn.pdf";
			}
			else {
				fileName = "/purchaseAddOn/" + clientobject.getLeadId() + "_p-purchaseAddOn.pdf";
			}

			logger.info("OtherProductsJasperPdfForm.getProposalPDF(), leadId :{} - fileName :{}",clientobject.getLeadId(),fileName);
			
			uploadFileTos3bucket(new ByteArrayInputStream(outputStream.toByteArray()), fileName);

			if (prosalEntity != null && StringUtils.isNotBlank(prosalEntity.getProposalNumber())) {
				restTemplate.fileUploadUtilproposal(base64String, filename, prosalEntity);
			}
			

//			JasperExportManager.exportReportToPdfFile(jasperPrint, "D:\\purchaseAddOn\\" + "sss2.pdf");
//			JasperExportManager.exportReportToPdfFile(jasperPrint, "D://" + fileName);

		} catch (Exception e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		} finally {
			logger.info("PDF generated successfully");
		}

		return base64String;

	}

	private void uploadFileTos3bucket(InputStream inputStream, String filePath) {

		logger.info(
				"OtherProductsJasperPdfForm.uploadFileTos3bucket(), inputStream :{} - filePath:{} - webBucketName:{}",
				inputStream, filePath, webBucketName);
		try {
			S3Client s3Client = authenticateS3.s3Config();
			PutObjectRequest putObjectRequest = PutObjectRequest.builder().bucket(webBucketName).key(filePath)
					.contentType(MediaType.APPLICATION_PDF_VALUE).build();
			s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(inputStream, inputStream.available()));
			URL objectUrl = s3Client.utilities().getUrl(builder -> builder.bucket(webBucketName).key(filePath).build());
			logger.info(
					"OtherProductsJasperPdfForm.uploadFileTos3bucket(), File uploaded successful on S3 : filePath : {} - objectUrl : {}",
					filePath, objectUrl.toString());
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

//
	public String isNull(String str) {

		if (StringUtils.isNotEmpty(str)) {
			return str;

		}
		if ("null".equals(str)) {
			return " ";
		}

		return " ";
	}

	public String getAbsolutePath(String fileName) {

		// Resource resource = new ClassPathResource(fileName);
		// ClassPathResource resource = new ClassPathResource(fileName);
		// File file = null;
		String filePath = null;
		try {
			// file = resource.getFile();
			// filePath = file.getAbsolutePath();
			// filePath = new String(Files.readAllBytes(Paths.get(resource.getURI())));
			// filePath= readFolderFromJar(fileName);
			String rootDirectory = System.getProperty("user.dir");

			logger.info("file pathsssss *****" + filePath);
			System.out.println("rootDirectory***" + rootDirectory);

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return filePath;

	}

	public static Map<String, String> answerMap = new HashMap<String, String>() {
		{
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

	private String getTravelMode(ClientRequestRoot root) {
		String tripMode = root.getObjPolicyEntryETT().getTravelMode();
		if (StringUtils.isNotBlank(tripMode) && tripMode.equalsIgnoreCase("Road")) {
			return "Road (Common Carrier)";
		}
		if (StringUtils.isNotBlank(tripMode)
				&& (tripMode.equalsIgnoreCase("Multimode") || tripMode.startsWith("Multimode"))) {
			return "Multi Mode";
		}
		if (StringUtils.isNotBlank(tripMode) && (tripMode.equalsIgnoreCase("Rail") || tripMode.startsWith("Rail"))) {
			return "Rail";
		}
		if (StringUtils.isNotBlank(tripMode) && (tripMode.equalsIgnoreCase("Air") || tripMode.startsWith("Air"))) {
			return "Air";
		}

		return "";
	}

	private String QuestionAnswer(String str) {
		if ("Yes".equalsIgnoreCase(str) || "Y".equals(str)) {
			return "Yes";
		}
		if ("No".equals(str) || "N".equals(str)) {
			return "No";
		}

		if (!StringUtils.isEmpty(str)) {

			String answer = answerMap.get(str.trim());
			logger.info("answer is ****" + str);
			if (StringUtils.isEmpty(answer)) {
				return "";
			} else {
				return answer;
			}
		} else {
			return "";
		}

	}

	private void setFamilyHealthOptimaInsurance(PDFUtil pdfUtil, List<Datasss> nomineDetails, RiskInfo riskInfoReq,
			String productCode) {

		String pedNameport = proposalUtil.diseaseName(riskInfoReq.getPreExstDisease(), isPed(riskInfoReq), productCode,
				riskInfoReq);

		pdfUtil.setOptionData(nomineDetails, "Do you have any health problems?",
				StringUtils.isNotBlank(pedNameport) ? pedNameport : "");

		pdfUtil.addQuestionHeader(nomineDetails, "<u>ACTIVITY RELATED QUESTIONS<u><br><br>");

		pdfUtil.setOptionData(nomineDetails,
				"How many days in a week you do physical exercise for at least 20 minutes?",
				riskInfoReq.getHlthInfo().getDaysOfExerciseInWeek());

		pdfUtil.setOptionData(nomineDetails, "How many hours do you sleep at night on daily basis ?",
				riskInfoReq.getHlthInfo().getHoursOfSleepPerDay());

		pdfUtil.setOptionData(nomineDetails, "Do you walk at least half an hour daily ?",
				riskInfoReq.getHlthInfo().getWalkAtleastHalfAnHourPerDay());

		pdfUtil.addQuestionHeader(nomineDetails, "<u>LIFE STYLE RELATED QUESTIONS<u><br><br>");

		pdfUtil.setOptionData(nomineDetails, "Are you able to spend quality time with your family on daily basis ?",
				riskInfoReq.getHlthInfo().getAbleToSpendTimeWithFamily());

		pdfUtil.setOptionData(nomineDetails, "How often do you feel stressed out due to work pressure ?",
				riskInfoReq.getHlthInfo().getFeelStressedDueToWorkPressure());

		pdfUtil.addQuestionHeader(nomineDetails, "<u>NUTRITION RELATED QUESTIONS<u><br><br>");

		pdfUtil.setOptionData(nomineDetails, "How many glasses of water do you drink on daily basis ?",
				riskInfoReq.getHlthInfo().getGlassesOfWaterPerDay());

		pdfUtil.setOptionData(nomineDetails,
				"Do you eat protein (Green vegetable (or) Dairy Products, Chicken, Pulses, Eggs) two or more times a \r\n week ?",
				riskInfoReq.getHlthInfo().getEatProteanTwoOrMoreAWeek());
	}

	private void setStarHealthAssureInsurancePolicy(PDFUtil pdfUtil, List<Datasss> nomineDetails, RiskInfo riskInfoReq,
			String productCode) throws JsonMappingException, JsonProcessingException {

		String pedNameport = proposalUtil.diseaseName(riskInfoReq.getPreExstDisease(), isPed(riskInfoReq), productCode,
				riskInfoReq);

		pdfUtil.setOptionData(nomineDetails, "Do you have any health problems?",
				StringUtils.isNotBlank(pedNameport) ? pedNameport : "");

		if (StringUtils.isNotBlank(riskInfoReq.getProposalAnswers())) {

			ProposalAnswers proposalAnswer = mapper.readValue(riskInfoReq.getProposalAnswers(), ProposalAnswers.class);

			pdfUtil.setOptionData(nomineDetails,
					"Is the person proposed for insurance in good health free from physical and mental disease or infirmity? If not give details",
					(StringUtils.isNotBlank(proposalAnswer.getInsPhysicalHealth())
							&& "No".equals(proposalAnswer.getInsPhysicalHealth()))
									? proposalAnswer.getInsPhysicalHealthSinceWhen()
									: "Yes");

			pdfUtil.setOptionData(nomineDetails,
					"Has the person proposed for insurance consulted / diagnosed / taken treatment / been admitted for any illness/injury. If yes give details",
					(StringUtils.isNotBlank(proposalAnswer.getInsIllnesscondition())
							&& "Yes".equals(proposalAnswer.getInsIllnesscondition()))
									? proposalAnswer.getInsIllnessconditionSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails,
					"Does the person proposed for insurance have any complications during /following birth. If yes, please submit all necessary documents",
					proposalAnswer.getInsBirthComplications());

			pdfUtil.addQuestionHeader(nomineDetails,
					"<u>Has the person proposed for insurance ever suffered or suffering from any of the following <u><br><br>");

			pdfUtil.setOptionData(nomineDetails, "Diabetes Mellitus",
					(StringUtils.isNotBlank(proposalAnswer.getInsDiabetesMellitus())
							&& "Yes".equals(proposalAnswer.getInsDiabetesMellitus()))
									? proposalAnswer.getInsDiabetesMellitusSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails, "High BP, Cholesterol",
					(StringUtils.isNotBlank(proposalAnswer.getInsBPCholestrol())
							&& "Yes".equals(proposalAnswer.getInsBPCholestrol()))
									? proposalAnswer.getInsBPCholestrolSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails, "Heart disease",
					(StringUtils.isNotBlank(proposalAnswer.getInsHeartDisease())
							&& "Yes".equals(proposalAnswer.getInsHeartDisease()))
									? proposalAnswer.getInsHeartDiseaseSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails,
					"Stroke, epilepsy, fainting attack, chronic head ache,Parkinson's disease, Alzheimer's disease",
					(StringUtils.isNotBlank(proposalAnswer.getInsStrokeDisease())
							&& "Yes".equals(proposalAnswer.getInsStrokeDisease()))
									? proposalAnswer.getInsStrokeDiseaseSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails, "Tuberculosis, asthma, other respiratory infections",
					(StringUtils.isNotBlank(proposalAnswer.getInsRespiratoryDisease())
							&& "Yes".equals(proposalAnswer.getInsRespiratoryDisease()))
									? proposalAnswer.getInsRespiratoryDiseaseSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails,
					"Disease of bones/joints, slipped disc, spinal disorder,injury to ligaments",
					(StringUtils.isNotBlank(proposalAnswer.getInsinjuryLigaments())
							&& "Yes".equals(proposalAnswer.getInsinjuryLigaments()))
									? proposalAnswer.getInsinjuryLigamentsSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails, "Cancer, pre cancerous lesions",
					(StringUtils.isNotBlank(proposalAnswer.getInsCancerDisease())
							&& "Yes".equals(proposalAnswer.getInsCancerDisease()))
									? proposalAnswer.getInsCancerDiseaseSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails,
					"Gynecological disorder such as DUB, fibroid uterus,ovarian cyst- or have undergone caesarian/hysterectomy",
					(StringUtils.isNotBlank(proposalAnswer.getInsGynecologicalDisease())
							&& "Yes".equals(proposalAnswer.getInsGynecologicalDisease()))
									? proposalAnswer.getInsGynecologicalDiseaseSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails,
					"Treatment for sub fertility or has been advised for?(answer if applicable)",
					(StringUtils.isNotBlank(proposalAnswer.getInsFertilityDisease())
							&& "Yes".equals(proposalAnswer.getInsFertilityDisease()))
									? proposalAnswer.getInsFertilitySinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails,
					"Disease of stomach, intestine , liver, gallbladder/pancreas, kidney, urinary bladder, urinary tractdiseases",
					(StringUtils.isNotBlank(proposalAnswer.getInsStomachDisease())
							&& "Yes".equals(proposalAnswer.getInsStomachDisease()))
									? proposalAnswer.getInsStomachSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails, "Disease of prostrate / fistula / piles / genital disease",
					(StringUtils.isNotBlank(proposalAnswer.getInsProstateDisease())
							&& "Yes".equals(proposalAnswer.getInsProstateDisease()))
									? proposalAnswer.getInsProstateSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails, "Cataract and other diseases of the eye and ENTdisease",
					(StringUtils.isNotBlank(proposalAnswer.getInsEyeDisease())
							&& "Yes".equals(proposalAnswer.getInsEyeDisease())) ? proposalAnswer.getInsEyeSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails, "Any other problem please specify",
					(StringUtils.isNotBlank(proposalAnswer.getInsAnyOtherProblem())
							&& "Yes".equals(proposalAnswer.getInsAnyOtherProblem()))
									? proposalAnswer.getInsanyotherProblemSinceWhen()
									: "No");

			pdfUtil.addQuestionHeader(nomineDetails, "<u>Has the person/s proposed for insurance<u><br><br>");

			pdfUtil.setOptionData(nomineDetails, "Undergone any medical test?",
					(StringUtils.isNotBlank(proposalAnswer.getInsMedicalTest())
							&& "Yes".equals(proposalAnswer.getInsMedicalTest()))
									? proposalAnswer.getInsmedicineDetails()
									: "No");

			pdfUtil.setOptionData(nomineDetails, "Been advised for any surgery/treatment?",
					(StringUtils.isNotBlank(proposalAnswer.getInsNewSurgeryDetails())
							&& "Yes".equals(proposalAnswer.getInsNewSurgeryDetails()))
									? proposalAnswer.getInsSurgeryDetailsSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails,
					"Received/receiving any payment for anydisability/injury/illness/diseases",
					(StringUtils.isNotBlank(proposalAnswer.getInsDiseasePaymentDetails())
							&& "Yes".equals(proposalAnswer.getInsDiseasePaymentDetails()))
									? proposalAnswer.getInsDiseasePaymentDetailsSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails, "Prescribed any medicines?",
					(StringUtils.isNotBlank(proposalAnswer.getInsPrescribedMedicine())
							&& "Yes".equals(proposalAnswer.getInsPrescribedMedicine()))
									? proposalAnswer.getInsPrescribedMedicineSinceWhen()
									: "No");

			pdfUtil.addQuestionHeader(nomineDetails, "<u>Does the person proposed for insurance<u><br><br>");

			pdfUtil.setOptionData(nomineDetails, "Chew Tobacco",
					(StringUtils.isNotBlank(proposalAnswer.getInstobocco())
							&& "Yes".equals(proposalAnswer.getInstobocco())) ? proposalAnswer.getInstoboccoSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails, "Smoke",
					(StringUtils.isNotBlank(proposalAnswer.getInssmoke()) && "Yes".equals(proposalAnswer.getInssmoke()))
							? proposalAnswer.getInssmokeSinceWhen()
							: "No");

			pdfUtil.setOptionData(nomineDetails, "Consume Alcohol",
					(StringUtils.isNotBlank(proposalAnswer.getInsalcohol())
							&& "Yes".equals(proposalAnswer.getInsalcohol())) ? proposalAnswer.getInsalcoholSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails, "Is the person proposed for insurance positive for HIV ?",
					(StringUtils.isNotBlank(proposalAnswer.getInshivCondition())
							&& "Yes".equals(proposalAnswer.getInshivCondition()))
									? proposalAnswer.getInshivConditionDetails()
									: "No");
		}
	}

	private void setStarCriticalIllnessMultipayInsurancePolicy(PDFUtil pdfUtil, List<Datasss> nomineDetails,
			RiskInfo riskInfoReq, String productCode) throws JsonMappingException, JsonProcessingException {

		ProposalAnswers proposalAnswer = mapper.readValue(riskInfoReq.getProposalAnswers(), ProposalAnswers.class);

		if (Objects.nonNull(proposalAnswer)
				&& ("M".equals(riskInfoReq.getInsGender()) && "No".equals(proposalAnswer.getInshealthHistory()))
				|| ("F".equals(riskInfoReq.getInsGender())
						&& "No".equals(proposalAnswer.getInsfemalehealthHistory()))) {

			pdfUtil.setOptionData(nomineDetails,
					"Is the person proposed for insurance in good health free from physical and mental disease or infirmity? If not give details",
					StringUtils.isNotBlank(proposalAnswer.getInsgoodHealthtext())
							? proposalAnswer.getInsgoodHealthtext()
							: "");

			pdfUtil.addQuestionHeader(nomineDetails, "<u>PRE EXISTING DISEASE DETAILS<u><br><br>");

			pdfUtil.setOptionData(nomineDetails,
					"Diabetes/high blood sugar/sugar in urine, High blood pressure/hypertension, Thyroid disorder?",
					(StringUtils.isNotBlank(proposalAnswer.getSugarCondition())
							&& "Yes".equals(proposalAnswer.getSugarCondition()))
									? proposalAnswer.getSugarConditionDetails()
									: "No");

			pdfUtil.setOptionData(nomineDetails,
					"Heart and Circulatory Conditions/Disorders: chest pain, angina, high cholesterol/lipids, palpitations, congestive heart failure, coronary heart disease, heart attack, bypass surgery/angioplasty, valve disorder/replacement, pacemaker insertion, rheumatic fever, congenital heart condition, conduction abnormalities, varicose venis, thrombosis, blood disorders etc",
					(StringUtils.isNotBlank(proposalAnswer.getHeartCondition())
							&& "Yes".equals(proposalAnswer.getHeartCondition()))
									? proposalAnswer.getHeartConditionDetails()
									: "No");

			pdfUtil.setOptionData(nomineDetails,
					"Brain/Nervous System/Psychiatric Conditions/Disorders: Loss of consciousness, fainting, dizziness, numbness/tingling, weakness, paralysis, head injury, stroke, migraine headaches or chronic severe headaches, sleep apnea, multiple sclerosis, seizures/epilepsy or any other brain/nervous system Disease, Mental/Psychiatric disorder, disability or unable to perform day to day activities?",
					(StringUtils.isNotBlank(proposalAnswer.getBrainCondition())
							&& "Yes".equals(proposalAnswer.getBrainCondition()))
									? proposalAnswer.getBrainConditionDetails()
									: "No");

			pdfUtil.setOptionData(nomineDetails, "Cancer/Tumor: Benign or Malignant tumor, Any growth/cyst, any cancer",
					(StringUtils.isNotBlank(proposalAnswer.getCancerCondition())
							&& "Yes".equals(proposalAnswer.getCancerCondition()))
									? proposalAnswer.getCancerConditionDetails()
									: "No");

			pdfUtil.setOptionData(nomineDetails,
					"Respiratory Conditions/Disorders: Shortness/difficulty of breath, Tuberculosis, Asthma, Bronchitis, Chronic Obstructive Pulmonary Disease COPD, Chronic cough, coughing of blood, etc or any other lung/respiratory disorder/impairment of lung function",
					(StringUtils.isNotBlank(proposalAnswer.getRespiratoryCondition())
							&& "Yes".equals(proposalAnswer.getRespiratoryCondition()))
									? proposalAnswer.getRespiratoryConditionDetails()
									: "No");

			pdfUtil.setOptionData(nomineDetails,
					"Urinary Conditions/Disorders: Renal Failure/Chronic renal disorder, Renal Transplant, Congenital disorders of renal system, End Stage Renal Disorder, Proteinuria",
					(StringUtils.isNotBlank(proposalAnswer.getUrinaryCondition())
							&& "Yes".equals(proposalAnswer.getUrinaryCondition()))
									? proposalAnswer.getUrinaryConditionDetails()
									: "No");

			pdfUtil.setOptionData(nomineDetails,
					"Digestive Conditions/Disorders: Jaundice, chronic diarrhea, intestinal bleeding/problems/polyps, diseases of the pancreas, liver or gall bladder, hepatitis A/B/C/other, jaundice, Cirrhosis, inflammatory Bowel Disease unexplained weight loss or gain, eating disorder or any other gastro intestinal condition",
					(StringUtils.isNotBlank(proposalAnswer.getDigestiveCondition())
							&& "Yes".equals(proposalAnswer.getDigestiveCondition()))
									? proposalAnswer.getDigestiveConditionDetails()
									: "No");

			pdfUtil.setOptionData(nomineDetails,
					"Autoimmune Disease (Rheumatoid Arthritis/SLE/Ankylosing Spondylitis etc.) or Genetic Disorder",
					(StringUtils.isNotBlank(proposalAnswer.getAutoImmuneCondition())
							&& "Yes".equals(proposalAnswer.getAutoImmuneCondition()))
									? proposalAnswer.getAutoImmuneConditionDetails()
									: "No");

			pdfUtil.setOptionData(nomineDetails, "Chew tobacco. If yes, since when",
					(StringUtils.isNotBlank(proposalAnswer.getTobocco()) && "Yes".equals(proposalAnswer.getTobocco()))
							? proposalAnswer.getToboccoSinceWhen()
							: "No");

			pdfUtil.setOptionData(nomineDetails, "Smoke. If yes, since when",
					(StringUtils.isNotBlank(proposalAnswer.getSmoke()) && "Yes".equals(proposalAnswer.getSmoke()))
							? proposalAnswer.getSmokeSinceWhen()
							: "No");

			pdfUtil.setOptionData(nomineDetails, "Consume Alcohol. if yes, since when",
					(StringUtils.isNotBlank(proposalAnswer.getAlcohol()) && "Yes".equals(proposalAnswer.getAlcohol()))
							? proposalAnswer.getAlcoholSinceWhen()
							: "No");

			pdfUtil.addQuestionHeader(nomineDetails, "<u>MEDICAL DECLARATION<u><br><br>");

			pdfUtil.setOptionData(nomineDetails,
					"Has any application for insurance on proposed life been postponed, declined,rejected, accepted with special terms or accepted with extra premium?",
					(StringUtils.isNotBlank(proposalAnswer.getApplicationCondition())
							&& "Yes".equals(proposalAnswer.getApplicationCondition()))
									? proposalAnswer.getApplicationConditionDetails()
									: "No");

			pdfUtil.setOptionData(nomineDetails,
					"Please provide details, if any, regarding occupation or business, which may render you to susceptible to injury or illness. (e.g. exposure to chemical substance/hazardous materia/harmful dust or gases/explosives/working at heights/handling heavy machinery etc.)? or Does the person proposed for insurance take part in any hobbies/activities that could be considered dangerous in any way? E.g. aviation (other than as a farepaying passenger), mountainerring, deep sea diving or any form of racing?",
					(StringUtils.isNotBlank(proposalAnswer.getOccupationCondition())
							&& "Yes".equals(proposalAnswer.getOccupationCondition()))
									? proposalAnswer.getOccupationConditionDetails()
									: "No");

			pdfUtil.setOptionData(nomineDetails,
					"Is the person proposed for insurance undergone or recommended to undergo any hospitalization, operation/sugery or any other investigations (excluding check ups for employment/insurance/foreign visit)?",
					(StringUtils.isNotBlank(proposalAnswer.getInvestigationCondition())
							&& "Yes".equals(proposalAnswer.getInvestigationCondition()))
									? proposalAnswer.getInvestigationConditionDetails()
									: "No");

			pdfUtil.setOptionData(nomineDetails,
					"Has the person proposed for insurance ever been tested positive for HIV/AIDS or been tested/treated for other sexually transmitted disease or awaiting the results of such a test?",
					(StringUtils.isNotBlank(proposalAnswer.getProposerhivCondition())
							&& "Yes".equals(proposalAnswer.getProposerhivCondition()))
									? proposalAnswer.getProposerhivConditionDetails()
									: "No");

			pdfUtil.setOptionData(nomineDetails,
					"Are any of your family members suffering from/have suffered from/have died of Heart Disease or High Blood Pressure or Stroke or Diabetes or Kidney disease or Cancer or HIV/AIDS?",
					(StringUtils.isNotBlank(proposalAnswer.getFamilyhivCondition())
							&& "Yes".equals(proposalAnswer.getFamilyhivCondition()))
									? proposalAnswer.getFamilyhivConditionDetails()
									: "No");

			if ("F".equals(riskInfoReq.getInsGender())) {

				pdfUtil.addQuestionHeader(nomineDetails, "<u>Additional questions for female life :<u><br><br>");

				pdfUtil.setOptionData(nomineDetails,
						"Is the person proposed for insurance presently pregnant? if yes, please mention the expected date of delivery?",
						(StringUtils.isNotBlank(proposalAnswer.getPregnantCondition())
								&& "Yes".equals(proposalAnswer.getPregnantCondition()))
										? proposalAnswer.getPregnantConditionDetails()
										: "No");

				pdfUtil.setOptionData(nomineDetails,
						"Any complaint of Diabetes, Hypertension or any complication during current or earlier pregnancy?",
						(StringUtils.isNotBlank(proposalAnswer.getPregnancyComplicationCondition())
								&& "Yes".equals(proposalAnswer.getPregnancyComplicationCondition()))
										? proposalAnswer.getPregnancyComplicationConditionDetails()
										: "No");

				pdfUtil.setOptionData(nomineDetails,
						"Has the person proposed for insurance ever undergone hysterectomy or ever had any disease of uterus, cervix or ovaries?",
						(StringUtils.isNotBlank(proposalAnswer.getHysterectomyCondition())
								&& "Yes".equals(proposalAnswer.getHysterectomyCondition()))
										? proposalAnswer.getHysterectomyConditionDetails()
										: "No");
			}
		} else if(Objects.nonNull(proposalAnswer) && ("Yes".equalsIgnoreCase(proposalAnswer.getInshealthHistory())) || ("Yes".equalsIgnoreCase(proposalAnswer.getInsfemalehealthHistory()))){
			
			pdfUtil.setOptionData(nomineDetails, "Is the person proposed for insurance in good health free from physical and mental disease or infirmity? If not give details", "Yes");
		}
	}

	private void setSmartHealthPro(ClientRequestRoot root, PDFUtil pdfUtil, List<Datasss> nomineDetails,
			RiskInfo riskInfoReq, String productCode) throws Exception {

		String pedNameport = proposalUtil.diseaseName(riskInfoReq.getPreExstDisease(), isPed(riskInfoReq), productCode,
				riskInfoReq);

		pdfUtil.setOptionData(nomineDetails, "Do you have any health problems?",
				StringUtils.isNotBlank(pedNameport) ? pedNameport : "");

		pdfUtil.setOptionData(nomineDetails, "Reduction of Waiting Period", riskInfoReq.getReducePEDWPeriod());

		if (StringUtils.isNotBlank(riskInfoReq.getProposalAnswers())) {

			ProposalAnswers proposalAnswer = mapper.readValue(riskInfoReq.getProposalAnswers(), ProposalAnswers.class);

			pdfUtil.setOptionData(nomineDetails,
					"Is the person proposed for insurance in good health free from physical and mental disease or infirmity? If not give details",
					(StringUtils.isNotBlank(proposalAnswer.getInsPhysicalHealth())
							&& "No".equals(proposalAnswer.getInsPhysicalHealth()))
									? proposalAnswer.getInsPhysicalHealthSinceWhen()
									: "Yes");

			pdfUtil.setOptionData(nomineDetails,
					"Has the person proposed for insurance consulted / diagnosed / taken treatment / been admitted for any illness/injury. If yes give details",
					(StringUtils.isNotBlank(proposalAnswer.getInsIllnesscondition())
							&& "Yes".equals(proposalAnswer.getInsIllnesscondition()))
									? proposalAnswer.getInsIllnessconditionSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails,
					"Does the person proposed for insurance have any complications during /following birth. If yes, please submit all necessary documents",
					proposalAnswer.getInsBirthComplications());

			pdfUtil.addQuestionHeader(nomineDetails,
					"<u>Has the person proposed for insurance ever suffered or suffering from any of the following <u><br><br>");

			pdfUtil.setOptionData(nomineDetails, "Diabetes Mellitus",
					(StringUtils.isNotBlank(proposalAnswer.getInsDiabetesMellitus())
							&& "Yes".equals(proposalAnswer.getInsDiabetesMellitus()))
									? proposalAnswer.getInsDiabetesMellitusSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails, "High BP, Cholesterol",
					(StringUtils.isNotBlank(proposalAnswer.getInsBPCholestrol())
							&& "Yes".equals(proposalAnswer.getInsBPCholestrol()))
									? proposalAnswer.getInsBPCholestrolSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails, "Heart disease",
					(StringUtils.isNotBlank(proposalAnswer.getInsHeartDisease())
							&& "Yes".equals(proposalAnswer.getInsHeartDisease()))
									? proposalAnswer.getInsHeartDiseaseSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails,
					"Stroke, epilepsy, fainting attack, chronic head ache,Parkinson's disease, Alzheimer's disease",
					(StringUtils.isNotBlank(proposalAnswer.getInsStrokeDisease())
							&& "Yes".equals(proposalAnswer.getInsStrokeDisease()))
									? proposalAnswer.getInsStrokeDiseaseSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails, "Tuberculosis, asthma, other respiratory infections",
					(StringUtils.isNotBlank(proposalAnswer.getInsRespiratoryDisease())
							&& "Yes".equals(proposalAnswer.getInsRespiratoryDisease()))
									? proposalAnswer.getInsRespiratoryDiseaseSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails,
					"Disease of bones/joints, slipped disc, spinal disorder,injury to ligaments",
					(StringUtils.isNotBlank(proposalAnswer.getInsinjuryLigaments())
							&& "Yes".equals(proposalAnswer.getInsinjuryLigaments()))
									? proposalAnswer.getInsinjuryLigamentsSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails, "Cancer, pre cancerous lesions",
					(StringUtils.isNotBlank(proposalAnswer.getInsCancerDisease())
							&& "Yes".equals(proposalAnswer.getInsCancerDisease()))
									? proposalAnswer.getInsCancerDiseaseSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails,
					"Gynecological disorder such as DUB, fibroid uterus,ovarian cyst- or have undergone caesarian/hysterectomy",
					(StringUtils.isNotBlank(proposalAnswer.getInsGynecologicalDisease())
							&& "Yes".equals(proposalAnswer.getInsGynecologicalDisease()))
									? proposalAnswer.getInsGynecologicalDiseaseSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails,
					"Treatment for sub fertility or has been advised for?(answer if applicable)",
					(StringUtils.isNotBlank(proposalAnswer.getInsFertilityDisease())
							&& "Yes".equals(proposalAnswer.getInsFertilityDisease()))
									? proposalAnswer.getInsFertilitySinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails,
					"Disease of stomach, intestine , liver, gallbladder/pancreas, kidney, urinary bladder, urinary tractdiseases",
					(StringUtils.isNotBlank(proposalAnswer.getInsStomachDisease())
							&& "Yes".equals(proposalAnswer.getInsStomachDisease()))
									? proposalAnswer.getInsStomachSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails, "Disease of prostrate / fistula / piles / genital disease",
					(StringUtils.isNotBlank(proposalAnswer.getInsProstateDisease())
							&& "Yes".equals(proposalAnswer.getInsProstateDisease()))
									? proposalAnswer.getInsProstateSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails, "Cataract and other diseases of the eye and ENTdisease",
					(StringUtils.isNotBlank(proposalAnswer.getInsEyeDisease())
							&& "Yes".equals(proposalAnswer.getInsEyeDisease())) ? proposalAnswer.getInsEyeSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails, "Any other problem please specify",
					(StringUtils.isNotBlank(proposalAnswer.getInsAnyOtherProblem())
							&& "Yes".equals(proposalAnswer.getInsAnyOtherProblem()))
									? proposalAnswer.getInsanyotherProblemSinceWhen()
									: "No");

			pdfUtil.addQuestionHeader(nomineDetails, "<u>Has the person/s proposed for insurance<u><br><br>");

			pdfUtil.setOptionData(nomineDetails, "Undergone any medical test?",
					(StringUtils.isNotBlank(proposalAnswer.getInsMedicalTest())
							&& "Yes".equals(proposalAnswer.getInsMedicalTest()))
									? proposalAnswer.getInsmedicineDetails()
									: "No");

			pdfUtil.setOptionData(nomineDetails, "Been advised for any surgery/treatment?",
					(StringUtils.isNotBlank(proposalAnswer.getInsNewSurgeryDetails())
							&& "Yes".equals(proposalAnswer.getInsNewSurgeryDetails()))
									? proposalAnswer.getInsSurgeryDetailsSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails,
					"Received/receiving any payment for anydisability/injury/illness/diseases",
					(StringUtils.isNotBlank(proposalAnswer.getInsDiseasePaymentDetails())
							&& "Yes".equals(proposalAnswer.getInsDiseasePaymentDetails()))
									? proposalAnswer.getInsDiseasePaymentDetailsSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails, "Prescribed any medicines?",
					(StringUtils.isNotBlank(proposalAnswer.getInsPrescribedMedicine())
							&& "Yes".equals(proposalAnswer.getInsPrescribedMedicine()))
									? proposalAnswer.getInsPrescribedMedicineSinceWhen()
									: "No");

			pdfUtil.addQuestionHeader(nomineDetails, "<u>Does the person proposed for insurance<u><br><br>");

			pdfUtil.setOptionData(nomineDetails, "Chew Tobacco",
					(StringUtils.isNotBlank(proposalAnswer.getInstobocco())
							&& "Yes".equals(proposalAnswer.getInstobocco())) ? proposalAnswer.getInstoboccoSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails, "Smoke",
					(StringUtils.isNotBlank(proposalAnswer.getInssmoke()) && "Yes".equals(proposalAnswer.getInssmoke()))
							? proposalAnswer.getInssmokeSinceWhen()
							: "No");

			pdfUtil.setOptionData(nomineDetails, "Consume Alcohol",
					(StringUtils.isNotBlank(proposalAnswer.getInsalcohol())
							&& "Yes".equals(proposalAnswer.getInsalcohol())) ? proposalAnswer.getInsalcoholSinceWhen()
									: "No");

			pdfUtil.setOptionData(nomineDetails, "Is the person proposed for insurance positive for HIV ?",
					(StringUtils.isNotBlank(proposalAnswer.getInshivCondition())
							&& "Yes".equals(proposalAnswer.getInshivCondition()))
									? proposalAnswer.getInshivConditionDetails()
									: "No");
		}

		pdfUtil.addQuestionHeader(nomineDetails, "<u>ACTIVITY RELATED QUESTIONS<u><br><br>");

		pdfUtil.setOptionData(nomineDetails,
				"How many days in a week you do physical exercise for at least 20 minutes?",
				riskInfoReq.getHlthInfo().getDaysOfExerciseInWeek());

		pdfUtil.setOptionData(nomineDetails, "How many hours do you sleep at night on daily basis ?",
				riskInfoReq.getHlthInfo().getHoursOfSleepPerDay());

		pdfUtil.setOptionData(nomineDetails, "Do you walk at least half an hour daily ?",
				riskInfoReq.getHlthInfo().getWalkAtleastHalfAnHourPerDay());

		pdfUtil.addQuestionHeader(nomineDetails, "<u>LIFE STYLE RELATED QUESTIONS<u><br><br>");

		pdfUtil.setOptionData(nomineDetails, "Are you able to spend quality time with your family on daily basis ?",
				riskInfoReq.getHlthInfo().getAbleToSpendTimeWithFamily());

		pdfUtil.setOptionData(nomineDetails, "How often do you feel stressed out due to work pressure ?",
				riskInfoReq.getHlthInfo().getFeelStressedDueToWorkPressure());

		pdfUtil.addQuestionHeader(nomineDetails, "<u>NUTRITION RELATED QUESTIONS<u><br><br>");

		pdfUtil.setOptionData(nomineDetails, "How many glasses of water do you drink on daily basis ?",
				riskInfoReq.getHlthInfo().getGlassesOfWaterPerDay());

		pdfUtil.setOptionData(nomineDetails,
				"Do you eat protein (Green vegetable (or) Dairy Products, Chicken, Pulses, Eggs) two or more times a week ?",
				riskInfoReq.getHlthInfo().getEatProteanTwoOrMoreAWeek());

		pdfUtil.addQuestionHeader(nomineDetails, "<u>Optional Covers :<u><br><br>");

		if (StringUtils.isNotBlank(root.getObjPolicyEntryETT().getCoverNonMobileItems())
				&& BancsConstant.Y.equals(root.getObjPolicyEntryETT().getCoverNonMobileItems())) {

			pdfUtil.setOptionData(nomineDetails, "Coverage For Non-Medical Items", "Yes");
		} else {

			pdfUtil.setOptionData(nomineDetails, "Coverage For Non-Medical Items", "No");
		}

		if ((StringUtils.isNotBlank(root.getObjPolicyEntryETT().getCumBonus())
				&& BancsConstant.Y.equals(root.getObjPolicyEntryETT().getCumBonus()))) {

			pdfUtil.setOptionData(nomineDetails, "Cumulative Bonus Booster", "Yes");
		} else {

			pdfUtil.setOptionData(nomineDetails, "Cumulative Bonus Booster", "No");
		}

		pdfUtil.setOptionData(nomineDetails, "Modification Of Room Category",
				getRoomCatg(root.getObjPolicyEntryETT().getRoomRentCatg()));

		if (StringUtils.isNotBlank(root.getObjPolicyEntryETT().getUnLimitRestoration())
				&& BancsConstant.Y.equals(root.getObjPolicyEntryETT().getUnLimitRestoration())) {

			pdfUtil.setOptionData(nomineDetails, "Unlimited Automatic Restoration of Sum Insured", "Yes");
		} else {

			pdfUtil.setOptionData(nomineDetails, "Unlimited Automatic Restoration of Sum Insured", "No");
		}
	}

	private String getRoomCatg(String str) {
		if ("Any Room".equals(str)) {
			return "ANYROOM";
		} else {
			return "SHRDACMO";
		}
	}

	private boolean isPed(RiskInfo riskInfoReq) {
		boolean isPed = true;
		String ped = riskInfoReq.getPreExstDisease();
		logger.info("PED = {}", ped);
		if (StringUtils.isNotBlank(ped)) {
			if (ped.equals("NONE")) {
				isPed = false;
			}
		}
		return isPed;
	}

	private static final Map<String, String> relationMap = new HashMap<String, String>() {
		{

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
	
	private static final Map<String, String> occupationMap = new HashMap<String, String>() {
		{
			put("001", "Business");
			put("002", "Clerical functions");
			put("003", "Public Sector Employees");
			put("005", "Private sector");
			put("007", "Agriculturalist");
			put("008", "Manual Labourers");
			put("009", "Professional");
			put("010", "Teachers/Professor/Lecturer");
			put("011", "Athletes and Sports Person");
			put("013", "Politician");
			put("014", "Artist");
			put("015", "Housewife");
			put("016", "Retired");
			put("017", "Student");
			put("018", "Infant");
			put("019", "Police officers/Para Military/Defence");
			put("021", "Office Worker");
			put("023", "Bank Employee");
			put("024", "Accountant");
			put("025", "IT Professional");
			put("026", "Librarians");
			put("027", "Customer Service Representatives");
			put("028", "Consultants");
			put("029", "Pensioner");
			put("030", "Rural Artisan");
			put("031", "Doctors");
			put("032", "Lawyers");
			put("034", "Architects");
			put("035", "Consulting Engineers");
			put("036", "Bankers");
			put("037", "Administrative Functions");
			put("038", "Retail Worker");
			put("039", "Healthcare Professional");
			put("040", "Hospitality Worker");
			put("041", "Sales Representative");
			put("042", "Driver");
			put("043", "Builders");
			put("044", "Contractors");
			put("045", "Engineers on site");
			put("046", "Veterinary Doctors workers");
			put("047", "Mechanics");
			put("049", "Cash carrying employee");
			put("050", "Carpenters");
			put("051", "Electricians");
			put("052", "Plumbers");
			put("053", "Machine Operators");
			put("054", "Assembly line workers");
			put("055", "Truck Drivers");
			put("056", "Bus drivers (High risk routes)");
			put("057", "Firefighters");
			put("058", "Paramedics");
			put("059", "Roofers");
			put("060", "Scaffolders");
			put("061", "Oil rig Workers");
			put("062", "Surveyors");
			put("063", "Miners");
			put("064", "Extraction technicians");
			put("065", "Pilots");
			put("066", "Aircraft maintenance personnel");
			put("067", "Offshore oil rig workers");
			put("068", "Maritime crew");
			put("069", "Skydiving instructors");
			put("070", "Mountain guides");
			put("071", "High risk site Managers");
			put("072", "Project Supervisors");
			put("073", "Underwater welders, Stunt Performers");
			put("074", "Geologists");
			put("075", "Archaeologists");
			put("076", "Jockey");
			put("077", "Circus Performers");
			put("078", "Big game hunters");
			put("079", "Professional River Rafters");
			put("080", "Racing");
			put("081", "Skiing");
			put("082", "Ballooning");
			put("083", "Hang gliding");
			put("084", "Winter sports");
			put("085", "Polo");
		}
	};
}