package com.shi.purchase.bancs.util;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CustomThreadNameExample {
	static ExecutorService executor = Executors.newFixedThreadPool(5, new CustomThreadFactory("Bancs-ckyc-Thread"));

	public static void main(String[] args) {
	for (int i=0;i<1200;i++) {
		CompletableFuture<Void> featureTaskCkyc = CompletableFuture
				.runAsync(() -> TestClass.sssTest(), executor);
	}
	executor.shutdown();
	}
}