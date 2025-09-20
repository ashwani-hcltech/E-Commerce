package com.practice.demo.service;

import com.practice.demo.entity.RefreshTokenEntity;
import com.practice.demo.entity.UserRegistrationEntity;
import com.practice.demo.exception.TokenExpiredException;
import com.practice.demo.exception.TokenNotFoundException;
import com.practice.demo.repository.RefreshTokenRepo;
import com.practice.demo.repository.UserRegistrationRepo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private static final Logger logger = LoggerFactory.getLogger(RefreshTokenService.class);

    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenTime;

    private final RefreshTokenRepo refreshTokenRepo;
    private final UserRegistrationRepo userRegistrationRepo;

    public RefreshTokenService(RefreshTokenRepo refreshTokenRepo, UserRegistrationRepo userRegistrationRepo) {
        this.refreshTokenRepo = refreshTokenRepo;
        this.userRegistrationRepo = userRegistrationRepo;
    }


    public RefreshTokenEntity createRefreshToken(String username) {
        Optional<UserRegistrationEntity> userOpt = userRegistrationRepo.findByEmail(username);
        if (userOpt.isEmpty()) {
            logger.warn("User not found with email: {}", username);
            throw new RuntimeException("User not found with email: " + username);
        }

        UserRegistrationEntity user = userOpt.get();

        Optional<RefreshTokenEntity> existingTokenOpt = refreshTokenRepo.findByUser(user);

        RefreshTokenEntity refreshToken;
        if (existingTokenOpt.isPresent()) {
            refreshToken = existingTokenOpt.get();
            logger.info("Existing refresh token found for user: {}. Updating token and expiry time.", username);
        } else {
            refreshToken = new RefreshTokenEntity();
            refreshToken.setUser(user);
            logger.info("No existing refresh token found for user: {}. Creating new token.", username);
        }

        refreshToken.setRefreshToken(UUID.randomUUID().toString());
        refreshToken.setExpiry(Instant.now().plusMillis(refreshTokenTime));

        RefreshTokenEntity savedToken = refreshTokenRepo.save(refreshToken);
        logger.debug("Refresh token saved for user: {} with token: {}", username, savedToken.getRefreshToken());

        return savedToken;
    }

    public RefreshTokenEntity verifyRefreshToken(String refreshToken) {
        RefreshTokenEntity refreshToken1 = refreshTokenRepo
                .findByRefreshToken(refreshToken)
                .orElseThrow(() -> new TokenNotFoundException("Invalid token"));

        if (refreshToken1.getExpiry().isBefore(Instant.now())) {
            refreshTokenRepo.deleteByRefreshToken(refreshToken);
            logger.warn("Refresh token expired for token: {}", refreshToken);
            refreshTokenRepo.deleteByRefreshToken(refreshToken);
            throw new TokenExpiredException("Refresh token expired!");
        }

        return refreshToken1;
    }

}
