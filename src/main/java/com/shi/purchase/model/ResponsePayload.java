package com.shi.purchase.model;

import lombok.Data;

@Data
public class ResponsePayload {
	public String accessToken;
	public Integer expiresIn;
	public Integer refreshExpiresIn;
	public String refreshToken;
	public String tokenType;
	public Integer notBeforePolicy;
	public String sessionState;
	public String scope;
}
