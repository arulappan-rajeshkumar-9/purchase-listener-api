package com.shi.purchase.bancs.uploaddocumentDetails;

import java.util.concurrent.Callable;

import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.prosalreqestDto.DocumentTypes;
import com.shi.purchase.bancs.prosalreqestDto.RestTemplateFileUpload;
import com.shi.purchase.utility.PurchaseUtility;

public class FileUploadThread implements Callable<String> {

	String fileName;
	String request;
	String url;
	GenerateProposalEntity generateProposalEntity;
	RestTemplateFileUpload fileuploadService;
	DocumentTypes doc;
	PurchaseUtility util;

	public FileUploadThread(String fileName, String request, String url, GenerateProposalEntity generateProposalEntity,
			RestTemplateFileUpload fileuploadService, DocumentTypes doc, PurchaseUtility util) {

		this.fileName = fileName;
		this.request = request;
		this.url = url;
		this.generateProposalEntity = generateProposalEntity;
		this.fileuploadService = fileuploadService;
		this.doc = doc;
		this.util = util;
	}

	@Override
	public String call() throws Exception {
		try {
			
			String base64 =  util.getFileFromS3(doc.getDocFilePath(), "STAR_PURCHASE");
			fileuploadService.fileUploadUtil(base64, fileName, request, url, generateProposalEntity, doc);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

}
