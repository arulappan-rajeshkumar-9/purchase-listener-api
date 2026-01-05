package com.shi.purchase.bancs.util;

import java.util.concurrent.ThreadFactory;

public class CustomThreadFactory implements ThreadFactory {  
    private int counter = 0;  
    private String name;  

    public CustomThreadFactory(String name) {  
        this.name = name;  
        
    }  

    @Override  
    public Thread newThread(Runnable r) {  
    	
        Thread thread = new Thread(r);  
        thread.setName(name + "-" + counter++);  
        return thread;  
    }  


}
