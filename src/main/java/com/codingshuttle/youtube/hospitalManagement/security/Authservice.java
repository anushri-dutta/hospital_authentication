package com.codingshuttle.youtube.hospitalManagement.security;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import com.codingshuttle.youtube.hospitalManagement.dto.LoginRequestDto;
import com.codingshuttle.youtube.hospitalManagement.dto.LoginResponseDto;
import com.codingshuttle.youtube.hospitalManagement.dto.SignUpResponseDto;
import com.codingshuttle.youtube.hospitalManagement.entity.User;
import com.codingshuttle.youtube.hospitalManagement.entity.type.OAuthProviderType;
import com.codingshuttle.youtube.hospitalManagement.repository.UserRepository;

import java.security.AuthProvider;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class Authservice {

        private final AuthUtility authUtility;
        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final AuthenticationManager authenticationManager;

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
                                .password(passwordEncoder.encode(loginRequestDto.getPassword()))
                                .build());
                return new SignUpResponseDto(user.getId(), user.getUsername());
        }

        public ResponseEntity<LoginResponseDto> handleOAuth2Login(OAuth2User oauth2User, String registrationId) {
                OAuthProviderType providerType = authUtility.getProviderTypeFromRegistrationId(oauth2User,
                                registrationId);
                String providerId = authUtility.getProviderIdFromOAuth2User(oauth2User, registrationId);
                String email = oauth2User.getAttribute("email");
                String name = oauth2User.getAttribute("name");

                User user = userRepository.findByProviderIdAndProviderType(providerId, providerType).orElse(null);

                if (user == null) {
                        user = userRepository.findByEmail(email).orElse(null);

                        if (user != null) {
                                user.setProviderId(providerId);
                                user.setProviderType(providerType);
                                user = userRepository.save(user);
                        } else {
                                user = User.builder()
                                                .username(name)
                                                .providerId(providerId)
                                                .providerType(providerType)
                                                .build();
                                user = userRepository.save(user);
                        }
                }

                String token = authUtility.generateAccessToken(user);
                return ResponseEntity.ok(new LoginResponseDto(token, user.getId()));
        }

}
