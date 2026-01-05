package com.shi.purchase.bancs.ocr.validator;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class NotNullNotEmptyValidator implements ConstraintValidator<NotNullNotEmpty, String>
{

	@Override
	public boolean isValid(String value, ConstraintValidatorContext context) {
		return value != null && ! value.trim().isEmpty();
	}

}
