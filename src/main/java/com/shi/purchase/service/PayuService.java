package com.shi.purchase.service;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.shi.purchase.model.common.RequestPayload;
import com.shi.purchase.model.common.ResponsePayload;

@Service
public interface PayuService {

	ResponseEntity<ResponsePayload> getPayuScoreDetails(RequestPayload req);
}
