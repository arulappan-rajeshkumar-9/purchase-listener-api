package com.shi.purchase.bancs.emiCancel;

import java.util.Base64;
import java.util.Objects;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.shi.purchase.bancs.entity.CancelEmiEntity;
import com.shi.purchase.bancs.entity.StarEmiBancsEntity;
import com.shi.purchase.bancs.repo.CancelEmiRestoreRepo;
import com.shi.purchase.bancs.util.PIIEncryption;
import com.shi.purchase.controller.AppConstants;

@Service
public class CancelEmiService {

	@Autowired
	CancelEmiUtils emiUtils;

	@Autowired
	CancelEmiRestoreRepo cancelEmiRepo;

	@Autowired
	CancelEmiStarpayService spayService;

	@Autowired
	CancelEmiBancsService bancsService;

	@Autowired
	ZohoPaymentCallbackService zohoServ;

	@Autowired
	PdfGenerateService pdfServ;

	@Autowired
	private PIIEncryption piiEncryption;

	private static final Logger log = LoggerFactory.getLogger(CancelEmiService.class);

	public void cancelEmiRestore(Long id) {
		CancelEmiEntity ett = cancelEmiRepo.getReferenceById(id);
		log.info("ett id ==>{}", ett.getId());
		try {
			ett = spayService.fetchTransDetails(ett);
			if (ett.getErrorDesc().equalsIgnoreCase(AppConstants.ORDER_STATUS_FAILURE)) {
				ett.setStatus(AppConstants.STATUS_FAILURE);
				cancelEmiRepo.saveAndFlush(ett);
				return;
			}
			ett = zohoServ.paymentSuccessCallbackZoho(ett);
			String content = pdfServ.getContent(Objects.toString(ett.getRequestPayload(), ""));
			if (!content.isEmpty() && null != content) {
				ett = bancsService.uploadGstDoc(ett);
			} else {
				log.info("GHD Upload not required :: {} :: {}", ett.getId(), ett.getOrderId());
				ett.setEmiRestoreFlag("1");
				ett.setErrorDesc(AppConstants.GHD_UPLOAD_NOT_REQUIRED);
				ett.setStatus(AppConstants.STATUS_SUCCESS);
			}
		} catch (Exception e) {
			e.printStackTrace();
			ett.setStatus(AppConstants.STATUS_FAILURE);
		} finally {
			try {
				ett.setRequestPayload(
						piiEncryption.getCancelEmiRestoreDataEncryptRequest(ett.getRequestPayload()).toString());
			} catch (Exception e) {
				log.error("Error in encryption :: {} :: {}", e.getMessage(), e.getStackTrace());
			}
			cancelEmiRepo.saveAndFlush(ett);
		}
	}

	public String getDecrptedToken(StarEmiBancsEntity emiEtt) {
		String token = "";
		CancelEmiEntity cancelEmiEtt = cancelEmiRepo.findbyTransIdAndInstNo(Objects.toString(emiEtt.getTransId(), ""),
				Objects.toString(emiEtt.getInstallmentNo(), ""));
		if (cancelEmiEtt != null) {
			String urlQuery = cancelEmiEtt.getUrlQuery();
			JSONObject jsonObj = new JSONObject(urlQuery);
			String encryptToken = jsonObj.optString("ptoken") != null ? jsonObj.optString("ptoken").toString() : "";
			byte[] decodedBytes = Base64.getDecoder().decode(encryptToken);
			token = new String(decodedBytes);
		} else {
			log.info("Decrypt Token not found");
		}
		log.info("ptoken=={}", token);
		return token;
	}
}
