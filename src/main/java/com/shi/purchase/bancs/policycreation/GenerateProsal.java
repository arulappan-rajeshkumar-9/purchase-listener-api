package com.shi.purchase.bancs.policycreation;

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
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.uploaddocumentDetails.DocumentThreadApi;
import com.shi.purchase.bancs.util.AmountValidationUtil;
import com.shi.purchase.bancs.util.BancsThreadPoolConfigUtil;
import com.shi.purchase.bancs.util.PIIDecryption;

@Component
public class GenerateProsal {

	/** 1) GenerateProposal ***/
	private static final Logger logger = LoggerFactory.getLogger(GenerateProsal.class);

	@Autowired
	GenerateProposal generateprosal;
	@Autowired
	PolicyIssueQuote policyissueQuote;
	@Autowired
	AmountValidationUtil amtValidationUtil;
	@Autowired
	IssueQuoteService policyIssueQuote;
	@Autowired
	PDFCreationThread pdfCreationThread;
	@Autowired
	CKYCThread ckycThread;
	@Autowired
	DocumentThreadApi docuploadService;
	
	private ObjectMapper mapper = new ObjectMapper();
	
	@Autowired	
	private PIIDecryption piiDecryption;
	
	public void doGenerateProposal(String message) {

		logger.info("GenerateProsal.doGenerateProposal(), message :{}",message);
		long startTime = System.currentTimeMillis();
		try {
			
			/** 1 Generate Prosal **/
			GenerateProposalEntity generateProposalObj = generateprosal.creatPolicy(String.valueOf(message));

			logger.info("GenerateProsal.doGenerateProposal(), leadId :{} - generateProposalStatus :{}",generateProposalObj.getLeadId(),generateProposalObj.getIsGenerateProsalSuccess());
			
			ClientRequestRoot clientobject = mapper.readValue(getDecryptData(generateProposalObj.getClientRequest()), ClientRequestRoot.class);	
			
			if (generateProposalObj.getIsGenerateProsalSuccess()) {
				
				/** pdf Start ***/
				CompletableFuture.runAsync(() -> {

						pdfCreationThread.doThePDFUpload(generateProposalObj, clientobject);
					}, BancsThreadPoolConfigUtil.pdfThread);

				/** ckyc Start ***/
				CompletableFuture<Void> featureTaskCkyc = CompletableFuture.runAsync(
						() -> ckycThread.doTheCkyc(generateProposalObj, clientobject), BancsThreadPoolConfigUtil.ckycExecutor);

				/*** 2 document upload API ***/

				CompletableFuture<Void> featureTaskUploadDoc = CompletableFuture.runAsync(
						() -> docuploadService.doTheDocumentUpload(generateProposalObj, clientobject),
						BancsThreadPoolConfigUtil.docuploadExcutor);

				CompletableFuture<Void> combinedFuture = CompletableFuture.allOf(featureTaskCkyc, featureTaskUploadDoc);
				
				combinedFuture.thenRunAsync(() -> {
					policyissueQuote.sendTheIssueQuote(generateProposalObj);
				}, BancsThreadPoolConfigUtil.issueQuoteExecutor).join();

				long endTime = System.currentTimeMillis();
				long seconds = (endTime - startTime) / 1000;

				logger.info("GenerateProsal.doGenerateProposal(), Propsoal creation completed  without payment in sec :{}",seconds);
			} else {

				logger.info("GenerateProsal.doGenerateProposal(), generate proposal failed!.");
			}

		} catch (Exception e) {
			
			logger.error("GenerateProsal.doGenerateProposal(), message :{} - strackTrace :{}",e.getMessage(),e.getStackTrace());
			e.printStackTrace();
		}
	}

	private String getDecryptData(String clientRequest) {
		
    	logger.info("GenerateProsal.getDecryptData(), clientRequest :{}",clientRequest);
    		
    	try {
    			
    		ObjectNode objectNode = piiDecryption.getGenerateProposalClientRequestDecrptData(clientRequest);
    		return objectNode.toString();
    	} catch (Exception ex) {
    		logger.error("GenerateProsal.getDecryptData(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
    		return clientRequest;
    	}
    }
}
