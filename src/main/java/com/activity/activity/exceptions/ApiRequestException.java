package com.activity.activity.exceptions;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.http.HttpStatus;

@Data
@EqualsAndHashCode(callSuper = true)
public class ApiRequestException extends RuntimeException{
    private final HttpStatus status;
    public ApiRequestException(String message, HttpStatus status) {
        super(message);
        this.status  = status;
    }

}
