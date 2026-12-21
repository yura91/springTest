package com.example.springlearning.service;

import com.example.springlearning.model.RefreshToken;
import com.example.springlearning.repository.RefreshTokenRepository;
import com.example.springlearning.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;

    @Value("${jwt.refresh-expiration}")
    private long refreshExpirationTime;

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            JwtService jwtService) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
    }

    @Transactional
    public void saveRefreshToken(String username, String refreshToken) {
        refreshTokenRepository.deleteByUsername(username);
        RefreshToken entity = new RefreshToken();

        entity.setUsername(username);
        entity.setTokenHash(jwtService.hashToken(refreshToken));
        entity.setExpiryDate(
                Instant.now().plusMillis(refreshExpirationTime)
        );

        refreshTokenRepository.save(entity);
    }

    @Transactional
    public void rotateRefreshToken(String username, String oldRefreshToken, String newRefreshToken) {
        String oldTokenHash = jwtService.hashToken(oldRefreshToken);

        refreshTokenRepository.deleteByTokenHash(oldTokenHash);

        RefreshToken entity = new RefreshToken();
        entity.setUsername(username);
        entity.setTokenHash(jwtService.hashToken(newRefreshToken));
        entity.setExpiryDate(
                Instant.now().plusMillis(refreshExpirationTime)
        );

        refreshTokenRepository.save(entity);
    }

    public boolean isTokenValid(String refreshToken) {

        String tokenHash = jwtService.hashToken(refreshToken);

        return refreshTokenRepository.findByTokenHash(tokenHash)
                .filter(token -> token.getExpiryDate().isAfter(Instant.now()))
                .isPresent();
    }

    @Transactional
    public void revokeToken(String refreshToken) {
        String tokenHash = jwtService.hashToken(refreshToken);

        refreshTokenRepository.deleteByTokenHash(tokenHash);
    }
}
