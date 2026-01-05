package com.shi.purchase.bancs.entity;

import java.time.LocalDateTime;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import lombok.Data;

@Entity
@Data
@Table(name = "SHI_BANCS_GENERATE_PROPOSAL")
public class GenerateProposalEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@Column(name = "RequestId")
	String RequestId;
	
	@Column(name = "lead_id")
	private String leadId;
	
	@Column(name = "QuoteId")
	String QuoteId;
	@Column(name = "ClientRequest", columnDefinition = "LONGTEXT")
	String ClientRequest;
	@Column(name = "callBackUrl")
	String callBackUrl;
	@Column(name = "divnCode")
	String divnCode;
	@Column(name = "sourceSystem")
	String sourceSystem;
	@Column(name = "IsAddonProduct", length = 6)
	String IsAddonProduct;
	@Column(name = "AddProductLeadIDs")
	String AddProductLeadIDs;
	@Column(name = "productCode", length = 100)
	String productCode;
	@Column(name = "productType", length = 100)
	String productType;
	@Column(name = "productDesc")
	String productDesc;
	@Column(name = "coreRequest", columnDefinition = "LONGTEXT")
	String coreRequest;
	@Column(name = "coreResponse", columnDefinition = "LONGTEXT")
	String coreResponse;
	@Column(name = "proposalNumber")
	String proposalNumber;
	@Column(name = "proposerCode")
	String proposerCode;
	@Column(name = "proposalStausCode", length = 100)
	String proposalStausCode;
	@Column(name = "proposalErrorDesc", columnDefinition = "LONGTEXT")
	String proposalErrorDesc;
	@Column(name = "firstInstallmentAmout", length = 100)
	String firstInstallmentAmout;
	@Column(name = "policyNumber")
	String policyNumber;
	@Column(name = "PolicyStaus", length = 10)
	String PolicyStaus;
	@Column(name = "policyErroDesc", columnDefinition = "LONGTEXT")
	String policyErroDesc;
	@Column(name = "DocumentVerificationStatus")
	String DocumentVerification;
	@Column(name = "CollectPremiumStatus", length = 10)
	String colletPremiumStatus;
	@Column(name = "CollectPremiumErrorDesc", columnDefinition = "LONGTEXT")
	String CollectPremiumErrorDesc;
	@Column(name = "IssueQutotedStatus", length = 10)
	String IssueQutotedStatus;
	@Column(name = "ISNSTP", length = 10)
	String isNSTP;
	@Column(name = "proccedPurchuseReuestId")
	String proccedPurchuseReuestId;
	@Column(name = "ProccedPurcReq", columnDefinition = "LONGTEXT")
	String ProccedPurcReq;
	@Column(name = "recepitAmount", length = 100)
	String recepitAmount;
	@Column(name = "createdDate", columnDefinition = "DATETIME")
	LocalDateTime createdDate;
	@Column(name = "updateDate", columnDefinition = "DATETIME")
	Date updateDate;
	@Transient
	Boolean isGenerateProsalSuccess;


//	@Transient
//	ClientRequestRoot clinetObject;
//	@Transient
//	Response generateProposalRes;

	@Column(name = "is_flexi_addon", length = 5)
	public String isFlexiAddOn;
}
