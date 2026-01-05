package com.shi.purchase.bancs.policycreation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.shi.purchase.bancs.entity.GenerateProposalEntity;
@Component
public class UIApprovalCallBackThread {
	@Autowired
	CreateCallback createCallback;

//	GenerateProposalEntity paymentObject;
//	String apiRequest;
//	String apiResponse;
//	CreateCallback createCallback;
//	String isNstp;
//
//	public UIApprovalCallBackThread(GenerateProposalEntity paymentObject, String apiRequest, String apiResponse,
//			CreateCallback createCallback,String isNstp) {
//
//		this.paymentObject = paymentObject;
//		this.apiRequest = apiRequest;
//		this.apiResponse = apiResponse;
//		this.createCallback = createCallback;
//		this.isNstp=isNstp;
//	}
//
//	@Override
//	public String call() throws Exception {
//
//		try {
//			createCallback.setApprovalData(paymentObject, apiRequest, apiResponse,isNstp);
//		} catch (Exception e) {
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//		}
//
//		return null;
//	}
//
//	public static void setCallBack(FutureTask<String> callBackFuture) {
//		try {
//			ExecutorService executor1 = Executors.newSingleThreadExecutor();
//			executor1.submit(callBackFuture);
//			ScheduledExecutorService cancelExecutor1 = Executors.newSingleThreadScheduledExecutor();
//			cancelExecutor1.schedule(() -> callBackFuture.cancel(true), 60, TimeUnit.SECONDS);
//		} catch (Exception e) {
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//		}
//	}
	public void UICallBackThread(GenerateProposalEntity paymentObject, String apiRequest, String apiResponse,String isNstp) {
		createCallback.setApprovalData(paymentObject, apiRequest, apiResponse,isNstp);
	}
	
}
