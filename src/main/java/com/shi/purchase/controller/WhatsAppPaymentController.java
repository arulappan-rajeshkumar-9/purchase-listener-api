//package com.shi.purchase.controller;
//
//import java.text.SimpleDateFormat;
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//import java.util.ArrayList;
//import java.util.Base64;
//import java.util.Date;
//import java.util.HashMap;
//import java.util.List;
//
//import javax.validation.Valid;
//
//import org.apache.commons.lang.StringUtils;
//import org.json.JSONArray;
//import org.json.JSONObject;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.http.HttpEntity;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.HttpMethod;
//import org.springframework.http.MediaType;
//import org.springframework.http.ResponseEntity;
//import org.springframework.util.LinkedMultiValueMap;
//import org.springframework.util.MultiValueMap;
//import org.springframework.validation.annotation.Validated;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestMethod;
//import org.springframework.web.bind.annotation.RestController;
//import org.springframework.web.client.RestClientException;
//import org.springframework.web.client.RestTemplate;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.shi.purchase.WhatsApp.Model.Action;
//import com.shi.purchase.WhatsApp.Model.Amount;
//import com.shi.purchase.WhatsApp.Model.Component;
//import com.shi.purchase.WhatsApp.Model.CreatePartyRequestPayload;
//import com.shi.purchase.WhatsApp.Model.Discount;
//import com.shi.purchase.WhatsApp.Model.Image;
//import com.shi.purchase.WhatsApp.Model.Item;
//import com.shi.purchase.WhatsApp.Model.Language;
//import com.shi.purchase.WhatsApp.Model.Metadata;
//import com.shi.purchase.WhatsApp.Model.Order;
//import com.shi.purchase.WhatsApp.Model.OrderDetails;
//import com.shi.purchase.WhatsApp.Model.Parameter;
//import com.shi.purchase.WhatsApp.Model.PartyAddress;
//import com.shi.purchase.WhatsApp.Model.PartyProperty;
//import com.shi.purchase.WhatsApp.Model.PartyResponse;
//import com.shi.purchase.WhatsApp.Model.PaymentGateway;
//import com.shi.purchase.WhatsApp.Model.PaymentSetting;
//import com.shi.purchase.WhatsApp.Model.Payu;
//import com.shi.purchase.WhatsApp.Model.ReceiptGenRequest;
//import com.shi.purchase.WhatsApp.Model.ReceiptRequest;
//import com.shi.purchase.WhatsApp.Model.RequestPayload;
//import com.shi.purchase.WhatsApp.Model.ScrollRequestPayload;
//import com.shi.purchase.WhatsApp.Model.ScrollResponse;
//import com.shi.purchase.WhatsApp.Model.Shipping;
//import com.shi.purchase.WhatsApp.Model.SimpleProperty;
//import com.shi.purchase.WhatsApp.Model.Subtotal;
//import com.shi.purchase.WhatsApp.Model.Tax;
//import com.shi.purchase.WhatsApp.Model.Template;
//import com.shi.purchase.WhatsApp.Model.TotalAmount;
//import com.shi.purchase.WhatsApp.Model.WhatsAppCommonResponse;
//import com.shi.purchase.WhatsApp.Model.WhatsAppQuoteDetails;
//import com.shi.purchase.WhatsApp.Model.WhatsAppReceiptGeneration;
//import com.shi.purchase.WhatsApp.Model.WhatsAppTextRequest;
//import com.shi.purchase.WhatsApp.Quote.GetQuoteRequest;
//import com.shi.purchase.WhatsApp.Quote.ProductsRes;
//import com.shi.purchase.WhatsApp.Receipt.CheckPaymentStatus;
//import com.shi.purchase.WhatsApp.Receipt.PaymentStatusResponsePayload;
//import com.shi.purchase.WhatsApp.StatusUpdateModel.OrderStatus;
//import com.shi.purchase.WhatsApp.StatusUpdateModel.PaymentStatusUpdateReq;
//import com.shi.purchase.bancs.policycreation.CreateCallback;
//import com.shi.purchase.model.LeadResponseDTO;
//import com.shi.purchase.model.PrefillAnswers;
//import com.shi.purchase.model.WhatsAppLeadRequestPayload;
//import com.shi.purchase.model.WhatsAppPaymentConfig;
//import com.shi.purchase.oauth2.entity.OauthResponse;
//import com.shi.purchase.repo.ReceiptGenRequestRepo;
//import com.shi.purchase.repo.WhatsAppPaymentConfigRepo;
//import com.shi.purchase.repo.WhatsAppQuoteDetailsRepo;
//import com.shi.purchase.repo.WhatsAppReceiptGenerationRepo;
//
//@Validated
//@RestController
//@RequestMapping("purchase-list")
//public class WhatsAppPaymentController {
//	
//	private static final Logger logger = LoggerFactory.getLogger(WhatsAppPaymentController.class);
//	
//	@Value("${WhatsApp.Payment.Token}")
//	private String tokenURL;
//	@Value("${WhatsApp.Payment.grant_type}")
//	private String grant_type;
//	@Value("${WhatsApp.Payment.client_id}")
//	private String client_id;
//	@Value("${WhatsApp.Payment.password}")
//	private String password;
//	@Value("${WhatsApp.Payment.username}")
//	private String username;
//	@Value("${WhatsApp.Payment.OrderDetails.push}")
//	private String orderInitiateURL;
//	
//	@Value("${WhatsApp.Payment.quotebasic.username}")
//	private String quotebasicusername;
//	
//	@Value("${WhatsApp.Payment.quotebasic.userpassword}")
//	private String quotebasicpassword;
//	
//	@Value("${WhatsApp.Payment.quoteTokenurl}")
//	private String oauthquoteurl;
//	
//	@Value("${WhatsApp.Payment.quoteurl}")
//	private String quoteurl;
//	
//	@Value("${WhatsApp.Payment.creatpartyurl}")
//	private String creatpartyurl;
//	
//	@Value("${WhatsApp.Payment.creatscrollurl}")
//	private String creatscrollurl;
//	
//	@Value("${WhatsApp.Payment.statuscheckurl}")
//	private String paymentstatuscheckurl;
//	
//	@Value("${WhatsApp.Payment.leadcreateurl}")
//	private String leadcreateurl;
//	
//	@Value("${WhatsApp.Payment.leadbasickey}")
//	private String leadbasicauthkey;
//	
//	
//	@Value("${WhatsApp.Payment.whatsappbasic.username}")
//	private String whatsappbasicusername;
//	
//	@Value("${WhatsApp.Payment.whatsappbasic.userpassword}")
//	private String whatsappbasicpassword;
//	
//	@Value("${WhatsApp.Payment.whatsappTokenurl}")
//	private String oauthwhatsappurl;
//	
//	@Value("${Sinch.QuoteApi.Url}")
//	private String whatsappurl;
//	
//	@Value("${WhatsApp.payment.frontendUI.callbackurl}")
//	private String frontendCallbackurl;
//	
//	@Value("${Sinch.QuoteApi.Url}")
//	private String quoteTokenUrl;
//	
//	@Value("${Sinch.QuoteApi.Username}")
//	private String quoteUsername;
//	
//	@Value("${Sinch.QuoteApi.Password}")
//	private String quotePassword;
//	
//	
//	@Value("${Sinch.WhatsAppApi.Url}")
//	private String WhatsappUrl;
//	
//	@Value("${Sinch.WhatsAppApi.Username}")
//	private String WhatsappUsername;
//	
//	@Value("${Sinch.WhatsAppApi.Password}")
//	private String WhatsappPassword;
//	
//	
//	@Autowired
//	private ReceiptGenRequestRepo receiptrepo;
//	
//	@Autowired
//	private WhatsAppQuoteDetailsRepo quoterepo;
//	
//	@Autowired
//	private WhatsAppPaymentConfigRepo Configrepo;
//	
//	@Autowired
//	private WhatsAppReceiptGenerationRepo Receiptrepo;
//	
//	@Value("${bancs.client.id}")
//    private String clientId;
//
//    @Value("${bancs.api.key}")
//    private String apiKey;
//    
//    @Value("${spring.profiles.active:}")
//   	private String activeProfiles;
//	@Autowired
//	CreateCallback uiCallback;
//    
//	@RequestMapping(value = "/paymentInitiateApi", consumes = "application/json", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
//	public ResponseEntity<WhatsAppCommonResponse> publish(@RequestBody RequestPayload request) {
//		logger.info("Whatsapp Payment Initiate Request {}", request);
//		WhatsAppCommonResponse appResponse = new WhatsAppCommonResponse();
//		try {
//			
//			ObjectMapper objectMapper = new ObjectMapper();  
//	        String json = objectMapper.writeValueAsString(request);  
//	        logger.info("Whatsapp Payment Initiate Request json {}", json);
//			String token=getAuthToken();
//			RestTemplate restTemplate = new RestTemplate();
//			HttpHeaders headers = new HttpHeaders();
//			headers.set("Content-Type", "application/json");
//			headers.set("Authorization", "Bearer " + token);
//			HttpEntity<RequestPayload> requestEntity = new HttpEntity<>(request,headers);
//			ResponseEntity<WhatsAppCommonResponse> response = restTemplate.exchange(orderInitiateURL, HttpMethod.POST, requestEntity,WhatsAppCommonResponse.class);
//			appResponse=response.getBody();
//			
//		} catch (Exception e) {
//			logger.error("Whatsapp Payment Initiate Error {}", e.getMessage());
//		}
//		logger.info("Whatsapp Payment Initiate Response {}", appResponse);
//		return ResponseEntity.ok(appResponse);
//	}
//	
//	@RequestMapping(value = "/orderStatusUpdateApi", consumes = "application/json", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
//	public HashMap<String, String> orderStatusUpdate(@RequestBody PaymentStatusUpdateReq request) {
//		logger.info("Whatsapp Payment Status Update Request {}", request);
//		HashMap<String, String> response=new HashMap<String, String>();
//		try {
//			
//			ObjectMapper objectMapper = new ObjectMapper();  
//	        String json = objectMapper.writeValueAsString(request);  
//	        logger.info("Whatsapp Payment Status Update Request json {}", json);
//			
//			String token=getAuthToken();
//			RestTemplate restTemplate = new RestTemplate();
//			HttpHeaders headers = new HttpHeaders();
//			headers.set("Content-Type", "application/json");
//			headers.set("Authorization", "Bearer " + token);
//			HttpEntity<PaymentStatusUpdateReq> requestEntity = new HttpEntity<>(request,headers);
//			 response = restTemplate.exchange(orderInitiateURL, HttpMethod.POST, requestEntity,HashMap.class).getBody();
//			
//		} catch (Exception e) {
//			logger.error("Whatsapp Payment Status Update Error {}", e.getMessage());
//		}
//		logger.info("Whatsapp Payment Status Update Response {}", response);
//		return response;
//	}
//	
//	
//	@RequestMapping(value = "/quoteVerifyApi", consumes = "application/json", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
//	public HashMap<String, String> quoteVerify(@RequestBody @Valid GetQuoteRequest request) {
//		logger.info("Quote Amount verify Request {}", request);
//		HashMap<String, String> response=new HashMap<String, String>();
//		try {
//			String LeadId=getCurrentLocalDateTimeStamp();
//			WhatsAppQuoteDetails quoteDTO=new WhatsAppQuoteDetails();
//			quoteDTO.setQuote_id(request.getQuoteRefId());
//			quoteDTO.setLead_id(LeadId);
//			quoteDTO.setAmount(request.getPolicyTotalAmount());
//			quoteDTO.setCustEmail(request.getCustEmail());
//			quoteDTO.setCustMobile(request.getCustMobile());
//			quoteDTO.setCustName(request.getCustName());
//			ObjectMapper objectMappers = new ObjectMapper();  
//	        String reqjson = objectMappers.writeValueAsString(request);
//	        quoteDTO.setRequest_payload(reqjson);
//	        java.sql.Date createdDate = new java.sql.Date(new java.util.Date().getTime());
//	        quoteDTO.setRequest_date(createdDate);
//	        
//	        quoteDTO=quoterepo.save(quoteDTO);
//			
//			ProductsRes productsRes = new ProductsRes();
//			String token=getToken();
//			System.out.println("token==>"+token);
//			RestTemplate restTemplate = new RestTemplate();
//			HttpHeaders headers = new HttpHeaders();
//			headers.set("Content-Type", "application/json");
//			headers.set("Authorization", "Bearer " + token);
//			HttpEntity<GetQuoteRequest> requestEntity = new HttpEntity<>(request,headers);
//			productsRes = restTemplate.exchange(quoteurl, HttpMethod.POST, requestEntity,ProductsRes.class).getBody();
//			
//			java.sql.Date updatedDate = new java.sql.Date(new java.util.Date().getTime());
//			quoteDTO.setResponse_date(updatedDate);
// 
//			objectMappers = new ObjectMapper();  
//	        String resjson = objectMappers.writeValueAsString(productsRes);
//			
//			quoteDTO.setQuote_response_payload(resjson);
//			quoteDTO=quoterepo.save(quoteDTO);
//			
////			System.out.println("productsRes=======>"+productsRes.getProducts().get(0).getQuotes().get(0).getTotalAmount());
////			if(true) {
////			//if (request.getPolicyTotalAmount().equalsIgnoreCase(productsRes.getProducts().get(0).getQuotes().get(0).getTotalAmount().toString())) {
////				WhatsAppCommonResponse appResponse = new WhatsAppCommonResponse();
////				RequestPayload PayrequestInitDTO=toGeneratePayload(request,LeadId);
////				
////				ObjectMapper objectMapper = new ObjectMapper();  
////		        String json = objectMapper.writeValueAsString(PayrequestInitDTO);  
////		        logger.info("Whatsapp Payment Initiate Request json {}", json);
////				String tokenval=getAuthToken();
////				restTemplate = new RestTemplate();
////				headers = new HttpHeaders();
////				headers.set("Content-Type", "application/json");
////				headers.set("Authorization", "Bearer " + tokenval);
////				HttpEntity<RequestPayload> requestEntitys = new HttpEntity<>(PayrequestInitDTO,headers);
////				ResponseEntity<WhatsAppCommonResponse> Finresponse = restTemplate.exchange(orderInitiateURL, HttpMethod.POST, requestEntitys,WhatsAppCommonResponse.class);
////				appResponse=Finresponse.getBody();
////				System.out.println("appResponse==>"+appResponse);
////				
////				if(appResponse.getSuccess().equalsIgnoreCase("true")) {
////					response.put("status", "Success");
////					response.put("code", "2000");
////					response.put("description", "Payment link successfully shared with the customer.");
////				}else {
////					response.put("status", "Success");
////					response.put("code", "2001");
////					response.put("description", "Payment link cannot shared with the customer.");
////				}
////			} else {
////				response.put("status", "Failed");
////				response.put("code", "2000");
////				response.put("description", "Quote Amount mismatch (Shared Amount- Rs "+request.getPolicyTotalAmount()+" And Actual Quote Amount Rs "+productsRes.getProducts().get(0).getQuotes().get(0).getTotalAmount().toString()+")");
////			}
//			
//			response.put("status", "Success");
//			response.put("code", "2000");
//			response.put("description", "Payment link successfully shared with the customer.");
//			
//			quoterepo.updateQuoteResponse(quoteDTO.getReqid(),response.toString());
//		} catch (Exception e) {
//			logger.error("Quote Amount verify Error {}", e.getMessage());
//		}
//		logger.info("Quote Amount verify Response {}", response);
//		return response;
//	}
// 
//	
//	public RequestPayload toGeneratePayload(GetQuoteRequest request,String uniqrefid) {
//		RequestPayload PayrequestInitDTO=new RequestPayload();
//		PayrequestInitDTO.setMessaging_product("whatsapp");
//		PayrequestInitDTO.setRecipient_type("individual");
//		PayrequestInitDTO.setTo(request.getCustMobile().length()==10?"91"+request.getCustMobile():request.getCustMobile());
//		PayrequestInitDTO.setType("template");
//		
//		Template tempDTO=new Template();
//			tempDTO.setName("payment_test");
//			Language language=new Language();
//				language.setPolicy("deterministic");
//				language.setCode("en");
//			tempDTO.setLanguage(language);
//			ArrayList<Component> components=new ArrayList<Component>();
//				Component compon1=new Component();
//					compon1.setType("header");
//					List<Parameter> parameters=new ArrayList<Parameter>();
//						Parameter parameter=new Parameter();
//							parameter.setType("image");
//							Image image=new Image();
//								image.setLink("https://web.starhealth.in/customerportal/static/logo.png");
//							parameter.setImage(image);	
//						parameters.add(parameter);
//					compon1.setParameters(parameters);
//				components.add(compon1);
//				
//				Component compon2=new Component();
//					compon2.setType("button");
//					compon2.setSub_type("order_details");
//					compon2.setIndex(0);
//					parameters=new ArrayList<Parameter>();
//						parameter=new Parameter();
//							parameter.setType("action");
//							Action action=new Action();
//								OrderDetails order_details=new OrderDetails();
//									order_details.setCurrency("INR");
//									Order order=new Order();
//										Discount discount=new Discount();
//											discount.setOffset(100);
//											discount.setValue(100);
//										order.setDiscount(discount);
//										ArrayList<Item> items=new ArrayList<Item>();
//											Item item=new Item();
//												Amount amount=new Amount();
//													amount.setOffset(100);
//													amount.setValue(200);
//												item.setAmount(amount);
//												item.setName("Super Star Product");
//												item.setQuantity(1);
//												item.setRetailer_id("");
//											items.add(item);
//										order.setItems(items);
//										Shipping shipping=new Shipping();
//											shipping.setOffset(100);
//											shipping.setValue(0);
//										order.setShipping(shipping);
//										order.setStatus("pending");
//										Subtotal subtotal=new Subtotal();
//											subtotal.setOffset(100);
//											subtotal.setValue(200);
//										order.setSubtotal(subtotal);
//										Tax tax=new Tax();
//											tax.setOffset(100);
//											tax.setValue(0);
//										order.setTax(tax);
//									order_details.setOrder(order);
//									ArrayList<PaymentSetting> payment_settings=new ArrayList<PaymentSetting>();
//										PaymentSetting paymentsetting=new PaymentSetting();
//											paymentsetting.setType("payment_gateway");
//											PaymentGateway payment_gateway=new PaymentGateway();
//												payment_gateway.setType("payu");	
//												payment_gateway.setConfiguration_name("starhealth_new");
//												Payu payu=new Payu();
//													payu.setUdf1(request.getQuoteRefId());
//													payu.setUdf2(uniqrefid);
//													payu.setUdf3("value3");
//													payu.setUdf4("value4");
//												payment_gateway.setPayu(payu);
//											paymentsetting.setPayment_gateway(payment_gateway);
//										payment_settings.add(paymentsetting);
//									order_details.setPayment_settings(payment_settings);
//									order_details.setReference_id("SHI_"+uniqrefid);
//									TotalAmount totalamount=new TotalAmount();
//									totalamount.setOffset(100);
//									totalamount.setValue(Integer.parseInt("100"));
//									order_details.setTotal_amount(totalamount);
//									order_details.setType("digital-goods");
//								action.setOrder_details(order_details);
//							parameter.setAction(action);
//							parameters.add(parameter);
//					compon2.setParameters(parameters);
//				components.add(compon2);
//			
//			
//			tempDTO.setComponents(components);
//		
//		PayrequestInitDTO.setTemplate(tempDTO);
//		Metadata metadata=new Metadata();
//			metadata.setMessageId("PC_"+uniqrefid);
//			metadata.setTransactionId("id");
//		PayrequestInitDTO.setMetadata(metadata);
//		
//		return PayrequestInitDTO;
//	}
//	
//	
//
//	
//	
// 	@RequestMapping(value = "/ReceiptGenerateApi", consumes = "application/json", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
//	public HashMap<String, String> orderReceiptGeneration(@RequestBody @Valid ReceiptRequest request) {
//		logger.info("Whatsapp Payment Receipt Generation Request {}", request);
//		HashMap<String, String> response=new HashMap<String, String>();
//		
//		try {
//			
//			 WhatsAppQuoteDetails quoteDTO=quoterepo.getDetailsbyquoteId(request.getQuote_id());
//		     System.out.println("Lead details=======>"+quoteDTO);
//		       
//			
//			ReceiptGenRequest Req =new ReceiptGenRequest();
//			Req.setQuote_id(request.getQuote_id());
//			Req.setLead_id(request.getLead_id());
//			Req.setTransactionId(request.getTransactionId());
//			Req.setAmount(quoteDTO.getAmount());
//			Req.setPaymentDate(request.getPaymentDate().toString());
//			Req.setPgName(request.getPgName());
//			Req.setOrderId(request.getOrderId());
//			
//			ObjectMapper objectMapper = new ObjectMapper();  
//	        String json = objectMapper.writeValueAsString(request);  
//	        logger.info("Whatsapp Payment Initiate Request json {}", json);
//	        Req.setRequest_payload(json);
//	        Req.setResponse_payload("Sucess");
//	        java.sql.Date createdDate = new java.sql.Date(new java.util.Date().getTime());
//	        Req.setRequest_date(createdDate);
//	        Req.setResponse_date(createdDate);
//	        
//	        Long receipid=receiptrepo.save(Req).getReceipt_reqid();
//	        
//	        
//	        PaymentStatusUpdateReq statusDTO=new PaymentStatusUpdateReq();
//	        statusDTO.setMessaging_product("whatsapp");
//	        statusDTO.setRecipient_type("individual");
//	        statusDTO.setTo(quoteDTO.getCustMobile().length()==10?"91"+quoteDTO.getCustMobile():quoteDTO.getCustMobile());
//	        statusDTO.setType("template");
//	        com.shi.purchase.WhatsApp.StatusUpdateModel.Template template=new com.shi.purchase.WhatsApp.StatusUpdateModel.Template();
//	        	template.setName("orderstatus_update");
//	        	com.shi.purchase.WhatsApp.StatusUpdateModel.Language language=new com.shi.purchase.WhatsApp.StatusUpdateModel.Language(); 
//	        		language.setCode("en");
//	        		language.setPolicy("deterministic");
//	        	template.setLanguage(language);
//	        	ArrayList<com.shi.purchase.WhatsApp.StatusUpdateModel.Component> components=new ArrayList<com.shi.purchase.WhatsApp.StatusUpdateModel.Component>(); 
//	        		com.shi.purchase.WhatsApp.StatusUpdateModel.Component component=new com.shi.purchase.WhatsApp.StatusUpdateModel.Component();
//	        			component.setType("body");
//			        	ArrayList<com.shi.purchase.WhatsApp.StatusUpdateModel.Parameter> parameters=new ArrayList<com.shi.purchase.WhatsApp.StatusUpdateModel.Parameter>();
//			        		com.shi.purchase.WhatsApp.StatusUpdateModel.Parameter parameter=new com.shi.purchase.WhatsApp.StatusUpdateModel.Parameter();
//			        		parameter.setType("text");
//			        		parameter.setText(quoteDTO.getCustName());
//			        		parameters.add(parameter);
//			        	component.setParameters(parameters);
//	        		components.add(component);
//			        	
//	        		component=new com.shi.purchase.WhatsApp.StatusUpdateModel.Component();
//	        			component.setType("order_status");
//	        			parameters=new ArrayList<com.shi.purchase.WhatsApp.StatusUpdateModel.Parameter>();
//		        		parameter=new com.shi.purchase.WhatsApp.StatusUpdateModel.Parameter();
//		        		parameter.setType("order_status");
//	        				OrderStatus order_status=new OrderStatus();
//	        					order_status.setReferenceId("SHI_"+request.getLead_id());
//	        					com.shi.purchase.WhatsApp.StatusUpdateModel.Order order=new com.shi.purchase.WhatsApp.StatusUpdateModel.Order();  
//	        						order.setStatus("completed");
//	        						order.setDescription("Your payment has been completed.");
//	        					order_status.setOrder(order);
//	        				parameter.setOrder_status(order_status);
//	        			parameters.add(parameter);
//	        			component.setParameters(parameters);
//	        		components.add(component);	
//	        	template.setComponents(components);
//	        statusDTO.setTemplate(template);
//	        
//	        com.shi.purchase.WhatsApp.StatusUpdateModel.Metadata metadata=new com.shi.purchase.WhatsApp.StatusUpdateModel.Metadata();
//	        	metadata.setMessageId("ID_"+request.getLead_id());
//	        	metadata.setTransactionId("id");
//	        statusDTO.setMetadata(metadata);
//	        
//	        objectMapper = new ObjectMapper();  
//	        String statusupdatejson = objectMapper.writeValueAsString(statusDTO);  
//	        logger.info("Whatsapp Status Update Request json {}", statusupdatejson);
//	        
//			String token=getAuthToken();
//			RestTemplate restTemplate = new RestTemplate();
//			HttpHeaders headers = new HttpHeaders();
//			headers.set("Content-Type", "application/json");
//			headers.set("Authorization", "Bearer " + token);
//			if (StringUtils.isNotBlank(activeProfiles) && StringUtils.isNotBlank(clientId) && StringUtils.isNotBlank(apiKey) && !"PROD".equalsIgnoreCase(activeProfiles)) {
//				
//		        logger.info("WhatsAppPaymentController.orderReceiptGeneration(), activeProfile :{} - clientId :{} - apiKey :{} ",activeProfiles.trim(),clientId.trim(),apiKey.trim());
//				headers.add("client_Id", clientId.trim());
//				headers.add("x_api_key", apiKey.trim());
//			}
//			HttpEntity<PaymentStatusUpdateReq> requestEntity = new HttpEntity<>(statusDTO,headers);
//			response = restTemplate.exchange(orderInitiateURL, HttpMethod.POST, requestEntity,HashMap.class).getBody();
//			
//			System.out.println("response for whatsapp push========>"+response);
//
//	        JSONObject jsonObject =new JSONObject(quoteDTO.getRequest_payload());
//	        String dob;
//	        if(StringUtils.isNotBlank(jsonObject.optString("adults"))) {
//	        	dob=jsonObject.optString("adultDOB1").replaceAll("/", "-");
//	        }
//	        else if(StringUtils.isNotBlank(jsonObject.optString("parents"))) {
//	        	dob=jsonObject.optString("parentDOB1").replaceAll("/", "-");
//	        }else {
//	        	dob=jsonObject.optString("otherDOB1").replaceAll("/", "-");
//	        }
//	        
//	        
//	        CreatePartyRequestPayload partyDTO=new CreatePartyRequestPayload();
//	        partyDTO.setServiceTransactionId(request.getTransactionId());
//	        partyDTO.setBusinessChannel("D2C");
//	        partyDTO.setUserCode("CRM");
//	        partyDTO.setRoleCode("UWRITER");
//	        partyDTO.setStakeCode("POLICY-HOL");
//	        partyDTO.setTypeOfParty("I");
//	        partyDTO.setTitle("Mr.");
//	        partyDTO.setFirstName(quoteDTO.getCustName());
//	        partyDTO.setGender("M");
//	        partyDTO.setDateOfBirth(dob);
//	        PartyProperty partyProperty=new PartyProperty();
//	        ArrayList<SimpleProperty> simpleProperty=new ArrayList<SimpleProperty>();
//	        	SimpleProperty simpleProp=new SimpleProperty();
//	        	simpleProp.setParamName("Physically Challenged");
//	        	simpleProp.setParamValue("NO");
//	        	simpleProperty.add(simpleProp);
//	        	
//	        	simpleProp=new SimpleProperty();
//	        	simpleProp.setParamName("Party Payment Method");
//	        	simpleProp.setParamValue("");
//	        	simpleProperty.add(simpleProp);
//	        	
//	        	simpleProp=new SimpleProperty();
//	        	simpleProp.setParamName("Policy Holder Type");
//	        	simpleProp.setParamValue("Customer");
//	        	simpleProperty.add(simpleProp);
//	        	
//	        	simpleProp=new SimpleProperty();
//	        	simpleProp.setParamName("Party Classification");
//	        	simpleProp.setParamValue("GC");
//	        	simpleProperty.add(simpleProp);
//	        	
//	        partyProperty.setSimpleProperty(simpleProperty);
//	        partyDTO.setPartyProperty(partyProperty);
//	        
//	        ArrayList<PartyAddress> partyAddress=new ArrayList<PartyAddress>();
//	        PartyAddress partyaddress=new PartyAddress();
//	        partyaddress.setOperationCode("ADD");
//	        partyaddress.setAddressType("Permanent");
//	        partyaddress.setAddress1("TempAddress");
//	        partyaddress.setAddress2("");
//	        partyaddress.setAddress3("");
//	        partyaddress.setCountry("");
//	        partyaddress.setState("");
//	        partyaddress.setCity("");
//	        partyaddress.setDistrict("");
//	        partyaddress.setLocationId("");
//	        partyaddress.setPincode(jsonObject.optString("pinCode"));
//	        partyaddress.setMobileNo(quoteDTO.getCustMobile());
//	        partyaddress.seteMailId(quoteDTO.getCustEmail());
//	        partyAddress.add(partyaddress);
//	        partyDTO.setPartyAddress(partyAddress);
//	        
//	        
//	        objectMapper = new ObjectMapper();  
//	        String partycreatejson = objectMapper.writeValueAsString(partyDTO);  
//	        logger.info("Whatsapp Payment partycreate json {}", partycreatejson);
//	        
//	        //System.out.println("request payload============================>"+partyDTO);
//	        
//	        
//	        WhatsAppReceiptGeneration receiptDTO=new WhatsAppReceiptGeneration();
//	        receiptDTO.setLead_id(request.getLead_id());
//	        receiptDTO.setQuote_id(request.getQuote_id());
//	        receiptDTO.setTransactionId(request.getTransactionId());
//	        receiptDTO.setAmount(quoteDTO.getAmount());
//	        receiptDTO.setParty_request_payload(partycreatejson);
//	        createdDate = new java.sql.Date(new java.util.Date().getTime());
//	        receiptDTO.setParty_request_date(createdDate);
//	        
//	        Long reqid=Receiptrepo.save(receiptDTO).getReqid();
//	        
//	        
//	        restTemplate = new RestTemplate();
//			headers = new HttpHeaders();
//			headers.set("Content-Type", "application/json");
//			if (StringUtils.isNotBlank(activeProfiles) && StringUtils.isNotBlank(clientId) && StringUtils.isNotBlank(apiKey) && !"PROD".equalsIgnoreCase(activeProfiles)) {
//				
//		        logger.info("WhatsAppPaymentController.orderReceiptGeneration(), activeProfile :{} - clientId :{} - apiKey :{} ",activeProfiles.trim(),clientId.trim(),apiKey.trim());
//				headers.add("client_Id", clientId.trim());
//				headers.add("x_api_key", apiKey.trim());
//			}
//			HttpEntity<CreatePartyRequestPayload> RequestEntity = new HttpEntity<>(partyDTO,headers);
//			PartyResponse partyResp = restTemplate.exchange(creatpartyurl.trim(), HttpMethod.POST, RequestEntity,PartyResponse.class).getBody();
//			logger.info("Whatsapp Create Party Response {}", partyResp);
//			
//			objectMapper = new ObjectMapper();  
//	        String partycreaterespjson = objectMapper.writeValueAsString(partyResp);  
//	        logger.info("Whatsapp Payment partycreate response json {}", partycreaterespjson);
//	        
//			
//			Receiptrepo.updatePartyResponse(reqid,partycreaterespjson,partyResp.getPartyCode());
//			
//			response=new HashMap<String, String>();
//			
//			//response.put("errorCode", ""+partyResp.getErrorCode());
//			//response.put("errorDescription", partyResp.getErrorDescription());
//			//response.put("partyCode", partyResp.getPartyCode());
//			//response.put("status", partyResp.getStatus());
//			
//			if("Success".equalsIgnoreCase(partyResp.getErrorDescription())) {
//				//creatscrollurl
//				
//				String pattern = "dd-MM-yyyy";  
//		        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(pattern);  
//		        String currentDate = simpleDateFormat.format(new Date());  
//		        
//		        WhatsAppPaymentConfig configDTO=Configrepo.getReqById((long) 1);
//				
//				ScrollRequestPayload scroll=new ScrollRequestPayload();
//				scroll.setServiceTransactionId(request.getTransactionId());
//				scroll.setBusinessChannel("D2C");
//				scroll.setUserCode("CUSTPORTAL");
//				scroll.setRoleCode("UWRITER");
//				scroll.setProposalNumber("");
//				scroll.setCollectionMode("PG");
//				scroll.setPaymentDate(request.getPaymentDate().toString());
//				scroll.setApprovalCode("vtvnw7896");
//				scroll.setCardNumber(request.getTransactionId());
//				scroll.setCardType("PAYU");
//				scroll.setCardExpiryDate("");
//				scroll.setCardholderName("");
//				scroll.setDebitOrCreditCard("");
//				scroll.setTransactionNumber(request.getTransactionId());
//				scroll.setCreditedOn(request.getPaymentDate().toString());
//				scroll.setCollectionAmount(quoteDTO.getAmount());
//				scroll.setNarration(configDTO.getNarration());
//				scroll.setSubCollectionMode("PAYU");
//				scroll.setPolicyOffice(configDTO.getPolicyOffice());
//				scroll.setScrollCategory("DR");
//				scroll.setScrollDate(currentDate);
//				scroll.setPartyCode(partyResp.getPartyCode());
//				scroll.setFulfillerCode(configDTO.getFulfillerCode());
//				scroll.setIntermediaryCode(configDTO.getIntermediaryCode());
//				scroll.setReceiptType("Multiple");
//				scroll.setMerchantId("");
//				
//				objectMapper = new ObjectMapper();  
//		        String scrollcreatejson = objectMapper.writeValueAsString(scroll);  
//		        logger.info("Whatsapp Payment scroll create json {}", scrollcreatejson);
//		        
//		        Receiptrepo.updatescrollRequest(reqid,scrollcreatejson);
//		        
//				restTemplate = new RestTemplate();
//				headers = new HttpHeaders();
//				headers.set("Content-Type", "application/json");
//				if (StringUtils.isNotBlank(activeProfiles) && StringUtils.isNotBlank(clientId) && StringUtils.isNotBlank(apiKey) && !"PROD".equalsIgnoreCase(activeProfiles)) {
//					
//			        logger.info("WhatsAppPaymentController.orderReceiptGeneration(), activeProfile :{} - clientId :{} - apiKey :{} ",activeProfiles.trim(),clientId.trim(),apiKey.trim());
//					headers.add("client_Id", clientId.trim());
//					headers.add("x_api_key", apiKey.trim());
//				}
//				HttpEntity<ScrollRequestPayload> requestEntitys = new HttpEntity<>(scroll,headers);
//				ScrollResponse ReceiptResp = restTemplate.exchange(creatscrollurl.trim(), HttpMethod.POST, requestEntitys,ScrollResponse.class).getBody();
//				logger.error("Whatsapp Create Receipt Response {}", ReceiptResp);
//				
//				objectMapper = new ObjectMapper();  
//		        String scrollresponsejson = objectMapper.writeValueAsString(ReceiptResp);  
//		        logger.info("Whatsapp Payment scroll create json {}", scrollcreatejson);
//				
//				Receiptrepo.updateScrollResponse(reqid,scrollresponsejson,ReceiptResp.getScrollNumber(),ReceiptResp.getReceiptNumber());
//				
//				response=new HashMap<String, String>();
//				
//				response.put("errorCode", ""+ReceiptResp.getErrorCode());
//				response.put("errorDescription", ReceiptResp.getErrorDescription());
//				response.put("scrollNumber", ReceiptResp.getScrollNumber());
//				response.put("receiptNumber", ReceiptResp.getReceiptNumber());
//				
//				//Lead Creation API call
//				
//				if("Success".equalsIgnoreCase(ReceiptResp.getErrorDescription())) {
//			//	if(true) {
//					
//					WhatsAppLeadRequestPayload leadDTO=new WhatsAppLeadRequestPayload();
//					leadDTO.setName(quoteDTO.getCustName());
//					leadDTO.setMobile(quoteDTO.getCustMobile());
//					leadDTO.setPincode(jsonObject.optString("pinCode"));
//					leadDTO.setEmail(quoteDTO.getCustEmail());
//					leadDTO.setPolicyPortType("new");
//					leadDTO.setType("health");
//					leadDTO.setUtmSource("");
//					leadDTO.setUtmCampaign("");
//					leadDTO.setUtmTerm("");
//					leadDTO.setUtmParams("");
//					leadDTO.setPlanCode("HSSSSTD1");
//					leadDTO.setLeadSource("paymentLead");
//					
//					PrefillAnswers prefillDTO=new PrefillAnswers();
//					prefillDTO.setDivnCode(configDTO.getDivCode());
//					prefillDTO.setIntMdryCode(configDTO.getIntermediaryCode());
//					prefillDTO.setFfCode(configDTO.getFulfillerCode());
//					prefillDTO.setMasterPolicyNo("");
//					prefillDTO.setIsPaymentStatus("success");
//					prefillDTO.setPolicyPortType("New");
//					prefillDTO.setQuoteId(quoteDTO.getQuote_id());
//					prefillDTO.setFullname(quoteDTO.getCustName());
//					prefillDTO.setMobile(quoteDTO.getCustMobile());
//					prefillDTO.setEmail(quoteDTO.getCustEmail());
//					prefillDTO.setZipcode(jsonObject.optString("pinCode"));
//					prefillDTO.setGender(jsonObject.optString("custGender"));
//					prefillDTO.setPolicyType(jsonObject.optString("policyType"));
//					
//					JSONObject jsonLeadObject =new JSONObject();
//					jsonLeadObject =(JSONObject) jsonObject.get("leadinfo");
//					
//					//System.out.println("jsonLeadObject=======>"+jsonLeadObject);
//					
//					prefillDTO.setMyself(jsonLeadObject.optString("myself"));
//					prefillDTO.setSpouse(jsonLeadObject.optString("spouse"));
//					prefillDTO.setChild(jsonLeadObject.optString("child"));
//					prefillDTO.setInsureMembers(jsonLeadObject.optString("insureMembers"));
//					prefillDTO.setChildMembers(jsonLeadObject.optString("childMembers"));
//					prefillDTO.setChildMembersGender(jsonLeadObject.optString("childMembersGender"));
//					prefillDTO.setMyselfdob(jsonLeadObject.optString("myselfdob"));
//					prefillDTO.setSpousedob(jsonLeadObject.optString("spousedob"));
//					prefillDTO.setChilddob(jsonLeadObject.optString("childdob"));
//					
//					JSONObject jsonzoneObject =new JSONObject(quoteDTO.getQuote_response_payload());
//					JSONArray jsonarr=jsonzoneObject.getJSONArray("products");
//					JSONObject jsonresObject =new JSONObject();
//					jsonresObject =jsonarr.getJSONObject(0);
//					JSONObject jsonquoteObject =new JSONObject();
//					jsonquoteObject=(JSONObject) jsonresObject.getJSONArray("quotes").get(0);
//					System.out.println(jsonquoteObject.optString("zone"));
//					prefillDTO.setZone(jsonquoteObject.optString("zone"));
//					prefillDTO.setProductCode("HSSSSTD1");
//					prefillDTO.setInsuranceCover(jsonObject.optString("insuranceCover"));
//					prefillDTO.setPaymentAddress(jsonLeadObject.optString("paymentAddress"));
//					prefillDTO.setIsAddonAvailable("true");
//
//					prefillDTO.setSspAddonHighEndDiagnostics("Yes");
//					
//					
//					JSONObject jsonaddongetObject =new JSONObject();
//					jsonaddongetObject =(JSONObject) jsonObject.get("superStarReq");
//					prefillDTO.setSspAddonHighEndDiagnostics("Y".equalsIgnoreCase(jsonaddongetObject.optString("highEndDiagnosticsYN"))?"Yes":"No");
//					
//					String roomrent="";
//					if("Y".equalsIgnoreCase(jsonaddongetObject.optString("roomRentModificationGeneralWardYN")))roomrent="General Ward";
//					if("Y".equalsIgnoreCase(jsonaddongetObject.optString("roomRentModificationPrivateACRoomYN")))roomrent="Single Private AC Room";
//					if("Y".equalsIgnoreCase(jsonaddongetObject.optString("roomRentModificationSharedRoomYN")))roomrent="Shared Room";
//					prefillDTO.setSspAddonRoomRent(roomrent);
//					
//					prefillDTO.setSspAddonColCopayment(jsonaddongetObject.optString("coPayment"));
//					
//					prefillDTO.setSspAddonEintSecOpt("Y".equalsIgnoreCase(jsonaddongetObject.optString("internationalSecondOpinionYN"))?"Yes":"No");
//					prefillDTO.setSspAddonMaternityExpense(jsonaddongetObject.optString("maternityExpensesOption"));
//					prefillDTO.setSspAddonVolDeductibleRequired(StringUtils.isNotBlank(jsonaddongetObject.optString("voluntaryDeductible"))?"Yes":"No");
//					prefillDTO.setSspAddonWomenCare("Y".equalsIgnoreCase(jsonaddongetObject.optString("womenCareYN"))?"Yes":"No");
//					prefillDTO.setSspAddonLimitlesscare("Y".equalsIgnoreCase(jsonaddongetObject.optString("limitlessCare"))?"Yes":"No");
//					prefillDTO.setSspAddonReductionWaitingPeriod("Y".equalsIgnoreCase(jsonaddongetObject.optString("reductionOfSpecificDiseaseWaitingPeriod"))?"Yes":"No");
//					prefillDTO.setSspAddonCompVisit("Y".equalsIgnoreCase(jsonaddongetObject.optString("compassionateVisitYN"))?"Yes":"No");
//					prefillDTO.setSspAddonMedEqCover("Y".equalsIgnoreCase(jsonaddongetObject.optString("durableMedicalEquipmentCoverYN"))?"Yes":"No");
//					prefillDTO.setSspAddonSubLimitMaternity(jsonaddongetObject.optString("maternityExpensesSubLimit"));
//					prefillDTO.setSspAddonNRIAdv("Y".equalsIgnoreCase(jsonaddongetObject.optString("nridiscountYN"))?"Yes":"No");
//					prefillDTO.setSspAddonSuperstarBonus("Y".equalsIgnoreCase(jsonaddongetObject.optString("superStarBonusYN"))?"Yes":"No");
//					prefillDTO.setSspAddonFutureShield("Y".equalsIgnoreCase(jsonaddongetObject.optString("futureShieldYN"))?"Yes":"No");
//					prefillDTO.setSspAddonColCopaymentRequired(StringUtils.isNotBlank(jsonaddongetObject.optString("coPayment"))?"Yes":"No");
//					prefillDTO.setSspAddonAnnualHealth("Y".equalsIgnoreCase(jsonaddongetObject.optString("annualHealthCheckupYN"))?"Yes":"No");
//					prefillDTO.setSspAddonConsumableCover("Y".equalsIgnoreCase(jsonaddongetObject.optString("consumablesCoverYN"))?"Yes":"No");
//					prefillDTO.setSspAddonRoomRentRequired(StringUtils.isNotBlank(roomrent)?"Yes":"No");
//					prefillDTO.setSspAddonVolDeductible(jsonaddongetObject.optString("voluntaryDeductible"));
//					prefillDTO.setSspAddonMaternityExpenseRequired(StringUtils.isNotBlank(jsonaddongetObject.optString("maternityExpensesOption"))?"Yes":"No");
//					prefillDTO.setPolicyPeriod(jsonObject.optString("period"));
//					prefillDTO.setPaymentOption("full");
//					prefillDTO.setInstallmentMethod("");
//					prefillDTO.setGrosspremium(jsonquoteObject.optString("premiumAmount"));
//					prefillDTO.setGst(jsonquoteObject.optString("premiumTax"));
//					prefillDTO.setPremium(jsonquoteObject.optString("totalAmount"));
//					prefillDTO.setFullGrosspremium(jsonquoteObject.optString("premiumAmount"));
//					prefillDTO.setFullGst(jsonquoteObject.optString("premiumTax"));
//					prefillDTO.setFullTotalAmount(jsonquoteObject.optString("totalAmount"));
//					prefillDTO.setEmiMultiples("1");
//					prefillDTO.setPaymentTc("true");
//					leadDTO.setPrefillAnswers(prefillDTO);
//					leadDTO.setSkipTo("proposerDetails");
//					
//					objectMapper = new ObjectMapper();  
//			        String LeadRequestjson = objectMapper.writeValueAsString(leadDTO);  
//			        
//			        logger.info("Whatsapp Create Lead Create Request {}", LeadRequestjson);
//			        
//			        Receiptrepo.updateLeadRequest(reqid,LeadRequestjson);
//					
//					restTemplate = new RestTemplate();
//					headers = new HttpHeaders();
//					headers.set("Content-Type", "application/json");
//					headers.set("Authorization", "Basic "+leadbasicauthkey);
//					HttpEntity<WhatsAppLeadRequestPayload> requestLeadEntity = new HttpEntity<>(leadDTO,headers);
//					LeadResponseDTO LeadResp = restTemplate.exchange(leadcreateurl.trim(), HttpMethod.POST, requestLeadEntity,LeadResponseDTO.class).getBody();
//					logger.info("Whatsapp Create Lead Create Response {}", LeadResp);
//					
//					objectMapper = new ObjectMapper();  
//			        String LeadResponsejson = objectMapper.writeValueAsString(LeadResp);
//					
//					Receiptrepo.updateLeadResponse(reqid, LeadResponsejson);
//					
//					if("200".equalsIgnoreCase(""+LeadResp.getStatusCode())) {
//					//	public void setApprovalDataPayment(String recepitNumber, String transcationNumber, String callBackurl,
//						//		String quoteId, String isnstallment, String errorDesc, String LeadId)	
//						
//					uiCallback.setApprovalDataPayment(ReceiptResp.getReceiptNumber(), request.getTransactionId(), frontendCallbackurl, request.getQuote_id(), 
//							"1", ReceiptResp.getErrorDescription(),""+quoteDTO.getLead_id());	
//						
//					
//					WhatsAppTextRequest whatsAppReq=new WhatsAppTextRequest();
//					whatsAppReq.setToMobileNum(quoteDTO.getCustMobile());
//					whatsAppReq.setTemplateId("agent_proposal_link01");
//					whatsAppReq.setReqSource("whatsapp");
//					
//					HashMap<String,String> params=new HashMap<String,String>();
//					params.put("1", quoteDTO.getCustName());
//					params.put("2", LeadResp.getData());
//					params.put("3", "Rs "+quoteDTO.getAmount());
//					whatsAppReq.setParameters(params);
//					
//					objectMapper = new ObjectMapper();  
//			        String whatsappRequestjson = objectMapper.writeValueAsString(whatsAppReq);
//			        Receiptrepo.updateWhatsAppRequest(reqid, whatsappRequestjson);
//			        
//			        System.out.println("whatsapp request========>"+whatsappRequestjson);
//					
//					WhatsAppCommonResponse whatsappresp=new WhatsAppCommonResponse();
//					String whatsapptoken=getWhatsAppToken();
//					System.out.println("whatsapptoken==>"+whatsapptoken);
//					restTemplate = new RestTemplate();
//					headers = new HttpHeaders();
//					headers.set("Content-Type", "application/json");
//					headers.set("Authorization", "Bearer " + whatsapptoken);
//					HttpEntity<WhatsAppTextRequest> requestwhatsappEntity = new HttpEntity<>(whatsAppReq,headers);
//					whatsappresp = restTemplate.exchange(whatsappurl, HttpMethod.POST, requestwhatsappEntity,WhatsAppCommonResponse.class).getBody();
//					
//					objectMapper = new ObjectMapper();  
//			        String whatsappResponsejson = objectMapper.writeValueAsString(whatsappresp);
//			        Receiptrepo.updateWhatsAppResponse(reqid, whatsappResponsejson);
//			        
//			        System.out.println("whatsapp response========>"+whatsappRequestjson);
//					
//					}
//					
//					
//				}
//				
//			}
//	        
//	        
//		} catch (Exception e) {
//			logger.error("Whatsapp Payment Receipt Generation Error {}", e.getMessage());
//		}
//		logger.info("Whatsapp Payment Receipt Generation Response {}", response);
//		return response;
//	}
//	
//	
// 	@RequestMapping(value = "/getPaymentStatus", consumes = "application/json", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
//	public PaymentStatusResponsePayload getpaymantstatus(@RequestBody CheckPaymentStatus request) {
//		logger.info("Whatsapp Payment Status Request {}", request);
//		PaymentStatusResponsePayload response=new PaymentStatusResponsePayload();
//		try {
//			
//			ObjectMapper objectMapper = new ObjectMapper();  
//	        String json = objectMapper.writeValueAsString(request);  
//	        logger.info("Whatsapp Payment Status Request json {}", json);
//			
//			String token=getAuthToken();
//			RestTemplate restTemplate = new RestTemplate();
//			HttpHeaders headers = new HttpHeaders();
//			headers.set("Content-Type", "application/json");
//			headers.set("Authorization", "Bearer " + token);
//			HttpEntity<CheckPaymentStatus> requestEntity = new HttpEntity<>(headers);
//			 response = restTemplate.exchange(paymentstatuscheckurl+request.getPaymentRefId(), HttpMethod.GET, requestEntity,PaymentStatusResponsePayload.class).getBody();
//			
//		} catch (Exception e) {
//			logger.error("Whatsapp Payment Status Error {}", e.getMessage());
//		}
//		logger.info("Whatsapp Payment Status  Response {}", response);
//		return response;
//	}
//	
//	
//	
//	private String getAuthToken() {
//		RestTemplate restTemplate = new RestTemplate();
//		HttpHeaders headers = new HttpHeaders();
//		headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
//		MultiValueMap<String, String> requestBody = new LinkedMultiValueMap<>();
//		requestBody.set("grant_type", grant_type);
//		requestBody.set("client_id", client_id);
//		requestBody.set("password", password);
//		requestBody.set("username", username);
//		HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(requestBody, headers);
//		HashMap<String, String> response = restTemplate.exchange(tokenURL, HttpMethod.POST, requestEntity, HashMap.class).getBody();
//		return response.get("access_token");
//	}
//	
//	public String getToken() {
//		String token = "";
//		try {
//			RestTemplate restTemplate = new RestTemplate();
//			HttpHeaders headers = new HttpHeaders();
//			headers.set("Content-Type", "application/json");
//
//			JSONObject reqObj = new JSONObject();
//			reqObj.put("username", quoteUsername);
//			reqObj.put("password", quotePassword);
//
//			HttpEntity<String> request = new HttpEntity<String>(reqObj.toString(), headers);
//			ResponseEntity<String> response = restTemplate.exchange(quoteTokenUrl, HttpMethod.POST, request, String.class);
//
//			JSONObject jsonObject = new JSONObject(response.getBody());
//			token = jsonObject.getString("accessToken");
//
//		} catch (RestClientException e) {
//			e.printStackTrace();
//		}
//		return token;
//	}
//	
//
//	
//	public String getWhatsAppToken() {
//		String token = "";
//		try {
//			RestTemplate restTemplate = new RestTemplate();
//			HttpHeaders headers = new HttpHeaders();
//			headers.set("Content-Type", "application/json");
//
//			JSONObject reqObj = new JSONObject();
//			reqObj.put("username", WhatsappUsername);
//			reqObj.put("password", WhatsappPassword);
//
//			HttpEntity<String> request = new HttpEntity<String>(reqObj.toString(), headers);
//			ResponseEntity<String> response = restTemplate.exchange(WhatsappUrl, HttpMethod.POST, request, String.class);
//
//			JSONObject jsonObject = new JSONObject(response.getBody());
//			token = jsonObject.getString("accessToken");
//
//		} catch (RestClientException e) {
//			e.printStackTrace();
//		}
//		return token;
//	}
//	
//	
//	public String getCurrentLocalDateTimeStamp() {
//		return LocalDateTime.now().format(DateTimeFormatter.ofPattern("ddMMyyyyhhmmssSSS"));
//	}
//	
//	
////	@Value("${Sinch.QuoteApi.Url}")
////	private String quoteUrl;
////	
////	@Value("${Sinch.QuoteApi.Username}")
////	private String quoteUsername;
////	
////	@Value("${Sinch.QuoteApi.Password}")
////	private String quotePassword;
//	
//	
//	//https://intuat-api.starhealth.in/SHI-Products/token
//	
//	public static void main(String[] args) {
//		String token="";
//		RestTemplate restTemplate = new RestTemplate();
//		HttpHeaders headers = new HttpHeaders();
//		headers.set("Content-Type", "application/json");
//		
//		JSONObject reqObj=new JSONObject();
//		reqObj.put("username", "WhatsApp");
//		reqObj.put("password", "D8Fvmj2wVfPUqCVURfJb8g==");
//		
//		HttpEntity<String> request = new HttpEntity<String>(reqObj.toString(),headers);
//		ResponseEntity<String> response = restTemplate.exchange("https://intuat-api.starhealth.in/SHI-Products/token", HttpMethod.POST, request,String.class);
//
//		 JSONObject jsonObject = new JSONObject(response.getBody());
//		token = jsonObject.getString("accessToken");
//		System.out.println("Token: " + token);
//		
//	}
//	
//
//	
//}
