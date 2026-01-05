package com.shi.purchase.model.smhi;

import javax.xml.bind.annotation.XmlAccessType;

import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;

import lombok.Data;

@XmlAccessorType(XmlAccessType.FIELD)
@Data
public class SMHIhealthInfo {

	@XmlElement(name = "ArQ1_DaysOfExerciseInWeek")
	private String daysOfExerciseInWeek;
	@XmlElement(name = "ArQ2_HoursOfSleepPerDay")
	private String hoursOfSleepPerDay;
	@XmlElement(name = "ArQ3_WalkAtleastHalfAnHourPerDay")
	private String walkAtleastHalfAnHourPerDay;
	@XmlElement(name = "LSQ1_AbleToSpendTimeWithFamily")
	private String ableToSpendTimeWithFamily;
	@XmlElement(name = "LSQ2_FeelStressedDueToWorkPressure")
	private String feelStressedDueToWorkPressure;
	@XmlElement(name = "NRQ1_GlassesOfWaterPerDay")
	private String glassesOfWaterPerDay;
	@XmlElement(name = "NRQ2_EatProteanTwoOrMoreAWeek")
	private String eatProteanTwoOrMoreAWeek;
}
