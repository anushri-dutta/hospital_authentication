package com.codingshuttle.youtube.hospitalManagement.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.codingshuttle.youtube.hospitalManagement.dto.LoginRequestDto;
import com.codingshuttle.youtube.hospitalManagement.dto.LoginResponseDto;
import com.codingshuttle.youtube.hospitalManagement.dto.SignUpResponseDto;
import com.codingshuttle.youtube.hospitalManagement.security.Authservice;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    public final Authservice authservice;

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginRequestDto loginRequestDto) {
        LoginResponseDto user = authservice.login(loginRequestDto);
        return ResponseEntity.ok("Login response: " + user);
    }

    @PostMapping("/signUp")
    public ResponseEntity<SignUpResponseDto> singUp(@RequestBody LoginRequestDto loginRequestDto) {
        return ResponseEntity.ok(authservice.signUp(loginRequestDto));
    }
    
}
