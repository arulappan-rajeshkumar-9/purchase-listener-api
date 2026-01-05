package com.shi.purchase.service;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.entity.PaymentLogttbEntity;
import com.shi.purchase.bancs.entity.ProposalNumberStatus;
import com.shi.purchase.bancs.prosalreqestDto.ClientRequestRoot;
import com.shi.purchase.bancs.prosalreqestDto.FlexiAddons;
import com.shi.purchase.bancs.prosalreqestDto.RiskInfo;
import com.shi.purchase.bancs.repo.GenerateProposalRepo;
import com.shi.purchase.bancs.repo.PaymentLogttbRepo;
import com.shi.purchase.bancs.repo.ProposalNumberStatusRepo;
import com.shi.purchase.bancs.util.CkycDetails;
import com.shi.purchase.bancs.util.CkycOtp;
import com.shi.purchase.bancs.util.CkycResponseService;
import com.shi.purchase.bancs.util.CollectPremium;
import com.shi.purchase.bancs.util.EncryptionService;
import com.shi.purchase.bancs.util.GenerateProposalService;
import com.shi.purchase.bancs.util.PartyDetails;
import com.shi.purchase.bancs.util.PaymentReceiptMTB;
import com.shi.purchase.bancs.util.PaymentReceiptTTB;
import com.shi.purchase.bancs.util.ProposalNumberStatusService;
import com.shi.purchase.bancs.util.ProposalRequestHistory;
import com.shi.purchase.bancs.util.ProposalRiskScore;
import com.shi.purchase.bancs.util.ProposalUtil;
import com.shi.purchase.bancs.util.RenewalBancs;
import com.shi.purchase.bancs.util.RenewalPrema;
import com.shi.purchase.constant.BancsConstant;
import com.shi.purchase.model.entity.RetryCountInfo;
import com.shi.purchase.repo.RetryCountRepo;
import com.shi.purchase.utility.ApprovalPremiaRequestDataEncryption;
import com.shi.purchase.utility.CancelEMIRestoreBancsDataEncryption;
import com.shi.purchase.utility.InstallmentCollectionBancsDataEncryption;
import com.shi.purchase.utility.InstallmentFailureDataEncryption;
import com.shi.purchase.utility.PaymentClientRequestDataEncryption;
import com.shi.purchase.utility.PaymentPremiaRequestDataEncryption;
import com.shi.purchase.utility.ProposalHistoryDataEncryption;
import com.shi.purchase.utility.WhatsappDetailsDataEncryption;
import com.shi.purchase.utility.ZohoCallbackDataEncryption;

@Service
@Scope
public class UtilService {

	private static final Logger logger = LoggerFactory.getLogger(UtilService.class);

	@Autowired
	private ProposalNumberStatusRepo proposalNumberStatusRepo;

	private ObjectMapper mapper = new ObjectMapper();

	@Autowired
	private ProposalUtil proposalUtil;

	private ObjectMapper om = new ObjectMapper();

	// Branch Code
	private Map<String, List<ObjectNode>> branchcodeMap = new HashMap<>();
	private List<ObjectNode> branchcodeList = new ArrayList<>();

	// Category
	private Map<String, List<ObjectNode>> categoryMap = new HashMap<>();
	private List<ObjectNode> categoryList = new ArrayList<>();

	// Workflow
	private Map<String, List<ObjectNode>> workflowMap = new HashMap<>();
	private List<ObjectNode> workflowList = new ArrayList<>();

	// Journey
	private Map<String, List<ObjectNode>> journeyMap = new HashMap<>();
	private List<ObjectNode> journeyList = new ArrayList<>();

	// premiumReceipted
	private List<ObjectNode> premiumReceiptedList = new ArrayList<>();
	private double premiumReceiptedTotalSum = 0.0;

	// premiumCollected
	private List<ObjectNode> premiumCollectedList = new ArrayList<>();
	private double premiumCollectedTotalSum = 0.0;

	// premiumFTD
	private List<String> receiptedFTDlist = new ArrayList<>();

	// premiumFTDDetails
	private List<ObjectNode> receiptedFTDDetailslist = new ArrayList<>();

	// Policy Issued
	private List<ObjectNode> policyIssuedList = new ArrayList<>();

	// Policy Query
	private List<ObjectNode> policyQueryList = new ArrayList<>();

	// Policy Rejected
	private List<ObjectNode> policyRejectedList = new ArrayList<>();

	// Policy Not Issued
	private List<ObjectNode> policyNotIssuedList = new ArrayList<>();

	// Policy Cancelled
	private List<ObjectNode> policyCancelledList = new ArrayList<>();

	@Autowired
	private PaymentLogttbRepo paymetlogttp;

	@Autowired
	private GenerateProposalRepo generateProposalRepo;

	private Map<String, Map<String, List<ObjectNode>>> divisionCodeAndAddOnMap = null;

	@Autowired
	private RetryCountRepo retryrepo;

	@Value("${shi.purchase.branch.list}")
	private String validBranchCode;

	@Autowired
	private PaymentReceiptTTB paymentReceiptTTB;

	@Autowired
	private PaymentReceiptMTB paymentReceiptMTB;

	@Autowired
	private PartyDetails partyDetails;

	@Autowired
	private CollectPremium collectPremium;

	@Autowired
	private ProposalRequestHistory proposalRequestHistory;

	@Autowired
	private GenerateProposalService generateProposal;

	@Autowired
	private CkycDetails ckycDetails;

	@Autowired
	private CkycOtp ckycOtp;

	@Autowired
	private ProposalNumberStatusService proposalNumberStatus;

	@Autowired
	private ProposalRiskScore proposalRiskScore;

	@Autowired
	private RenewalBancs renewalBancs;

	@Autowired
	private RenewalPrema renewalPrema;

	@Autowired
	private ProposalHistoryDataEncryption proposalRequestPremia;

	@Autowired
	private PaymentPremiaRequestDataEncryption paymentRequestPremia;

	@Autowired
	private WhatsappDetailsDataEncryption whatsappAndEmailPremia;

	@Autowired
	private InstallmentCollectionBancsDataEncryption installmentCollectionBancsDataEncryption;

	@Autowired
	private CancelEMIRestoreBancsDataEncryption cancelEMIRestoreBancsDataEncryption;

	@Autowired
	private InstallmentFailureDataEncryption installmentFailureDataEncryption;

	@Autowired
	private ZohoCallbackDataEncryption zohoCallbackDataEncryption;

	@Autowired
	private CkycResponseService ckycResponse;

	@Autowired
	private PaymentClientRequestDataEncryption paymentClientRequestDataEncryption;

	@Autowired
	private ApprovalPremiaRequestDataEncryption approvalPremiaRequestDataEncryption;

	@SuppressWarnings("deprecation")
	public ResponseEntity<ObjectNode> getIssuanceTrackerStatus(JsonNode inputData) {

		logger.info("UtilService.getIssuanceTrackerStatus(), inputData = " + inputData);

		premiumReceiptedTotalSum = 0.0;
		premiumCollectedTotalSum = 0.0;

		ObjectNode response = JsonNodeFactory.instance.objectNode();

		if (inputData.has("fromDate") && StringUtils.isNotBlank(inputData.get("fromDate").asText())
				&& inputData.has("toDate") && StringUtils.isNotBlank(inputData.get("toDate").asText())) {

			try {

				SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

				SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

				Date startDate = dateFormat.parse(inputData.get("fromDate").asText());

				Date fromDate = new Date(startDate.getYear(), startDate.getMonth(), startDate.getDate(), 0, 0, 0);
				Date formattedFromDate = outputFormat.parse(outputFormat.format(fromDate));

				Date endDate = dateFormat.parse(inputData.get("toDate").asText());

				Date toDate = new Date(endDate.getYear(), endDate.getMonth(), endDate.getDate(), 23, 59, 59);
				Date formattedToDate = outputFormat.parse(outputFormat.format(toDate));

				logger.info("UtilService.getIssuanceTrackerStatus(), formattedFromDate :{} - formattedToDate :{}"
						+ formattedFromDate, formattedToDate);

				List<ProposalNumberStatus> proposalNumberStatusList = proposalNumberStatusRepo
						.findByStatusAndCollectPremiumDateBetween("SUCCESS", formattedFromDate, formattedToDate);

				if (proposalNumberStatusList.isEmpty()) {

					response.put("status", "Data Not Found");

					return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
				}

				ArrayNode branchArryNode = JsonNodeFactory.instance.arrayNode();

				ArrayNode categoryArrayNode = JsonNodeFactory.instance.arrayNode();

				ArrayNode workflowArrayNode = JsonNodeFactory.instance.arrayNode();

				ArrayNode journeyArrayNode = JsonNodeFactory.instance.arrayNode();

				ArrayNode premiumArrayNode = JsonNodeFactory.instance.arrayNode();

				ArrayNode policyIssuedArrayNode = JsonNodeFactory.instance.arrayNode();

				for (ProposalNumberStatus proposalNumberStatus : proposalNumberStatusList) {

					if (Objects.nonNull(proposalNumberStatus)
							&& StringUtils.isNotBlank(proposalNumberStatus.getProposalNumber())) {

						JsonNode bancsResponse = om.readTree(proposalNumberStatus.getApiResponse());

						if (bancsResponse.has("totalCollectedAmount")
								&& StringUtils.isBlank(bancsResponse.get("totalCollectedAmount").asText())
								&& bancsResponse.has("collectionDate")
								&& StringUtils.isBlank(bancsResponse.get("collectionDate").asText())) {

							continue;
						}

						ObjectNode proposalStatus = getProposalStatus(proposalNumberStatus, bancsResponse);

						logger.info("UtilService.getIssuanceTrackerStatus, proposalStatus :{}", proposalStatus);

						if (proposalStatus.has("premiumReceipted")
								&& StringUtils.isNotBlank(proposalStatus.get("premiumReceipted").asText())) {

							premiumReceiptedTotalSum += Double
									.parseDouble(proposalStatus.get("premiumReceipted").asText());

							premiumReceiptedList.add(proposalStatus);
						}

						if (proposalStatus.has("premiumCollected")
								&& StringUtils.isNotBlank(proposalStatus.get("premiumCollected").asText())) {

							premiumCollectedTotalSum += Double
									.parseDouble(proposalStatus.get("premiumCollected").asText());

							premiumCollectedList.add(proposalStatus);
						}

						if (proposalStatus.has("collectionDate")
								&& StringUtils.isNotBlank(proposalStatus.get("collectionDate").asText())) {

							receiptedFTDlist.add(proposalStatus.get("collectionDate").asText());
							receiptedFTDDetailslist.add(proposalStatus);
						}

						if (proposalStatus.has("policyStatus")
								&& StringUtils.isNotBlank(proposalStatus.get("policyStatus").asText())) {

							if ("Policy Issued".equals(proposalStatus.get("policyStatus").asText())) {

								policyIssuedList.add(proposalStatus);
							}

							if ("Query".equals(proposalStatus.get("policyStatus").asText())) {

								policyQueryList.add(proposalStatus);
							}

							if ("Rejected".equals(proposalStatus.get("policyStatus").asText())) {

								policyRejectedList.add(proposalStatus);
							}

							if ("policyNotIssued".equals(proposalStatus.get("policyStatus").asText())) {
								policyNotIssuedList.add(proposalStatus);
							}

							if ("CANCELLED".equals(proposalStatus.get("policyStatus").asText())) {
								policyCancelledList.add(proposalStatus);
							}
						}
					}
				}

				if (branchcodeMap.size() > 0) {

					branchcodeMap.forEach((key, value) -> {

						ObjectNode branchCode = JsonNodeFactory.instance.objectNode();

						branchCode.put("branchCode", key);
						branchCode.put("count", value.size());

						ArrayNode arrayNode = JsonNodeFactory.instance.arrayNode();
						value.stream().forEach(arrayNode::add);
						branchCode.set("countDetails", arrayNode);

						branchArryNode.add(branchCode);
					});

					response.set("branchCode", branchArryNode);
				} else {

					response.set("branchCode", branchArryNode);
				}

				if (categoryMap.size() > 0) {

					categoryMap.forEach((key, value) -> {

						ObjectNode category = JsonNodeFactory.instance.objectNode();

						category.put("category", key);
						category.put("count", value.size());

						ArrayNode arrayNode = JsonNodeFactory.instance.arrayNode();
						value.stream().forEach(arrayNode::add);
						category.set("countDetails", arrayNode);

						categoryArrayNode.add(category);
					});

					response.set("category", categoryArrayNode);
				} else {

					response.set("category", categoryArrayNode);
				}

				if (workflowMap.size() > 0) {

					workflowMap.forEach((key, value) -> {

						ObjectNode workflow = JsonNodeFactory.instance.objectNode();

						workflow.put("workflow", key);
						workflow.put("count", value.size());

						ArrayNode arrayNode = JsonNodeFactory.instance.arrayNode();
						value.stream().forEach(arrayNode::add);
						workflow.set("countDetails", arrayNode);

						workflowArrayNode.add(workflow);
					});

					response.set("workflow", workflowArrayNode);
				} else {

					response.set("workflow", workflowArrayNode);
				}

				if (journeyMap.size() > 0) {

					journeyMap.forEach((key, value) -> {

						ObjectNode journey = JsonNodeFactory.instance.objectNode();

						journey.put("journey", key);
						journey.put("count", value.size());

						ArrayNode arrayNode = JsonNodeFactory.instance.arrayNode();
						value.stream().forEach(arrayNode::add);
						journey.set("countDetails", arrayNode);

						journeyArrayNode.add(journey);
					});

					response.set("journey", journeyArrayNode);
				} else {

					response.set("journey", journeyArrayNode);
				}

				ObjectNode premiumReceipted = JsonNodeFactory.instance.objectNode();
				if (premiumReceiptedTotalSum > 0 && premiumReceiptedList.size() > 0) {

					ArrayNode arrayNode = JsonNodeFactory.instance.arrayNode();
					premiumReceiptedList.stream().forEach(arrayNode::add);

					premiumReceipted.put("premium", "premiumReceipted - (" + premiumReceiptedTotalSum + ")");
					premiumReceipted.put("count", premiumReceiptedList.size());
					premiumReceipted.set("countDetails", arrayNode);
					premiumArrayNode.add(premiumReceipted);
				}

				ObjectNode premiumCollected = JsonNodeFactory.instance.objectNode();
				if (premiumCollectedTotalSum > 0 && premiumCollectedList.size() > 0) {

					ArrayNode arrayNode = JsonNodeFactory.instance.arrayNode();
					premiumCollectedList.stream().forEach(arrayNode::add);

					premiumCollected.put("premium", "premiumCollected - (" + premiumCollectedTotalSum + ")");
					premiumCollected.put("count", premiumCollectedList.size());
					premiumCollected.set("countDetails", arrayNode);
					premiumArrayNode.add(premiumCollected);
				}

				ObjectNode receiptedFTD = JsonNodeFactory.instance.objectNode();
				if (receiptedFTDlist.size() > 0 && receiptedFTDDetailslist.size() > 0) {

					ArrayNode arrayNode = JsonNodeFactory.instance.arrayNode();
					receiptedFTDDetailslist.stream().forEach(arrayNode::add);

					ArrayNode receiptedFTPArrayNode = JsonNodeFactory.instance.arrayNode();
					receiptedFTDlist.stream().forEach(receiptedFTPArrayNode::add);

					receiptedFTD.put("premium", "receiptedFTD");
					receiptedFTD.set("receiptedFTD", receiptedFTPArrayNode);
					receiptedFTD.put("count", receiptedFTDlist.size());
					receiptedFTD.set("countDetails", arrayNode);
					premiumArrayNode.add(receiptedFTD);
				}

				if (premiumArrayNode.size() > 0) {

					response.set("premium", premiumArrayNode);
				} else {

					response.set("premium", premiumArrayNode);
				}

				ObjectNode policyIssued = JsonNodeFactory.instance.objectNode();
				if (policyIssuedList.size() > 0) {

					ArrayNode arrayNode = JsonNodeFactory.instance.arrayNode();
					policyIssuedList.stream().forEach(arrayNode::add);

					policyIssued.put("policyStatus", "policyIssued");
					policyIssued.put("count", policyIssuedList.size());
					policyIssued.set("countDetails", arrayNode);
					policyIssuedArrayNode.add(policyIssued);
				}

				ObjectNode policyQuery = JsonNodeFactory.instance.objectNode();
				if (policyQueryList.size() > 0) {

					ArrayNode arrayNode = JsonNodeFactory.instance.arrayNode();
					policyQueryList.stream().forEach(arrayNode::add);

					policyQuery.put("policyStatus", "Query");
					policyQuery.put("count", policyQueryList.size());
					policyQuery.set("countDetails", arrayNode);
					policyIssuedArrayNode.add(policyQuery);
				}

				ObjectNode policyRejected = JsonNodeFactory.instance.objectNode();
				if (policyRejectedList.size() > 0) {

					ArrayNode arrayNode = JsonNodeFactory.instance.arrayNode();
					policyRejectedList.stream().forEach(arrayNode::add);

					policyRejected.put("policyStatus", "Rejected");
					policyRejected.put("count", policyRejectedList.size());
					policyRejected.set("countDetails", arrayNode);
					policyIssuedArrayNode.add(policyRejected);
				}

				ObjectNode policyNotIssued = JsonNodeFactory.instance.objectNode();
				if (policyNotIssuedList.size() > 0) {

					ArrayNode arrayNode = JsonNodeFactory.instance.arrayNode();
					policyNotIssuedList.stream().forEach(arrayNode::add);

					policyNotIssued.put("policyStatus", "policyNotIssued");
					policyNotIssued.put("count", policyNotIssuedList.size());
					policyNotIssued.set("countDetails", arrayNode);
					policyIssuedArrayNode.add(policyNotIssued);
				}

				ObjectNode policyCancelled = JsonNodeFactory.instance.objectNode();
				if (policyCancelledList.size() > 0) {

					ArrayNode arrayNode = JsonNodeFactory.instance.arrayNode();
					policyCancelledList.stream().forEach(arrayNode::add);

					policyCancelled.put("policyStatus", "Cancelled");
					policyCancelled.put("count", policyCancelledList.size());
					policyCancelled.set("countDetails", arrayNode);
					policyIssuedArrayNode.add(policyCancelled);

				}

				if (policyIssuedArrayNode.size() > 0) {

					response.set("policyStatus", policyIssuedArrayNode);
				} else {

					response.set("policyStatus", policyIssuedArrayNode);
				}
			} catch (Exception ex) {
				ex.printStackTrace();

				logger.info("UtilService.getIssuanceTrackerStatus(), Exception :{}", ex.getMessage());

				return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
			}
		} else {

			response.put("status", "Data not available");
		}

		branchcodeList.clear();
		branchcodeMap.clear();

		categoryList.clear();
		categoryMap.clear();

		workflowList.clear();
		workflowMap.clear();

		journeyList.clear();
		journeyMap.clear();

		premiumReceiptedList.clear();

		premiumCollectedList.clear();

		receiptedFTDlist.clear();
		receiptedFTDDetailslist.clear();

		policyIssuedList.clear();
		policyQueryList.clear();
		policyNotIssuedList.clear();

		policyRejectedList.clear();

		policyCancelledList.clear();

		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	private ObjectNode getProposalStatus(ProposalNumberStatus proposalNumberStatus, JsonNode bancsResponse)
			throws Exception {

		ObjectNode proposalStatus = JsonNodeFactory.instance.objectNode();

		String leadId = proposalNumberStatus.getLeadId(),
				proposerNumber = (StringUtils.isNotBlank(proposalNumberStatus.getProposalNumber())
						? proposalNumberStatus.getProposalNumber()
						: ""),
				policyNumber = "", branchCode = "", category = "", workflow = "", journey = "Online",
				premiumCollected = StringUtils.isNotBlank(proposalNumberStatus.getPremiumCollected())
						? proposalNumberStatus.getPremiumCollected()
						: "",
				premiumReceipted = "", collectionDate = "", policyStatus = "", policySubStatus1 = "",
				policySubStatus2 = "", policySubStatus3 = "", policySubStatus4 = "", policySubStatus5 = "", refund = "",
				verified = "", policyConvertedDate = "", remark = "";

		proposalStatus.put("leadId", leadId);
		proposalStatus.put("proposalNumber", proposerNumber);

		if (bancsResponse.has("policyNumber") && StringUtils.isNotBlank(bancsResponse.get("policyNumber").asText())
				&& bancsResponse.has("policyConvertedDate")
				&& StringUtils.isNotBlank(bancsResponse.get("policyConvertedDate").asText())) {

			policyNumber = bancsResponse.get("policyNumber").asText();

			policyConvertedDate = bancsResponse.get("policyConvertedDate").asText();

			if (bancsResponse.has("policyStatus") && StringUtils.isNotBlank(bancsResponse.get("policyStatus").asText())
					&& !"ACTIVE POLICY".equals(bancsResponse.get("policyStatus").asText())) {
				policyStatus = bancsResponse.get("policyStatus").asText();
			} else {
				policyStatus = "Policy Issued";
			}
		} else {

			if (bancsResponse.has("policyStatus")
					&& StringUtils.isNotBlank(bancsResponse.get("policyStatus").asText())) {

				if ("REJECTED APPLICATION".equals(bancsResponse.get("policyStatus").asText())) {

					policyStatus = "Rejected";
				} else if ("DRAFT APPLICATION".equals(bancsResponse.get("policyStatus").asText())) {

					policyStatus = "Query";
				}
				if ("APPROVED APPLICATION".equals(bancsResponse.get("policyStatus").asText())
						&& bancsResponse.has("proposalSubStatus")
						&& StringUtils.isNotBlank(bancsResponse.get("proposalSubStatus").asText())
						&& "Bind".equals(bancsResponse.get("proposalSubStatus").asText())) {

					policyStatus = "policyNotIssued";
				}
			}
		}

		if (!"Policy Issued".equals(policyStatus)) {

			if (bancsResponse.has("policyStatus")
					&& StringUtils.isNotBlank(bancsResponse.get("policyStatus").asText())) {

				policySubStatus1 = bancsResponse.get("policyStatus").asText();
			}

			if (bancsResponse.has("proposalSubStatus")
					&& StringUtils.isNotBlank(bancsResponse.get("proposalSubStatus").asText())) {

				policySubStatus2 = bancsResponse.get("proposalSubStatus").asText();
			}

			if (bancsResponse.has("approvalWorkflowStatus")
					&& StringUtils.isNotBlank(bancsResponse.get("approvalWorkflowStatus").asText())) {

				policySubStatus3 = bancsResponse.get("approvalWorkflowStatus").asText();
			}

			if (bancsResponse.has("proposalMERStatus")
					&& StringUtils.isNotBlank(bancsResponse.get("proposalMERStatus").asText())) {

				policySubStatus4 = bancsResponse.get("proposalMERStatus").asText();
			}

			if (bancsResponse.has("approvalWorkflowRemarks")
					&& StringUtils.isNotBlank(bancsResponse.get("approvalWorkflowRemarks").asText())) {

				policySubStatus5 = bancsResponse.get("approvalWorkflowRemarks").asText();
			}
		}

		if (StringUtils.isNotBlank(proposalNumberStatus.getDivisionCode())) {

			branchCode = proposalNumberStatus.getDivisionCode();
		}

		ClientRequestRoot clientobject = mapper.readValue(proposalNumberStatus.getGenerateProposalClientRequest(),
				ClientRequestRoot.class);
		String portablility = proposalUtil.getRiskObject(clientobject).getPortabilityYN();

		if (StringUtils.isNotBlank(portablility) && BancsConstant.Y.equals(portablility)) {

			category = "Portability";
		} else if (StringUtils.isNotBlank(clientobject.getSourceSystem())
				&& clientobject.getSourceSystem().equalsIgnoreCase("STAR_RENEWAL")) {
			category = "Renewal Fresh";
		} else {

			category = "Fresh";
		}

		if (StringUtils.isNotBlank(proposalNumberStatus.getIsNSTP())
				&& BancsConstant.Y.equals(proposalNumberStatus.getIsNSTP())) {

			workflow = "NSTP";
		} else {

			workflow = "STP";
		}

		if (bancsResponse.has("totalCollectedAmount")
				&& StringUtils.isNotBlank(bancsResponse.get("totalCollectedAmount").asText())) {

			premiumReceipted = bancsResponse.get("totalCollectedAmount").asText();
		}

		if (bancsResponse.has("collectionDate")
				&& StringUtils.isNotBlank(bancsResponse.get("collectionDate").asText())) {

			collectionDate = bancsResponse.get("collectionDate").asText();
		}

		proposalStatus.put("policyNumber", policyNumber);

		proposalStatus.put("policyConvertedDate", policyConvertedDate);

		proposalStatus.put("branchCode", branchCode);

		proposalStatus.put("category", category);

		proposalStatus.put("workflow", workflow);

		proposalStatus.put("journey", journey);

		proposalStatus.put("premiumCollected", premiumCollected);

		proposalStatus.put("premiumReceipted", premiumReceipted);

		proposalStatus.put("collectionDate", collectionDate);

		proposalStatus.put("policyStatus", policyStatus);

		proposalStatus.put("policySubStatus1", policySubStatus1);

		proposalStatus.put("policySubStatus2", policySubStatus2);

		proposalStatus.put("policySubStatus3", policySubStatus3);

		proposalStatus.put("policySubStatus4", policySubStatus4);

		proposalStatus.put("policySubStatus5", policySubStatus5);

		proposalStatus.put("refund", refund);

		proposalStatus.put("verified", verified);

		proposalStatus.put("remark", remark);

		if (!branchcodeMap.containsKey(branchCode)) {

			branchcodeList = new ArrayList<>();
			branchcodeList.add(proposalStatus);
			branchcodeMap.put(branchCode, branchcodeList);
		} else if (branchcodeMap.containsKey(branchCode)) {

			branchcodeList = branchcodeMap.get(branchCode);
			branchcodeList.add(proposalStatus);
		}

		if (!categoryMap.containsKey(category)) {

			categoryList = new ArrayList<>();
			categoryList.add(proposalStatus);
			categoryMap.put(category, categoryList);
		} else if (categoryMap.containsKey(category)) {

			categoryList = categoryMap.get(category);
			categoryList.add(proposalStatus);
		}

		if (!workflowMap.containsKey(workflow)) {

			workflowList = new ArrayList<>();
			workflowList.add(proposalStatus);
			workflowMap.put(workflow, workflowList);
		} else if (workflowMap.containsKey(workflow)) {

			workflowList = workflowMap.get(workflow);
			workflowList.add(proposalStatus);
		}

		if (StringUtils.isNotBlank(journey)) {
			journeyList.add(proposalStatus);
			journeyMap.put(journey, journeyList);
		}

		return proposalStatus;
	}

	public ResponseEntity<ObjectNode> getAddOnReports(JsonNode inputData) {

		logger.info("UtilService.getAddOnReports(), inputData :{}", inputData);

		divisionCodeAndAddOnMap = new HashMap<>();

		ObjectNode responseData = JsonNodeFactory.instance.objectNode();

//		ArrayNode responseArray = responseData.arrayNode();

		ObjectNode objectNode = JsonNodeFactory.instance.objectNode();

		String branchCodeValid = "";

		try {

			LocalDate startDate = null;
			LocalDate toDate = null;

			if (inputData.has("startDate") && inputData.has("endDate")) {

				String startDateStr = inputData.get("startDate").asText();
				String endDateStr = inputData.get("endDate").asText();

				logger.info("UtilService.getAddOnReports(), startDate :{} - endDate :{}", startDateStr, endDateStr);

				if (StringUtils.isNotBlank(startDateStr) && StringUtils.isNotBlank(endDateStr)) {

					try {
						startDate = LocalDate.parse(startDateStr);
						toDate = LocalDate.parse(endDateStr);
					} catch (Exception e) {

						responseData.put("status", "Kindly Provide Proper Start And End Date!!!");
						return new ResponseEntity<>(responseData, HttpStatus.NOT_FOUND);
					}

				} else {

					responseData.put("status", "Please Check Start And End Date!!!");
					return new ResponseEntity<>(responseData, HttpStatus.NOT_FOUND);
				}
			} else {

				responseData.put("status", "Please Provide Proper Input Keys!!!");
				return new ResponseEntity<>(responseData, HttpStatus.NOT_FOUND);
			}

			RetryCountInfo isInnerQueryExecuted = retryrepo.findByBatch("addOnReportQuery");

			List<PaymentLogttbEntity> paymentLeadIdList = null;

			if (inputData.hasNonNull("branchCode") && !inputData.get("branchCode").asText().trim().isEmpty()) {

				logger.info("UtilService.getAddOnReports(), startDate :{} - toDate :{} - branchCode :{}", startDate,
						toDate, inputData.get("branchCode").asText());

				List<String> validBranchCodeList = Arrays.asList(validBranchCode.split(","));

				if (validBranchCodeList.contains(inputData.get("branchCode").asText().trim())) {

					branchCodeValid = inputData.get("branchCode").asText().trim();

					paymentLeadIdList = paymetlogttp.getAllBetweenDates(startDate, toDate,
							inputData.get("branchCode").asText().trim());
				} else {
					responseData.put("status", "Invalid BranchCode");
					return new ResponseEntity<>(responseData, HttpStatus.NOT_FOUND);
				}

			} else {

				logger.info("UtilService.getAddOnReports(), startDate :{} - toDate :{}", startDate, toDate);
				paymentLeadIdList = paymetlogttp.getAllBetweenDates(startDate, toDate);
			}

			paymentLeadIdList = paymentLeadIdList.stream().filter(distinctByKey(PaymentLogttbEntity::getLeadId))
					.collect(Collectors.toList());

			logger.info("UtilService.getAddOnReports(), paymentLeadIdList :{}", paymentLeadIdList.size());

			if (paymentLeadIdList.isEmpty()) {

				return new ResponseEntity<>(responseData, HttpStatus.NOT_FOUND);
			}

			Map<String, Date> leadIdAgainstDate = paymentLeadIdList.stream()
					.filter(s -> (null != s.getCreatedDate() && !s.getCreatedDate().toString().trim().isEmpty()))
					.collect(Collectors.toMap(PaymentLogttbEntity::getLeadId, PaymentLogttbEntity::getCreatedDate));

			List<String> leadIdList = paymentLeadIdList.stream().map(PaymentLogttbEntity::getLeadId)
					.collect(Collectors.toList());

			List<GenerateProposalEntity> generateProposalList = null;

			if ("Y".equalsIgnoreCase(isInnerQueryExecuted.getRetry_count())) {
				logger.info("findByLeadIdIn Query Executing");

				generateProposalList = generateProposalRepo.findByLeadIdIn(leadIdList);
			} else {
				logger.info("findByLeadList Inner Query Executing");

				if (StringUtils.isNotBlank(branchCodeValid)) {

					generateProposalList = generateProposalRepo.findByLeadList(startDate, toDate, branchCodeValid);
				} else {

					generateProposalList = generateProposalRepo.findByLeadList(startDate, toDate);
				}
			}

			if (Objects.isNull(generateProposalList) || generateProposalList.isEmpty()) {

				responseData.put("status", "generateProposalList is empty");
				return new ResponseEntity<>(responseData, HttpStatus.NOT_FOUND);
			}

			logger.info("UtilService.getAddOnReports(), leadIdList :{}", leadIdList);

			Map<String, List<GenerateProposalEntity>> groupedByDivisionCodeGpList = generateProposalList.stream()
					.filter(gp -> (null != gp.getDivnCode() && !gp.getDivnCode().trim().isEmpty()))
					.collect(Collectors.groupingBy(GenerateProposalEntity::getDivnCode));

			logger.info("UtilService.getAddOnReports(), divisionCodeList :{} - groupedByDivisionCodeGpList size :{}",
					groupedByDivisionCodeGpList.keySet(), groupedByDivisionCodeGpList.values().size());

			if (!groupedByDivisionCodeGpList.isEmpty()) {

				Iterator<Map.Entry<String, List<GenerateProposalEntity>>> iterator = groupedByDivisionCodeGpList
						.entrySet().iterator();

				while (iterator.hasNext()) {

					Map.Entry<String, List<GenerateProposalEntity>> entry = iterator.next();

					entry.getValue().stream()
							.filter(gp -> (null != gp.getClientRequest() && !gp.getClientRequest().trim().isEmpty()))
							.forEach(generateProposal -> {

								try {

									logger.info("UtilService.getAddOnReports(), key :{}", entry.getKey());

									ClientRequestRoot coreRestObject = om.readValue(generateProposal.getClientRequest(),
											ClientRequestRoot.class);

									if (Objects.nonNull(coreRestObject.getObjPolicyEntryETT())
											&& (null != coreRestObject.getFlexiAddons()
													&& !coreRestObject.getFlexiAddons().trim().isEmpty())) {

										FlexiAddons flexiAddons = mapper.readValue(coreRestObject.getFlexiAddons(),
												FlexiAddons.class);

										if (!divisionCodeAndAddOnMap.containsKey(entry.getKey())) {

											Map<String, List<ObjectNode>> addOnMap = new HashMap<>();
											getFlexiReport(generateProposal, coreRestObject, flexiAddons,
													leadIdAgainstDate, addOnMap);
											divisionCodeAndAddOnMap.put(entry.getKey(), addOnMap);

										} else if (divisionCodeAndAddOnMap.containsKey(entry.getKey())) {

											Map<String, List<ObjectNode>> addOnMap = divisionCodeAndAddOnMap
													.get(entry.getKey());
											getFlexiReport(generateProposal, coreRestObject, flexiAddons,
													leadIdAgainstDate, addOnMap);
										}
									} else if (Objects.nonNull(coreRestObject.getObjPolicyEntryETT())) {

										if (!divisionCodeAndAddOnMap.containsKey(entry.getKey())) {

											Map<String, List<ObjectNode>> addOnMap = new HashMap<>();
											getClassicReport(generateProposal, coreRestObject, leadIdAgainstDate,
													addOnMap);
											divisionCodeAndAddOnMap.put(entry.getKey(), addOnMap);
										} else if (divisionCodeAndAddOnMap.containsKey(entry.getKey())) {

											Map<String, List<ObjectNode>> addOnMap = divisionCodeAndAddOnMap
													.get(entry.getKey());
											getClassicReport(generateProposal, coreRestObject, leadIdAgainstDate,
													addOnMap);
										}
									}
								} catch (Exception e) {

									logger.info("UtilService.getAddOnReports(), message :{} - strackTrack :{}",
											e.getMessage(), e.getStackTrace());
									e.printStackTrace();
								}
							});
				}
			}

			logger.info("UtilService.getAddOnReports(), divisionCodeAndAddOnMap :{}", divisionCodeAndAddOnMap);

			if (!divisionCodeAndAddOnMap.isEmpty()) {

				divisionCodeAndAddOnMap.entrySet().stream().forEach(entry -> {

//					logger.info("UtilService.getAddOnReports(), entry :{}", entry.getKey());

//					ObjectNode objectNode = JsonNodeFactory.instance.objectNode();														

					Map<String, List<ObjectNode>> ridersMap = entry.getValue();

					List<ObjectNode> allAddOnsList = ridersMap.values().stream().flatMap(List::stream)
							.collect(Collectors.toList());

					ArrayNode allAddOnsArrayNode = JsonNodeFactory.instance.arrayNode();
					allAddOnsList.forEach(allAddOnsArrayNode::add);

					ObjectNode allAddOnsObjectNode = JsonNodeFactory.instance.objectNode();
					allAddOnsObjectNode.put("type", "allAddons");
					allAddOnsObjectNode.put("count", allAddOnsList.size());
					allAddOnsObjectNode.set("countDetails", allAddOnsArrayNode);

					ArrayNode arrayNode = JsonNodeFactory.instance.arrayNode();
					arrayNode.add(allAddOnsObjectNode);

					ridersMap.entrySet().stream().forEach(rider -> {

//						logger.info("UtilService.getAddOnReports(), divisionCode :{} - type :{} - count :{}", entry.getKey(),rider.getKey(),rider.getValue().size());

						ObjectNode riderObjectNode = JsonNodeFactory.instance.objectNode();
						riderObjectNode.put("type", rider.getKey());
						riderObjectNode.put("count", rider.getValue().size());

						ArrayNode riderDetailArrayNode = JsonNodeFactory.instance.arrayNode();
						rider.getValue().stream().forEach(riderDetailArrayNode::add);
						riderObjectNode.set("countDetails", riderDetailArrayNode);

						arrayNode.add(riderObjectNode);
					});

					objectNode.set(entry.getKey(), arrayNode);
//					responseArray.add(objectNode);
				});
			} else {

				responseData.put("status", "failure");
				return new ResponseEntity<>(responseData, HttpStatus.NOT_FOUND);
			}

			if (!objectNode.isEmpty()) {

				responseData.put("status", "success");
				responseData.set("data", objectNode);
			} else {

				responseData.put("status", "failure");
				return new ResponseEntity<>(responseData, HttpStatus.NOT_FOUND);
			}
		} catch (Exception e) {

			logger.error("UtilService.getAddOnReports(), main error message :{} - strackTrace :{}", e.getMessage(),
					e.getStackTrace());
			e.printStackTrace();
		}

//		divisionCodeAndAddOnMap.clear();
		return new ResponseEntity<>(responseData, HttpStatus.OK);
	}

	private void getFlexiReport(GenerateProposalEntity generateProposal, ClientRequestRoot coreRestObject,
			FlexiAddons flexiAddons, Map<String, Date> leadIdAgainstDate, Map<String, List<ObjectNode>> addOnMap) {

		logger.info("UtilService.getFlexiReport(), leadId :{}", generateProposal.getLeadId());
		/*----------------maternityBenefit start----------*/
//		if (StringUtils.isNotBlank(flexiAddons.getFmaternityExpensesYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFmaternityExpensesYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFmaternityExpensesYN()))) {
		if ("Y".equalsIgnoreCase(flexiAddons.getFmaternityExpensesYN())
				|| BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFmaternityExpensesYN())) {

			String maternityBenefit = "maternityBenefitOpted";
			ObjectNode maternityBenefitDetails = JsonNodeFactory.instance.objectNode();
			maternityBenefitDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			maternityBenefitDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			maternityBenefitDetails.put("createdDate",
					leadIdAgainstDate.containsKey(generateProposal.getLeadId())
							? proposalUtil
									.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString())
							: BancsConstant.EMPTY_STR);
			maternityBenefitDetails.put("policyStatus", generateProposal.getPolicyStaus());
			maternityBenefitDetails.put("proposalNumber", generateProposal.getProposalNumber());
			maternityBenefitDetails.put("policyNumber", generateProposal.getPolicyNumber());
			maternityBenefitDetails.put("type", maternityBenefit);
			maternityBenefitDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(maternityBenefit)) {

				List<ObjectNode> maternityBenefitList = new ArrayList<>();
				maternityBenefitList.add(maternityBenefitDetails);
				addOnMap.put(maternityBenefit, maternityBenefitList);
			} else if (addOnMap.containsKey(maternityBenefit)) {

				List<ObjectNode> maternityBenefitList = addOnMap.get(maternityBenefit);
				maternityBenefitList.add(maternityBenefitDetails);
			}
		}
		/*----------------maternityBenefit end----------*/

		/*----------------futureShieldCoverOpted start----------*/
//		if (StringUtils.isNotBlank(flexiAddons.getFfutureShieldYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFfutureShieldYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFfutureShieldYN()))) {
		if (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFfutureShieldYN())
				|| BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFfutureShieldYN())) {

			String futureShieldCover = "futureShieldCoverOpted";
			ObjectNode futureShieldCoverDetails = JsonNodeFactory.instance.objectNode();
			futureShieldCoverDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			futureShieldCoverDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			futureShieldCoverDetails.put("createdDate",
					leadIdAgainstDate.containsKey(generateProposal.getLeadId())
							? proposalUtil
									.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString())
							: BancsConstant.EMPTY_STR);
			futureShieldCoverDetails.put("policyStatus", generateProposal.getPolicyStaus());
			futureShieldCoverDetails.put("proposalNumber", generateProposal.getProposalNumber());
			futureShieldCoverDetails.put("policyNumber", generateProposal.getPolicyNumber());
			futureShieldCoverDetails.put("type", futureShieldCover);
			futureShieldCoverDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(futureShieldCover)) {

				List<ObjectNode> futureShieldCoverList = new ArrayList<>();
				futureShieldCoverList.add(futureShieldCoverDetails);
				addOnMap.put(futureShieldCover, futureShieldCoverList);
			} else if (addOnMap.containsKey(futureShieldCover)) {

				List<ObjectNode> futureShieldCoverList = addOnMap.get(futureShieldCover);
				futureShieldCoverList.add(futureShieldCoverDetails);
			}
		}
		/*----------------futureShieldCoverOpted end----------*/

		/*----------------flexiQuickShield start----------*/
		ArrayList<RiskInfo> riskList = coreRestObject.getObjPolicyEntryETT().getRiskInfo();
		Boolean quickShield = riskList.stream().filter(s -> "Y".equals(s.getFQuickShield())).findAny().isPresent();
		if (quickShield) {

			String flexiQuickShield = "flexiQuickShield";
			ObjectNode flexiQuickShieldDetails = JsonNodeFactory.instance.objectNode();
			flexiQuickShieldDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			flexiQuickShieldDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			flexiQuickShieldDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			flexiQuickShieldDetails.put("policyStatus", generateProposal.getPolicyStaus());
			flexiQuickShieldDetails.put("proposalNumber", generateProposal.getProposalNumber());
			flexiQuickShieldDetails.put("policyNumber", generateProposal.getPolicyNumber());
			flexiQuickShieldDetails.put("type", flexiQuickShield);
			flexiQuickShieldDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(flexiQuickShield)) {

				List<ObjectNode> flexiQuickShieldList = new ArrayList<>();
				flexiQuickShieldList.add(flexiQuickShieldDetails);
				addOnMap.put(flexiQuickShield, flexiQuickShieldList);
			} else if (addOnMap.containsKey(flexiQuickShield)) {

				List<ObjectNode> flexiQuickShieldList = addOnMap.get(flexiQuickShield);
				flexiQuickShieldList.add(flexiQuickShieldDetails);
			}
		}
		/*----------------flexiQuickShield end----------*/

		/*----------------VoluntaryCoPaymentOpted Start----------*/
//		if(StringUtils.isNotBlank(flexiAddons.getFcoPaymentYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFcoPaymentYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFcoPaymentYN())) && StringUtils.isNotBlank(flexiAddons.getFcoPayment())) {
		if ((BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFcoPaymentYN())
				|| BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFcoPaymentYN()))
				&& (null != flexiAddons.getFcoPayment() && !flexiAddons.getFcoPayment().trim().isEmpty())) {

			String voluntaryCopayment = "voluntaryCoPaymentOpted";
			ObjectNode voluntaryCopaymentDetails = JsonNodeFactory.instance.objectNode();
			voluntaryCopaymentDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			voluntaryCopaymentDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			voluntaryCopaymentDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			voluntaryCopaymentDetails.put("policyStatus", generateProposal.getPolicyStaus());
			voluntaryCopaymentDetails.put("proposalNumber", generateProposal.getProposalNumber());
			voluntaryCopaymentDetails.put("policyNumber", generateProposal.getPolicyNumber());
			voluntaryCopaymentDetails.put("type", voluntaryCopayment);
			voluntaryCopaymentDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(voluntaryCopayment)) {

				List<ObjectNode> voluntaryCopaymentList = new ArrayList<>();
				voluntaryCopaymentList.add(voluntaryCopaymentDetails);
				addOnMap.put(voluntaryCopayment, voluntaryCopaymentList);
			} else if (addOnMap.containsKey(voluntaryCopayment)) {

				List<ObjectNode> voluntaryCopaymentList = addOnMap.get(voluntaryCopayment);
				voluntaryCopaymentList.add(voluntaryCopaymentDetails);
			}
		}
		/*----------------VoluntaryCoPaymentOpted end----------*/

		/*----------------VoluntaryDeductibleOpted start----------*/
//		if(StringUtils.isNotBlank(flexiAddons.getFvoluntaryDeductibleYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFvoluntaryDeductibleYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFvoluntaryDeductibleYN())) && StringUtils.isNotBlank(flexiAddons.getFvoluntaryDeductible())) {
		if ((BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFvoluntaryDeductibleYN())
				|| BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFvoluntaryDeductibleYN()))
				&& (null != flexiAddons.getFvoluntaryDeductible()
						&& !flexiAddons.getFvoluntaryDeductible().trim().isEmpty())) {

			String voluntaryDeductible = "VoluntaryDeductibleOpted";
			ObjectNode voluntaryDeductibleDetails = JsonNodeFactory.instance.objectNode();
			voluntaryDeductibleDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			voluntaryDeductibleDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			voluntaryDeductibleDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			voluntaryDeductibleDetails.put("policyStatus", generateProposal.getPolicyStaus());
			voluntaryDeductibleDetails.put("proposalNumber", generateProposal.getProposalNumber());
			voluntaryDeductibleDetails.put("policyNumber", generateProposal.getPolicyNumber());
			voluntaryDeductibleDetails.put("type", voluntaryDeductible);
			voluntaryDeductibleDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(voluntaryDeductible)) {

				List<ObjectNode> voluntaryDeductibleList = new ArrayList<>();
				voluntaryDeductibleList.add(voluntaryDeductibleDetails);
				addOnMap.put(voluntaryDeductible, voluntaryDeductibleList);
			} else if (addOnMap.containsKey(voluntaryDeductible)) {

				List<ObjectNode> voluntaryDeductibleList = addOnMap.get(voluntaryDeductible);
				voluntaryDeductibleList.add(voluntaryDeductibleDetails);
			}
		}
		/*----------------VoluntaryDeductibleOpted end----------*/

		/*----------------LimitlessCareOpted Start----------*/
//		if(StringUtils.isNotBlank(flexiAddons.getFlimitlesscareCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFlimitlesscareCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFlimitlesscareCoverYN()))) {
		if (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFlimitlesscareCoverYN())
				|| BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFlimitlesscareCoverYN())) {

			String limitlessCare = "limitlessCareOpted";
			ObjectNode limitlessCareDetails = JsonNodeFactory.instance.objectNode();
			limitlessCareDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			limitlessCareDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			limitlessCareDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			limitlessCareDetails.put("policyStatus", generateProposal.getPolicyStaus());
			limitlessCareDetails.put("proposalNumber", generateProposal.getProposalNumber());
			limitlessCareDetails.put("policyNumber", generateProposal.getPolicyNumber());
			limitlessCareDetails.put("type", limitlessCare);
			limitlessCareDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(limitlessCare)) {

				List<ObjectNode> limitlessCareList = new ArrayList<>();
				limitlessCareList.add(limitlessCareDetails);
				addOnMap.put(limitlessCare, limitlessCareList);
			} else if (addOnMap.containsKey(limitlessCare)) {

				List<ObjectNode> limitlessCareList = addOnMap.get(limitlessCare);
				limitlessCareList.add(limitlessCareDetails);
			}
		}
		/*----------------LimitlessCareOpted end----------*/

		/*----------------ConsumablesCoverOpted Start----------*/
//		if(StringUtils.isNotBlank(flexiAddons.getFconsumablesCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFconsumablesCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFconsumablesCoverYN()))) {
		if (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFconsumablesCoverYN())
				|| BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFconsumablesCoverYN())) {

			String consumablesCover = "consumablesCoverOpted";
			ObjectNode consumablesCoverDetails = JsonNodeFactory.instance.objectNode();
			consumablesCoverDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			consumablesCoverDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			consumablesCoverDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			consumablesCoverDetails.put("policyStatus", generateProposal.getPolicyStaus());
			consumablesCoverDetails.put("proposalNumber", generateProposal.getProposalNumber());
			consumablesCoverDetails.put("policyNumber", generateProposal.getPolicyNumber());
			consumablesCoverDetails.put("type", consumablesCover);
			consumablesCoverDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(consumablesCover)) {

				List<ObjectNode> consumablesCoverList = new ArrayList<>();
				consumablesCoverList.add(consumablesCoverDetails);
				addOnMap.put(consumablesCover, consumablesCoverList);
			} else if (addOnMap.containsKey(consumablesCover)) {

				List<ObjectNode> consumablesCoverList = addOnMap.get(consumablesCover);
				consumablesCoverList.add(consumablesCoverDetails);
			}
		}
		/*----------------ConsumablesCoverOpted End----------*/

		/*----------------FlexiGracePeriodCover Start----------*/
//		if(StringUtils.isNotBlank(flexiAddons.getFgracePeriodCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFgracePeriodCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFgracePeriodCoverYN()))) {
		if (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFgracePeriodCoverYN())
				|| BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFgracePeriodCoverYN())) {

			String flexiGracePeriodCover = "flexiGracePeriodCover";
			ObjectNode flexiGracePeriodCoverDetails = JsonNodeFactory.instance.objectNode();
			flexiGracePeriodCoverDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			flexiGracePeriodCoverDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			flexiGracePeriodCoverDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			flexiGracePeriodCoverDetails.put("policyStatus", generateProposal.getPolicyStaus());
			flexiGracePeriodCoverDetails.put("proposalNumber", generateProposal.getProposalNumber());
			flexiGracePeriodCoverDetails.put("policyNumber", generateProposal.getPolicyNumber());
			flexiGracePeriodCoverDetails.put("type", flexiGracePeriodCover);
			flexiGracePeriodCoverDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(flexiGracePeriodCover)) {

				List<ObjectNode> flexiGracePeriodCoverList = new ArrayList<>();
				flexiGracePeriodCoverList.add(flexiGracePeriodCoverDetails);
				addOnMap.put(flexiGracePeriodCover, flexiGracePeriodCoverList);
			} else if (addOnMap.containsKey(flexiGracePeriodCover)) {

				List<ObjectNode> flexiGracePeriodCoverList = addOnMap.get(flexiGracePeriodCover);
				flexiGracePeriodCoverList.add(flexiGracePeriodCoverDetails);
			}
		}
		/*----------------FlexiGracePeriodCover End----------*/

		/*----------------FlexiLimitlessLoyaltyBonus Start----------*/
//		if(StringUtils.isNotBlank(flexiAddons.getFlimitLoyaltyBonusCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFlimitLoyaltyBonusCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFlimitLoyaltyBonusCoverYN()))) {
		if (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFlimitLoyaltyBonusCoverYN())
				|| BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFlimitLoyaltyBonusCoverYN())) {

			String flexiLimitlessLoyaltyBonus = "flexiLimitlessLoyaltyBonus";
			ObjectNode flexiLimitlessLoyaltyBonusDetails = JsonNodeFactory.instance.objectNode();
			flexiLimitlessLoyaltyBonusDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			flexiLimitlessLoyaltyBonusDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			flexiLimitlessLoyaltyBonusDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			flexiLimitlessLoyaltyBonusDetails.put("policyStatus", generateProposal.getPolicyStaus());
			flexiLimitlessLoyaltyBonusDetails.put("proposalNumber", generateProposal.getProposalNumber());
			flexiLimitlessLoyaltyBonusDetails.put("policyNumber", generateProposal.getPolicyNumber());
			flexiLimitlessLoyaltyBonusDetails.put("type", flexiLimitlessLoyaltyBonus);
			flexiLimitlessLoyaltyBonusDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(flexiLimitlessLoyaltyBonus)) {

				List<ObjectNode> flexiLimitlessLoyaltyBonusList = new ArrayList<>();
				flexiLimitlessLoyaltyBonusList.add(flexiLimitlessLoyaltyBonusDetails);
				addOnMap.put(flexiLimitlessLoyaltyBonus, flexiLimitlessLoyaltyBonusList);
			} else if (addOnMap.containsKey(flexiLimitlessLoyaltyBonus)) {

				List<ObjectNode> flexiLimitlessLoyaltyBonusList = addOnMap.get(flexiLimitlessLoyaltyBonus);
				flexiLimitlessLoyaltyBonusList.add(flexiLimitlessLoyaltyBonusDetails);
			}
		}
		/*----------------FlexiLimitlessLoyaltyBonus End----------*/

		/*----------------FlexiLongTermDeductible Start----------*/
//		if(StringUtils.isNotBlank(flexiAddons.getFlongtermDeductibleCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFlongtermDeductibleCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFlongtermDeductibleCoverYN()))) {
		if (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFlongtermDeductibleCoverYN())
				|| BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFlongtermDeductibleCoverYN())) {

			String flexiLongTermDeductible = "flexiLongTermDeductible";
			ObjectNode flexiLongTermDeductibleDetails = JsonNodeFactory.instance.objectNode();
			flexiLongTermDeductibleDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			flexiLongTermDeductibleDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			flexiLongTermDeductibleDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			flexiLongTermDeductibleDetails.put("policyStatus", generateProposal.getPolicyStaus());
			flexiLongTermDeductibleDetails.put("proposalNumber", generateProposal.getProposalNumber());
			flexiLongTermDeductibleDetails.put("policyNumber", generateProposal.getPolicyNumber());
			flexiLongTermDeductibleDetails.put("type", flexiLongTermDeductible);
			flexiLongTermDeductibleDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(flexiLongTermDeductible)) {

				List<ObjectNode> flexiLongTermDeductibleList = new ArrayList<>();
				flexiLongTermDeductibleList.add(flexiLongTermDeductibleDetails);
				addOnMap.put(flexiLongTermDeductible, flexiLongTermDeductibleList);
			} else if (addOnMap.containsKey(flexiLongTermDeductible)) {

				List<ObjectNode> flexiLongTermDeductibleList = addOnMap.get(flexiLongTermDeductible);
				flexiLongTermDeductibleList.add(flexiLongTermDeductibleDetails);
			}
		}
		/*----------------FlexiLongTermDeductible End----------*/

		/*----------------FlexiRoomRentModification Start----------*/
//		if(StringUtils.isNotBlank(flexiAddons.getFroomrentModificationYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFroomrentModificationYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFroomrentModificationYN()))) {
		if (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFroomrentModificationYN())
				|| BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFroomrentModificationYN())) {

			String flexiRoomRentModification = "flexiRoomRentModification";
			ObjectNode flexiRoomRentModificationDetails = JsonNodeFactory.instance.objectNode();
			flexiRoomRentModificationDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			flexiRoomRentModificationDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			flexiRoomRentModificationDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			flexiRoomRentModificationDetails.put("policyStatus", generateProposal.getPolicyStaus());
			flexiRoomRentModificationDetails.put("proposalNumber", generateProposal.getProposalNumber());
			flexiRoomRentModificationDetails.put("policyNumber", generateProposal.getPolicyNumber());
			flexiRoomRentModificationDetails.put("type", flexiRoomRentModification);
			flexiRoomRentModificationDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(flexiRoomRentModification)) {

				List<ObjectNode> flexiRoomRentModificationList = new ArrayList<>();
				flexiRoomRentModificationList.add(flexiRoomRentModificationDetails);
				addOnMap.put(flexiRoomRentModification, flexiRoomRentModificationList);
			} else if (addOnMap.containsKey(flexiRoomRentModification)) {

				List<ObjectNode> flexiRoomRentModificationList = addOnMap.get(flexiRoomRentModification);
				flexiRoomRentModificationList.add(flexiRoomRentModificationDetails);
			}
		}
		/*----------------FlexiRoomRentModification End----------*/

		/*----------------FlexiValueNetwork Start----------*/
//		if(StringUtils.isNotBlank(flexiAddons.getFvalueNetworkCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFvalueNetworkCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFvalueNetworkCoverYN()))) {
		if (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFvalueNetworkCoverYN())
				|| BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFvalueNetworkCoverYN())) {

			String flexiValueNetwork = "flexiValueNetwork";
			ObjectNode flexiValueNetworkDetails = JsonNodeFactory.instance.objectNode();
			flexiValueNetworkDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			flexiValueNetworkDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			flexiValueNetworkDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			flexiValueNetworkDetails.put("policyStatus", generateProposal.getPolicyStaus());
			flexiValueNetworkDetails.put("proposalNumber", generateProposal.getProposalNumber());
			flexiValueNetworkDetails.put("policyNumber", generateProposal.getPolicyNumber());
			flexiValueNetworkDetails.put("type", flexiValueNetwork);
			flexiValueNetworkDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(flexiValueNetwork)) {

				List<ObjectNode> flexiValueNetworkList = new ArrayList<>();
				flexiValueNetworkList.add(flexiValueNetworkDetails);
				addOnMap.put(flexiValueNetwork, flexiValueNetworkList);
			} else if (addOnMap.containsKey(flexiValueNetwork)) {

				List<ObjectNode> flexiValueNetworkList = addOnMap.get(flexiValueNetwork);
				flexiValueNetworkList.add(flexiValueNetworkDetails);
			}
		}
		/*----------------FlexiValueNetwork End----------*/

		/*----------------FlexiSumInsuredMultiplier Start----------*/
//		if(StringUtils.isNotBlank(flexiAddons.getFsumInsuredMultiplierCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFsumInsuredMultiplierCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFsumInsuredMultiplierCoverYN()))) {
		if (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFsumInsuredMultiplierCoverYN())
				|| BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFsumInsuredMultiplierCoverYN())) {

			String flexiSumInsuredMultiplier = "flexiSumInsuredMultiplier";
			ObjectNode flexiSumInsuredMultiplierDetails = JsonNodeFactory.instance.objectNode();
			flexiSumInsuredMultiplierDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			flexiSumInsuredMultiplierDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			flexiSumInsuredMultiplierDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			flexiSumInsuredMultiplierDetails.put("policyStatus", generateProposal.getPolicyStaus());
			flexiSumInsuredMultiplierDetails.put("proposalNumber", generateProposal.getProposalNumber());
			flexiSumInsuredMultiplierDetails.put("policyNumber", generateProposal.getPolicyNumber());
			flexiSumInsuredMultiplierDetails.put("type", flexiSumInsuredMultiplier);
			flexiSumInsuredMultiplierDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(flexiSumInsuredMultiplier)) {

				List<ObjectNode> flexiSumInsuredMultiplierList = new ArrayList<>();
				flexiSumInsuredMultiplierList.add(flexiSumInsuredMultiplierDetails);
				addOnMap.put(flexiSumInsuredMultiplier, flexiSumInsuredMultiplierList);
			} else if (addOnMap.containsKey(flexiSumInsuredMultiplier)) {

				List<ObjectNode> flexiSumInsuredMultiplierList = addOnMap.get(flexiSumInsuredMultiplier);
				flexiSumInsuredMultiplierList.add(flexiSumInsuredMultiplierDetails);
			}
		}
		/*----------------FlexiSumInsuredMultiplier End----------*/

		/*----------------FlexiPreventiveHealthCheckup Start----------*/
		Boolean preventHealthCheckUp = riskList.stream()
				.filter(s -> (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFpreventiveHealthCheckupYN())
						|| BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFpreventiveHealthCheckupYN())))
				.findAny().isPresent();
		if (preventHealthCheckUp) {

			String flexiPreventiveHealthCheckup = "flexiPreventiveHealthCheckup";
			ObjectNode flexiPreventiveHealthCheckupDetails = JsonNodeFactory.instance.objectNode();
			flexiPreventiveHealthCheckupDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			flexiPreventiveHealthCheckupDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			flexiPreventiveHealthCheckupDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			flexiPreventiveHealthCheckupDetails.put("policyStatus", generateProposal.getPolicyStaus());
			flexiPreventiveHealthCheckupDetails.put("proposalNumber", generateProposal.getProposalNumber());
			flexiPreventiveHealthCheckupDetails.put("policyNumber", generateProposal.getPolicyNumber());
			flexiPreventiveHealthCheckupDetails.put("type", flexiPreventiveHealthCheckup);
			flexiPreventiveHealthCheckupDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(flexiPreventiveHealthCheckup)) {

				List<ObjectNode> flexiPreventiveHealthCheckupList = new ArrayList<>();
				flexiPreventiveHealthCheckupList.add(flexiPreventiveHealthCheckupDetails);
				addOnMap.put(flexiPreventiveHealthCheckup, flexiPreventiveHealthCheckupList);
			} else if (addOnMap.containsKey(flexiPreventiveHealthCheckup)) {

				List<ObjectNode> flexiPreventiveHealthCheckupList = addOnMap.get(flexiPreventiveHealthCheckup);
				flexiPreventiveHealthCheckupList.add(flexiPreventiveHealthCheckupDetails);
			}
		}
		/*----------------FlexiPreventiveHealthCheckup End----------*/

		/*----------------FlexiDurableMedicalEquimentCover Start----------*/
//		if(StringUtils.isNotBlank(flexiAddons.getFdurableMedicalEquipmentYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFdurableMedicalEquipmentYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFdurableMedicalEquipmentYN()))) {
		if (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFdurableMedicalEquipmentYN())
				|| BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFdurableMedicalEquipmentYN())) {

			String flexiDurableMedicalEquimentCover = "flexiDurableMedicalEquimentCover";
			ObjectNode flexiDurableMedicalEquimentCoverDetails = JsonNodeFactory.instance.objectNode();
			flexiDurableMedicalEquimentCoverDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			flexiDurableMedicalEquimentCoverDetails.put("branchCode",
					coreRestObject.getObjPolicyEntryETT().getDivnCode());
			flexiDurableMedicalEquimentCoverDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			flexiDurableMedicalEquimentCoverDetails.put("policyStatus", generateProposal.getPolicyStaus());
			flexiDurableMedicalEquimentCoverDetails.put("proposalNumber", generateProposal.getProposalNumber());
			flexiDurableMedicalEquimentCoverDetails.put("policyNumber", generateProposal.getPolicyNumber());
			flexiDurableMedicalEquimentCoverDetails.put("type", flexiDurableMedicalEquimentCover);
			flexiDurableMedicalEquimentCoverDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(flexiDurableMedicalEquimentCover)) {

				List<ObjectNode> flexiDurableMedicalEquimentCoverList = new ArrayList<>();
				flexiDurableMedicalEquimentCoverList.add(flexiDurableMedicalEquimentCoverDetails);
				addOnMap.put(flexiDurableMedicalEquimentCover, flexiDurableMedicalEquimentCoverList);
			} else if (addOnMap.containsKey(flexiDurableMedicalEquimentCover)) {

				List<ObjectNode> flexiDurableMedicalEquimentCoverList = addOnMap.get(flexiDurableMedicalEquimentCover);
				flexiDurableMedicalEquimentCoverList.add(flexiDurableMedicalEquimentCoverDetails);
			}
		}
		/*----------------FlexiDurableMedicalEquimentCover End----------*/

		/*----------------FlexiEConnect Start----------*/
//		if(StringUtils.isNotBlank(flexiAddons.getFeConnect()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFeConnect()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFeConnect()))) {
		if (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFeConnect())
				|| BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFeConnect())) {

			String flexiEConnect = "flexiEConnect";
			ObjectNode flexiEConnectDetails = JsonNodeFactory.instance.objectNode();
			flexiEConnectDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			flexiEConnectDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			flexiEConnectDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			flexiEConnectDetails.put("policyStatus", generateProposal.getPolicyStaus());
			flexiEConnectDetails.put("proposalNumber", generateProposal.getProposalNumber());
			flexiEConnectDetails.put("policyNumber", generateProposal.getPolicyNumber());
			flexiEConnectDetails.put("type", flexiEConnect);
			flexiEConnectDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(flexiEConnect)) {

				List<ObjectNode> flexiEConnectList = new ArrayList<>();
				flexiEConnectList.add(flexiEConnectDetails);
				addOnMap.put(flexiEConnect, flexiEConnectList);
			} else if (addOnMap.containsKey(flexiEConnect)) {

				List<ObjectNode> flexiEConnectList = addOnMap.get(flexiEConnect);
				flexiEConnectList.add(flexiEConnectDetails);
			}
		}
		/*----------------FlexiEConnect End----------*/

		/*----------------FlexiMamta Start----------*/
//		if(StringUtils.isNotBlank(flexiAddons.getFmamtaYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFmamtaYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFmamtaYN()))) {
		if (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFmamtaYN())
				|| BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFmamtaYN())) {

			String flexiMamta = "flexiMamta";
			ObjectNode flexiMamtaDetails = JsonNodeFactory.instance.objectNode();
			flexiMamtaDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			flexiMamtaDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			flexiMamtaDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			flexiMamtaDetails.put("policyStatus", generateProposal.getPolicyStaus());
			flexiMamtaDetails.put("proposalNumber", generateProposal.getProposalNumber());
			flexiMamtaDetails.put("policyNumber", generateProposal.getPolicyNumber());
			flexiMamtaDetails.put("type", flexiMamta);
			flexiMamtaDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(flexiMamta)) {

				List<ObjectNode> flexiMamtaList = new ArrayList<>();
				flexiMamtaList.add(flexiMamtaDetails);
				addOnMap.put(flexiMamta, flexiMamtaList);
			} else if (addOnMap.containsKey(flexiMamta)) {

				List<ObjectNode> flexiMamtaList = addOnMap.get(flexiMamta);
				flexiMamtaList.add(flexiMamtaDetails);
			}
		}
		/*----------------FlexiMamta End----------*/

		/*----------------FlexiNursingAtHome Start----------*/
//		if(StringUtils.isNotBlank(flexiAddons.getFnursingatHomeYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFnursingatHomeYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFnursingatHomeYN()))) {
		if (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFnursingatHomeYN())
				|| BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFnursingatHomeYN())) {

			String flexiNursingAtHome = "flexiNursingAtHome";
			ObjectNode flexiNursingAtHomeDetails = JsonNodeFactory.instance.objectNode();
			flexiNursingAtHomeDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			flexiNursingAtHomeDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			flexiNursingAtHomeDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			flexiNursingAtHomeDetails.put("policyStatus", generateProposal.getPolicyStaus());
			flexiNursingAtHomeDetails.put("proposalNumber", generateProposal.getProposalNumber());
			flexiNursingAtHomeDetails.put("policyNumber", generateProposal.getPolicyNumber());
			flexiNursingAtHomeDetails.put("type", flexiNursingAtHome);
			flexiNursingAtHomeDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(flexiNursingAtHome)) {

				List<ObjectNode> flexiNursingAtHomeList = new ArrayList<>();
				flexiNursingAtHomeList.add(flexiNursingAtHomeDetails);
				addOnMap.put(flexiNursingAtHome, flexiNursingAtHomeList);
			} else if (addOnMap.containsKey(flexiNursingAtHome)) {

				List<ObjectNode> flexiNursingAtHomeList = addOnMap.get(flexiNursingAtHome);
				flexiNursingAtHomeList.add(flexiNursingAtHomeDetails);
			}
		}
		/*----------------FlexiNursingAtHome End----------*/

		/*----------------FlexiParamSeva Start----------*/
//		if(StringUtils.isNotBlank(flexiAddons.getFparamSevaYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFparamSevaYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFparamSevaYN()))) {
		if (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFparamSevaYN())
				|| BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFparamSevaYN())) {

			String flexiParamSeva = "flexiParamSeva";
			ObjectNode flexiParamSevaDetails = JsonNodeFactory.instance.objectNode();
			flexiParamSevaDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			flexiParamSevaDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			flexiParamSevaDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			flexiParamSevaDetails.put("policyStatus", generateProposal.getPolicyStaus());
			flexiParamSevaDetails.put("proposalNumber", generateProposal.getProposalNumber());
			flexiParamSevaDetails.put("policyNumber", generateProposal.getPolicyNumber());
			flexiParamSevaDetails.put("type", flexiParamSeva);
			flexiParamSevaDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(flexiParamSeva)) {

				List<ObjectNode> flexiParamSevaList = new ArrayList<>();
				flexiParamSevaList.add(flexiParamSevaDetails);
				addOnMap.put(flexiParamSeva, flexiParamSevaList);
			} else if (addOnMap.containsKey(flexiParamSeva)) {

				List<ObjectNode> flexiParamSevaList = addOnMap.get(flexiParamSeva);
				flexiParamSevaList.add(flexiParamSevaDetails);
			}
		}
		/*----------------FlexiParamSeva End----------*/

		/*----------------FlexiPhysicalConsultation Start----------*/
//		if(StringUtils.isNotBlank(flexiAddons.getFinClinicConsultationYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFinClinicConsultationYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFinClinicConsultationYN()))) {
		if (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFinClinicConsultationYN())
				|| BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFinClinicConsultationYN())) {

			String flexiPhysicalConsultation = "flexiPhysicalConsultation";
			ObjectNode flexiPhysicalConsultationDetails = JsonNodeFactory.instance.objectNode();
			flexiPhysicalConsultationDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			flexiPhysicalConsultationDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			flexiPhysicalConsultationDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			flexiPhysicalConsultationDetails.put("policyStatus", generateProposal.getPolicyStaus());
			flexiPhysicalConsultationDetails.put("proposalNumber", generateProposal.getProposalNumber());
			flexiPhysicalConsultationDetails.put("policyNumber", generateProposal.getPolicyNumber());
			flexiPhysicalConsultationDetails.put("type", flexiPhysicalConsultation);
			flexiPhysicalConsultationDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(flexiPhysicalConsultation)) {

				List<ObjectNode> flexiPhysicalConsultationList = new ArrayList<>();
				flexiPhysicalConsultationList.add(flexiPhysicalConsultationDetails);
				addOnMap.put(flexiPhysicalConsultation, flexiPhysicalConsultationList);
			} else if (addOnMap.containsKey(flexiPhysicalConsultation)) {

				List<ObjectNode> flexiPhysicalConsultationList = addOnMap.get(flexiPhysicalConsultation);
				flexiPhysicalConsultationList.add(flexiPhysicalConsultationDetails);
			}
		}
		/*----------------FlexiPhysicalConsultation End----------*/

		/*----------------FlexiStayFit Start----------*/
//		if(StringUtils.isNotBlank(flexiAddons.getFstayFitYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFstayFitYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFstayFitYN()))) {
		if (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFstayFitYN())
				|| BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFstayFitYN())) {

			String flexiStayFit = "flexiStayFit";
			ObjectNode flexiStayFitDetails = JsonNodeFactory.instance.objectNode();
			flexiStayFitDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			flexiStayFitDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			flexiStayFitDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			flexiStayFitDetails.put("policyStatus", generateProposal.getPolicyStaus());
			flexiStayFitDetails.put("proposalNumber", generateProposal.getProposalNumber());
			flexiStayFitDetails.put("policyNumber", generateProposal.getPolicyNumber());
			flexiStayFitDetails.put("type", flexiStayFit);
			flexiStayFitDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(flexiStayFit)) {

				List<ObjectNode> flexiStayFitList = new ArrayList<>();
				flexiStayFitList.add(flexiStayFitDetails);
				addOnMap.put(flexiStayFit, flexiStayFitList);
			} else if (addOnMap.containsKey(flexiStayFit)) {

				List<ObjectNode> flexiStayFitList = addOnMap.get(flexiStayFit);
				flexiStayFitList.add(flexiStayFitDetails);
			}
		}
		/*----------------FlexiStayFit End----------*/

		/*----------------FlexiHealthBooster Start----------*/
//		if(StringUtils.isNotBlank(flexiAddons.getFhealthBoosterCoverYN()) && (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFhealthBoosterCoverYN()) || BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFhealthBoosterCoverYN()))) {
		if (BancsConstant.Y.equalsIgnoreCase(flexiAddons.getFhealthBoosterCoverYN())
				|| BancsConstant.YES.equalsIgnoreCase(flexiAddons.getFhealthBoosterCoverYN())) {

			String flexiHealthBooster = "flexiHealthBooster";
			ObjectNode flexiHealthBoosterDetails = JsonNodeFactory.instance.objectNode();
			flexiHealthBoosterDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			flexiHealthBoosterDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			flexiHealthBoosterDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			flexiHealthBoosterDetails.put("policyStatus", generateProposal.getPolicyStaus());
			flexiHealthBoosterDetails.put("proposalNumber", generateProposal.getProposalNumber());
			flexiHealthBoosterDetails.put("policyNumber", generateProposal.getPolicyNumber());
			flexiHealthBoosterDetails.put("type", flexiHealthBooster);
			flexiHealthBoosterDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(flexiHealthBooster)) {

				List<ObjectNode> flexiHealthBoosterList = new ArrayList<>();
				flexiHealthBoosterList.add(flexiHealthBoosterDetails);
				addOnMap.put(flexiHealthBooster, flexiHealthBoosterList);
			} else if (addOnMap.containsKey(flexiHealthBooster)) {

				List<ObjectNode> flexiHealthBoosterList = addOnMap.get(flexiHealthBooster);
				flexiHealthBoosterList.add(flexiHealthBoosterDetails);
			}
		}
		/*----------------FlexiHealthBooster End----------*/

		/*----------baseProductDetails start-------------*/
		String flexiBaseProduct = coreRestObject.getProductSubType().toLowerCase() + "BaseProduct";
		ObjectNode baseProductDetails = JsonNodeFactory.instance.objectNode();
		baseProductDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
		baseProductDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
		baseProductDetails.put("createdDate",
				proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
		baseProductDetails.put("policyStatus", generateProposal.getPolicyStaus());
		baseProductDetails.put("proposalNumber", generateProposal.getProposalNumber());
		baseProductDetails.put("policyNumber", generateProposal.getPolicyNumber());
		baseProductDetails.put("type", flexiBaseProduct);
		baseProductDetails.put("varientType", coreRestObject.getProductSubType());

		if (!addOnMap.containsKey(flexiBaseProduct)) {

			List<ObjectNode> baseProductOptedList = new ArrayList<>();
			baseProductOptedList.add(baseProductDetails);
			addOnMap.put(flexiBaseProduct, baseProductOptedList);
		} else if (addOnMap.containsKey(flexiBaseProduct)) {

			List<ObjectNode> baseProductOptedList = addOnMap.get(flexiBaseProduct);
			baseProductOptedList.add(baseProductDetails);
		}
		/*----------baseProductDetails end-------------*/

//		logger.info("UtilService.getFlexiReport(), leadId :{} - addOnMap :{}",generateProposal.getLeadId(),addOnMap);
	}

	private void getClassicReport(GenerateProposalEntity generateProposal, ClientRequestRoot coreRestObject,
			Map<String, Date> leadIdAgainstDate, Map<String, List<ObjectNode>> addOnMap) {

		logger.info("UtilService.getClassicReport(), leadId :{}", generateProposal.getLeadId());
		/*----------womenCareOpted start-------------*/
		String womenCareOpted = coreRestObject.getObjPolicyEntryETT().getWomenCareOpted();
//		if(StringUtils.isNotBlank(womenCareOpted) && "Y".equals(womenCareOpted)) {
		if ("Y".equals(womenCareOpted)) {

			String womenCare = "womenCare";
			ObjectNode womenCareDetails = JsonNodeFactory.instance.objectNode();
			womenCareDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			womenCareDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			womenCareDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			womenCareDetails.put("policyStatus", generateProposal.getPolicyStaus());
			womenCareDetails.put("proposalNumber", generateProposal.getProposalNumber());
			womenCareDetails.put("policyNumber", generateProposal.getPolicyNumber());
			womenCareDetails.put("type", womenCare);
			womenCareDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(womenCare)) {

				List<ObjectNode> womenCareList = new ArrayList<>();
				womenCareList.add(womenCareDetails);
				addOnMap.put(womenCare, womenCareList);
			} else if (addOnMap.containsKey(womenCare)) {

				List<ObjectNode> womenCareList = addOnMap.get(womenCare);
				womenCareList.add(womenCareDetails);
			}
		}
		/*----------womenCareOpted end-------------*/

		/*----------superStarBonusOpted star-------------*/
		String superStarBonusOptedStr = coreRestObject.getObjPolicyEntryETT().getSuperStarBonus();
//		if (StringUtils.isNotBlank(superStarBonusOptedStr) && "Y".equals(superStarBonusOptedStr)) {
		if ("Y".equals(superStarBonusOptedStr)) {

			String superStarBonusOpted = "superStarBonusOpted";
			ObjectNode superStarBonusDetails = JsonNodeFactory.instance.objectNode();
			superStarBonusDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			superStarBonusDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			superStarBonusDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			superStarBonusDetails.put("policyStatus", generateProposal.getPolicyStaus());
			superStarBonusDetails.put("proposalNumber", generateProposal.getProposalNumber());
			superStarBonusDetails.put("policyNumber", generateProposal.getPolicyNumber());
			superStarBonusDetails.put("type", superStarBonusOpted);
			superStarBonusDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(superStarBonusOpted)) {

				List<ObjectNode> superStarBonusList = new ArrayList<>();
				superStarBonusList.add(superStarBonusDetails);
				addOnMap.put(superStarBonusOpted, superStarBonusList);
			} else if (addOnMap.containsKey(superStarBonusOpted)) {

				List<ObjectNode> superStarBonusList = addOnMap.get(superStarBonusOpted);
				superStarBonusList.add(superStarBonusDetails);
			}
		}
		/*----------superStarBonusOpted end-------------*/

		/*----------consumableCover start-------------*/
		String consumableCoverStr = coreRestObject.getObjPolicyEntryETT().getConsumablesCover();
//		if (StringUtils.isNotBlank(consumableCoverStr) && "Y".equals(consumableCoverStr)) {
		if ("Y".equals(consumableCoverStr)) {

			String consumableCover = "consumableCover";
			ObjectNode consumableCoverDetails = JsonNodeFactory.instance.objectNode();
			consumableCoverDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			consumableCoverDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			consumableCoverDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			consumableCoverDetails.put("policyStatus", generateProposal.getPolicyStaus());
			consumableCoverDetails.put("proposalNumber", generateProposal.getProposalNumber());
			consumableCoverDetails.put("policyNumber", generateProposal.getPolicyNumber());
			consumableCoverDetails.put("type", consumableCover);
			consumableCoverDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(consumableCover)) {

				List<ObjectNode> consumableCoverList = new ArrayList<>();
				consumableCoverList.add(consumableCoverDetails);
				addOnMap.put(consumableCover, consumableCoverList);
			} else if (addOnMap.containsKey(consumableCover)) {

				List<ObjectNode> consumableCoverList = addOnMap.get(consumableCover);
				consumableCoverList.add(consumableCoverDetails);
			}
		}
		/*----------consumableCover end-------------*/

		/*----------annualHealthCheck start-------------*/
		String annualHealthCheckStr = coreRestObject.getObjPolicyEntryETT().getAnnualHealthCheck();
//		if (StringUtils.isNotBlank(annualHealthCheckStr) && "Y".equals(annualHealthCheckStr)) {
		if ("Y".equals(annualHealthCheckStr)) {

			String annualHealthCheck = "annualHealthCheck";
			ObjectNode annualHealthCheckDetails = JsonNodeFactory.instance.objectNode();
			annualHealthCheckDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			annualHealthCheckDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			annualHealthCheckDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			annualHealthCheckDetails.put("policyStatus", generateProposal.getPolicyStaus());
			annualHealthCheckDetails.put("proposalNumber", generateProposal.getProposalNumber());
			annualHealthCheckDetails.put("policyNumber", generateProposal.getPolicyNumber());
			annualHealthCheckDetails.put("type", annualHealthCheck);
			annualHealthCheckDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(annualHealthCheck)) {

				List<ObjectNode> annualHealthCheckList = new ArrayList<>();
				annualHealthCheckList.add(annualHealthCheckDetails);
				addOnMap.put(annualHealthCheck, annualHealthCheckList);
			} else if (addOnMap.containsKey(annualHealthCheck)) {

				List<ObjectNode> annualHealthCheckList = addOnMap.get(annualHealthCheck);
				annualHealthCheckList.add(annualHealthCheckDetails);
			}
		}
		/*----------annualHealthCheck end-------------*/

		/*----------futureShield start-------------*/
		String futureShieldStr = coreRestObject.getObjPolicyEntryETT().getFutureshield();
//		if (StringUtils.isNotBlank(futureShieldStr) && "Y".equals(futureShieldStr)) {
		if ("Y".equals(futureShieldStr)) {

			String futureShield = "futureShield";
			ObjectNode futureShieldDetails = JsonNodeFactory.instance.objectNode();
			futureShieldDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			futureShieldDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			futureShieldDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			futureShieldDetails.put("policyStatus", generateProposal.getPolicyStaus());
			futureShieldDetails.put("proposalNumber", generateProposal.getProposalNumber());
			futureShieldDetails.put("policyNumber", generateProposal.getPolicyNumber());
			futureShieldDetails.put("type", futureShield);
			futureShieldDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(futureShield)) {

				List<ObjectNode> futureShieldList = new ArrayList<>();
				futureShieldList.add(futureShieldDetails);
				addOnMap.put(futureShield, futureShieldList);
			} else if (addOnMap.containsKey(futureShield)) {

				List<ObjectNode> futureShieldList = addOnMap.get(futureShield);
				futureShieldList.add(futureShieldDetails);
			}
		}
		/*----------futureShield end-------------*/

		/*----------highEndDiagnostics start-------------*/
		String highEndDiagnosticsStr = coreRestObject.getObjPolicyEntryETT().getHighEndDiagnostics();
//		if (StringUtils.isNotBlank(highEndDiagnosticsStr) && "Y".equals(highEndDiagnosticsStr)) {
		if ("Y".equals(highEndDiagnosticsStr)) {

			String highEndDiagnostics = "highEndDiagnostics";
			ObjectNode highEndDiagnosticsDetails = JsonNodeFactory.instance.objectNode();
			highEndDiagnosticsDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			highEndDiagnosticsDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			highEndDiagnosticsDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			highEndDiagnosticsDetails.put("policyStatus", generateProposal.getPolicyStaus());
			highEndDiagnosticsDetails.put("proposalNumber", generateProposal.getProposalNumber());
			highEndDiagnosticsDetails.put("policyNumber", generateProposal.getPolicyNumber());
			highEndDiagnosticsDetails.put("type", highEndDiagnostics);
			highEndDiagnosticsDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(highEndDiagnostics)) {

				List<ObjectNode> highEndDiagnosticsList = new ArrayList<>();
				highEndDiagnosticsList.add(highEndDiagnosticsDetails);
				addOnMap.put(highEndDiagnostics, highEndDiagnosticsList);
			} else if (addOnMap.containsKey(highEndDiagnostics)) {

				List<ObjectNode> highEndDiagnosticsList = addOnMap.get(highEndDiagnostics);
				highEndDiagnosticsList.add(highEndDiagnosticsDetails);
			}
		}
		/*----------highEndDiagnostics end-------------*/

		/*----------internationalSecondOpinion start-------------*/
		String internationalSecondOpinionStr = coreRestObject.getObjPolicyEntryETT().getInternationalSecondOpinion();
//		if (StringUtils.isNotBlank(internationalSecondOpinionStr) && "Y".equals(internationalSecondOpinionStr)) {
		if ("Y".equals(internationalSecondOpinionStr)) {

			String internationalSecondOpinion = "internationalSecondOpinion";
			ObjectNode internationalSecondOpinionDetails = JsonNodeFactory.instance.objectNode();
			internationalSecondOpinionDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			internationalSecondOpinionDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			internationalSecondOpinionDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			internationalSecondOpinionDetails.put("policyStatus", generateProposal.getPolicyStaus());
			internationalSecondOpinionDetails.put("proposalNumber", generateProposal.getProposalNumber());
			internationalSecondOpinionDetails.put("policyNumber", generateProposal.getPolicyNumber());
			internationalSecondOpinionDetails.put("type", internationalSecondOpinion);
			internationalSecondOpinionDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(internationalSecondOpinion)) {

				List<ObjectNode> internationalSecondOpinionList = new ArrayList<>();
				internationalSecondOpinionList.add(internationalSecondOpinionDetails);
				addOnMap.put(internationalSecondOpinion, internationalSecondOpinionList);
			} else if (addOnMap.containsKey(internationalSecondOpinion)) {

				List<ObjectNode> highEndDiagnosticsList = addOnMap.get(internationalSecondOpinion);
				highEndDiagnosticsList.add(internationalSecondOpinionDetails);
			}
		}
		/*----------internationalSecondOpinion end-------------*/

		/*----------maternityBenefit start-------------*/
		String maternityBenefitOptedStr = coreRestObject.getObjPolicyEntryETT().getMaternityBenefitOpted();
//		if (StringUtils.isNotBlank(maternityBenefitOptedStr) && "Y".equals(maternityBenefitOptedStr)) {
		if ("Y".equals(maternityBenefitOptedStr)) {

			String maternityBenefitOpted = "maternityBenefitOpted";
			ObjectNode maternityBenefitDetails = JsonNodeFactory.instance.objectNode();
			maternityBenefitDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			maternityBenefitDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			maternityBenefitDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			maternityBenefitDetails.put("policyStatus", generateProposal.getPolicyStaus());
			maternityBenefitDetails.put("proposalNumber", generateProposal.getProposalNumber());
			maternityBenefitDetails.put("policyNumber", generateProposal.getPolicyNumber());
			maternityBenefitDetails.put("type", maternityBenefitOpted);
			maternityBenefitDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(maternityBenefitOpted)) {

				List<ObjectNode> maternityBenefitList = new ArrayList<>();
				maternityBenefitList.add(maternityBenefitDetails);
				addOnMap.put(maternityBenefitOpted, maternityBenefitList);
			} else if (addOnMap.containsKey(maternityBenefitOpted)) {

				List<ObjectNode> maternityBenefitList = addOnMap.get(maternityBenefitOpted);
				maternityBenefitList.add(maternityBenefitDetails);
			}
		}
		/*----------maternityBenefit end-------------*/

		/*----------reductionSpecificDisease start-------------*/
		String reductionSpecificDiseaseStr = coreRestObject.getObjPolicyEntryETT().getReductionSpecificDisease();
//		if (StringUtils.isNotBlank(reductionSpecificDiseaseStr) && "Y".equals(reductionSpecificDiseaseStr)) {
		if ("Y".equals(reductionSpecificDiseaseStr)) {

			String reductionSpecificDisease = "reductionSpecificDisease";
			ObjectNode reductionSpecificDiseaseDetails = JsonNodeFactory.instance.objectNode();
			reductionSpecificDiseaseDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			reductionSpecificDiseaseDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			reductionSpecificDiseaseDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			reductionSpecificDiseaseDetails.put("policyStatus", generateProposal.getPolicyStaus());
			reductionSpecificDiseaseDetails.put("proposalNumber", generateProposal.getProposalNumber());
			reductionSpecificDiseaseDetails.put("policyNumber", generateProposal.getPolicyNumber());
			reductionSpecificDiseaseDetails.put("type", reductionSpecificDisease);
			reductionSpecificDiseaseDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(reductionSpecificDisease)) {

				List<ObjectNode> reductionSpecificDiseaseList = new ArrayList<>();
				reductionSpecificDiseaseList.add(reductionSpecificDiseaseDetails);
				addOnMap.put(reductionSpecificDisease, reductionSpecificDiseaseList);
			} else if (addOnMap.containsKey(reductionSpecificDisease)) {

				List<ObjectNode> reductionSpecificDiseaseList = addOnMap.get(reductionSpecificDisease);
				reductionSpecificDiseaseList.add(reductionSpecificDiseaseDetails);
			}
		}
		/*----------reductionSpecificDisease end-------------*/

		/*----------voluntaryCoPayment start-------------*/
		String voluntaryCoPaymentStr = coreRestObject.getObjPolicyEntryETT().getVoluntaryCoPayment();
//		if (StringUtils.isNotBlank(voluntaryCoPaymentStr)) {
		if (null != voluntaryCoPaymentStr && !voluntaryCoPaymentStr.trim().isEmpty()) {

			String voluntaryCoPayment = "voluntaryCoPayment";
			ObjectNode voluntaryCoPaymentDetails = JsonNodeFactory.instance.objectNode();
			voluntaryCoPaymentDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			voluntaryCoPaymentDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			voluntaryCoPaymentDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			voluntaryCoPaymentDetails.put("policyStatus", generateProposal.getPolicyStaus());
			voluntaryCoPaymentDetails.put("proposalNumber", generateProposal.getProposalNumber());
			voluntaryCoPaymentDetails.put("policyNumber", generateProposal.getPolicyNumber());
			voluntaryCoPaymentDetails.put("type", voluntaryCoPayment);
			voluntaryCoPaymentDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(voluntaryCoPayment)) {

				List<ObjectNode> voluntaryCoPaymentList = new ArrayList<>();
				voluntaryCoPaymentList.add(voluntaryCoPaymentDetails);
				addOnMap.put(voluntaryCoPayment, voluntaryCoPaymentList);
			} else if (addOnMap.containsKey(voluntaryCoPayment)) {

				List<ObjectNode> voluntaryCoPaymentList = addOnMap.get(voluntaryCoPayment);
				voluntaryCoPaymentList.add(voluntaryCoPaymentDetails);
			}
		}
		/*----------voluntaryCoPayment end-------------*/

		/*----------voluntaryDeductible start-------------*/
		String voluntaryDeductibleStr = coreRestObject.getObjPolicyEntryETT().getVoluntaryDeductible();
//		if (StringUtils.isNotBlank(voluntaryDeductibleStr)) {
		if (null != voluntaryDeductibleStr && !voluntaryDeductibleStr.trim().isEmpty()) {

			String voluntaryDeductible = "voluntaryDeductible";
			ObjectNode voluntaryDeductibleDetails = JsonNodeFactory.instance.objectNode();
			voluntaryDeductibleDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			voluntaryDeductibleDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			voluntaryDeductibleDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			voluntaryDeductibleDetails.put("policyStatus", generateProposal.getPolicyStaus());
			voluntaryDeductibleDetails.put("proposalNumber", generateProposal.getProposalNumber());
			voluntaryDeductibleDetails.put("policyNumber", generateProposal.getPolicyNumber());
			voluntaryDeductibleDetails.put("type", voluntaryDeductible);
			voluntaryDeductibleDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(voluntaryDeductible)) {

				List<ObjectNode> voluntaryDeductibleList = new ArrayList<>();
				voluntaryDeductibleList.add(voluntaryDeductibleDetails);
				addOnMap.put(voluntaryDeductible, voluntaryDeductibleList);
			} else if (addOnMap.containsKey(voluntaryDeductible)) {

				List<ObjectNode> voluntaryDeductibleList = addOnMap.get(voluntaryDeductible);
				voluntaryDeductibleList.add(voluntaryDeductibleDetails);
			}
		}
		/*----------voluntaryDeductible end-------------*/

		/*----------roomRentModification start-------------*/
		String roomRentModificationStr = coreRestObject.getObjPolicyEntryETT().getRoomRentModification();
//		if (StringUtils.isNotBlank(roomRentModificationStr) && "Y".equals(roomRentModificationStr)) {
		if ("Y".equals(roomRentModificationStr)) {

			String roomRentModification = "roomRentModification";
			ObjectNode roomRentModificationDetails = JsonNodeFactory.instance.objectNode();
			roomRentModificationDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			roomRentModificationDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			roomRentModificationDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			roomRentModificationDetails.put("policyStatus", generateProposal.getPolicyStaus());
			roomRentModificationDetails.put("proposalNumber", generateProposal.getProposalNumber());
			roomRentModificationDetails.put("policyNumber", generateProposal.getPolicyNumber());
			roomRentModificationDetails.put("type", roomRentModification);
			roomRentModificationDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(roomRentModification)) {

				List<ObjectNode> roomRentModificationList = new ArrayList<>();
				roomRentModificationList.add(roomRentModificationDetails);
				addOnMap.put(roomRentModification, roomRentModificationList);
			} else if (addOnMap.containsKey(roomRentModification)) {

				List<ObjectNode> roomRentModificationList = addOnMap.get(roomRentModification);
				roomRentModificationList.add(roomRentModificationDetails);
			}
		}
		/*----------roomRentModification end-------------*/

		/*----------durableMedicalEquipment start-------------*/
		String durableMedicalEquipmentStr = coreRestObject.getObjPolicyEntryETT().getDurableMedicalEquipment();
//		if (StringUtils.isNotBlank(durableMedicalEquipmentStr) && "Y".equals(durableMedicalEquipmentStr)) {
		if ("Y".equals(durableMedicalEquipmentStr)) {

			String durableMedicalEquipment = "durableMedicalEquipment";
			ObjectNode durableMedicalEquipmentDetails = JsonNodeFactory.instance.objectNode();
			durableMedicalEquipmentDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			durableMedicalEquipmentDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			durableMedicalEquipmentDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			durableMedicalEquipmentDetails.put("policyStatus", generateProposal.getPolicyStaus());
			durableMedicalEquipmentDetails.put("proposalNumber", generateProposal.getProposalNumber());
			durableMedicalEquipmentDetails.put("policyNumber", generateProposal.getPolicyNumber());
			durableMedicalEquipmentDetails.put("type", durableMedicalEquipment);
			durableMedicalEquipmentDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(durableMedicalEquipment)) {

				List<ObjectNode> durableMedicalEquipmentList = new ArrayList<>();
				durableMedicalEquipmentList.add(durableMedicalEquipmentDetails);
				addOnMap.put(durableMedicalEquipment, durableMedicalEquipmentList);
			} else if (addOnMap.containsKey(durableMedicalEquipment)) {

				List<ObjectNode> durableMedicalEquipmentList = addOnMap.get(durableMedicalEquipment);
				durableMedicalEquipmentList.add(durableMedicalEquipmentDetails);
			}
		}
		/*----------durableMedicalEquipment end-------------*/

		/*----------compassionateVisit start-------------*/
		String compassionateVisitStr = coreRestObject.getObjPolicyEntryETT().getCompassionateVisit();
//		if (StringUtils.isNotBlank(compassionateVisitStr) && "Y".equals(compassionateVisitStr)) {
		if ("Y".equals(compassionateVisitStr)) {

			String compassionateVisit = "compassionateVisit";
			ObjectNode compassionateVisitDetails = JsonNodeFactory.instance.objectNode();
			compassionateVisitDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			compassionateVisitDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			compassionateVisitDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			compassionateVisitDetails.put("policyStatus", generateProposal.getPolicyStaus());
			compassionateVisitDetails.put("proposalNumber", generateProposal.getProposalNumber());
			compassionateVisitDetails.put("policyNumber", generateProposal.getPolicyNumber());
			compassionateVisitDetails.put("type", compassionateVisit);
			compassionateVisitDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(compassionateVisit)) {

				List<ObjectNode> compassionateVisitList = new ArrayList<>();
				compassionateVisitList.add(compassionateVisitDetails);
				addOnMap.put(compassionateVisit, compassionateVisitList);
			} else if (addOnMap.containsKey(compassionateVisit)) {

				List<ObjectNode> compassionateVisitList = addOnMap.get(compassionateVisit);
				compassionateVisitList.add(compassionateVisitDetails);
			}
		}
		/*----------compassionateVisit end-------------*/

		/*----------hospitalCashOpted start-------------*/
		String hospitalCashOptedStr = coreRestObject.getObjPolicyEntryETT().getHospitalcashOpted();
//		if (StringUtils.isNotBlank(hospitalCashOptedStr) && "Y".equals(hospitalCashOptedStr)) {
		if ("Y".equals(hospitalCashOptedStr)) {

			String hospitalCashOpted = "hospitalCashOpted";
			ObjectNode hospitalCashDetails = JsonNodeFactory.instance.objectNode();
			hospitalCashDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			hospitalCashDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			hospitalCashDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			hospitalCashDetails.put("policyStatus", generateProposal.getPolicyStaus());
			hospitalCashDetails.put("proposalNumber", generateProposal.getProposalNumber());
			hospitalCashDetails.put("policyNumber", generateProposal.getPolicyNumber());
			hospitalCashDetails.put("type", hospitalCashOpted);
			hospitalCashDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(hospitalCashOpted)) {

				List<ObjectNode> hospitalCashOptedList = new ArrayList<>();
				hospitalCashOptedList.add(hospitalCashDetails);
				addOnMap.put(hospitalCashOpted, hospitalCashOptedList);
			} else if (addOnMap.containsKey(hospitalCashOpted)) {

				List<ObjectNode> hospitalCashOptedList = addOnMap.get(hospitalCashOpted);
				hospitalCashOptedList.add(hospitalCashDetails);
			}
		}
		/*----------hospitalCashOpted end-------------*/

		/*----------limitlessCare start-------------*/
		String limitlessCareStr = coreRestObject.getObjPolicyEntryETT().getLimitlessCare();
//		if (StringUtils.isNotBlank(limitlessCareStr) && "Y".equals(limitlessCareStr)) {
		if ("Y".equals(limitlessCareStr)) {

			String limitlessCare = "limitlessCare";
			ObjectNode limitlessCareDetails = JsonNodeFactory.instance.objectNode();
			limitlessCareDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			limitlessCareDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			limitlessCareDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			limitlessCareDetails.put("policyStatus", generateProposal.getPolicyStaus());
			limitlessCareDetails.put("proposalNumber", generateProposal.getProposalNumber());
			limitlessCareDetails.put("policyNumber", generateProposal.getPolicyNumber());
			limitlessCareDetails.put("type", limitlessCare);
			limitlessCareDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(limitlessCare)) {

				List<ObjectNode> limitlessCareList = new ArrayList<>();
				limitlessCareList.add(limitlessCareDetails);
				addOnMap.put(limitlessCare, limitlessCareList);
			} else if (addOnMap.containsKey(limitlessCare)) {

				List<ObjectNode> limitlessCareList = addOnMap.get(limitlessCare);
				limitlessCareList.add(limitlessCareDetails);
			}
		}
		/*----------limitlessCare end-------------*/

		/*----------nriDiscountOpted start-------------*/
		String nriDiscountOptedStr = coreRestObject.getObjPolicyEntryETT().getNRIDiscountOpted();
//		if (StringUtils.isNotBlank(nriDiscountOptedStr) && "Y".equals(nriDiscountOptedStr)) {
		if ("Y".equals(nriDiscountOptedStr)) {

			String nriDiscountOpted = "nriDiscountOpted";
			ObjectNode nriDiscountDetails = JsonNodeFactory.instance.objectNode();
			nriDiscountDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			nriDiscountDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			nriDiscountDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			nriDiscountDetails.put("policyStatus", generateProposal.getPolicyStaus());
			nriDiscountDetails.put("proposalNumber", generateProposal.getProposalNumber());
			nriDiscountDetails.put("policyNumber", generateProposal.getPolicyNumber());
			nriDiscountDetails.put("type", nriDiscountOpted);
			nriDiscountDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(nriDiscountOpted)) {

				List<ObjectNode> nriDiscountOptedList = new ArrayList<>();
				nriDiscountOptedList.add(nriDiscountDetails);
				addOnMap.put(nriDiscountOpted, nriDiscountOptedList);
			} else if (addOnMap.containsKey(nriDiscountOpted)) {

				List<ObjectNode> nriDiscountOptedList = addOnMap.get(nriDiscountOpted);
				nriDiscountOptedList.add(nriDiscountDetails);
			}
		}
		/*----------nriDiscountOpted end-------------*/

		/*----------quickShield start-------------*/
		ArrayList<RiskInfo> riskList = coreRestObject.getObjPolicyEntryETT().getRiskInfo();
		Boolean isQuickShield = riskList.stream()
				.filter(s -> StringUtils.isNotBlank(s.getQuickShield()) && "Y".equals(s.getQuickShield())).findAny()
				.isPresent();
		if (isQuickShield) {

			String quickShield = "quickShield";
			ObjectNode quickShieldDetails = JsonNodeFactory.instance.objectNode();
			quickShieldDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			quickShieldDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			quickShieldDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			quickShieldDetails.put("policyStatus", generateProposal.getPolicyStaus());
			quickShieldDetails.put("proposalNumber", generateProposal.getProposalNumber());
			quickShieldDetails.put("policyNumber", generateProposal.getPolicyNumber());
			quickShieldDetails.put("type", quickShield);
			quickShieldDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(quickShield)) {

				List<ObjectNode> quickShieldList = new ArrayList<>();
				quickShieldList.add(quickShieldDetails);
				addOnMap.put(quickShield, quickShieldList);
			} else if (addOnMap.containsKey(quickShield)) {

				List<ObjectNode> quickShieldList = addOnMap.get(quickShield);
				quickShieldList.add(quickShieldDetails);
			}
		}
		/*----------quickShield end-------------*/

		/*----------smartNetWorkDiscount start-------------*/
		String smartNetWorkDiscountStr = coreRestObject.getObjPolicyEntryETT().getSmartNetworkdiscount();
//		if (StringUtils.isNotBlank(smartNetWorkDiscountStr) && "Y".equals(smartNetWorkDiscountStr)) {
		if ("Y".equals(smartNetWorkDiscountStr)) {

			String smartNetWorkDiscount = "smartNetWorkDiscount";
			ObjectNode smartNetWorkDiscountDetails = JsonNodeFactory.instance.objectNode();
			smartNetWorkDiscountDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			smartNetWorkDiscountDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			smartNetWorkDiscountDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			smartNetWorkDiscountDetails.put("policyStatus", generateProposal.getPolicyStaus());
			smartNetWorkDiscountDetails.put("proposalNumber", generateProposal.getProposalNumber());
			smartNetWorkDiscountDetails.put("policyNumber", generateProposal.getPolicyNumber());
			smartNetWorkDiscountDetails.put("type", smartNetWorkDiscount);
			smartNetWorkDiscountDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(smartNetWorkDiscount)) {

				List<ObjectNode> smartNetWorkDiscountList = new ArrayList<>();
				smartNetWorkDiscountList.add(smartNetWorkDiscountDetails);
				addOnMap.put(smartNetWorkDiscount, smartNetWorkDiscountList);
			} else if (addOnMap.containsKey(smartNetWorkDiscount)) {

				List<ObjectNode> smartNetWorkDiscountList = addOnMap.get(smartNetWorkDiscount);
				smartNetWorkDiscountList.add(smartNetWorkDiscountDetails);
			}
		}
		/*----------smartNetWorkDiscount end-------------*/

		/*----------paOpted start-------------*/
		Boolean isPaSumInsured = riskList.stream().filter(s -> StringUtils.isNotBlank(s.getPaSumInsured())).findAny()
				.isPresent();
		if (isPaSumInsured) {

			String paOpted = "paOpted";
			ObjectNode paOptedDetails = JsonNodeFactory.instance.objectNode();
			paOptedDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			paOptedDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			paOptedDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			paOptedDetails.put("policyStatus", generateProposal.getPolicyStaus());
			paOptedDetails.put("proposalNumber", generateProposal.getProposalNumber());
			paOptedDetails.put("policyNumber", generateProposal.getPolicyNumber());
			paOptedDetails.put("type", paOpted);
			paOptedDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(paOpted)) {

				List<ObjectNode> paOptedList = new ArrayList<>();
				paOptedList.add(paOptedDetails);
				addOnMap.put(paOpted, paOptedList);
			} else if (addOnMap.containsKey(paOpted)) {

				List<ObjectNode> paOptedList = addOnMap.get(paOpted);
				paOptedList.add(paOptedDetails);
			}
		}
		/*----------paOpted end-------------*/

		/*----------reductionPedWaittingPeriod start-------------*/
		Boolean isReductionPedWaittingPeriod = riskList.stream()
				.filter(s -> StringUtils.isNotBlank(s.getReductionPedWaitPeriod())).findAny().isPresent();
		if (isReductionPedWaittingPeriod) {

			String reductionPedWaittingPeriod = "reductionPedWaittingPeriod";
			ObjectNode reductionPedWaittingPeriodDetails = JsonNodeFactory.instance.objectNode();
			reductionPedWaittingPeriodDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			reductionPedWaittingPeriodDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			reductionPedWaittingPeriodDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			reductionPedWaittingPeriodDetails.put("policyStatus", generateProposal.getPolicyStaus());
			reductionPedWaittingPeriodDetails.put("proposalNumber", generateProposal.getProposalNumber());
			reductionPedWaittingPeriodDetails.put("policyNumber", generateProposal.getPolicyNumber());
			reductionPedWaittingPeriodDetails.put("type", reductionPedWaittingPeriod);
			reductionPedWaittingPeriodDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(reductionPedWaittingPeriod)) {

				List<ObjectNode> reductionPedWaittingPeriodList = new ArrayList<>();
				reductionPedWaittingPeriodList.add(reductionPedWaittingPeriodDetails);
				addOnMap.put(reductionPedWaittingPeriod, reductionPedWaittingPeriodList);
			} else if (addOnMap.containsKey(reductionPedWaittingPeriod)) {

				List<ObjectNode> reductionPedWaittingPeriodList = addOnMap.get(reductionPedWaittingPeriod);
				reductionPedWaittingPeriodList.add(reductionPedWaittingPeriodDetails);
			}

		}
		/*----------reductionPedWaittingPeriod end-------------*/

		/*----------modernTreatmentOpted start-------------*/
		Boolean isModernTreatmentOpted = riskList.stream().filter(
				s -> StringUtils.isNotBlank(s.getModernTreatmentOpted()) && "Y".equals(s.getModernTreatmentOpted()))
				.findAny().isPresent();
		if (isModernTreatmentOpted) {

			String modernTreatmentOpted = "modernTreatmentOpted";
			ObjectNode modernTreatmentDetails = JsonNodeFactory.instance.objectNode();
			modernTreatmentDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
			modernTreatmentDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
			modernTreatmentDetails.put("createdDate",
					proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
			modernTreatmentDetails.put("policyStatus", generateProposal.getPolicyStaus());
			modernTreatmentDetails.put("proposalNumber", generateProposal.getProposalNumber());
			modernTreatmentDetails.put("policyNumber", generateProposal.getPolicyNumber());
			modernTreatmentDetails.put("type", modernTreatmentOpted);
			modernTreatmentDetails.put("varientType", coreRestObject.getProductSubType());

			if (!addOnMap.containsKey(modernTreatmentOpted)) {

				List<ObjectNode> modernTreatmentOptedList = new ArrayList<>();
				modernTreatmentOptedList.add(modernTreatmentDetails);
				addOnMap.put(modernTreatmentOpted, modernTreatmentOptedList);
			} else if (addOnMap.containsKey(modernTreatmentOpted)) {

				List<ObjectNode> modernTreatmentOptedList = addOnMap.get(modernTreatmentOpted);
				modernTreatmentOptedList.add(modernTreatmentDetails);
			}
		}
		/*----------modernTreatmentOpted end-------------*/

		/*----------baseProductDetails start-------------*/
		String classicBaseProduct = coreRestObject.getProductSubType().toLowerCase() + "BaseProduct";
		ObjectNode baseProductDetails = JsonNodeFactory.instance.objectNode();
		baseProductDetails.put("leadId", String.valueOf(coreRestObject.getLeadId()));
		baseProductDetails.put("branchCode", coreRestObject.getObjPolicyEntryETT().getDivnCode());
		baseProductDetails.put("createdDate",
				proposalUtil.getDDMMYYFormatDate(leadIdAgainstDate.get(generateProposal.getLeadId()).toString()));
		baseProductDetails.put("policyStatus", generateProposal.getPolicyStaus());
		baseProductDetails.put("proposalNumber", generateProposal.getProposalNumber());
		baseProductDetails.put("policyNumber", generateProposal.getPolicyNumber());
		baseProductDetails.put("type", classicBaseProduct);
		baseProductDetails.put("varientType", coreRestObject.getProductSubType());

		if (!addOnMap.containsKey(classicBaseProduct)) {

			List<ObjectNode> baseProductOptedList = new ArrayList<>();
			baseProductOptedList.add(baseProductDetails);
			addOnMap.put(classicBaseProduct, baseProductOptedList);
		} else if (addOnMap.containsKey(classicBaseProduct)) {

			List<ObjectNode> baseProductOptedList = addOnMap.get(classicBaseProduct);
			baseProductOptedList.add(baseProductDetails);
		}
		/*----------baseProductDetails end-------------*/

//		logger.info("UtilService.getClassicReport(), leadId :{} - addOnMap",generateProposal.getLeadId(),addOnMap);
	}

	public ResponseEntity<ObjectNode> isValidateInputData(JsonNode inputData) {

		ObjectNode responseData = JsonNodeFactory.instance.objectNode();

		if (inputData.isEmpty()) {

			responseData.put("status", "Please provide the proper input keys.");
			return new ResponseEntity<>(responseData, HttpStatus.BAD_REQUEST);
		}

		boolean hasAllKeys = inputData.has("startDate") && inputData.has("endDate") && inputData.has("encryptionType");
		if (!hasAllKeys) {

			responseData.put("status", "Missing required input keys: startDate, endDate, or encryptionType.");
			return new ResponseEntity<>(responseData, HttpStatus.BAD_REQUEST);
		}

		String startDate = inputData.get("startDate").asText();
		String endDate = inputData.get("endDate").asText();
		String encryptionType = inputData.get("encryptionType").asText();

		if (StringUtils.isBlank(startDate) || !isValidDate(startDate, "yyyy-MM-dd HH:mm:ss")) {

			responseData.put("status", "Invalid or missing start date. Format must be yyyy-MM-dd HH:mm:ss.");
			return new ResponseEntity<>(responseData, HttpStatus.BAD_REQUEST);
		}

		if (StringUtils.isBlank(endDate) || !isValidDate(endDate, "yyyy-MM-dd HH:mm:ss")) {

			responseData.put("status", "Invalid or missing end date. Format must be yyyy-MM-dd HH:mm:ss.");
			return new ResponseEntity<>(responseData, HttpStatus.BAD_REQUEST);
		}

		if (!("encryption".equalsIgnoreCase(encryptionType) || "decryption".equalsIgnoreCase(encryptionType))) {

			responseData.put("status", "Please provide the proper encryption key.");
			return new ResponseEntity<>(responseData, HttpStatus.BAD_REQUEST);
		}

		responseData.put("status", "Task started asynchronously");
		return new ResponseEntity<>(responseData, HttpStatus.OK);
	}

	public void getEncryptPIIData(JsonNode inputData) {

		logger.info("UtilService.getEncryptPIIData(), inputData :{}", inputData);

		try {

			String startDate = inputData.get("startDate").asText();
			String endDate = inputData.get("endDate").asText();
			String encryptionType = inputData.get("encryptionType").asText();
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

			LocalDateTime fromDate = LocalDateTime.parse(startDate, formatter);
			LocalDateTime toDate = LocalDateTime.parse(endDate, formatter);

			int noOfThreads = Optional.ofNullable(retryrepo.findByBatch("encryptionNoOfThreads"))
					.map(RetryCountInfo::getRetry_count).filter(StringUtils::isNotBlank).map(Integer::parseInt)
					.orElse(5);

			Map<String, EncryptionService> batchServiceMap = new HashMap<>();
			batchServiceMap.put("paymentReceiptTTB", paymentReceiptTTB);
			batchServiceMap.put("paymentReceiptMTB", paymentReceiptMTB);
			batchServiceMap.put("partyDetails", partyDetails);
			batchServiceMap.put("collectPremium", collectPremium);
			batchServiceMap.put("proposalRequestHistory", proposalRequestHistory);
			batchServiceMap.put("generateProposal", generateProposal);
			batchServiceMap.put("ckycDetails", ckycDetails);
			batchServiceMap.put("ckycOtp", ckycOtp);
			batchServiceMap.put("ckycResponse", ckycResponse);
			batchServiceMap.put("proposalNumberStatus", proposalNumberStatus);
			batchServiceMap.put("proposalRiskScore", proposalRiskScore);
			batchServiceMap.put("renewalBancs", renewalBancs);
			batchServiceMap.put("renewalPrema", renewalPrema);
			batchServiceMap.put("proposalRequestPremia", proposalRequestPremia);
			batchServiceMap.put("paymentRequestPremia", paymentRequestPremia);
			batchServiceMap.put("whatsappAndEmailPremia", whatsappAndEmailPremia);
			batchServiceMap.put("paymentClientRequestDataEncryption", paymentClientRequestDataEncryption);
			batchServiceMap.put("approvalPremiaRequestDataEncryption", approvalPremiaRequestDataEncryption);
			batchServiceMap.put("installmentCollectionBancsDataEncryption", installmentCollectionBancsDataEncryption);
			batchServiceMap.put("cancelEMIRestoreBancsDataEncryption", cancelEMIRestoreBancsDataEncryption);
			batchServiceMap.put("installmentFailureDataEncryption", installmentFailureDataEncryption);
			batchServiceMap.put("zohoCallbackDataEncryption", zohoCallbackDataEncryption);

			logger.info("UtilService.getEncryptPIIData(), Start!... fromDate :{} - toDate :{}", fromDate, toDate);

			batchServiceMap.forEach((batchName, service) -> {

				String retryCount = Optional.ofNullable(retryrepo.findByBatch(batchName))
						.map(RetryCountInfo::getRetry_count).filter(StringUtils::isNotBlank).orElse("false");

				if ("true".equalsIgnoreCase(retryCount)) {

					service.doEncryptionOrDecryption(fromDate, toDate, encryptionType, noOfThreads);
				}
			});

			logger.info("UtilService.getEncryptPIIData(), End!... fromDate :{} - toDate :{}", fromDate, toDate);
		} catch (Exception e) {

			logger.error("UtilService.getEncryptPIIData(), Exception message :{} - strackTrace :{}", e.getMessage(),
					e.getStackTrace());
			e.printStackTrace();
		}
	}

	private <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
		Set<Object> seen = ConcurrentHashMap.newKeySet();
		return t -> seen.add(keyExtractor.apply(t));
	}

	private boolean isValidDate(String dateStr, String format) {

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);

		try {
			LocalDate.parse(dateStr, formatter);
			return true;
		} catch (DateTimeParseException e) {
			return false;
		}
	}
}
