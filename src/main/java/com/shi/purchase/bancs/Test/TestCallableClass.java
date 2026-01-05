package com.shi.purchase.bancs.Test;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class TestCallableClass implements Callable<String> {

	String data;

	public TestCallableClass(String data) {
		this.data = data;
	}

	@Override
	public String call() throws Exception {
		TimeUnit time = TimeUnit.SECONDS; 
		time.sleep(10);
		System.out.println("task is started"+data);
		return "taskdone";
	}

public static void  ss() {
	FutureTask<String> futureTask1 = new FutureTask<>(new TestCallableClass("Hi"));

	ExecutorService executor = Executors.newSingleThreadExecutor();
	long startTime = System.currentTimeMillis();
	long seconds = 00;
	executor.submit(futureTask1);
	ScheduledExecutorService cancelExecutor = Executors.newSingleThreadScheduledExecutor();

	cancelExecutor.schedule(() -> futureTask1.cancel(true), 10, TimeUnit.SECONDS);

	while (true) {

		if (futureTask1.isDone()) {
			System.out.println("task is dones");
			break;
		}
		long endTime = System.currentTimeMillis();
		seconds = (endTime - startTime)/1000;
		

	}
	System.out.println("task completed time***" + seconds);
}	
	
}
