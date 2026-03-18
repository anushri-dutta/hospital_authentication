package com.codingshuttle.youtube.hospitalManagement.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;

import com.codingshuttle.youtube.hospitalManagement.entity.User;
import com.codingshuttle.youtube.hospitalManagement.entity.type.OAuthProviderType;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class AuthUtility {

    @Value("${jwt.securityKey}")
    private String jwtSecretKey;

    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(jwtSecretKey.getBytes(StandardCharsets.UTF_8));
    }




    public String generateAccessToken(User user) {
        return Jwts.builder()
                .setSubject(user.getUsername())
                .claim("userId", user.getId().toString())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() * 1000 * 60 * 10))
                .signWith(getSecretKey())
                .compact();
    }

    public String getUsernameFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSecretKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public String getProviderIdFromOAuth2User(OAuth2User oauth2User, String registrationId) {
       String providerId = switch (registrationId.toLowerCase()) {
            case "google" -> oauth2User.getAttributes().get("sub").toString();
            case "github" -> oauth2User.getAttributes().get("id").toString();
            default -> throw new IllegalArgumentException("Unsupported registrationId: " + registrationId);
        };  

        if(providerId == null || providerId.isBlank()) {
            throw new IllegalArgumentException("Provider ID not found in OAuth2User");
        }

        return providerId;
       
    } 

    public OAuthProviderType getProviderTypeFromRegistrationId(OAuth2User oauth2User, String registrationId) {
        OAuthProviderType providerType = switch (registrationId.toLowerCase()) {
            case "google" -> OAuthProviderType.GOOGLE;
            case "github" -> OAuthProviderType.GITHUB;
            default -> throw new IllegalArgumentException("Unsupported registrationId: " + registrationId);
        };

        return providerType;
    }


    

}
