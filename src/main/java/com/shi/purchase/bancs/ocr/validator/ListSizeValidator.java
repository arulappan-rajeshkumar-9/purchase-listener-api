package com.shi.purchase.bancs.ocr.validator;

import java.util.List;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class ListSizeValidator implements ConstraintValidator<ListSize, List<String>> {

	@Override
	public boolean isValid(List<String> file, ConstraintValidatorContext context) {

		if (file == null || file.size() < 1) {
			return false;
		}

		for (String fileName : file) {
			if (fileName == null) {
				return false;
			}

			String lowerName = fileName.toLowerCase().trim();

			if (!(lowerName.endsWith(".pdf") || lowerName.endsWith(".jpg"))) {

				return false;
			}
		}

		return true;
	}

}
