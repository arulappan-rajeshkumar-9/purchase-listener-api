package com.shi.purchase.bancs.prosalreqestDto;

import org.apache.commons.lang.StringUtils;

public class Test
{
public static void main(String[] args) {
	String diseaseName=diseaseType("Y~Y~Y~dijsdijfidjs", 3);
	System.out.println(diseaseName);
}	
public static String diseaseType(String preExitinsDisease, int i) {
	if (preExitinsDisease.equals("NONE")) {
		return "";
	}
	String diseaseList[] = preExitinsDisease.split("\\~");
	if (!StringUtils.isEmpty(preExitinsDisease) && diseaseList.length > 1 && i < diseaseList.length) {
		return diseaseList[i];
	}
	return "";

}



}