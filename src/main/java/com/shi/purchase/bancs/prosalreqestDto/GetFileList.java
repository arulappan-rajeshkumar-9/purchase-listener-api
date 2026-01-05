package com.shi.purchase.bancs.prosalreqestDto;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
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
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shi.purchase.bancs.entity.GenerateProposalEntity;
import com.shi.purchase.bancs.generateProsal.MemberInfo;
import com.shi.purchase.bancs.generateProsal.Response;
import com.shi.purchase.bancs.util.PIIDecryption;

@Component
public class GetFileList {
	private static final Logger logger = LoggerFactory.getLogger(GetFileList.class);
	
	@Autowired	
	private PIIDecryption piiDecryption;

	public List<DocumentTypes> Data(GenerateProposalEntity obj, ClientRequestRoot root) {
		List<DocumentTypes> docList = new ArrayList<>();
		try {

			ArrayList<RiskInfo> riskListReqdetails = root.getObjPolicyEntryETT().getRiskInfo();
			ArrayList<RiskInfo> riskListReq = new ArrayList<>();

			// setting REL_01 frist
			Optional<RiskInfo> RiskSelfObj = riskListReqdetails.stream()
					.filter(r -> r.getInsRelation().equals("REL_01") || r.getInsRelation().equals("S")).findAny();
			if (RiskSelfObj.isPresent()) {
				riskListReq.add(RiskSelfObj.get());
				riskListReq.addAll(riskListReqdetails.stream().filter(r -> !r.getInsRelation().equals("REL_01"))
						.filter(s -> !s.getInsRelation().equals("S")).collect(Collectors.toList()));
			} else {
				riskListReq = riskListReqdetails;
			}

			ObjectMapper objectMapper = new ObjectMapper();
			Response coreRresponse;
			String dateOfBirth = root.getObjPolicyEntryETT().getDateOfBirth();
			if(StringUtils.isNotBlank(dateOfBirth) && isValidDate(dateOfBirth, "dd/MM/yyyy")) {
				
				coreRresponse = objectMapper.readValue(getCoreResponseDecrptData(obj.getCoreResponse()), Response.class);
			} else {
				
				coreRresponse = objectMapper.readValue(obj.getCoreResponse(), Response.class);
			}
			ArrayList<MemberInfo> memeberInof = coreRresponse.getMemberInfo();
			Boolean isPIcodeMatched = true;
			logger.info("insured size***" + riskListReq.size());
			String partyId = "";
			for (RiskInfo riskInfo2 : riskListReq) {

				for (MemberInfo memberInfos : memeberInof) {

					String name = riskInfo2.getInsuredName();
					logger.info("isnured Name****" + name);
					logger.info("member  Name****" + memberInfos.getMemberName());
					if (memberInfos.getMemberCode().startsWith("PI") && isPIcodeMatched) {
						logger.info("proporeser Macthed");
						name = memberInfos.getMemberName();
						isPIcodeMatched = false;
						partyId = memberInfos.getMemberCode();
					}

					if (memberInfos.getMemberName().trim().equalsIgnoreCase(name.trim())) {
						logger.info("matched Member Name****" + name);
						logger.info("matched Member Name****" + memberInfos.getMemberCode());
						List<LinkedHashMap<String, String>> docMapList1 = riskInfo2.getDocList();
						logger.info("doclnked hasmap***" + docMapList1.toString());
						for (LinkedHashMap<String, String> docmap : docMapList1) {
							logger.info("docmappedlist hasmap***" + docmap);
							
							//docmap.remove("Proposal_Form");
							
							docmap.forEach((k, v) -> {
								logger.info("docmappedlist key***" + k);
								logger.info("docmappedlist value***" + v);
								DocumentTypes doc = new DocumentTypes();
								doc.setDocType(k);
								doc.setMemberCode(memberInfos.getMemberCode());
								doc.setDocFilePath(v);
								doc.setMemberName(memberInfos.getMemberName());
								docList.add(doc);

							});
						}
					}
				}
			}

			String checkLeafDocPath = root.getObjPolicyEntryETT().getProposerBank().getCancelledChequeLeaf();
			String passBookDocPath = root.getObjPolicyEntryETT().getProposerBank().getBankPassbookPage();
			String incomeDoc = root.getObjPolicyEntryETT().getProposerBank().getIncomeDoc();
			try {
				if (StringUtils.isNotBlank(checkLeafDocPath)) {
					DocumentTypes doc = new DocumentTypes();
					doc.setDocFilePath(checkLeafDocPath);
					doc.setDocType("Cancelled Cheque Leaf");
					doc.setMemberCode(memeberInof.get(0).getMemberCode());

					doc.setMemberName("");
					docList.add(doc);
				}
				if (StringUtils.isNotBlank(passBookDocPath)) {
					DocumentTypes doc = new DocumentTypes();
					doc.setDocFilePath(checkLeafDocPath);
					doc.setDocType("Bank details");
					doc.setMemberCode(memeberInof.get(0).getMemberCode());
					doc.setMemberName("");
					docList.add(doc);
				}
				if (StringUtils.isNotBlank(incomeDoc)) {
					DocumentTypes doc = new DocumentTypes();
					doc.setDocFilePath(incomeDoc);
					doc.setDocType("Income_Proof");
					doc.setMemberCode(memeberInof.get(0).getMemberCode());
					doc.setMemberName("");
					docList.add(doc);
				}
				
			} catch (Exception e) {
				e.printStackTrace();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

//		List<DocumentTypes> finalDocumentList = docList.stream().filter(doc -> StringUtils.isNotBlank(doc.getMemberCode())).filter(distinctByKey(DocumentTypes::getMemberCode)).collect(Collectors.toList());

		logger.info("GetFileList.Data(), finalDocumentList size :{} - finalDocumentList :{}",docList.size(),docList.toString());
		 return docList;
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
	
	private String getCoreResponseDecrptData(String coreResponse) {
		
		logger.info("GetFileList.getCoreResponseDecrptData(), coreResponse :{}",coreResponse);
		
		try {
			
			ObjectNode objectNode = piiDecryption.getGenerateProposalCoreResponseDecrptData(coreResponse);
			return objectNode.toString();
		} catch (Exception ex) {
			logger.error("GetFileList.getCoreResponseDecrptData(), message :{} - strackTrace :{}",ex.getMessage(),ex.getStackTrace());
			return coreResponse;
		}
	}
}
