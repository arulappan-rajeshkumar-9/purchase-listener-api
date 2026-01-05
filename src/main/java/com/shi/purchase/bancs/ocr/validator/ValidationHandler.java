package com.shi.purchase.bancs.ocr.validator;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.shi.purchase.bancs.ocr.pojo.BaseResponse;

@RestControllerAdvice
public class ValidationHandler
{
	
	@ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<BaseResponse> handleValidationExceptions(MethodArgumentNotValidException ex) {
       
		ArrayList<String> list = new ArrayList<>();
        String field = ex.getBindingResult().getFieldError().getField();
        String message = ex.getBindingResult().getFieldError().getDefaultMessage();
 
        
        BaseResponse errorResponse = new BaseResponse();
        errorResponse.setStatusCode("101");
        errorResponse.setStatusDesc(field + " - " + message);
        list.add(field + " - " + message);
        errorResponse.setError(list);
        
		Date date = new Date(new java.util.Date().getTime());
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
		
		errorResponse.setTimeStamp(dateFormat.format(date));
        
        return ResponseEntity.ok(errorResponse);
	}
}
