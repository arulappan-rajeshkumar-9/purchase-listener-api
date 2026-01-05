package com.shi.purchase.bancs.searchpolicy;

import org.json.JSONObject;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import com.shi.purchase.bancs.util.ResponseObj;

public class GetAuth {

	private String getNewAuthToken() {
		JSONObject jsonRes = null;
		try {
			String baseurl = "https://dp2policy.starhealth.in/oauth/token";
			RestTemplate restTemplate = new RestTemplate();
			// String url = "https://uat-shapi.starhealth.in/starpay/oauth/token";
			String url = baseurl;
			System.out.println("resssssss2222" + url);
			HttpHeaders headers = new HttpHeaders();
			headers.set(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE);
			headers.set(HttpHeaders.CONTENT_TYPE, "application/x-www-form-urlencoded");
			headers.set(HttpHeaders.AUTHORIZATION, "Basic cHVyY2hhc2V1c2VyOiRUYXIkM2NyM1Q=");
			MultiValueMap<String, String> body = new LinkedMultiValueMap<String, String>();
			body.set("username", "website_prod");
			body.set("password", "$t@r$3cre3S@2023");
			body.set("grant_type", "password");
			HttpEntity<?> httpEntity = new HttpEntity<Object>(body, headers);
			ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, httpEntity, String.class);
			// System.out.println("resssssss2222" + response.getBody());
			jsonRes = new JSONObject(response.getBody());
		} catch (Exception e) {
			e.printStackTrace();
		}
		return jsonRes.getString("access_token");
	}

	public ResponseObj getServiceCall(String query) {

		String url = "https://dp2policy.starhealth.in/purchase/proposalDetUpdate";
		System.out.println("query*******" + query);
		ResponseObj responseObj = new ResponseObj();
		HttpHeaders headers = new HttpHeaders();
		// headers.set(HttpHeaders.CONTENT_TYPE, MediaType.TEXT_PLAIN);
		headers.setContentType(MediaType.TEXT_PLAIN);

		headers.set(HttpHeaders.AUTHORIZATION, "Bearer ".concat(getNewAuthToken()));
		String sql = query;
		HttpEntity<?> entity = new HttpEntity<>(sql, headers);

		try {
			RestTemplate resttemplate = new RestTemplate();

			ResponseEntity<String> responseDto = resttemplate.exchange(url, HttpMethod.POST, entity, String.class);
			System.out.println("response body****" + responseDto.getBody());
		} catch (Exception e) {

			responseObj.setIsSuccess(false);
			responseObj.setCoreResponse(e.getMessage());
			e.printStackTrace();
		}
		return responseObj;
	}

	public static void main(String[] args) {
		GetAuth ss = new GetAuth();
		//System.out.println(ss.getNewAuthToken());
		 ss.getServiceCall("delete from shi_bancs_generate_proposal  where lead_id='4672640';");
		
//ss.getServiceCall("delete from shi_bancs_retry_policy where  error_desc like '%Proposal Number should be in Approved status. Current Status is ACTIVE POLICY%'"); 
//ss.getServiceCall("update shi_bancs_retry_policy set is_collect_preium_success='',is_ckyc_success='FAIL', is_genprierate_proposal_success='FAIL',is_issue_policy_success='FAIL',is_issue_quote_success='FAIL' where lead_id='3567607'");	
	
//ss.getServiceCall("delete FROM shi_bancs_generate_proposal where lead_id in ( '3782722', '3782975', '3783201', '3782912', '3783309', '3773935', '3783111', '3783126', '3783004', '3781959', '3782957', '3783083', '3783630', '3783105', '3782847', '3783138', '3782293', '3783723', '3782919', '3783887', '3781957', '3783881', '3783584', '3761584', '3775392', '3782944', '3783692', '3783757', '3783979', '3783018', '3783733', '3783617', '3756832', '3782981')"); 
//ss.getServiceCall("delete FROM shi_bancs_policy_issue_quote where lead_id in ( '3782722', '3782975', '3783201', '3782912', '3783309', '3773935', '3783111', '3783126', '3783004', '3781959', '3782957', '3783083', '3783630', '3783105', '3782847', '3783138', '3782293', '3783723', '3782919', '3783887', '3781957', '3783881', '3783584', '3761584', '3775392', '3782944', '3783692', '3783757', '3783979', '3783018', '3783733', '3783617', '3756832', '3782981')");

//ss.getServiceCall("delete from shi_bancs_retry_policy where lead_id not in ('3782722', '3782975', '3783201', '3782912', '3783309', '3773935', '3783111', '3783126', '3783004', '3781959', '3782957', '3783083', '3783630', '3783105', '3782847', '3783138', '3782293', '3783723', '3782919', '3783887', '3781957', '3783881', '3783584', '3761584', '3775392', '3782944', '3783692', '3783757', '3783979', '3783018', '3783733', '3783617', '3756832', '3782981')");


//ss.getServiceCall("update shi_bancs_collect_premium set status='SUCCESS' where lead_id='3764443'");
//ss.getServiceCall("update shi_bancs_collect_premium set status='SUCCESS',response='{\"errorCode\":0,\"errorDescription\":\"Success\",\"scrollNumber\":\"70001899240000000923\",\"receiptNumber\":\"700018/TC/2025/0171012214\"}'   where lead_id='3777385'");
	
	//	ss.getServiceCall("update shi_bancs_payment_receipt_ttb set lead_id='3551611_pan' where id='15093'");
				
		
//ss.getServiceCall("update shi_bancs_prosal_request_history set receipt_amount='700013/TC/2025/0167512812',scroll_number='70001399240000001550',propose_code='PI0006844083',receipt_amount='4741.00' where lead_id='3567607'");

		//two times called paymet
		
//		ss.getServiceCall("delete from shi_bancs_partydetails where lead_id in('3567607')");
//		 ss.getServiceCall("delete from shi_bancs_payment_receipt_mtb where lead_id in('3567607')");
//		 ss.getServiceCall("delete from shi_bancs_collect_premium where lead_id='35676073567607'");
	
	
	
	
	}

}
