package com.example.fitnesstracker.security;

import com.example.fitnesstracker.config.JwtProperties;
import com.example.fitnesstracker.entity.RefreshToken;
import com.example.fitnesstracker.entity.User;
import com.example.fitnesstracker.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    private final JwtProperties jwtProperties;
    private final RefreshTokenRepository repository;

    public RefreshToken createRefreshToken(User user){
        RefreshToken token = new RefreshToken();

        token.setUser(user);
        token.setToken(UUID.randomUUID().toString());
        token.setExpiryDate(Instant.now().plusMillis(jwtProperties.getRefreshExpiration()));

        return token;
    }

    public RefreshToken verifyExpiration(RefreshToken token){
        if(token.getExpiryDate().compareTo(Instant.now()) < 0){
            repository.delete(token);
            throw new RuntimeException("Refresh token expired");
        }

        return token;
    }

}
