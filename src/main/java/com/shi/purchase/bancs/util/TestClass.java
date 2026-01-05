package com.shi.purchase.bancs.util;

public class TestClass {
public static void sssTest () {
	System.out.println("thread****"+Thread.currentThread().getName());
	try {
		Thread.sleep(1000);
	} catch (InterruptedException e) {
		// TODO Auto-generated catch block
		e.printStackTrace();
	}
}
}
