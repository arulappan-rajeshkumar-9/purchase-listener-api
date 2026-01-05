package com.shi.purchase.model.omp;

import java.util.ArrayList;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class Ped {
	
	@XmlElement(name="OMPPED")
	public ArrayList<Ompped> ompped;

}
