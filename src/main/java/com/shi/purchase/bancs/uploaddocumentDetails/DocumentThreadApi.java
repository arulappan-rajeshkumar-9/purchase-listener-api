package com.shi.purchase.bancs.uploaddocumentDetails;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;

@Component
public class DocumentThreadApi {
	@Autowired
	DocumentDetailService documentService;

	public String doTheDocumentUpload(GenerateProposalEntity obj, ClientRequestRoot clientobject) {
		documentService.uploadDocument(obj, clientobject);
		return "";
	}
}
