package com.shi.purchase.bancs.emiCancel;

import java.sql.Date;
import java.util.ArrayList;

import org.apache.commons.lang.ObjectUtils;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Component;

import com.shi.purchase.bancs.entity.CancelEmiEntity;
import com.shi.purchase.bancs.uploaddocumentDetails.DocumentData;
import com.shi.purchase.bancs.uploaddocumentDetails.DocumentDetail;
import com.shi.purchase.controller.AppConstants;

@Component
public class CancelEmiUtils {

	public DocumentData prepareBancsUploadDocReq(CancelEmiEntity ett, String fileName) {
		DocumentData req = new DocumentData();
		DocumentDetail doc = new DocumentDetail();
		doc.setOperationCode(AppConstants.ADD);
		doc.setDocumentType(AppConstants.GHD_DOC_TYPE);
		doc.setDocumentCode("");
		doc.setFileName(fileName);

		req.setServiceTransactionId(AppConstants.DEFAULT_TRANS_ID);
		req.setBusinessChannel(AppConstants.BUSINESS_CHANNEL_D2C);
		req.setUserCode(AppConstants.BUSINESS_CHANNEL_D2C);
		req.setRoleCode(AppConstants.ROLE_CODE);
		req.setLevel(AppConstants.POLICY_TEXT);
		req.setProposalNumber(ObjectUtils.toString(ett.getPolicyNo(), ""));
		req.setRiskSerialNumber("");
		req.setMemberCode("");
		req.setPartyCode("");
		req.setCoverCode("");

		ArrayList<DocumentDetail> docDet = new ArrayList<>();
		docDet.add(doc);
		req.setDocumentDetails(docDet);
		return req;
	}

	public Date getDateTime() {
		return new java.sql.Date(new java.util.Date().getTime());
	}

	public ClientHttpRequestFactory customClientHttpRequestFactory() {
		HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory();
		factory.setConnectTimeout(AppConstants.CONNECT_TIMEOUT);
		factory.setReadTimeout(AppConstants.READ_TIMEOUT);
		return factory;
	}

}
