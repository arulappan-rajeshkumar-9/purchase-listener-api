package com.shi.purchase.bancs.renewaladdon;

import java.util.concurrent.CompletableFuture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shi.purchase.bancs.IssueQuote.IssueQuoteService;
import com.shi.purchase.bancs.ckycDto.CKYCThread;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.generateProsal.GenerateProposal;
import com.shi.purchase.bancs.policycreation.PDFCreationThread;
import com.shi.purchase.bancs.policycreation.PolicyIssueQuote;
import com.shi.purchase.bancs.proposalpdfcreation.OtherProductsJasperPdfForm;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.uploaddocumentDetails.DocumentDetailService;
import com.shi.purchase.bancs.uploaddocumentDetails.DocumentThreadApi;
import com.shi.purchase.bancs.util.AddonProduct;
import com.shi.purchase.bancs.util.AmountValidationUtil;
import com.shi.purchase.bancs.util.BancsThreadPoolConfigUtil;
import com.shi.purchase.bancs.util.PIIDecryption;
import com.shi.purchase.controller.KafkaProducer;
import com.shi.purchase.renewal.service.BancsProposalForm;
import com.shi.purchase.staremi.ZohoService;

@Component
public class RenewalAddOnGenerateProposal {
	
	private static final Logger logger = LoggerFactory.getLogger(RenewalAddOnGenerateProposal.class);

	@Autowired
	GenerateProposal generateprosal;
	@Autowired
	DocumentDetailService documentService;
	
	@Autowired
	ZohoService zohoService; 

	@Autowired
	PolicyIssueQuote policyissueQuote;
	@Autowired
	AmountValidationUtil amtValidationUtil;
	@Autowired
	IssueQuoteService policyIssueQuote;
	@Autowired
	KafkaProducer kafkaRetry;

	@Autowired
	BancsProposalForm proposalPDF;

	@Autowired
	AddonProduct addOnProposal;

	@Autowired
	PDFCreationThread pdfCreationThread;
	@Autowired
	CKYCThread ckycThread;
	@Autowired
	DocumentThreadApi docuploadService;
	
	@Autowired
	private OtherProductsJasperPdfForm jasperPdfForm;
	
	private ObjectMapper mapper = new ObjectMapper();
	
	@Autowired	
	private PIIDecryption piiDecryption;

	public void doGenerateProposalForRenewalAddOn(String message) {
		
		logger.info("RenewalAddOnGenerateProposal.doGenerateProposalForRenewalAddOn(), requestId :{}",message);
		long startTime = System.currentTimeMillis();
		try {
			/** 1 Generate Prosal **/
			GenerateProposalEntity generateProposalObj = generateprosal.creatPolicy(String.valueOf(message));
			
			logger.info("RenewalAddOnGenerateProposal.doGenerateProposalForRenewalAddOn(), leadId :{} - generateProposalStatus :{}",generateProposalObj.getLeadId(),generateProposalObj.getIsGenerateProsalSuccess());
			
			ClientRequestRoot clientobject = mapper.readValue(getDecryptData(generateProposalObj.getClientRequest()), ClientRequestRoot.class);	
			
			if (generateProposalObj.getIsGenerateProsalSuccess()) {

				jasperPdfForm.getProposalPDF(generateProposalObj, clientobject);
				
				/** ckyc Start ***/
				CompletableFuture<Void> featureTaskCkyc = CompletableFuture.runAsync(() -> ckycThread.doTheCkyc(generateProposalObj, clientobject), BancsThreadPoolConfigUtil.ckycExecutor);
				
				/*** 2 document upload API ***/
				CompletableFuture<Void> featureTaskUploadDoc = CompletableFuture.runAsync(() -> docuploadService.doTheDocumentUpload(generateProposalObj, clientobject), BancsThreadPoolConfigUtil.docuploadExcutor);

				CompletableFuture<Void> combinedFuture = CompletableFuture.allOf(featureTaskCkyc, featureTaskUploadDoc);

				combinedFuture.thenRunAsync(() -> {
					policyissueQuote.sendTheIssueQuote(generateProposalObj);
				}, BancsThreadPoolConfigUtil.issueQuoteExecutor).join();

				logger.info("RenewalAddOnGenerateProposal.doGenerateProposalForRenewalAddOn(), Renewal PA Zoho Call Started");
				zohoService.addOnZohoCallBack(generateProposalObj);
				logger.info("RenewalAddOnGenerateProposal.doGenerateProposalForRenewalAddOn(), Renewal PA Zoho Call Ended");
				
				long endTime = System.currentTimeMillis();
				long seconds = (endTime - startTime) / 1000;

				logger.info("RenewalAddOnGenerateProposal.doGenerateProposalForRenewalAddOn(), Propsoal creation completed  without payment in sec :{}",seconds);
			} else {
				logger.info("Bancs policy  failed ");
			}
		} catch (Exception e) {
			
			logger.error("RenewalAddOnGenerateProposal.doGenerateProposalForRenewalAddOn(), message :{} - strackTrace :{}",e.getMessage(),e.getStackTrace());
			e.printStackTrace();
		} 
	}
	
	private String getDecryptData(String clientRequest) {
		
    	logger.info("RenewalAddOnGenerateProposal.doGenerateProposalForRenewalAddOn(), clientRequest :{}",clientRequest);
    		
    	try {
    			
    		ObjectNode objectNode = piiDecryption.getGenerateProposalClientRequestDecrptData(clientRequest);
    		return objectNode.toString();
    	} catch (Exception ex) {
    		logger.error("RenewalAddOnGenerateProposal.doGenerateProposalForRenewalAddOn(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
    		return clientRequest;
    	}
    }	
}
