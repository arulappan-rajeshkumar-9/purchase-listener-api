package com.shi.purchase.model.entity;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
@XmlRootElement(name="DmsUploadDocs")
public class DmsUploadDoc {

	@XmlElement(name="Type")
	private String type;
	
	@XmlElement(name="UniqId")
	private String uniqId;
	
	@XmlElement(name="FileName")
	private String fileName;
	
	@XmlElement(name="File")
	private byte[] file;
	
	@XmlElement(name="Category")
	private String category;
	
	@XmlElement(name="DocSubCategory")
	private String docSubCategory;
	
	@XmlElement(name="Action")
	private String action;
	

	 
	 
}