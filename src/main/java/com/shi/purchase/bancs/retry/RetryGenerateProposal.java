/*
 * package com.shi.purchase.bancs.retry;
 * 
 * import java.util.ArrayList; import java.util.concurrent.FutureTask; import
 * java.util.stream.Collectors;
 * 
 * import org.apache.commons.lang.StringUtils; import org.slf4j.Logger; import
 * org.slf4j.LoggerFactory; import
 * org.springframework.beans.factory.annotation.Autowired; import
 * org.springframework.stereotype.Component;
 * 
 * import com.fasterxml.jackson.databind.ObjectMapper; import
 * com.shi.purchase.bancs.apiDto.PolicyGenerationRoot; import
 * com.shi.purchase.bancs.entity.GenerateProposalEntity; import
 * com.shi.purchase.bancs.entity.ProsalHistory; import
 * com.shi.purchase.bancs.generateProsal.Response; import
 * com.shi.purchase.bancs.policycreation.CreateCallback; import
 * com.shi.purchase.bancs.policycreation.GenerateProsal; import
 * com.shi.purchase.bancs.policycreation.UICallBackThread; import
 * com.shi.purchase.bancs.prosalreqestDto.AddOnProduct; import
 * com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot; import
 * com.shi.purchase.bancs.prosalreqestDto.GenerateProsalData; import
 * com.shi.purchase.bancs.prosalreqestDto.ProductCodeUtil; import
 * com.shi.purchase.bancs.repo.GenerateProposalRepo; import
 * com.shi.purchase.bancs.repo.ProsalHistoryRepo; import
 * com.shi.purchase.bancs.util.AddonProduct; import
 * com.shi.purchase.bancs.util.GenereateProposalUtil; import
 * com.shi.purchase.bancs.util.HttpConnection; import
 * com.shi.purchase.bancs.util.ResponseObj; import
 * com.shi.purchase.constant.BancsConstant; import
 * com.shi.purchase.constant.BancsMiddleWareConstant;
 * 
 * @Component public class RetryGenerateProposal { private static final Logger
 * logger = LoggerFactory.getLogger(GenerateProsal.class); private static String
 * Status = "Success"; private static int SuccessCode = 0;
 * 
 * @Autowired GenerateProposalRepo generateProsalRepo;
 * 
 * @Autowired ProsalHistoryRepo prosalHistoryRepo;
 * 
 * @Autowired GenerateProsalData generateProsalData;
 * 
 * @Autowired BancsMiddleWareConstant bancsMiddleWareConstant;
 * 
 * @Autowired HttpConnection httpConnection;
 * 
 * @Autowired ProductCodeUtil productUtil;
 * 
 * @Autowired GenereateProposalUtil generateProposalUtil;
 * 
 * @Autowired AddonProduct addonProduct;
 * 
 * @Autowired CreateCallback createCallback;
 * 
 * public GenerateProposalEntity creatPolicy(String id) {
 * 
 * 
 * 
 * Response generateProsalCoreResponse = null; ObjectMapper om = new
 * ObjectMapper(); ResponseObj apiresposeobj = null; GenerateProposalEntity
 * generateProposalEntity = null; try { generateProposalEntity =
 * generateProsalRepo.getProsalObject(String.valueOf(clientobject.getLeadId()));
 * ClientRequestRoot clientobject = om.readValue(proposalRequest,
 * ClientRequestRoot.class);
 * 
 * String memberCode = ""; String scrollNumber = "";
 * 
 * if (StringUtils.isEmpty(memberCode)) { if
 * (StringUtils.isNotBlank(propsoalReq.getProposeCode())) { memberCode =
 * propsoalReq.getProposeCode(); } } if
 * (StringUtils.isNotBlank(propsoalReq.getScrollNumber())) { scrollNumber =
 * propsoalReq.getScrollNumber(); } PolicyGenerationRoot policReqObj =
 * generateProsalData.getGenerateProsalData(clientobject, memberCode,
 * scrollNumber); String coreRequest = om.writeValueAsString(policReqObj);
 * 
 *//** checking the proposal already present or not **/
/*
 * 
 * Boolean isproposalAlreadyPresent =
 * generateProposalUtil.isAlreadyProposalPresent(generateProposalEntity); if
 * (isproposalAlreadyPresent) {
 * generateProposalUtil.saveTheErrorLogs(propsoalReq);
 * logger.info("same combination of proposal already present in DB....");
 * generateProposalEntity.setIsGenerateProsalSuccess(false); return
 * generateProposalEntity; }
 * 
 * String url = bancsMiddleWareConstant.getBaseurl() +
 * bancsMiddleWareConstant.getGenerateprosalUrl();
 * generateProposalEntity.setClientRequest(proposalRequest);
 * generateProposalEntity.setRecepitAmount(propsoalReq.getReceiptAmount());
 * generateProposalEntity.setRequestId(id);
 * generateProposalEntity.setClinetObject(clientobject);
 * generateProposalEntity.setCoreRequest(coreRequest);
 * generateProposalEntity.setLeadId(String.valueOf(clientobject.getLeadId()));
 * generateProposalEntity.setQuoteId(clientobject.getQuoteId());
 * generateProposalEntity.setPolicyStaus(BancsConstant.I);
 * generateProposalEntity.setIsGenerateProsalSuccess(false);
 * generateProposalEntity.setSourceSystem(clientobject.getSourceSystem());
 * generateProposalEntity.setCallBackUrl(clientobject.getCallBackUrl());
 * generateProposalEntity.setDivnCode(clientobject.objPolicyEntryETT.getDivnCode
 * ());
 * generateProposalEntity.setProductCode(productUtil.getData().getProductId());
 * generateProposalEntity.setProductDesc(productUtil.getData().getProductDesc())
 * ; generateProposalEntity.setProductType(clientobject.getProductType());
 * generateProposalEntity.setCreatedDate(new java.sql.Date(new
 * java.util.Date().getTime())); generateProposalEntity.setUpdateDate(new
 * java.sql.Date(new java.util.Date().getTime())); apiresposeobj =
 * httpConnection.getResponsefrmApi(url, coreRequest, false,
 * "GENPROPOSALCONNECTIONTIMEOUT"); logger.info("core Response***" +
 * apiresposeobj.getCoreResponse()); logger.info("response from api  " +
 * apiresposeobj.getIsSuccess()); if (apiresposeobj.getIsSuccess()) {
 * generateProposalEntity.setCoreResponse(apiresposeobj.getCoreResponse());
 * generateProsalCoreResponse = om.readValue(apiresposeobj.getCoreResponse(),
 * Response.class);
 * generateProposalEntity.setGenerateProposalRes(generateProsalCoreResponse);
 * int errorCode = generateProsalCoreResponse.getErrorCode(); String errorDesc =
 * generateProsalCoreResponse.getErrorDescription(); logger.info("error code***"
 * + errorCode); logger.info("error errorDesc***" + errorDesc); if (errorCode ==
 * SuccessCode && Status.equals(errorDesc)) {
 *//** insert the success response in the databse **//*
														 * 
														 * String isAddonProduct =
														 * clientobject.getObjPolicyEntryETT().getAddOnProductYN();
														 * logger.info("Addon product Entering******" + isAddonProduct);
														 * 
														 * if (StringUtils.isEmpty(memberCode)) {
														 * 
														 * memberCode = generateProsalCoreResponse.getProposerCode(); }
														 * generateProposalEntity.setProposerCode(memberCode);
														 * 
														 * if (StringUtils.isNotBlank(isAddonProduct) &&
														 * BancsConstant.Y.equals(isAddonProduct)) {
														 * 
														 * ArrayList<AddOnProduct> addonArrayList =
														 * clientobject.getObjPolicyEntryETT().getAddOnProduct(); String
														 * leadIds = addonArrayList.stream().map(s ->
														 * Integer.toString(s.getLeadId()))
														 * .collect(Collectors.joining(","));
														 * generateProposalEntity.setAddProductLeadIDs(leadIds);
														 * generateProposalEntity.setIsAddonProduct(BancsConstant.Y);
														 * addonProduct.sendAddonProductkafa(proposalRequest,
														 * memberCode, scrollNumber); }
														 * 
														 * if (BancsConstant.AACCIND2.equals(productUtil.getData().
														 * getProductId())) { String amount =
														 * generateProsalCoreResponse.getTotalPremiumAfterDiscount();
														 * generateProposalEntity.setFirstInstallmentAmout(amount);
														 * 
														 * } else { generateProposalEntity
														 * .setFirstInstallmentAmout(generateProsalCoreResponse.
														 * getFirstInstallmentPremium()); }
														 * generateProposalEntity.setProposalErrorDesc(errorDesc);
														 * generateProposalEntity.setProposalStausCode(apiresposeobj.
														 * getHttpStatusCode());
														 * generateProposalEntity.setProposalNumber(
														 * generateProsalCoreResponse.getProposalNumber());
														 * generateProposalEntity.setIsGenerateProsalSuccess(true);
														 * 
														 * } else { generateProposalEntity.setFirstInstallmentAmout("");
														 * generateProposalEntity.setProposerCode("");
														 * generateProposalEntity.setProposalErrorDesc(errorDesc);
														 * generateProposalEntity.setProposalStausCode(apiresposeobj.
														 * getHttpStatusCode());
														 * generateProposalEntity.setIsGenerateProsalSuccess(false); } }
														 * else { if (apiresposeobj.getIsoccureEexcptionCathBlock()) {
														 * generateProposalEntity.setProposerCode("");
														 * generateProposalEntity.setCoreResponse(apiresposeobj.
														 * getCoreResponse());
														 * generateProposalEntity.setProposalErrorDesc(apiresposeobj.
														 * getErroCodeDesc());
														 * generateProposalEntity.setIsGenerateProsalSuccess(false); } }
														 * } catch (Exception e) {
														 * 
														 * generateProposalEntity.setIsGenerateProsalSuccess(false);
														 * generateProposalEntity.setProposalErrorDesc(e.getMessage());
														 * e.printStackTrace();
														 * 
														 * } finally { generateProsalRepo.save(generateProposalEntity);
														 * String status = BancsConstant.SUCCESS; if
														 * (!generateProposalEntity.getIsGenerateProsalSuccess()) {
														 * status = BancsConstant.FAIL; } FutureTask<ResponseObj>
														 * callBackFuture = new FutureTask<>( new
														 * UICallBackThread(generateProposalEntity, status,
														 * createCallback));
														 * UICallBackThread.setCallBack(callBackFuture);
														 * 
														 * } return generateProposalEntity; }
														 * 
														 * }
														 */