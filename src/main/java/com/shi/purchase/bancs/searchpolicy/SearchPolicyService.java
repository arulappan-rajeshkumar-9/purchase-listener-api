package com.shi.purchase.bancs.searchpolicy;

import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.generateProsal.Response;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;
import com.shi.purchase.bancs.util.HttpConnection;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class SearchPolicyService {

	@Autowired
	HttpConnection connection;
	@Autowired
	ObjectMapper obj;
	@Autowired
	GenerateProposalRepo genearRepo;

	public ResponseData getTheProposalNumber(GenerateProposalEntity generateProposlEntity) {
		String proposalNumber = "";
		try {

			ClientRequestRoot clientRequest = obj.readValue(generateProposlEntity.getClientRequest(),
					ClientRequestRoot.class);
			String mobileNumber = clientRequest.getObjPolicyEntryETT().getMobileNo();
			String partyId = null;
			if (StringUtils.isNotBlank(generateProposlEntity.getCoreResponse())) {

				log.info("coming inside the party id taking from core requst");
				Response generateProsalCoreResponse = obj.readValue(generateProposlEntity.getCoreResponse(),
						Response.class);
				if (StringUtils.isNotBlank(generateProposlEntity.getProposerCode())) {
					partyId = generateProposlEntity.getProposerCode();
				} else {

					if (StringUtils.isNotBlank(generateProsalCoreResponse.getProposerCode())) {
						partyId = generateProsalCoreResponse.getProposerCode();
					} else {
						log.info("core request no party id found");
					}
				}
			}
			ResponseEntity<String> responseEntity = getTheSearchPolicyResponse(mobileNumber);
			ResponseData responseData = new ResponseData();
			if (responseEntity != null) {
				if (responseEntity.getBody() != null) {
					log.info("search propposal number**** is ****" + responseEntity.getBody());
					SearchPolicyRequest serchPolicyData = obj.readValue(responseEntity.getBody(),
							SearchPolicyRequest.class);
					if (serchPolicyData != null) {

						if (serchPolicyData.getErrorCode() == 0) {

							if (StringUtils.isNotBlank(partyId)) {
								log.info("*****search with party code*****");
								PolicyDetail policyDetails = serchPolicyData.getPolicyDetails().stream()
										.filter(s -> s.getPartyCode().equals(generateProposlEntity.getProposerCode()))
										.findAny().orElse(null);
								if (policyDetails != null) {
									responseData.setErrorDesc("Success");
									responseData.setProposalNumber(policyDetails.getProposalNumber());
									responseData.setPolicyNumber(policyDetails.getPolicyNumber());
								}

								return responseData;
							} else {
								log.info("Party id is empty so going the search with mobileNumber");
								List<PolicyDetail> policyDetails = serchPolicyData.getPolicyDetails();
								if (policyDetails != null && policyDetails.size() != 0) {
									if (policyDetails.size() >= 1) {
//										String policyFromDate = generateProsalCoreResponse.getObjPolicyEntryETT()
//												.getPolFmDt();
//										log.info("Policy From date for request******" + policyFromDate);
//										List<PolicyDetail> policyDetailsList = policyDetails.stream().filter(
//												s -> s.getPolicyInceptionDate().split(" ")[0].equals(policyFromDate))
//												.collect(Collectors.toList());
//										log.info("search policyDetailsList size is****" + policyDetailsList);
//										if (policyDetailsList.size() == 1) {
//											proposalNumber = policyDetailsList.get(0).getProposalNumber();
//										} else {
//											log.info("*****same so many proposal submited please retry manually*****");
//										}
										log.info("*****same so many proposal submited please retry manually*****");
										responseData
												.setErrorDesc("same so many proposal submited please retry manually");
										responseData.setProposalNumber(null);
										responseData.setPolicyNumber(null);
										return responseData;

									} else {

										log.info("*****same so many proposal submited please retry manually*****");
										responseData.setErrorDesc("Success");
										responseData.setProposalNumber(policyDetails.get(0).getProposalNumber());
										responseData.setPolicyNumber(policyDetails.get(0).getPolicyNumber());

										return responseData;
										// retry the proposal.....
									}
								} else {

									log.info("*****policyDetails  policyDetails proposal is empty****");
								}
							}

						}
					} else {
						log.info("response****body ******");
					}

				} else {
					log.info("response****body failed***" + responseEntity.getBody());
				}
			} else {
				log.info("proposalNumber*******" + proposalNumber);
			}

			log.info("response****failed***" + responseEntity);

		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;

	}

	public ResponseEntity<String> getTheSearchPolicyResponse(String mobileNumber) {
		log.info("request*****" + mobileNumber);
		String url = "https://uat-shbancs.star-app.in/IIMS/rest/webservice/underwrite/searchPolicy";
		String req = "{\r\n" + "    \"serviceTransactionId\": \"15707198\",\r\n"
				+ "    \"businessChannel\": \"EAPI1001\",\r\n" + "    \"userCode\": \"bancseapi\",\r\n"
				+ "    \"roleCode\": \"UWRITER\",\r\n" + "    \"stakeCode\": \"POLICY-HOL\",\r\n"
				+ "    \"policyNumber\": \"\",\r\n" + "    \"partyCode\": \"\",\r\n" + "    \"partyName\": \"\",\r\n"
				+ "    \"alternateMobileNo\": \"\",\r\n" + "    \"mobileNo\": \"" + mobileNumber + "\",\r\n"
				+ "    \"emailId\": \"\"\r\n" + "}";

		log.info("request*****" + req);
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		ResponseEntity<String> response = connection.getResponse(req, url, headers, "CKYCAPITIMEOUT");
		return response;

	}

//	public static void main(String[] args) {
//		searchPolicyService ss= new searchPolicyService();
//		genearRepo
//		ss.getTheProposalNumber(null, null)
//	}
}
