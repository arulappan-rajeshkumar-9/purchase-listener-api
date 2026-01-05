package com.shi.purchase.accesslog;

import java.time.Instant;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class LoggingInterceptor implements HandlerInterceptor {

	private static final Logger logger = LoggerFactory.getLogger("AuthenticationLogger");
	private static final Logger loggerMain = LoggerFactory.getLogger(LoggingInterceptor.class);

	@Autowired
	GetIpAddressUtil getIpUtil;

	@Autowired
	ObjectMapper objMapper;

	@Override
	public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex)
			throws Exception {
		AuthenticationObj obj = new AuthenticationObj();
		Instant currentTimestamp = Instant.now();
		String ipAddress = getIpUtil.getIp(request);
		obj.setTimestamp(currentTimestamp.toString());
		obj.setAction("-");
		obj.setUser("NA");
		obj.setApplication("purchase-listener-api");
		obj.setSrcIp(ipAddress);
		obj.setLocation("NA");
		obj.setSecondfactor("NA");
		obj.setStatus(response.getStatus() == 200 ? "Success" : "Failed");
		obj.setReqMethod(request.getMethod());
		obj.setReqURL(request.getRequestURL().toString());
		obj.setHost(null != request.getHeader("host") ? request.getHeader("host") : "");
		obj.setClientId("NA");
		String finalObj = objMapper.writeValueAsString(obj);
		loggerMain.info("Authentication Log : {}", finalObj);
		logger.info(finalObj);
	}
}
