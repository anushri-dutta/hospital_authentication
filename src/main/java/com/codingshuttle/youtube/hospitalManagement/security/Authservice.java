package com.codingshuttle.youtube.hospitalManagement.security;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.stereotype.Service;

import com.codingshuttle.youtube.hospitalManagement.dto.LoginRequestDto;
import com.codingshuttle.youtube.hospitalManagement.dto.LoginResponseDto;
import com.codingshuttle.youtube.hospitalManagement.dto.SignUpResponseDto;
import com.codingshuttle.youtube.hospitalManagement.entity.User;
import com.codingshuttle.youtube.hospitalManagement.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class Authservice {

        private final AuthenticationManager authenticationManager;
        private final AuthUtility authUtility;
        private final UserRepository userRepository;

        public LoginResponseDto login(LoginRequestDto loginRequestDto) {

                Authentication authentication = authenticationManager.authenticate(
                                new UsernamePasswordAuthenticationToken(
                                                loginRequestDto.getUsername(),
                                                loginRequestDto.getPassword()));

                User user = (User) authentication.getPrincipal();

                String token = authUtility.generateAccessToken(user);

                return new LoginResponseDto(token, user.getId());
        }

        public SignUpResponseDto signUp(LoginRequestDto loginRequestDto) {
                User user = userRepository.findByUsername(loginRequestDto.getUsername()).orElse(null);
                if (user != null) {
                        throw new RuntimeException("Username already exists");
                }
                user = userRepository.save(User.builder()
                                .username(loginRequestDto.getUsername())
                                .password(loginRequestDto.getPassword())
                                .build());
                return new SignUpResponseDto(user.getId(), user.getUsername());
        }

}
