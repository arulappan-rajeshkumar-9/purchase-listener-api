package com.shi.purchase.bancs.proposalpdfcreation;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.time.LocalDate;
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

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.aws.s3.AuthenticateS3;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.prosalreqestDto.Address;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.prosalreqestDto.DetailsOfPrevPolicy;
import com.shi.purchase.bancs.prosalreqestDto.FlexiAddons;
import com.shi.purchase.bancs.prosalreqestDto.PortabilityDetail;
import com.shi.purchase.bancs.prosalreqestDto.ProposalAnswers;
import com.shi.purchase.bancs.prosalreqestDto.ProposerNominee;
import com.shi.purchase.bancs.prosalreqestDto.RestTemplateFileUpload;
import com.shi.purchase.bancs.prosalreqestDto.RiskInfo;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;
import com.shi.purchase.bancs.repo.ProsalHistoryRepo;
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
public class SuperStarPortabilityPdfForm {
	@Autowired
	GenerateProposalRepo generateProsalRepo;
	
	@Autowired
	ProsalHistoryRepo prosalHistoryRepo;

	@Autowired
	private AuthenticateS3 authenticateS3;

	@Value("${aws.s3.web.bucket.name}")
	private String webBucketName;
	@Autowired
	ProposalUtil proposalUtil;
	@Autowired
	RestTemplateFileUpload restTemplate;
	private static final Logger logger = LoggerFactory.getLogger(ProposalPDFForm.class);
	
	private static ObjectMapper mapper = new ObjectMapper();

	public String getProposalPDF(GenerateProposalEntity prosalEntity, ClientRequestRoot clientobject) throws IOException {

		logger.info("SuperStarPortabilityPdfForm.getProposalPDF(), generating the PDF start");

		String base64String = null;
		try {

			Map<String, Object> parameters = new HashMap<String, Object>();

			parameters.put("Title", "STAR HEALTH AND ALLIED INSURANCE COMPANY LTD");
			parameters.put("policyname", "Super Star");
			if(StringUtils.isNotBlank(clientobject.getFlexiAddons())) {
				
				parameters.put("QuotId", "UIN: SHAHLIP25036V012425 / Star Flexi UIN: SHAHLIA26040V012526");
			} else {
				
				parameters.put("QuotId", "SHAHLIP25036V012425");
			}
			parameters.put("sysid", "Unique Reference No.SHAI/PR0081");

			parameters.put("logo", "classpath:star-new-logo.png");
			parameters.put("TableHeaderName", "Following are the details entered to obtain your policy");

			parameters.put("Proposer Details", "Proposer Details:");

			// PropposerDetails
			parameters.put("propname", clientobject.getObjPolicyEntryETT().getFirstName());

			String occupation = clientobject.getObjPolicyEntryETT().getProposerOccupation();
			
			logger.info("SuperStarPortabilityPdfForm.getProposalPDF(), occupation :{}",occupation);
			
			if (StringUtils.isEmpty(occupation)) {
				occupation = "OTHERS";
			}
			
			logger.info("SuperStarPortabilityPdfForm.getProposalPDF(), occupation value :{}",occupation);
			parameters.put("occupation", occupatimap.get(occupation));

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
			if ("OG".equalsIgnoreCase(geneder)) {
				genderpdf = "OT";
			}
			parameters.put("gender", genderpdf);

			parameters.put("AnnuIncome", clientobject.getObjPolicyEntryETT().getProposerAnnualIncome());
			parameters.put("PanNumber", clientobject.getObjPolicyEntryETT().getPanNo());
			String isAvilable = "No";
			if (StringUtils.isNotBlank(clientobject.getObjPolicyEntryETT().getEiaNumber())) {
				isAvilable = clientobject.getObjPolicyEntryETT().getEiaNumber();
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
				nomineData2.setLeftparamValue( getappointieeRelation( proposerNominee.getNomineeRelationship()));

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
				nomineDataAppointee2.setLeftparamValue(getappointieeRelation(proposerNominee.getAppointeeRelationship()));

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
			
			String policyStartDate = getPolicyStartDate(clientobject);
			String policyExpireDate = getPolicyExpireDate(clientobject, policyStartDate);

			Datasss PlanDetils1 = new Datasss();
			PlanDetils1.setLeftlabel("Start Date :");
			PlanDetils1.setLeftparamValue(policyStartDate);
			PlanDetils1.setRightLable("End Date :");
			PlanDetils1.setRightLableValue(policyExpireDate);
			nomineDetails.add(PlanDetils1);

			Datasss PlanDetils3 = new Datasss();
			PlanDetils3.setLeftlabel("Policy Period :");
			PlanDetils3.setLeftparamValue(clientobject.getObjPolicyEntryETT().getPeriod());
			PlanDetils3.setRightLable("Scheme :");
			PlanDetils3.setRightLableValue(clientobject.getObjPolicyEntryETT().getScheme());
			nomineDetails.add(PlanDetils3);

			Datasss PlanDetils4 = new Datasss();
			PlanDetils4.setLeftlabel("Sum Insured :");
			PlanDetils4.setLeftparamValue(clientobject.getObjPolicyEntryETT().getSumInsured());
			PlanDetils4.setRightLable("Installment Plan :");
			PlanDetils4.setRightLableValue(clientobject.getObjPolicyEntryETT().getInstallMethod());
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
			bankDetails1.setRightLableValue(clientobject.getObjPolicyEntryETT().getProposerBank().getAccountType());
			nomineDetails.add(bankDetails1);

			Datasss bankDetails2 = new Datasss();
			bankDetails2.setLeftlabel("Bank Name : ");
			bankDetails2.setLeftparamValue(clientobject.getObjPolicyEntryETT().getProposerBank().getBankName());
			bankDetails2.setRightLable("Bank Branch : ");
			bankDetails2.setRightLableValue(clientobject.getObjPolicyEntryETT().getProposerBank().getBankBranchName());
			nomineDetails.add(bankDetails2);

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
				 insureDetails1.setLeftparamValue(getappointieeRelation(riskInfoReq.getInsRelation()));
				insureDetails1.setRightLable("Date Of Birth : ");
				insureDetails1.setRightLableValue(riskInfoReq.getDateOfBirth());
				nomineDetails.add(insureDetails1);

				Datasss insureDetails2 = new Datasss();
				insureDetails2.setLeftlabel("Height :");
				insureDetails2.setLeftparamValue(riskInfoReq.getHeight());
				insureDetails2.setRightLable("Name :");
				insureDetails2.setRightLableValue(riskInfoReq.getInsuredName());
				nomineDetails.add(insureDetails2);

				Datasss insureDetails3 = new Datasss();
				insureDetails3.setLeftlabel("Occupation :");
				insureDetails3.setLeftparamValue(occupatimap.get(riskInfoReq.getOccupation()));
				insureDetails3.setRightLable("Gender :");
				String insGender = "";
				
				if ("M".equalsIgnoreCase(riskInfoReq.getInsGender())) {
					insGender = "Male";
				}
				if ("F".equalsIgnoreCase(riskInfoReq.getInsGender())) {
					insGender = "Female";
				}
				if ("OG".equalsIgnoreCase(riskInfoReq.getInsGender())) {
					insGender = "OT";
				}
				
				insureDetails3.setRightLableValue(insGender);
				nomineDetails.add(insureDetails3);

				Datasss insureDetails4 = new Datasss();
				insureDetails4.setLeftlabel("Weight :");
				insureDetails4.setLeftparamValue(riskInfoReq.getWeight());
				insureDetails4.setRightLable("Engage Manual Labour :");
				insureDetails4.setRightLableValue("No");
				nomineDetails.add(insureDetails4);

				Datasss insureDetails5 = new Datasss();
				insureDetails5.setLeftlabel("Engage WinterSports :<br><br>");
				insureDetails5.setLeftparamValue("No");
				insureDetails5.setRightLable(null);
				insureDetails5.setRightLableValue(null);
				nomineDetails.add(insureDetails5);
				
				if (Objects.nonNull(riskInfoReq.getDetailsOfPrevPolicy()) && !riskInfoReq.getDetailsOfPrevPolicy().isEmpty() && Objects.nonNull(riskInfoReq.getPortabilityDetail())) {
					
					PortabilityDetail portabilityDetail = riskInfoReq.getPortabilityDetail();
					
					for(DetailsOfPrevPolicy detailsOfPolicy : riskInfoReq.getDetailsOfPrevPolicy()) {
						
						Datasss portability = new Datasss();
						portability.setLeftlabel("<u>Portability<u><br><br>");
						portability.setLeftparamValue(null);
						portability.setRightLable(null);
						portability.setRightLableValue(null);
						nomineDetails.add(portability);
						
						Datasss portabilityData = new Datasss();
						portabilityData.setLeftlabel("Name of Insurer :");
						portabilityData.setLeftparamValue(StringUtils.isNotBlank(portabilityDetail.getPreInsurerName()) ? portabilityDetail.getPreInsurerName() : "");
						portabilityData.setRightLable("Name of Product :");
						portabilityData.setRightLableValue(StringUtils.isNotBlank(detailsOfPolicy.getProductName()) ? detailsOfPolicy.getProductName() : "");
						nomineDetails.add(portabilityData);
						
						Datasss portabilityData1 = new Datasss();
						portabilityData1.setLeftlabel("Policy Type :");
						portabilityData1.setLeftparamValue(StringUtils.isNotBlank(detailsOfPolicy.getPolicyType()) ? detailsOfPolicy.getPolicyType() : "");
						portabilityData1.setRightLable("Previous insurance detail :");
						portabilityData1.setRightLableValue(StringUtils.isNotBlank(riskInfoReq.getPolicyTypePertains()) ? policyDetailsmap.get(riskInfoReq.getPolicyTypePertains()) : "");
						nomineDetails.add(portabilityData1);
						
						Datasss portabilityData2 = new Datasss();
						portabilityData2.setLeftlabel("First Risk Inception Date :");
						portabilityData2.setLeftparamValue(StringUtils.isNotBlank(portabilityDetail.getFirstRiskInceptionDate()) ? portabilityDetail.getFirstRiskInceptionDate() : "");
						
						if(Objects.nonNull(clientobject.getObjPolicyEntryETT()) && StringUtils.isNotBlank(clientobject.getObjPolicyEntryETT().getPortabilityReason())) {
							
							portabilityData2.setRightLable("Reason For Portability :");
							portabilityData2.setRightLableValue(proposalUtil.getReasonValue(clientobject.getObjPolicyEntryETT().getPortabilityReason()));
						} else {
							
							portabilityData2.setRightLable(null);
							portabilityData2.setRightLableValue(null);
						}											
						nomineDetails.add(portabilityData2);
						
						Datasss policyDetail = new Datasss();
						policyDetail.setLeftlabel("<u>Previous Policy Details<u><br><br>");
						policyDetail.setLeftparamValue(null);
						policyDetail.setRightLable(null);
						policyDetail.setRightLableValue(null);
						nomineDetails.add(policyDetail);
						
						Datasss policyDetail1 = new Datasss();
						policyDetail1.setLeftlabel("Policy No :");
						policyDetail1.setLeftparamValue(StringUtils.isNotBlank(detailsOfPolicy.getPolicyNo()) ? detailsOfPolicy.getPolicyNo() : "");
						policyDetail1.setRightLable("Customer ID :");
						policyDetail1.setRightLableValue("");
						nomineDetails.add(policyDetail1);
						
						Datasss policyDetail2 = new Datasss();
						policyDetail2.setLeftlabel("Policy From Date :");
						policyDetail2.setLeftparamValue(StringUtils.isNotBlank(detailsOfPolicy.getPolicyFormDate()) ? detailsOfPolicy.getPolicyFormDate() : "");
						policyDetail2.setRightLable("Policy To Date :");
						policyDetail2.setRightLableValue(StringUtils.isNotBlank(detailsOfPolicy.getPolicyToDate()) ? detailsOfPolicy.getPolicyToDate() : "");
						nomineDetails.add(policyDetail2);
						
						Datasss policyDetail3 = new Datasss();
						policyDetail3.setLeftlabel("Sum Insured :");
						policyDetail3.setLeftparamValue(StringUtils.isNotBlank(detailsOfPolicy.getSumInsured()) ? detailsOfPolicy.getSumInsured() : "");
						policyDetail3.setRightLable("Cumulative Bonus :");
						policyDetail3.setRightLableValue(StringUtils.isNotBlank(detailsOfPolicy.getCumBonus()) ? detailsOfPolicy.getCumBonus() : "");
						nomineDetails.add(policyDetail3);
						
						if(StringUtils.isNotBlank(detailsOfPolicy.getNoOfClaims()) && Integer.parseInt(detailsOfPolicy.getNoOfClaims()) > 0) {
							
							Datasss policyDetail4 = new Datasss();
							policyDetail4.setLeftlabel("No of Claims :");
							policyDetail4.setLeftparamValue(StringUtils.isNotBlank(detailsOfPolicy.getNoOfClaims()) ? detailsOfPolicy.getNoOfClaims() : "");
							policyDetail4.setRightLable("Claims Amount :");
							policyDetail4.setRightLableValue(StringUtils.isNotBlank(detailsOfPolicy.getClaimAmount()) ? detailsOfPolicy.getClaimAmount() : "0");
							nomineDetails.add(policyDetail4);
							
							Datasss policyDetail5 = new Datasss();
							policyDetail5.setLeftlabel("Nature of illness for which claims has been paid :");
							policyDetail5.setLeftparamValue(StringUtils.isNotBlank(detailsOfPolicy.getNatureOfIllness()) ? detailsOfPolicy.getNatureOfIllness() : "");
							policyDetail5.setRightLable(null);
							policyDetail5.setRightLableValue(null);
							nomineDetails.add(policyDetail5);
						}						
					}					
				}

				pdfUtil.addQuestionHeader(nomineDetails, "<u>Reflex Medical questions: <u><br><br>");
				if (StringUtils.isNotBlank(riskInfoReq.getDiabetesQuestions())
						&& BancsConstant.Y.equals(riskInfoReq.getDiabetesQuestions())) {
					pdfUtil.setOptionData(nomineDetails, "Diabetes Mellitus", riskInfoReq.getDiabetesQuestions());
					pdfUtil.setOptionData(nomineDetails, "Duration of Diabetes", riskInfoReq.getDurationDiabetes());
					pdfUtil.setOptionData(nomineDetails, "Type of Diabetes", riskInfoReq.getTypeOfDiabetes());
					String typeOfDiabites = "Diagnosis or treatment or hospitalization related to Retina, Heart, Brain or Neuro, Kidney related diagnosis.Complications related to Diabetes, Chronic non healing ulcers";
					pdfUtil.setOptionData(nomineDetails, typeOfDiabites, riskInfoReq.getDiabetesdisease());
					pdfUtil.setOptionData(nomineDetails, "HbA1C", riskInfoReq.getHBA1c());
					pdfUtil.setOptionData(nomineDetails, "precentageHbA1C", riskInfoReq.getPrecentageHbA1C());
					String pdfFindAge = "Was your age between 30 to 65 years when you were first diagnosed with Diabetes?";
					pdfUtil.setOptionData(nomineDetails, pdfFindAge, riskInfoReq.getDiabetesFindAge());

				} else {
					pdfUtil.setOptionData(nomineDetails, "Diabetes Mellitus", "No");
				}

				// hyperTension
				String hypertensionQuestions = riskInfoReq.getHypertensionQuestions();

				if (StringUtils.isNotBlank(hypertensionQuestions) && hypertensionQuestions.equals("Y")) {
					pdfUtil.setOptionData(nomineDetails, "Hypertension (High BP)", "Yes");
					pdfUtil.setOptionData(nomineDetails, "Duration", riskInfoReq.getDurationHypertension());
					pdfUtil.setOptionData(nomineDetails,
							"Diagnosis/treatment/ Hospitalization related to Retina, Heart, Brain or Neuro, Kidney related conditions and\r\n"
									+ "complications related to Hypertension",
							riskInfoReq.getHypertensionDiseas());
					pdfUtil.setOptionData(nomineDetails,
							" Was your age between 30 to 65 years when you were first diagnosed with Hypertension?",
							riskInfoReq.getHypertensionFindAge());

				} else {
					pdfUtil.setOptionData(nomineDetails, "Hypertension (High BP)", "No");
				}

				String cardiacInterventionQuestions = riskInfoReq.getCardiacInterventionQuestions();

				if (StringUtils.isNotBlank(cardiacInterventionQuestions) && cardiacInterventionQuestions.equals("Y")) {
					pdfUtil.setOptionData(nomineDetails, "Heart disease", "Yes");
					pdfUtil.setOptionData(nomineDetails, "Date of Cardiac Intervention",
							riskInfoReq.getDateOfCardiacIntervention());
					pdfUtil.setOptionData(nomineDetails, "Have you undergone CAG (Coronary Angiography)",
							riskInfoReq.getCoronaryCAG());
					pdfUtil.setOptionData(nomineDetails, "Have you undergone PTCA (Angioplasty)",
							riskInfoReq.getAngioplastyPTCA());
					pdfUtil.setOptionData(nomineDetails,
							"c4. Have you undergone CABG (Coronary Artery Bypass Grafting) Surgery",
							riskInfoReq.getCoronaryCABG());
					pdfUtil.setOptionData(nomineDetails,
							"Any Diagnosis/treatment/ Hospitalization related to Retina, Brain or Neuro, Kidney related conditions.",
							riskInfoReq.getCardiacDiagnosis());
					pdfUtil.setOptionData(nomineDetails, "Update Treatment details", riskInfoReq.getTreatmentDetails());
				} else {
					pdfUtil.setOptionData(nomineDetails, "Heart disease", "No");
				}

				String asthmaQuestions = riskInfoReq.getAsthmaQuestions();

				if (StringUtils.isNotBlank(asthmaQuestions) && asthmaQuestions.equals("Y")) {
					pdfUtil.setOptionData(nomineDetails, "Asthma", "Yes");
					pdfUtil.setOptionData(nomineDetails, "Duration", riskInfoReq.getDurationAsthma());
					pdfUtil.setOptionData(nomineDetails, "Symptoms", riskInfoReq.getAsthmaSymptoms());
					pdfUtil.setOptionData(nomineDetails, "Under Oral Steroids or Immune modulatory drugs",
							riskInfoReq.getAsthmaDrugs());

					pdfUtil.setOptionData(nomineDetails, "Hospitalization for complications related to Asthma",
							riskInfoReq.getAsthmaComplications());

					pdfUtil.setOptionData(nomineDetails,
							"Have you ever been diagnosed to have respiratory or cardiac failure",
							riskInfoReq.getAsthmaCardiacFailure());

//			

					pdfUtil.setOptionData(nomineDetails,
							"Have you undergone pulmonary function test, in last one year. Value FEV1/FVC",
							riskInfoReq.getAsthmaUndergoneFbv1());

				} else {
					pdfUtil.setOptionData(nomineDetails, "Asthma", "No");
				}

				String bmiQuestions = riskInfoReq.getBmiQuestions();

				if (StringUtils.isNotBlank(bmiQuestions) && bmiQuestions.equals("Y")) {
					pdfUtil.setOptionData(nomineDetails, "BMI (Obesity & Its Complications) ", "Yes");
					pdfUtil.setOptionData(nomineDetails,
							"Have you Been Diagnosed to Have, Hypertension, Hyperlipidaemia, Diabetes, advised for any surgery",
							riskInfoReq.getBmiDisease());

					pdfUtil.setOptionData(nomineDetails, "Symptoms", riskInfoReq.getAsthmaSymptoms());

					pdfUtil.setOptionData(nomineDetails, "Under Oral Steroids or Immune modulatory drugs",
							riskInfoReq.getAsthmaDrugs());

					pdfUtil.setOptionData(nomineDetails, "Hospitalization for complications related to Asthma",
							riskInfoReq.getAsthmaComplications());

					pdfUtil.setOptionData(nomineDetails, "Hospitalization for complications related to Asthma",
							riskInfoReq.getAsthmaComplications());

					pdfUtil.setOptionData(nomineDetails,
							"Have you ever been diagnosed to have respiratory or cardiac failure",
							riskInfoReq.getAsthmaCardiacFailure());

					pdfUtil.setOptionData(nomineDetails,
							"Have you undergone pulmonary function test, in last one year. Value FEV1/FVC",
							riskInfoReq.getAsthmaUndergoneFbv1());
				} else {
					pdfUtil.setOptionData(nomineDetails, "BMI (Obesity & Its Complications) ", "No");
				}

				String Hyperlipidaemia = riskInfoReq.getHyperlipidaemiaQuestions();

				if (StringUtils.isNotBlank(Hyperlipidaemia) && Hyperlipidaemia.equals("Y")) {
					pdfUtil.setOptionData(nomineDetails, "Hyperlipidaemia", "Yes");
					pdfUtil.setOptionData(nomineDetails, "Duration since detection",
							riskInfoReq.getDetectionHyperlipidaemia());
					pdfUtil.setOptionData(nomineDetails, " Number of oral medicines components",
							riskInfoReq.getNumberMedicines());

					pdfUtil.setOptionData(nomineDetails, " Cholesterol level",
							riskInfoReq.getCholesterolHyperlipidaemiaLevel());

					pdfUtil.setOptionData(nomineDetails,
							"f4. Diagnosis/treatment/ Hospitalization related to Retina, Heart, Brain or Neuro, Kidney related conditions",
							riskInfoReq.getHyperlipidaemiaDiagnosis());

				} else {
					pdfUtil.setOptionData(nomineDetails, "Hyperlipidaemia", "No");
				}

				pdfUtil.setOptionData(nomineDetails, "Intervertebral disc disorders",
						riskInfoReq.getIntervertebraliDisc());

				pdfUtil.setOptionData(nomineDetails, "Nephro and urolithiasis", riskInfoReq.getIntervertebraliDisc());

				pdfUtil.setOptionData(nomineDetails, "Osteoarthritis", riskInfoReq.getOsteoarthritis());

				pdfUtil.setOptionData(nomineDetails, "Thyroid disorders", riskInfoReq.getTrhyroidDisorders());
				pdfUtil.setOptionData(nomineDetails, "Uterine disorders", riskInfoReq.getUterineDisorders());

				pdfUtil.setOptionData(nomineDetails,
						"Stroke, epilepsy, fainting attack, chronic head ache, Parkinson’s disease, Alzheimer’s disease",
						riskInfoReq.getStrokeEpilepsy());
				pdfUtil.setOptionData(nomineDetails, "Tuberculosis other respiratory infections",
						riskInfoReq.getTuberculosisInfections());

				pdfUtil.setOptionData(nomineDetails,
						"Disease of bones/joints, slipped disc, spinal disorder, injury to ligaments",
						riskInfoReq.getDiseaseOfBones());

				pdfUtil.setOptionData(nomineDetails, "Cancer, pre cancerous lesions",
						riskInfoReq.getCancerPreCancerous());

				pdfUtil.setOptionData(nomineDetails,
						"Gynecological disorder such as DUB, fibroid uterus, ovarian cyst- or have undergone caesarian / hysterectomy",
						riskInfoReq.getGynecologicalDisorder());

				pdfUtil.setOptionData(nomineDetails,
						"Treatment for sub fertility or has been advised for? (answer if applicable)",
						riskInfoReq.getTreatmentForSubFertility());

				pdfUtil.setOptionData(nomineDetails,
						"Disease of stomach, intestine , liver, gall bladder/pancreas, kidney, urinary bladder, urinary tract diseases",
						riskInfoReq.getDiseaseOfStomach());

				pdfUtil.setOptionData(nomineDetails, "Disease of prostrate / fistula / piles / genital disease",
						riskInfoReq.getDiseaseOfProstrate());
				pdfUtil.setOptionData(nomineDetails, "Cataract and other diseases of the eye and ENT disease",
						riskInfoReq.getEyeAndENTDisease());
				String anyotherProblem = riskInfoReq.getAnyOtherProblem();
				if (StringUtils.isNotBlank(anyotherProblem)) {
					pdfUtil.setOptionData(nomineDetails, "Any other problem", riskInfoReq.getAnyOtherProblem());
				} else {
					pdfUtil.setOptionData(nomineDetails, "Any other problem", riskInfoReq.getAnyOtherProblem());

				}

				pdfUtil.addQuestionHeader(nomineDetails, "<u>Medical History<u><br>");

				pdfUtil.setOptionData(nomineDetails, "Chew Tobacco", riskInfoReq.getChewTobacco());

				pdfUtil.setOptionData(nomineDetails, "Smoke", riskInfoReq.getSmoke());

				pdfUtil.setOptionData(nomineDetails, "Consume Alcohol", riskInfoReq.getConsumeAlcohol());

				pdfUtil.addQuestionHeader(nomineDetails, "<u>Optional Covers:<u>");

				String isSuperBonusOpted = clientobject.getObjPolicyEntryETT().getSuperStarBonus();
				logger.info("SuperStarPortabilityPdfForm.getProposalPDF(), isSuperBonusOpted :{}",isSuperBonusOpted);
				if (StringUtils.isNotBlank(isSuperBonusOpted) && isSuperBonusOpted.equals("Y")) {
					pdfUtil.setOptionData(nomineDetails, "Super Star Bonus Opted", "Yes");
				} else {
					pdfUtil.setOptionData(nomineDetails, "Super Star Bonus Opted", "No");
				}
				
				if(StringUtils.isNotBlank(clientobject.getFlexiAddons())) {
					
					FlexiAddons flexiAddons = mapper.readValue(clientobject.getFlexiAddons(), FlexiAddons.class);
					
					if(StringUtils.isNotBlank(flexiAddons.getFconsumablesCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFconsumablesCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFconsumablesCoverYN()))) {
						
						pdfUtil.setOptionData(nomineDetails, "Consumables cover opted", "Yes");
					} else {
						
						pdfUtil.setOptionData(nomineDetails, "Consumables cover opted", "No");
					}
					
					if (StringUtils.isNotBlank(flexiAddons.getFfutureShieldYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFfutureShieldYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFfutureShieldYN()))) {
						
						pdfUtil.setOptionData(nomineDetails, "Future Shield Cover Opted", "Yes");
					} else {
						
						pdfUtil.setOptionData(nomineDetails, "Future Shield Cover Opted", "No");
					}
				} else {
					
					String consumablesCover = clientobject.getObjPolicyEntryETT().getConsumablesCover();
		
					if (StringUtils.isNotBlank(consumablesCover) && consumablesCover.equals("Y")) {
						pdfUtil.setOptionData(nomineDetails, "Consumables cover opted", "Yes");
					} else {
						pdfUtil.setOptionData(nomineDetails, "Consumables cover opted", "No");
					}
						
					String futureShield = clientobject.getObjPolicyEntryETT().getFutureshield();
					if (StringUtils.isNotBlank(futureShield) && futureShield.equals("Y")) {
						pdfUtil.setOptionData(nomineDetails, "Future Shield Cover Opted", "Yes");
					} else {
						pdfUtil.setOptionData(nomineDetails, "Future Shield Cover Opted", "No");
					}
				}
				
				if(StringUtils.isNotBlank(clientobject.getFlexiAddons())) {
					
					FlexiAddons flexiAddons = mapper.readValue(clientobject.getFlexiAddons(), FlexiAddons.class);	

					String maternityBenefitOpted = flexiAddons.getFmaternityExpensesOption();
	
					if (StringUtils.isNotBlank(flexiAddons.getFmaternityExpensesYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFmaternityExpensesYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFmaternityExpensesYN())) && StringUtils.isNotBlank(maternityBenefitOpted)) {
							
						String insRelation = riskInfoReq.getInsRelation();
			
						if (insRelation.equalsIgnoreCase("S") || insRelation.equalsIgnoreCase("SPOUSE") || insRelation.equalsIgnoreCase("L")) {
							
							pdfUtil.setOptionData(nomineDetails, "Maternity Benefit Opted", maternityBenefitOpted);
							
							String submetirityLimt = flexiAddons.getFmaternityExpensesSubLimit();
	
							if (StringUtils.isNotBlank(maternityBenefitOpted) && ("OPTB".equals(maternityBenefitOpted) || "OPTBC".equals(maternityBenefitOpted))) {
								
								submetirityLimt = "30000";
							}
								pdfUtil.setOptionData(nomineDetails, "Sub Limit for Maternity", submetirityLimt);
							} else {
								pdfUtil.setOptionData(nomineDetails, "Maternity Benefit Opted", "No");
							}
					} else {
						pdfUtil.setOptionData(nomineDetails, "Maternity Benefit Opted", "No");
					}
				
				} else {
					
					String maternityBenefitOpted = clientobject.getObjPolicyEntryETT().getMaternityBenefitOpted();
	
					if (StringUtils.isNotBlank(maternityBenefitOpted)) {
						String answer = answerMap.get(maternityBenefitOpted);
						if (StringUtils.isNotBlank(answer)) {
							String insRelation = riskInfoReq.getInsRelation();								
							if (insRelation.equalsIgnoreCase("S") || insRelation.equalsIgnoreCase("SPOUSE") || insRelation.equalsIgnoreCase("L")) {
								pdfUtil.setOptionData(nomineDetails, "Maternity Benefit Opted", answer);
								String submetirityLimt = clientobject.getObjPolicyEntryETT().getSubLimitForMaternity();
	
								if (StringUtils.isNotBlank(maternityBenefitOpted) && ("OPTB".equals(maternityBenefitOpted)
											|| "OPTBC".equals(maternityBenefitOpted))) {
									submetirityLimt = "30000";
								}
								pdfUtil.setOptionData(nomineDetails, "Sub Limit for Maternity", submetirityLimt);
							} else {
								pdfUtil.setOptionData(nomineDetails, "Maternity Benefit Opted", "No");
							}
						} else {
							pdfUtil.setOptionData(nomineDetails, "Maternity Benefit Opted", "No");
						}
					} else {
						pdfUtil.setOptionData(nomineDetails, "Maternity Benefit Opted", "No");
					}
				}

				String womenCareOpted = clientobject.getObjPolicyEntryETT().getWomenCareOpted();

				String insRelation = riskInfoReq.getInsRelation();
				String insGender1 = riskInfoReq.getInsGender();
				if (StringUtils.isNotBlank(womenCareOpted) && BancsConstant.Y.equals(womenCareOpted)
						&& !insRelation.equals("D") && "F".equals(insGender1)) {
					pdfUtil.setOptionData(nomineDetails, "Women care Opted", "Yes");
				} else {
					pdfUtil.setOptionData(nomineDetails, "Women care Opted", "No");
				}

				String highEndDiagnostics = clientobject.getObjPolicyEntryETT().getHighEndDiagnostics();
				if (StringUtils.isNotBlank(highEndDiagnostics) && BancsConstant.Y.equals(highEndDiagnostics)) {
					pdfUtil.setOptionData(nomineDetails, "High end Diagnostics Opted", "Yes");
				} else {
					pdfUtil.setOptionData(nomineDetails, "High end Diagnostics Opted", "No");
				}

				String annualHealthCheck = clientobject.getObjPolicyEntryETT().getAnnualHealthCheck();
				if (StringUtils.isNotBlank(annualHealthCheck) && BancsConstant.Y.equals(annualHealthCheck)) {
					pdfUtil.setOptionData(nomineDetails, "Annual HealthCheckUp  Opted", "Yes");
				} else {
					pdfUtil.setOptionData(nomineDetails, "Annual HealthCheckUp  Opted", "No");
				}

				String limitlessCare = clientobject.getObjPolicyEntryETT().getLimitlessCare();
			
				logger.info("SuperStarPortabilityPdfForm.getProposalPDF(), limitlessCare :{}",limitlessCare);
				
				if(StringUtils.isNotBlank(clientobject.getFlexiAddons())) {
					
					FlexiAddons flexiAddons = mapper.readValue(clientobject.getFlexiAddons(), FlexiAddons.class);	
					
					if(StringUtils.isNotBlank(flexiAddons.getFlimitlesscareCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFlimitlesscareCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFlimitlesscareCoverYN()))) {
						
						pdfUtil.setOptionData(nomineDetails, "Limitless Care Opted", "Yes");
					} else {
						
						pdfUtil.setOptionData(nomineDetails, "Limitless Care Opted", "No");
					}
				} else {
					
					if (StringUtils.isNotBlank(limitlessCare) && BancsConstant.Y.equals(limitlessCare)) {
						pdfUtil.setOptionData(nomineDetails, "Limitless Care Opted", "Yes");
					} else {
						pdfUtil.setOptionData(nomineDetails, "Limitless Care Opted", "No");
					}
				}

				String reductionSpecificDisease = clientobject.getObjPolicyEntryETT().getReductionSpecificDisease();
				if (StringUtils.isNotBlank(reductionSpecificDisease)
						&& BancsConstant.Y.equals(reductionSpecificDisease)) {
					pdfUtil.setOptionData(nomineDetails, "Reduction of Specific disease waiting period Opted", "Yes");
				} else {
					pdfUtil.setOptionData(nomineDetails, "Reduction of Specific disease waiting period Opted", "No");
				}
				String internationalSecondOpinion = clientobject.getObjPolicyEntryETT().getInternationalSecondOpinion();
				if (StringUtils.isNotBlank(internationalSecondOpinion)
						&& BancsConstant.Y.equals(internationalSecondOpinion)) {
					pdfUtil.setOptionData(nomineDetails, "International Second Opinion", "Yes");
				} else {
					pdfUtil.setOptionData(nomineDetails, "International Second Opinion", "No");
				}

				String durableMedicalEquipment = clientobject.getObjPolicyEntryETT().getDurableMedicalEquipment();
				if (StringUtils.isNotBlank(durableMedicalEquipment)
						&& BancsConstant.Y.equals(durableMedicalEquipment)) {
					pdfUtil.setOptionData(nomineDetails, "Durable Medical Equipment Cover", "Yes");

				} else {
					pdfUtil.setOptionData(nomineDetails, "Durable Medical Equipment Cover", "No");
				}

				String compassionateVisit = clientobject.getObjPolicyEntryETT().getCompassionateVisit();
				if (StringUtils.isNotBlank(compassionateVisit) && BancsConstant.Y.equals(compassionateVisit)) {
					pdfUtil.setOptionData(nomineDetails, "Compassionate Visit Opted", "Yes");
				} else {
					pdfUtil.setOptionData(nomineDetails, "Compassionate Visit Opted", "No");
				}

				String hospitalcashOpted = clientobject.getObjPolicyEntryETT().getHospitalcashOpted();
				if (StringUtils.isNotBlank(hospitalcashOpted) && BancsConstant.Y.equals(hospitalcashOpted)) {
					pdfUtil.setOptionData(nomineDetails, "Hospital Cash Opted", "Y");
					String noOfDays = clientobject.getObjPolicyEntryETT().getHospitalCashDays();
					String hospitalCashBenefitPerDay = clientobject.getObjPolicyEntryETT()
							.getHospitalCashBenefitPerDay();
					pdfUtil.setOptionData(nomineDetails, "No of Days HOSPCASH", noOfDays);
					pdfUtil.setOptionData(nomineDetails, "Cash Limit Per Day", hospitalCashBenefitPerDay);

				} else {
					pdfUtil.setOptionData(nomineDetails, "Hospital Cash Opted", "N");
				}				
								
				String roomRentModification = clientobject.getObjPolicyEntryETT().getRoomRentModification(); 
				if (StringUtils.isNotBlank(roomRentModification)) {
					pdfUtil.setOptionData(nomineDetails, "Room Rent Modification Opted", roomRentModification);
				} else {
					pdfUtil.setOptionData(nomineDetails, "Room Rent Modification Opted", "N");
				}
				
				if(StringUtils.isNotBlank(clientobject.getFlexiAddons())) {
					
					FlexiAddons flexiAddons = mapper.readValue(clientobject.getFlexiAddons(), FlexiAddons.class);
					
					if(StringUtils.isNotBlank(flexiAddons.getFcoPaymentYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFcoPaymentYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFcoPaymentYN())) && StringUtils.isNotBlank(flexiAddons.getFcoPayment())) {
						
						pdfUtil.setOptionData(nomineDetails, "Voluntary co-payment Opted", (flexiAddons.getFcoPayment()+"%"));
					} else {
						
						pdfUtil.setOptionData(nomineDetails, "Voluntary co-payment Opted", "N");
					}					
					
					if(StringUtils.isNotBlank(flexiAddons.getFvoluntaryDeductibleYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFvoluntaryDeductibleYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFvoluntaryDeductibleYN())) && StringUtils.isNotBlank(flexiAddons.getFvoluntaryDeductible())) {
						
						pdfUtil.setOptionData(nomineDetails, "Voluntary Deductible Opted", flexiAddons.getFvoluntaryDeductible());
					} else {
						
						pdfUtil.setOptionData(nomineDetails, "Voluntary Deductible Opted", "N");
					}
				} else {
					
					String voluntaryCoPayment = clientobject.getObjPolicyEntryETT().getVoluntaryCoPayment();
					
					if (StringUtils.isNotBlank(voluntaryCoPayment)) {
						pdfUtil.setOptionData(nomineDetails, "Voluntary co-payment Opted", (voluntaryCoPayment+"%"));
					} else {
						pdfUtil.setOptionData(nomineDetails, "Voluntary co-payment Opted", "N");
					}
					
					String voluntaryDeductible = clientobject.getObjPolicyEntryETT().getVoluntaryDeductible();
		
					if (StringUtils.isNotBlank(voluntaryDeductible)) {
						pdfUtil.setOptionData(nomineDetails, "Voluntary Deductible Opted", voluntaryDeductible);
					} else {
						pdfUtil.setOptionData(nomineDetails, "Voluntary Deductible Opted", "N");
					}
				}

				String nRIDiscountOpted = clientobject.getObjPolicyEntryETT().getNRIDiscountOpted();
				if (StringUtils.isNotBlank(nRIDiscountOpted) && BancsConstant.Y.equals(nRIDiscountOpted)) {
					pdfUtil.setOptionData(nomineDetails, "NRI Discount Opted", "Yes");
				}
				
				if(StringUtils.isNotBlank(riskInfoReq.getFQuickShield())) {
					
					pdfUtil.setOptionData(nomineDetails, "Quick Shield Cover Opted", riskInfoReq.getFQuickShield());
				} else {
					
					String quickShield = riskInfoReq.getQuickShield();
		
					if (StringUtils.isNotBlank(quickShield)) {
		
						pdfUtil.setOptionData(nomineDetails, "Quick Shield Cover Opted", answerMap.get(quickShield));
					} else {
						pdfUtil.setOptionData(nomineDetails, "Quick Shield Cover Opted", "No");
					}	
				}

				String paCoverOpted = riskInfoReq.getPaCoverOpted();

				if (StringUtils.isNotBlank(paCoverOpted)) {
					String paSumInsured = riskInfoReq.getPaSumInsured();
					pdfUtil.setOptionData(nomineDetails, "PA Cover Opted", paCoverOpted);
					pdfUtil.setOptionData(nomineDetails, "PA Sum Insured", paSumInsured);
				} else {
					pdfUtil.setOptionData(nomineDetails, "PA Cover Opted", "No");
				}

				String smartNetWorkDiscount = clientobject.getObjPolicyEntryETT().getSmartNetworkdiscount();
				if (StringUtils.isNotBlank(smartNetWorkDiscount)) {

					pdfUtil.setOptionData(nomineDetails, "Smart NetWork Discount", smartNetWorkDiscount);

				} else {
					pdfUtil.setOptionData(nomineDetails, "Smart NetWork Discount", "No");
				}

				String reductionPedWaitPeriod = riskInfoReq.getReductionPedWaitPeriod();

				if (StringUtils.isNotBlank(reductionPedWaitPeriod)) {
					pdfUtil.setOptionData(nomineDetails, "Reduction of PED waiting period Opted",
							answerMap.get(reductionPedWaitPeriod));
				} else {
					pdfUtil.setOptionData(nomineDetails, "Reduction of PED waiting period Opted", "No");
				}
				
				if (StringUtils.isNotBlank(clientobject.getFlexiAddons())) {
					
					FlexiPdfOptionalCover.getFlexiPdfOptionalCover(pdfUtil, nomineDetails, riskInfoReq, clientobject);
				}

				if (riskSerialNo == riskInfo.size()) {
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
					
//					Datasss totalAmountData2 = new Datasss();
//					String gst = clientobject.getObjPolicyEntryETT().getGst();
//					totalAmountData2.setMediQuestions(
//							"<font color='#354BA0'>GST &nbsp;  &nbsp; &nbsp; &nbsp;&nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; &nbsp; </font>"
//									+ gst);
//					totalAmountData2.setColorText("N");
//					totalAmountData2.setLeftparamValue(null);
//					totalAmountData2.setRightLable(null);
//					totalAmountData2.setRightLableValue(null);
//					nomineDetails.add(totalAmountData2);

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
			
			InputStream reportStream = Thread.currentThread().getContextClassLoader().getResourceAsStream("ss2.jrxml");
			
			JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);

			JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, new JREmptyDataSource());

			ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
			JasperExportManager.exportReportToPdfStream(jasperPrint, outputStream);

			byte[] pdfBytes = outputStream.toByteArray();
			base64String = Base64.encodeBase64String(pdfBytes);
			String filename = clientobject.getLeadId() + "_p-SuperStarPortabilityForm.pdf";
			String fileName = "/purchaseAddOn/" + clientobject.getLeadId() + "_p-purchaseAddOn.pdf";
			uploadFileTos3bucket(new ByteArrayInputStream(outputStream.toByteArray()), fileName);

			if (prosalEntity != null && StringUtils.isNotBlank(prosalEntity.getProposalNumber())) {
				restTemplate.fileUploadUtilproposal(base64String, filename, prosalEntity);
			}

//			JasperExportManager.exportReportToPdfFile(jasperPrint, "D:\\" + filename);

		} catch (Exception ex) {
			
			logger.info("SuperStarPortabilityPdfForm.getProposalPDF(), message :{} - strackTrack :{}", ex.getMessage(), ex.getStackTrace());
			ex.printStackTrace();
		} finally {
			logger.info("PDF generated successfully");
		}

		return base64String;

	}

	private void uploadFileTos3bucket(InputStream inputStream, String filePath) {
		
		logger.info("SuperStarPortabilityPdfForm.uploadFileTos3bucket(), inputStream :{} - filePath:{} - webBucketName:{}",inputStream,filePath,webBucketName);
		try {
			S3Client s3Client = authenticateS3.s3Config();
		    PutObjectRequest putObjectRequest = PutObjectRequest.builder()
		        .bucket(webBucketName)
		        .key(filePath)
		        .contentType(MediaType.APPLICATION_PDF_VALUE)
		        .build();
		    s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(inputStream, inputStream.available()));
		    URL objectUrl = s3Client.utilities().getUrl(builder -> builder.bucket(webBucketName).key(filePath).build());
		    logger.info("SuperStarPortabilityPdfForm.uploadFileTos3bucket(), File uploaded successful on S3 : filePath : {} - objectUrl : {}", filePath,objectUrl.toString());
		} catch (Exception e) {
			e.printStackTrace();
		}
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

	public String getAbsolutePath(String fileName) {
		
		String filePath = null;
		
		try {
			String rootDirectory=System.getProperty("user.dir");
				
				logger.info("SuperStarPortabilityPdfForm.uploadFileTos3bucket(), filePath :{} - rootDirectory :{}",filePath,rootDirectory);		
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
	
	private static final Map<String , String> policyDetailsmap = new HashMap<String , String>() {
        {
            put("GRP_OTHER", "Group Policy of Other Company");
            put("GRP_STAR", "Group Policy of Star Health");
            put("RETAIL_POL", "Retail Policy");
        }};
        
    private String getPolicyStartDate(ClientRequestRoot clientRequestRoot) {
        	
        String rValue = BancsConstant.EMPTY_STR;        
        	
        if(Objects.nonNull(clientRequestRoot) && Objects.nonNull(clientRequestRoot.getObjPolicyEntryETT())) {
        	
        	RiskInfo riskInfo = proposalUtil.getRiskObject(clientRequestRoot);
        		
        	DetailsOfPrevPolicy detailsOfPrevPolicy = riskInfo.getDetailsOfPrevPolicy().get(0);
			
			String policyExpireDateStr = detailsOfPrevPolicy.getPolicyToDate();
       			
			DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
			
			LocalDate policyExpireDate = LocalDate.parse(policyExpireDateStr, dtf);
			
			LocalDate currentDate = LocalDate.now();							
			
			if(policyExpireDate.isBefore(currentDate)) {
				
				rValue = currentDate.format(dtf);
			} else if(policyExpireDate.isAfter(currentDate) || policyExpireDate.equals(currentDate)) {
				
				rValue = policyExpireDate.plusDays(1).format(dtf);
			} 
        }   
        	
        return rValue;
   }
           
    private String getPolicyExpireDate(ClientRequestRoot clientRequest, String startDate) {
    	
    	String rValue = BancsConstant.EMPTY_STR;
    	
    	if(Objects.nonNull(clientRequest) && Objects.nonNull(clientRequest.getObjPolicyEntryETT()) && StringUtils.isNotBlank(clientRequest.getObjPolicyEntryETT().getPeriod()) && StringUtils.isNotBlank(startDate)) {
    		
    		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    		
    		String policyPeriod = clientRequest.getObjPolicyEntryETT().getPeriod().split(" ")[0];
			
			LocalDate policyStartDate = LocalDate.parse(startDate, dtf);
			
			LocalDate policyExpireDate = policyStartDate.plusYears(Integer.parseInt(policyPeriod.trim())).minusDays(1);
			
			rValue = policyExpireDate.format(dtf);
    	}   
    	
    	return rValue;
    }
}