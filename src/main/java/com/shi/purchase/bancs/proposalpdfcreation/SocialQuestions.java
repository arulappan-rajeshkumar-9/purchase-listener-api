package com.shi.purchase.bancs.proposalpdfcreation;

public class SocialQuestions {
	public SocialQuestions(String socialquestion, String socialanswer) {
		super();
		this.socialquestion = socialquestion;
		this.socialanswer = socialanswer;
	}

	String socialquestion;
	String socialanswer;

	public String getSocialquestion() {
		return socialquestion;
	}

	public void setSocialquestion(String socialquestion) {
		this.socialquestion = socialquestion;
	}

	public String getSocialanswer() {
		return socialanswer;
	}

	public void setSocialanswer(String socialanswer) {
		this.socialanswer = socialanswer;
	}

}
