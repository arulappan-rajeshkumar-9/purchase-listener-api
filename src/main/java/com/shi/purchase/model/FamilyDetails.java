package com.shi.purchase.model;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import lombok.Data;
@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class FamilyDetails {
	@XmlElement(name="FamilyMember")
	private String familyMember;
	@XmlElement(name="AgeinYrs")
	private String ageinYrs;
	@XmlElement(name="HealthStatus")
	private String healthStatus;
	@XmlElement(name="AgeWhenDied")
	private String ageWhenDied;
	@XmlElement(name="CauseOfDeath")
	private String causeOfDeath;
}
