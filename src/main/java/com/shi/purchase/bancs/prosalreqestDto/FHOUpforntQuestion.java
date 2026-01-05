package com.shi.purchase.bancs.prosalreqestDto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.shi.purchase.bancs.apiDto.SimpleProperty;

public class FHOUpforntQuestion {
	private static final Logger logger = LoggerFactory.getLogger(FHOUpforntQuestion.class);

	public static void addQuestions(ArrayList<SimpleProperty> risksimpleProperty, RiskInfo riskInfo) {
		try {

			risksimpleProperty
					.add(new SimpleProperty("How many days in a week you do physical exercise for at least 20 minutes",
							QuestionAnswer(riskInfo.getHlthInfo().getDaysOfExerciseInWeek())));

			gettheAnswer(riskInfo.getHlthInfo().getDaysOfExerciseInWeek());

			risksimpleProperty.add(new SimpleProperty("How many hours do you sleep at night on daily basis",
					QuestionAnswer(riskInfo.getHlthInfo().getHoursOfSleepPerDay())));

			gettheAnswer(riskInfo.getHlthInfo().getDaysOfExerciseInWeek());

			risksimpleProperty.add(new SimpleProperty("Do you walk at least half an hour daily",
					QuestionAnswer(riskInfo.getHlthInfo().getWalkAtleastHalfAnHourPerDay())));

			gettheAnswer(riskInfo.getHlthInfo().getWalkAtleastHalfAnHourPerDay());

			risksimpleProperty
					.add(new SimpleProperty("Are you able to spend quality time with your family on daily basis",

							QuestionAnswer(riskInfo.getHlthInfo().getAbleToSpendTimeWithFamily())));

			gettheAnswer(riskInfo.getHlthInfo().getAbleToSpendTimeWithFamily());

			risksimpleProperty.add(new SimpleProperty("How often do you feel stressed out due to work pressure",

					QuestionAnswer(riskInfo.getHlthInfo().getFeelStressedDueToWorkPressure())));

			gettheAnswer(riskInfo.getHlthInfo().getFeelStressedDueToWorkPressure());

			risksimpleProperty.add(new SimpleProperty("How many glasses of water do you drink on daily basis",
					QuestionAnswer(riskInfo.getHlthInfo().getGlassesOfWaterPerDay())));
			gettheAnswer(riskInfo.getHlthInfo().getGlassesOfWaterPerDay());

			risksimpleProperty.add(new SimpleProperty(
					"Do you eat protean Green vegetable or Dairy Products Chicken Pulses Eggs two or more times a week",
					QuestionAnswer(riskInfo.getHlthInfo().getEatProteanTwoOrMoreAWeek())));

			ArrayList<String> qusetionList = gettheAnswer(riskInfo.getHlthInfo().getEatProteanTwoOrMoreAWeek());

			if (qusetionList.contains("Y")) {
				logger.info("Qustion inside Y");
				risksimpleProperty.add(new SimpleProperty(
						"Upfront Discount Additional questions related to lifestyle and habits", "Y"));
			} else {
				risksimpleProperty.add(new SimpleProperty(
						"Upfront Discount Additional questions related to lifestyle and habits", "N"));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

	}
	
	public static void addNewQuestions(ArrayList<SimpleProperty> risksimpleProperty, RiskInfo riskInfo) {
		try {

			risksimpleProperty.add(new SimpleProperty("How many days in a week you do physical exercise for at least 20 minutes", "OTWK"));

			risksimpleProperty.add(new SimpleProperty("How many hours do you sleep at night on daily basis", "MTEIT"));

			risksimpleProperty.add(new SimpleProperty("Do you walk at least half an hour daily", "Y"));

			risksimpleProperty.add(new SimpleProperty("Are you able to spend quality time with your family on daily basis", "Y"));

			risksimpleProperty.add(new SimpleProperty("How often do you feel stressed out due to work pressure", "R"));

			risksimpleProperty.add(new SimpleProperty("How many glasses of water do you drink on daily basis", "MTSEV"));

			risksimpleProperty.add(new SimpleProperty("Do you eat protean Green vegetable or Dairy Products Chicken Pulses Eggs two or more times a week", "Y"));
			
			risksimpleProperty.add(new SimpleProperty("Upfront Discount Additional questions related to lifestyle and habits", "Y"));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static ArrayList<String> gettheAnswer(String str) {

		ArrayList<String> qusetions = new ArrayList<>();
		logger.info("Qustion answers" + str);
		if (!StringUtils.isEmpty(str)) {
			qusetions.add("Y");
		}

		return qusetions;

	}

	public static String QuestionAnswer(String str) {
		if ("Yes".equalsIgnoreCase(str) || "Y".equals(str)) {
			return "Y";
		}
		if ("No".equals(str) || "N".equals(str)) {
			return "N";
		}

		if (!StringUtils.isEmpty(str)) {

			String answer = answerMap.get(str.trim());
			logger.info("answer is ****" + str);
			if (StringUtils.isEmpty(answer)) {
				return "";
			} else {
				return answer;
			}
		} else {
			return "";
		}

	}

	public static Map<String, String> answerMap = new HashMap<String, String>() {
		{
			put("Less than 6 hours a day", "LTSIX");
			put("6 – 7 hours a day", "SIZSEV");
			put("6 to 7 hours a day", "SIZSEV");
			put("More than 8 hours a day", "MTEIT");
			put("6 – 7 glasses", "SIXTSEV");
			put("6 to 7 glasses", "SIXTSEV");
			put("More than 7 glasses", "MTSEV");
		
			put("Never or Rarely", "NR");
			put("1 – 2 times a week", "OTWK");
			put("1 to 2 times a week", "OTWK");
			put("More than 3 times a week", "MTHTHREE");
			put("Rarely", "R");
			put("Frequency", "F");
			put("Frequently", "F");

		}
	};

}
