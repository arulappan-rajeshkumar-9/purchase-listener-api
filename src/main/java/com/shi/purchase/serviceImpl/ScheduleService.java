package com.shi.purchase.serviceImpl;

import org.springframework.stereotype.Service;

@Service
public interface ScheduleService {
	
	public void emailSend();
	
	public void emailSendRetry();

	public void policyconvertionStatusUpdate();
	
}
