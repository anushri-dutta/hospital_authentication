package com.codingshuttle.youtube.hospitalManagement.security;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private final Authservice authService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {
        OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
        OAuth2User oauth2user = (OAuth2User) authentication.getPrincipal();
        System.out.println("OAuth2 login successful for email: " + oauth2user.getAttribute("email"));

        String registrationId = oauthToken.getAuthorizedClientRegistrationId();
        System.out.println("OAuth2 provider: " + registrationId);

        authService.handleOAuth2Login(oauth2user, registrationId);


    }

}
