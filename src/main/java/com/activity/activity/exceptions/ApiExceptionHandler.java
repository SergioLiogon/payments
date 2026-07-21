package com.activity.activity.exceptions;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.ZoneId;
import java.time.ZonedDateTime;

@ControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(value = {ApiRequestException.class})
    public ResponseEntity<Object> handleApiRequestException(ApiRequestException e) {
        // 1. Create payload containing exception
        ApiException apiException = new ApiException(e.getMessage(), e.getStatus(), ZonedDateTime.now(ZoneId.of("Z")));
        // 2. Return response Entity
        return new ResponseEntity<>(apiException, e.getStatus());
    }
}
