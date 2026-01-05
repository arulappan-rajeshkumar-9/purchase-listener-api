package com.shi.purchase.model.sghi;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlTransient;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class ProposerBank {
	@XmlTransient
	private String nameAsPerBank;
	@XmlTransient
	private String bankCode;
	@XmlTransient
	private String bankbranchCode;
	@XmlTransient
	private String bankRelation;
	@XmlTransient
	private String bankName;
	@XmlTransient
	private String bankBranchName;
	@XmlTransient
	private String accountType;
	@XmlTransient
	private String accountNo;
	

}
