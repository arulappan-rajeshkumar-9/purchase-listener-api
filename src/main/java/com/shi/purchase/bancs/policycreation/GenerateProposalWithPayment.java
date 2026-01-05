package com.shi.purchase.bancs.policycreation;

import java.util.concurrent.CompletableFuture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shi.purchase.bancs.CollectPremium.CollectPremiumService;
import com.shi.purchase.bancs.IssueQuote.IssueQuoteService;
import com.shi.purchase.bancs.ckycDto.BancsCKYC;
import com.shi.purchase.bancs.ckycDto.CKYCThread;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.generateProsal.GenerateProposal;
import com.shi.purchase.bancs.proposalpdfcreation.ProposalPDFForm;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.uploaddocumentDetails.DocumentThreadApi;
import com.shi.purchase.bancs.util.AmountValidationUtil;
import com.shi.purchase.bancs.util.BancsThreadPoolConfigUtil;
import com.shi.purchase.bancs.util.PIIDecryption;

@Component
public class GenerateProposalWithPayment {
	private static final Logger logger = LoggerFactory.getLogger(GenerateProposalWithPayment.class);

	@Autowired
	GenerateProposal generateprosal;
	@Autowired
	BancsCKYC ckycUtil;
	@Autowired
	PolicyIssueQuote policyissueQuote;
	@Autowired
	IssueQuoteService policyIssueQuote;

	@Autowired
	ProposalPDFForm proposalPdf;

	@Autowired
	AmountValidationUtil amtValidationUtil;
	@Autowired
	CollectPremiumService collectPreiumService;

	@Autowired
	PDFCreationThread pdfCreationThread;
	@Autowired
	CKYCThread ckycThread;
	@Autowired
	DocumentThreadApi docuploadService;
	
	private ObjectMapper mapper = new ObjectMapper();
	
	@Autowired	
	private PIIDecryption piiDecryption;

	public void doProposalWithPayment(String id) {
		
		logger.info("GenerateProposalWithPayment.doProposalWithPayment(), requestId :{}",id);
		
		try {
			GenerateProposalEntity generateProposalObj = generateprosal.creatPolicy(String.valueOf(id));

			logger.info("GenerateProposalWithPayment.doProposalWithPayment(), leadId :{} - generateProposalStatus :{}",generateProposalObj.getLeadId(),generateProposalObj.getIsGenerateProsalSuccess());
			
			ClientRequestRoot clientobject = mapper.readValue(getDecryptData(generateProposalObj.getClientRequest()), ClientRequestRoot.class);			
			
			if (generateProposalObj.getIsGenerateProsalSuccess()) {

				CompletableFuture.runAsync(() -> pdfCreationThread.doThePDFUpload(generateProposalObj, clientobject),BancsThreadPoolConfigUtil.pdfThread);

				/** ckyc Start ***/
				CompletableFuture<Void> featureTaskCkyc = CompletableFuture.runAsync(() -> ckycThread.doTheCkyc(generateProposalObj, clientobject), BancsThreadPoolConfigUtil.ckycExecutor);
				
				/*** document upload API ***/
				CompletableFuture<Void> featureTaskUploadDoc = CompletableFuture.runAsync(() -> docuploadService.doTheDocumentUpload(generateProposalObj, clientobject),BancsThreadPoolConfigUtil.docuploadExcutor);
			
				Boolean isCollectPreiumIsTrue = collectPreiumService.getCollectPremiumData(generateProposalObj.getLeadId(), generateProposalObj.getProposalNumber());

				logger.info("GenerateProposalWithPayment.doProposalWithPayment(), collect premium status :{}",isCollectPreiumIsTrue);
				
				Boolean isAmountValid = amtValidationUtil.getamountValidation(generateProposalObj);
				
				logger.info("GenerateProposalWithPayment.doProposalWithPayment(), isAmountValid :{}",isAmountValid);

				CompletableFuture<Void> combinedFuture = CompletableFuture.allOf(featureTaskCkyc, featureTaskUploadDoc);
				
				combinedFuture.thenRunAsync(() -> {
					policyissueQuote.sendTheIssueQuote(generateProposalObj);
				}, BancsThreadPoolConfigUtil.issueQuoteExecutor).join();

			} else {

				logger.info("GenerateProposalWithPayment.doProposalWithPayment(), generate proposal failed!.");
			}
		} catch (Exception e) {
			
			logger.error("GenerateProposalWithPayment.doProposalWithPayment(), message :{} - strackTrace :{}",e.getMessage(),e.getStackTrace());
			e.printStackTrace();
		}
	}
	
	private String getDecryptData(String clientRequest) {
		
    	logger.info("GenerateProposalWithPayment.doProposalWithPayment(), clientRequest :{}",clientRequest);
    		
    	try {
    			
    		ObjectNode objectNode = piiDecryption.getGenerateProposalClientRequestDecrptData(clientRequest);
    		return objectNode.toString();
    	} catch (Exception ex) {
    		logger.error("GenerateProposalWithPayment.doProposalWithPayment(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
    		return clientRequest;
    	}
    }
}
