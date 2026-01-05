package com.shi.purchase.controller;

import javax.servlet.http.HttpServletRequest;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;


import lombok.extern.slf4j.Slf4j;

@Controller
@Slf4j
public class SpayErrorController implements ErrorController {
	@RequestMapping("/error")
	@ResponseBody
	public String handleError(HttpServletRequest request) {
		//log.error("mysterious request {}", request.toString());
		if (request.getAttribute("javax.servlet.error.exception") != null) {
			return "Invalid Request!";
		} else {
			return "Invalid Request!";
		}
	}
}
