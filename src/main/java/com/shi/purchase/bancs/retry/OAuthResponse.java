package com.shi.purchase.bancs.retry;




import lombok.Data;

@Data
public class OAuthResponse {
	private String access_token;
	private String token_type;
	private String refresh_token;
	private int expires_in;
	private String scope;
}
