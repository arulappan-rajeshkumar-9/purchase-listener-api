package com.shi.purchase.bancs.policycreation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ExtraAmountLoadingThread {
//	@Autowired
//	CreateCallback createCallback;
//	GenerateProposalEntity generateProposal;
//	String extraAmout;
//	CreateCallback createCallback;
//	private static final Logger logger = LoggerFactory.getLogger(ExtraAmountLoadingThread.class);
//
//	public ExtraAmountLoadingThread(GenerateProposalEntity generateProposal, String extraAmout, CreateCallback createCallback) {
//		this.generateProposal = generateProposal;
//		this.extraAmout = extraAmout;
//		this.createCallback=createCallback;
//	}
//
//	@Override
//	public String call() throws Exception {
//		try {
//			logger.info("extra amount thread starting****");
//			createCallback.pedLoadingProposal(generateProposal, extraAmout);
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//		return "ss";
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
	//createCallback.pedLoadingProposal(generateProposal, extraAmout);
}
