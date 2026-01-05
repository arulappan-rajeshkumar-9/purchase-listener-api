package com.shi.purchase.model.updateProposal;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class ProposerBank {
	@XmlElement(name="NameAsPerBank")
	private String nameAsPerBank;
	@XmlElement(name="BankCode")
	private String bankCode;
	@XmlElement(name="BankName")
	private String bankName;
	@XmlElement(name="BankBranchName")
	private String bankBranchName;
	@XmlElement(name="AccountType")
	private String accountType;
	@XmlElement(name="AccountNo")
	private String accountNo;
	@XmlElement(name="IFSCCode")
	private String ifscCode;
	

}
