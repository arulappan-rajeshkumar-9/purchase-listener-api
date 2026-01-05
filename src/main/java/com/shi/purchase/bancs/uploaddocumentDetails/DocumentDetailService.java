package com.shi.purchase.bancs.uploaddocumentDetails;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.prosalreqestDto.DocumentTypes;
import com.shi.purchase.bancs.prosalreqestDto.GetFileList;
import com.shi.purchase.bancs.prosalreqestDto.ProductCodeUtil;
import com.shi.purchase.bancs.prosalreqestDto.RestTemplateFileUpload;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;
import com.shi.purchase.bancs.retry.BancsRetryUtil;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.constant.BancsMiddleWareConstant;
import com.shi.purchase.utility.PurchaseUtility;

@Component
public class DocumentDetailService {

	@Autowired
	PurchaseUtility util;
	@Autowired
	RestTemplateFileUpload fileUpload;
	@Autowired
	GenerateProposalRepo genrpo;
	@Autowired
	BancsMiddleWareConstant props;
	@Autowired
	ProductCodeUtil productUtil;
	@Autowired
	ProposalUtil proposalutil;
	@Autowired
	BancsRetryUtil bancsRetry;
	@Autowired
	RestTemplateFileUpload fileuploadService;
	
	@Autowired
	private GetFileList ss;

	private static final Logger logger = LoggerFactory.getLogger(DocumentDetailService.class);

	public void uploadDocument(GenerateProposalEntity obj, ClientRequestRoot clientobject) {
		logger.info("entering the ddddddocument");
		String url = props.getBaseurl().concat(props.getUploadocuments());

//		GetFileList ss = new GetFileList();
		List<DocumentTypes> listFile = ss.Data(obj, clientobject);
		logger.info("final document size****" + listFile.size());

		String productId = productUtil.getProductDetails(clientobject.getProductCode()).getProductId();
		String jsonData = "";
		String docReplaceNames = proposalutil.getCommonMessage("DOC_NAME", productId);
		logger.info("docNames json****" + docReplaceNames);
		HashMap<String, String> docNameshm = proposalutil.jsonTohasMap(docReplaceNames);
		logger.info("HM json****" + docNameshm);
		for (DocumentTypes doc : listFile) {
			
			
			
			ArrayList<DocumentDetail> documentDetails = new ArrayList<>();
			DocumentDetail docDetails = new DocumentDetail();
			DocumentData documentdata = new DocumentData();
			documentdata.setServiceTransactionId(obj.getProposalNumber());
			documentdata.setBusinessChannel(props.getBussinesscode());
			documentdata.setUserCode(props.getBussinesschanel());
			documentdata.setRoleCode(props.getRolecode());
			if(doc.getDocType().equalsIgnoreCase("FormA")) {
				continue;
			}
			
			if (doc.getDocType().equalsIgnoreCase("PPC") || doc.getDocType().equalsIgnoreCase("FormA")) {
				documentdata.setLevel("POLICY");
				documentdata.setProposalNumber(obj.getProposalNumber());
				documentdata.setMemberCode("");
				documentdata.setPartyCode("");
			} else {
				documentdata.setLevel("RISK PARTY");
				documentdata.setProposalNumber(obj.getProposalNumber());
				documentdata.setMemberCode(doc.getMemberCode());
			}
			documentdata.setRiskSerialNumber("");

			documentdata.setCoverCode("");
			documentdata.setPartyCode("");

			String filenamearray[] = doc.getDocFilePath().split("/");
			String name = filenamearray[filenamearray.length - 1];

			docDetails.setFileName(name);
			logger.info("document type**" + doc.getDocType());
			
			if (StringUtils.isNotBlank(docReplaceNames)) {
				if (StringUtils.isNotBlank(doc.getDocType())) {
					String docNames = docNameshm.get(doc.getDocType());
					logger.info("document docNames docNames****" + docNames);
					if (StringUtils.isNotBlank(docNames)) {
						docDetails.setDocumentType(docNames);
					} else {
						docDetails.setDocumentType(doc.getDocType().replace("_", " "));
					}
				}
			}

			docDetails.setOperationCode("ADD");

			documentDetails.add(docDetails);

			documentdata.setDocumentDetails(documentDetails);

			ObjectMapper om = new ObjectMapper();

			try {
				jsonData = om.writeValueAsString(documentdata);
				logger.info("document json data***" + jsonData);

				String base64 = util.getFileFromS3(doc.getDocFilePath(), "STAR_PURCHASE");
				fileuploadService.fileUploadUtil(base64, name, jsonData, url, obj, doc);

			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}
}
