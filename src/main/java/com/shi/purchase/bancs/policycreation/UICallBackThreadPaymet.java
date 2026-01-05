package com.shi.purchase.bancs.policycreation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class UICallBackThreadPaymet {

	@Autowired
	CreateCallback callback;
	
//	String recepitNumber;
//	String transNumber;
//	String callbackurl;
//	String QuoteId;
//	String isInstallMent;
//	String errorMessage;
//	CreateCallback callback;
//	String LeadId;
//
//	public UICallBackThreadPaymet(String recepitNumber, String transNumber, String callbackurl, String quoteId,
//			String isInstallMent, String errorMessage, CreateCallback callback,String extraAmount ) {
//
//		this.recepitNumber = recepitNumber;
//		this.transNumber = transNumber;
//		this.callbackurl = callbackurl;
//		this.QuoteId = quoteId;
//		this.isInstallMent = isInstallMent;
//		this.errorMessage = errorMessage;
//		this.callback = callback;
//		this.LeadId=extraAmount;
//	
//	}
//
//	@Override
//	public String call() throws Exception {
//		try {
//			callback.setApprovalDataPayment(recepitNumber, transNumber, callbackurl, QuoteId, isInstallMent, errorMessage,LeadId);
//			return QuoteId;
//		} catch (Exception e) {
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//		}
//		return QuoteId;
//	}
//
//	public static void setCallBack(FutureTask<String> callBackFuture) {
//		ExecutorService executor1 = Executors.newSingleThreadExecutor();
//		executor1.submit(callBackFuture);
//		ScheduledExecutorService cancelExecutor1 = Executors.newSingleThreadScheduledExecutor();
//		cancelExecutor1.schedule(() -> callBackFuture.cancel(true), 60, TimeUnit.SECONDS);
//	}

	public void dotheUICallBackForPayment(String recepitNumber, String transNumber, String callbackurl, String quoteId,
			String isInstallMent, String errorMessage, String extraAmount, String LeadId) {
		callback.setApprovalDataPayment(recepitNumber, transNumber, callbackurl, quoteId, isInstallMent, errorMessage,
				LeadId);
	}

}
