package com.shi.purchase.bancs.util;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ThreadPool {
	static ExecutorService executor = Executors.newFixedThreadPool(5);  
	public static void main(String[] args) {
		
	
		
		ExecutorService executor = Executors.newFixedThreadPool(1000);
		 
        try {
            // Submit tasks that don't complete
            for (int i = 0; i < Integer.MAX_VALUE; i++) {
                executor.submit(() -> {
                    while (true) {
                        // Infinite loop to keep thread alive
                    }
                });
 
                System.out.println("Submitted task #" + i);
            }
        } catch (OutOfMemoryError e) {
            System.err.println("OutOfMemoryError: " + e.getMessage());
        }
 
        executor.shutdown();
    }
	
	
	
}
