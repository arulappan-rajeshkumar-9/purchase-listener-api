package com.shi.purchase.accesslog;

import java.io.IOException;
import java.time.Instant;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class LoggingFilter implements Filter {

	@Autowired
	GetIpAddressUtil getIpUtil;
	
	@Autowired
	ObjectMapper objMapper;

	private static final Logger logger = LoggerFactory.getLogger("AccessLogger");
	private static final Logger loggerMain = LoggerFactory.getLogger(LoggingFilter.class);

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		HttpServletRequest httpRequest = (HttpServletRequest) request;

		if (httpRequest.getRequestURL().toString().contains("/oauth/token")) {

//			Enumeration<String> headerNames = httpRequest.getHeaderNames();
//			while (headerNames.hasMoreElements()) {
//				String headerName = headerNames.nextElement();
//				String headerValue = httpRequest.getHeader(headerName);
//				logger.info("Header: {} = {}", headerName, headerValue);
//			}

			Instant currentTimestamp = Instant.now();
			String ipAddress = getIpUtil.getIp(httpRequest);
			long startTime = System.currentTimeMillis();
			chain.doFilter(request, response);
			long endTime = System.currentTimeMillis();
			long processingTime = endTime - startTime;
			HttpServletResponse httpResponse = (HttpServletResponse) response;
			String contentType = httpResponse.getContentType();
			String contentLength = httpResponse.getHeader("Content-Length");

			Resobj resobj = new Resobj();
			resobj.setContentType(contentType);
			resobj.setContentLength(contentLength != null ? contentLength : "0");

			AccessObj accobj = new AccessObj();
			accobj.setTimestamp(currentTimestamp.toString());
			accobj.setType("Access Log");
			accobj.setHost(null != httpRequest.getHeader("host") ? httpRequest.getHeader("host") : "");
			accobj.setClientIP(ipAddress);
			accobj.setUser("-");
			accobj.setRequest(httpRequest.getMethod() + " " + httpRequest.getRequestURI());
			accobj.setRequestUri(httpRequest.getRequestURI());
			accobj.setResponseCode(Integer.toString(httpResponse.getStatus()));
			accobj.setContentLength(contentLength != null ? contentLength : "0");
			accobj.setProcessingTime(processingTime + " ms");
			accobj.setHostName(System.getenv("HOSTNAME"));
			accobj.setApplicationName("purchase-listener-api");
			accobj.setUserAgent(httpRequest.getHeader("User-Agent"));
			accobj.setReferer("");
			accobj.setXForwardedFor(null != httpRequest.getHeader("x-original-forwarded-for")
					? httpRequest.getHeader("x-original-forwarded-for")
					: "");
			accobj.setResponse(resobj);
			String finalObj = objMapper.writeValueAsString(accobj);
			logger.info(finalObj);
			loggerMain.info("Access Log : {}", finalObj);

			/*
			 * logger.info("url==>{}", httpRequest.getRequestURL());
			 * logger.info("X-Forwarded-For==>{}",
			 * httpRequest.getHeader("x-original-forwarded-for"));
			 * logger.info("Hostname ==>{}", System.getenv("HOSTNAME"));
			 */

		} else {
			chain.doFilter(request, response);
		}
	}

}
