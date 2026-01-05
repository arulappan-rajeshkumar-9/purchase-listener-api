package com.shi.purchase.bancs.policycreation;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.proposalpdfcreation.OtherProductsJasperPdfForm;
import com.shi.purchase.bancs.proposalpdfcreation.PortabilityFormAPDFGeneration;
import com.shi.purchase.bancs.proposalpdfcreation.PortabilityProductsPdfForm;
import com.shi.purchase.bancs.proposalpdfcreation.ProposalPDFForm;
import com.shi.purchase.bancs.proposalpdfcreation.SuperStarPortabilityPdfForm;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.superstar.SuperStarProposalPdfForm;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.constant.BancsConstant;

@Component
public class PDFCreationThread {
	
	private static final Logger logger = LoggerFactory.getLogger(PDFCreationThread.class);

	@Value("${spring.profiles.active:}")
	private String activeProfiles;

	@Autowired
	SuperStarProposalPdfForm superStarPdfutil;

	@Autowired
	private ProposalPDFForm proposalForm;

	@Autowired
	private OtherProductsJasperPdfForm otherProductsJasperPdfForm;
	
	@Autowired
	private PortabilityProductsPdfForm portabilityProductsPdfForm;
	
	@Autowired
	private SuperStarPortabilityPdfForm superStarPortabilityPdfForm;

	@Autowired
	ProposalUtil ProsalUtil;
	
	@Autowired
	PortabilityFormAPDFGeneration portPDf;

	public void doThePDFUpload(GenerateProposalEntity generateProposalEntity, ClientRequestRoot clientobject) {
		try {
			
			String portablility = ProsalUtil.getRiskObject(clientobject).getPortabilityYN();
			
			if(BancsConstant.SUPERSTARPRODUCT.equals(generateProposalEntity.getProductCode()) && BancsConstant.Y.equals(portablility)) {
				
				portPDf.getFormAPDF(generateProposalEntity, clientobject);
				superStarPortabilityPdfForm.getProposalPDF(generateProposalEntity, clientobject);
			} else if (BancsConstant.SUPERSTARPRODUCT.equals(generateProposalEntity.getProductCode())) {

				proposalForm.getProposalPDF(generateProposalEntity, clientobject);
			} else if (StringUtils.isNotBlank(portablility) && BancsConstant.Y.equals(portablility)) {
				
				portPDf.getFormAPDF(generateProposalEntity, clientobject);
				portabilityProductsPdfForm.getProposalPDF(generateProposalEntity, clientobject);
			} else {

				otherProductsJasperPdfForm.getProposalPDF(generateProposalEntity, clientobject);
			}
		} catch (Exception e) {

			logger.error("PDFCreationThread.doThePDFUpload(), message :{} - strackTrace :{}",e.getMessage(),e.getStackTrace());
			e.printStackTrace();
		}
	}

}
