package com.shi.purchase.bancs.prosalreqestDto;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

import com.shi.purchase.bancs.apiDto.SimpleProperty;

public class simplePropertyData {
	public static ArrayList<SimpleProperty> getdata(ClientRequestRoot root, LinkedHashMap<Integer, SimpleProperty> hm) {
		ArrayList<SimpleProperty> listSimpleProperty = new ArrayList<>();
		for (Map.Entry m : hm.entrySet()) {
			listSimpleProperty.add((SimpleProperty) m.getValue());
		}
		return listSimpleProperty;
	}

}
