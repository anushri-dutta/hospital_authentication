package com.codingshuttle.youtube.hospitalManagement.security;

import org.springframework.stereotype.Component;

import lombok.Value;

@Component
public class AuthUtility {

    @Value("${jwt.securityKey}")
    private String jwtSecretKey;


    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(jwtSecretKey.getBytes());
    }
    
}
