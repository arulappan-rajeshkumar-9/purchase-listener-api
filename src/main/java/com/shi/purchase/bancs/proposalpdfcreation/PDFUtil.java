package com.shi.purchase.bancs.proposalpdfcreation;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.shi.purchase.constant.BancsConstant;

public class PDFUtil {

	public void setOptionData(List<Datasss> nomineDetails, String question, String answer) {

		Datasss reflexQuestion1 = new Datasss();
		reflexQuestion1.setLeftlabel(null);
		reflexQuestion1.setLeftparamValue(null);
		reflexQuestion1.setRightLable(null);
		reflexQuestion1.setRightLableValue(null);
		reflexQuestion1.setMediQuestions(question);
		reflexQuestion1.setColorText("Y");
		nomineDetails.add(reflexQuestion1);
		Datasss reflexQuestion2 = new Datasss();
		reflexQuestion2.setLeftlabel(null);
		reflexQuestion2.setLeftparamValue(null);
		reflexQuestion2.setRightLable(null);
		reflexQuestion2.setRightLableValue(null);
		if (StringUtils.isNotBlank(answer) && !BancsConstant.N.equals(answer) ) {
		String answer1=	answerMap.get(answer);
			if(StringUtils.isNotBlank(answer1)) {
				reflexQuestion2.setMediQuestions(answer1);
			}else {
			if (BancsConstant.Y.equals(answer) || BancsConstant.YES.equalsIgnoreCase(answer)) {
				reflexQuestion2.setMediQuestions("Yes");
			} else {
			
				reflexQuestion2.setMediQuestions(answer);
			}
			}
		} else {
			reflexQuestion2.setMediQuestions("No");
		}

		reflexQuestion2.setColorText("N");

		nomineDetails.add(reflexQuestion2);

	}
	public void setupFrontQuestion(List<Datasss> nomineDetails, String question, String answer) {

		Datasss reflexQuestion1 = new Datasss();
		reflexQuestion1.setLeftlabel(null);
		reflexQuestion1.setLeftparamValue(null);
		reflexQuestion1.setRightLable(null);
		reflexQuestion1.setRightLableValue(null);
		reflexQuestion1.setMediQuestions(question);
		reflexQuestion1.setColorText("Y");
		nomineDetails.add(reflexQuestion1);
		Datasss reflexQuestion2 = new Datasss();
		reflexQuestion2.setLeftlabel(null);
		reflexQuestion2.setLeftparamValue(null);
		reflexQuestion2.setRightLable(null);
		reflexQuestion2.setRightLableValue(null);
		if (StringUtils.isNotBlank(answer) && !BancsConstant.N.equals(answer) ) {
			if (BancsConstant.Y.equals(answer) || BancsConstant.YES.equalsIgnoreCase(answer)) {
				reflexQuestion2.setMediQuestions("Yes");
			} else {
				reflexQuestion2.setMediQuestions(answer);
			}
		} else {
			reflexQuestion2.setMediQuestions("Not Answered");
		}

		reflexQuestion2.setColorText("N");

		nomineDetails.add(reflexQuestion2);

	}
	
	
	public void addQuestionHeader(List<Datasss> nomineDetails, String str) {
		Datasss reflexQuestion = new Datasss();
		// reflexQuestion.setMediQuestions("<u>Reflex Medical questions: <u><br><br>");
		reflexQuestion.setMediQuestions(str);
		reflexQuestion.setColorText("Y");
		reflexQuestion.setLeftparamValue(null);
		reflexQuestion.setRightLable(null);
		reflexQuestion.setRightLableValue(null);
		nomineDetails.add(reflexQuestion);
	}
	public static Map<String, String> answerMap = new HashMap<String, String>() {
		{
//			put("Less than 6 hours a day", "LTSIX");
//			put("6 – 7 hours a day", "SIZSEV");
//			put("6 to 7 hours a day", "SIZSEV");
//			put("More than 8 hours a day", "MTEIT");
//			put("6 – 7 glasses", "SIXTSEV");
//			put("6 to 7 glasses", "SIXTSEV");
//			put("More than 7 glasses", "MTSEV");
//
//			put("Never or Rarely", "NR");
//			put("1 – 2 times a week", "OTWK");
//			put("1 to 2 times a week", "OTWK");
//			put("More than 3 times a week", "MTHTHREE");
//			put("Rarely", "R");
//			put("Frequency", "F");
//			put("Frequently", "F");
//			
			put("L10Y", "Less than 10years");
			put("M10Y", "More than 10years");

			put("TYPE1", "Type -1 Insulin Dependent");
			put("TYPE2", "Type -2 Non Insulin Dependent");
			put("L7P", "Less than 7%");
			put("M71", "More than 7%,");

			put("L15Y", "Less than 15Years");
			put("M15Y", "More than 15%,");

			put("L15Y", "Less than 15Years");
			put("M15Y", "More than 15%,");

			// L2WK

			put("L2WK", "Less than twice a week");
			put("CSYMP", "Continous symptoms during waking hours and frequent symptoms at night");

			put("L70", "Less than 70");
			put("M70", "More than 70");

			put("L70", "Less than 70");
			put("M70", "More than 70");

			put("L240MGDI", "Less than 240mg/dl");
			put("M240MGDI", "More than 240mg/dl");

			put("L240MGDI", "Less than 240mg/dl");
			put("M240MGDI", "More than 240mg/dl");

			put("PECA", "Coronary Artery Disease not a PED");
			put("PICA", "Coronary Artery Disease is a PED");

			put("OPTA", "Option A");
			put("OPTB", "Option B");
			put("OPTC", "Option C");
			put("OPTAC", "Option AC");
			put("OPTBC", "Option BC");

			put("3Y1R", "3 years To 1 Years");
			put("3Y2R", "3 years To 2 Years");
			put("N", "N");
		}
	};


}
