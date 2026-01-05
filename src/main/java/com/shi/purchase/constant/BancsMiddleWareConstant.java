package com.shi.purchase.constant;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import lombok.Data;

@Component
@ConfigurationProperties(prefix = "bancsprops")
@Configuration("bancsMiddleWareConstant")
@Data
public class BancsMiddleWareConstant {

	public String baseurl;
	public String generateprosalUrl;
	public String collectpremiumurl;
	public String uploadocuments;
//	public String oauthurl;
//	public String authkey;
//	public String user_name;
//	public String password;
//	public String password_type;
	public String bussinesscode;
	public String usercode;
	public String rolecode;
	public String fileuploadtmppath;
	public String issuequote;
	public String issuepolicy;
	public String getpolicydetails;
	public String multicollectapi;
	public String dmsurl;
	public String ckycproposalurl;
	public String proposalstatus;
	public String bussinesschanel;
	public String createPartyurl;
	public String searchckycurl;
	public String shcontexsearch;
	public String uuidsearch;
	public String apikeysearch;
	public String clientidsearch;
	public String clientcontexgetckyc;
	public String uuidgetckyc;
	public String clientidgetckyc;
	public String apikeygetckyc;
	public String updatePolicyPeriod;
	public String dmsuploadapikey;
	public String dmsuploadclientid;
}

