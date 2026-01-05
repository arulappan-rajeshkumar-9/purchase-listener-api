package com.shi.purchase.WhatsApp.Model;

import java.util.HashMap;

import lombok.Data;
@Data
public class WhatsAppTextRequest {
	 public String templateId;
	 public String toMobileNum;
	 public String reqSource;
	 public HashMap<String,String> parameters=new HashMap<String,String>();
}
