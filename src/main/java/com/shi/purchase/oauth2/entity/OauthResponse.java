package com.shi.purchase.oauth2.entity;

import lombok.Data;

@Data
public class OauthResponse {
	private String access_token;
	private String token_type;
	private String refresh_token;
	private int expires_in;
	private String scope;
}
