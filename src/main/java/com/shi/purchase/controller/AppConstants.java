package com.shi.purchase.controller;

import java.util.Arrays;
import java.util.List;

public class AppConstants {

	private AppConstants() {
		throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
	}

	public static final String TOPIC_NAME = "purchase-journey";
	public static final String PROPOSAL_TOPIC_NAME = "proposal";
	public static final String PAYMENT_TOPIC_NAME = "payment";
	public static final String APPROVE_TOPIC_NAME = "policyApprove";
	public static final String VENDOR_APPROVE_TOPIC_NAME = "policyApproveVendor";
	public static final String PAYMENT_BANCS_TOPIC_NAME = "paymentBancs";
	public static final String RENEWAL_TOPIC_NAME = "renewal";
	public static final String DOCUMENT_TOPIC_NAME = "uploadDoc";
	public static final String GROUP_ID = "purchase-journey";
	public static final String PROPOSAL_SUCCESS = "Proposal created successfully";
	public static final String PROPOSAL_NSTP = "NSTP Flow Initiated";
	public static final String PROPOSAL_IRDA_ERROR = "You cannot proceed further,Since given IRDA code is invalid";
	public static final String PROPOSAL_NSTP_SMART = "Proposal falls under NSTP. Proposal routed to CMU for processing.";
	public static final String PROPOSAL_SUCCESS_SMART = "Proposal created sucessfully";
	public static final String PROPOSAL_DOCTOR_APPROVAL = "ORA-20001: 01-12345678-Doctor Approval Required.";
	public static final String DOCTOR_APPROVAL = "Doctor Approval Required";
	public static final String PROPOSAL_INDIVIDUAL = "INDIVIDUAL";
	public static final String STAR_URL = "http://starhealth.in/";
	public static final String ERROR_DESC_TAG = "ERROR_DESC";
	public static final String SOAP_ACTION_HEADER = "SOAPAction";
	public static final String SOAP_ENVELOPE = "soap:Envelope";
	public static final String SOAP_BODY = "soap:Body";
	public static final String SUCCESS = "SUCCESS";
	public static final String PROCESS = "Process";
	public static final String PENDING = "Process";
	public static final String COMPLETED = "Completed";
	public static final String PROCESS_PROPOSAL = "PROPOSAL";
	public static final String PROCESS_PAYMENT = "PAYMENT";
	public static final String PROCESS_DOCUPLOAD = "DOCUPLOAD";
	public static final String PROCESS_APPROVAL = "APPROVAL";
	public static final String SEGGREGATION_VALUE = "~###~";
	public static final String KEY_FILENAME = "fileName";
	public static final String KEY_ACTION = "action";
	public static final String KEY_CUSTID = "CustId";
	public static final String CH_INDIVIDUAL_CONST = "COMPREHENSIVEIND";
	public static final String CH_FLOATER_CONST = "COMPREHENSIVE";
	public static final String CKYC_STATE = "state";
	public static final String CKYC_DISTRICT = "district";
	public static final String CKYC_COUNTRY = "country";
	public static final String CKYC_DOB = "dateOfBirth";
	public static final String CKYC_PREFIX = "prefix";
	public static final String CKYC_PINCODE = "pincode";
	public static final String CKYC_MIDDLE_NAME = "middleName";
	public static final String CKYC_FIRST_NAME = "firstName";
	public static final String CKYC_LAST_NAME = "lastName";
	public static final String CKYC_MNAME = "mName";
	public static final String CKYC_FNAME = "fName";
	public static final String CKYC_LNAME = "lName";
	public static final String CKYC_LINE1 = "line1";
	public static final String CKYC_LINE2 = "line2";
	public static final String CKYC_LINE3 = "line3";
	public static final String GRANT_TYPE_PASSWORD = "password";
	public static final String AUTHORIZATION_CODE = "authorization_code";
	public static final String REFRESH_TOKEN = "refresh_token";
	public static final String SCOPE_READ = "read";
	public static final String SCOPE_WRITE = "write";
	public static final int TOKEN_VALID_FOREVER = 1200;
	public static final int REF_VALID_FOREVER = 3600;
	
	public static final String EMI_RESPONSE = "Request received, processing initiated. Please wait for batch process";
	public static final String ROLE_CODE = "UWRITER";
	public static final String USER_CODE = "CRM";
	public static final String BUSINESS_CHANNEL = "CRM";
	public static final String BUSINESS_CHANNEL_D2C = "D2C";
	public static final String MANDATE_COLLECTION_STATUS = "PAYLINK";
	public static final String COLLECTION_MODE = "PG";
	public static final String RETRY_Y = "Y";
	public static final String RETRY_N = "N";
	public static final String STATUS_PENDING = "Pending";
	public static final String STATUS_MANDATE_SENT = "Mandate Sent Successfully";
	public static final String STATUS_SUCCESS = "Success";
	public static final String STATUS_FAILURE = "Failed";
	public static final String NA = "NA";
	public static final String POLICY_CANCEL = "09";
	public static final String STATUS_RECEIPT_CAPTURE_SUCCESS = "Receipt Captured Successfully";
	public static final String STATUS_RECEIPT_IN_PROGRESS = "Receipt In-Progress";
	public static final String STATUS_RECEIPT_CAPTURE_FAIL = "Receipt Not Available";
	public static final String PREMIA_FLOW_CHECK_STATUS = "Policy Number is invalid";
	public static final String TO_BE_RAISED_FUTURE_STATUS = "To be raised (Future)";
	public static final String RAISED_AND_PAID_STATUS = "Raised and paid";
	public static final String LAST_INSTALLMENT_REFUND = "Last Installment Refund";
	public static final String CANCEL_POLICY_STATUS = "Cancelled Policy";
	public static final String FAILED_TO_CREATE_SESSION_FACTORY = "Failed to create session factory";
	public static final String MANDATE_ID_NOT_AVAILABLE = "Mandate ID is not Available";
	public static final String REFUND = "Refund";
	public static final String REFUND_TO_BE_INITIATED = "Refund to be Initiated";
	public static final String CURRENT_AND_NEXT_INST_PAID = "Installment Paid. Next Installment also Raised and Paid";
	public static final String DIRECT_EMI = "Direct EMI";
	public static final String DIRECT_EMI_LINK = "Direct EMI Link";

	public static final String IMPLICIT = "implicit";
	public static final String TRUST = "trust";
	public static final String FAILURE = "Failure";

	public static final String COMPREHENSIVE_RESPONSE_TAG = "GenerateComprehensiveProposalResponse";
	public static final String COMPREHENSIVE_RESULT_TAG = "GenerateComprehensiveProposalResult";
	public static final String FHO_RESPONSE_TAG = "GenerateFHONewProposalResponse";
	public static final String FHO_RESULT_TAG = "GenerateFHONewProposalResult";
	public static final String PED_MER = "Medical Documents Uploaded";

	public static final String POLICY_TOPIC_CREATE_PROPSOAL = "bancscreateproposal";
	public static final String POLICY_TOPIC_PAYMENT = "bancsPayment";
	
	public static final String ORDER_STATUS_SUCCESS = "Order Status Success";
	public static final String ORDER_STATUS_FAILURE = "Order Status Failure";
	public static final String GHD_SUCCESS = "GHD Upload Success";
	public static final String GHD_FAILURE = "GHD Upload Failure";
	public static final String ZOHO_CALLBACK_SUCCESS = "Zoho Callback Success";
	public static final String ZOHO_CALLBACK_FAILURE = "Zoho Callback Failure";
	public static final String POLICY_TEXT = "POLICY";
	public static final String OTHERS = "Others";
	public static final String GHD_DOC_TYPE = "Good health Declaration and PROPOSAL - NEW RISK";
	public static final String ADD = "ADD";
	public static final String DEFAULT_TRANS_ID = "12345";
	public static final String DEFAULT_ERROR = "error";
	
	public static final String send = "emailSend";

	public static final String WHATS_APP_SHARE = "whatsApp";
	public static final String RECEPIT_TOPIC = "recepittpoic";
	public static final String IssueQuoteTopic = "issueQuote";
	
	public static final String IssuePolicyTopic = "issuePolicy";
	public static final String PROPOSOAL_FIRST_FLOW = "ProposalFirstFlow";
	public static final String POLICY_TOPIC_CREATE_PROPSOAL_WITH_ISSQUE_QUOTE = "generateProposalIssueQuote";
	public static final String PAYMENT_FIRST = "paymentFirstProposal";
	public static final String PROPOSALWITH_PAYMENT = "proposalWithPayment";
	public static final int PROPOSAL_TIME_OUT = 200000;
	public static final int API_TIME_OUT = 300000;
	public static final int CKYC_READ_TIME_OUT = 40000;
	public static final int CONNECT_TIMEOUT = 20000;
	public static final int READ_TIMEOUT = 60000;
	public static final int ZOHO_CONNECT_TIMEOUT = 20000;
	public static final int ZOHO_READ_TIMEOUT = 30000;
	
	public static final String ELIGIBILITY_CHECK = "eligibilityCheck";
	public static final String POLICY_SCHEDULE = "policySchedule";
	public static final String EMAIL_SEND = "emailSend";
	public static final String EMAIL_RETRY = "emailRetry";
	public static final String BANCS_EMI = "bancsEMI";
	public static final String BANCS_RECEIPT_MANUAL = "bancsReceiptManual";
	
	// For bancs receipt callback in UAT environment old credentials used
	public static final String BANCS_UAT_CLIENT_ID = "purchaseuser";
	public static final String BANCS_UAT_CLIENT_PASSWORD = "$Tar$3cr3T";
	public static final String ONLINE_DISCOUNT_DATE = "onlineDiscountDate";
	
	public static final String GHD_UPLOAD_NOT_REQUIRED = "GHD Upload Not Required";
	 
}
