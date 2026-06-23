package com.stackly.ajss.service;

import com.stackly.ajss.entity.RefreshToken;
import com.stackly.ajss.entity.User;
import com.stackly.ajss.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository repository;

    @Value("${jwt.refresh-expiration}")
    private long refreshExpiration;

    public RefreshToken createToken(
            User user
    ) {

        RefreshToken token =
                RefreshToken.builder()
                        .token(UUID.randomUUID().toString())
                        .expiryDate(
                                LocalDateTime.now()
                                        .plusSeconds(
                                                refreshExpiration / 1000
                                        ))
                        .user(user)
                        .build();

        return repository.save(token);
    }

    public RefreshToken verifyToken(
            String token
    ) {

        RefreshToken refreshToken =
                repository.findByToken(token)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Refresh token not found"));

        if(refreshToken.getExpiryDate()
                .isBefore(LocalDateTime.now())) {

            repository.delete(refreshToken);

            throw new RuntimeException(
                    "Refresh token expired");
        }

        return refreshToken;
    }
}