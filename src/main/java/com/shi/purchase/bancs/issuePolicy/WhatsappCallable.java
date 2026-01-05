package com.shi.purchase.bancs.issuePolicy;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import com.shi.purchase.bancs.util.WhatsappUtil;

public class WhatsappCallable implements Callable<String> {
	String LeadId;
	String PolicyNumber;
	WhatsappUtil smsUtil;

	public WhatsappCallable(String leadId, String policyNumber, WhatsappUtil smsUtil) {

		this.LeadId = leadId;
		this.PolicyNumber = policyNumber;
		this.smsUtil = smsUtil;
	}

	@Override
	public String call() throws Exception {
		try {
			smsUtil.sendMsg(LeadId, PolicyNumber);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return null;
	}

	public static void setCallBack(FutureTask<String> callBackwhatsapp) {
		try {
			ExecutorService executor1 = Executors.newSingleThreadExecutor();
			executor1.submit(callBackwhatsapp);
			ScheduledExecutorService cancelExecutor1 = Executors.newSingleThreadScheduledExecutor();
			cancelExecutor1.schedule(() -> callBackwhatsapp.cancel(true), 120, TimeUnit.SECONDS);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
}
