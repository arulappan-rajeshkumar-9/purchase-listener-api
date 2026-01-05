package com.shi.purchase.bancs.ocr.validator;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import javax.validation.Constraint;
import javax.validation.Payload;

@Documented
@Constraint(validatedBy = ListSizeValidator.class)
@Target({ ElementType.METHOD , 
ElementType.FIELD , ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface ListSize {

	String message() default "Please Upload document of type .jpg or .pdf only";
	Class<?> [] groups() default{};
	Class<? extends Payload> [] payload() default {};
}
