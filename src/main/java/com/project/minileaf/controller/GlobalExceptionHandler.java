package com.project.minileaf.controller;


import java.time.LocalDateTime;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


import com.project.minileaf.apiException.ValidationException;
import com.project.minileaf.dto.ErrorResponse;


@RestControllerAdvice
public class GlobalExceptionHandler {
  
   @ExceptionHandler()
   public ResponseEntity<ErrorResponse> handelSchemaValidation(ValidationException validation){


       ErrorResponse error = ErrorResponse.builder()
           .error("API_ERROR")
           .message(validation.getMessage())
           .timestamp(LocalDateTime.now())
           .build();


           return new ResponseEntity<>(error,validation.getStatus());
   }
}
