package com.shi.purchase.bancs.util;

import com.shi.purchase.bancs.generateProsal.Response;
import com.shi.purchase.bancs.ploicypaymentdetails.ProccedPurchaseRequest;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;

import lombok.Data;

@Data
public class ResponseObj {

	Boolean isSuccess;
	String coreResponse;
	String quoteId;
	String proposalNumber;
	String cleintPayloadRequest;
	String generatePolicyCoreReq;
	ProccedPurchaseRequest paymentResponse;
	Response generatePropsoalResponse;
	ClientRequestRoot cleintPayloadObject;
    String HttpStatusCode;
    String requestId;
    Long createProsalId;
    String LeadId;
    int errorCode;
    String errorDesc;
    String proposalMemberCode;
    Boolean isPaymentDone;
   String request;
   String statusCode;
   String erroCodeDesc;
   String isAddonProduct;
   Boolean isoccureEexcptionCathBlock;
}
