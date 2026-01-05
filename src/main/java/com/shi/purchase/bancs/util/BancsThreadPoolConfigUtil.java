package com.shi.purchase.bancs.util;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BancsThreadPoolConfigUtil {
	// static ExecutorService uiCallBakExcutor = Executors.newFixedThreadPool(5, new
	// CustomThreadFactory("Bancs-UI-Call-Back-Thread"));

	public static ExecutorService ckycExecutor = Executors.newFixedThreadPool(20,
			new CustomThreadFactory("Bancs-ckyc-Thread"));
	public static ExecutorService docuploadExcutor = Executors.newFixedThreadPool(20,
			new CustomThreadFactory("Bancs-documentUpload-Thread"));

	public static ExecutorService issueQuoteExecutor = Executors.newFixedThreadPool(20,
			new CustomThreadFactory("Bancs-issueQuote-Thread"));

	public static ExecutorService pdfThread = Executors.newFixedThreadPool(20,
			new CustomThreadFactory("Bancs-PDF-Thread"));

	public static ExecutorService uiThread = Executors.newFixedThreadPool(20,
			new CustomThreadFactory("Bancs-UI-Thread"));
	public static ExecutorService paymentResponseThread = Executors.newFixedThreadPool(20,
			new CustomThreadFactory("Bancs-UI-Payment Thread"));
}
