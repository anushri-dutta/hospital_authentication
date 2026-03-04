package com.codingshuttle.youtube.hospitalManagement.error;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;

import lombok.Data;

@Data
public class ApiError {

    private LocalDateTime timestamp;
    private String error;
    private HttpStatus statusCode;

    public ApiError(){
        this.timestamp = LocalDateTime.now();
    }

    public ApiError(String error, HttpStatus statusCode) {
        this.timestamp = LocalDateTime.now();
        this.error = error;
        this.statusCode = statusCode;
    }
    
}
