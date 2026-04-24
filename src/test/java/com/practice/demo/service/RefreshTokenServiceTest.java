package com.practice.demo.service;

import com.practice.demo.entity.RefreshTokenEntity;
import com.practice.demo.entity.UserRegistrationEntity;
import com.practice.demo.exception.TokenExpiredException;
import com.practice.demo.exception.TokenNotFoundException;
import com.practice.demo.repository.RefreshTokenRepo;
import com.practice.demo.repository.UserRegistrationRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RefreshTokenServiceTest {

    @Mock
    private RefreshTokenRepo refreshTokenRepo;

    @Mock
    private UserRegistrationRepo userRegistrationRepo;

    @InjectMocks
    private RefreshTokenService refreshTokenService;

    private UserRegistrationEntity user;
    private RefreshTokenEntity refreshToken;

    @BeforeEach
    public void setUp() {
        user = new UserRegistrationEntity();
        user.setId("user123");
        user.setEmail("user@example.com");

        refreshToken = new RefreshTokenEntity();
        refreshToken.setId(1L);
        refreshToken.setUser(user);
        refreshToken.setRefreshToken("token123");
        refreshToken.setExpiry(Instant.now().plusSeconds(3600));

        // Set the refresh token expiration time
        ReflectionTestUtils.setField(refreshTokenService, "refreshTokenTime", 3600000L);
    }

    @Test
    public void testCreateRefreshTokenNewToken() {
        when(userRegistrationRepo.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(refreshTokenRepo.findByUser(user)).thenReturn(Optional.empty());
        when(refreshTokenRepo.save(any(RefreshTokenEntity.class))).thenReturn(refreshToken);

        RefreshTokenEntity result = refreshTokenService.createRefreshToken("user@example.com");

        assertNotNull(result);
        assertEquals(user.getId(), result.getUser().getId());
        verify(refreshTokenRepo, times(1)).save(any(RefreshTokenEntity.class));
    }

    @Test
    public void testCreateRefreshTokenUpdateExisting() {
        RefreshTokenEntity existingToken = new RefreshTokenEntity();
        existingToken.setUser(user);
        existingToken.setRefreshToken("oldtoken123");

        when(userRegistrationRepo.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(refreshTokenRepo.findByUser(user)).thenReturn(Optional.of(existingToken));
        when(refreshTokenRepo.save(any(RefreshTokenEntity.class))).thenReturn(refreshToken);

        RefreshTokenEntity result = refreshTokenService.createRefreshToken("user@example.com");

        assertNotNull(result);
        verify(refreshTokenRepo, times(1)).save(any(RefreshTokenEntity.class));
    }

    @Test
    public void testCreateRefreshTokenUserNotFound() {
        when(userRegistrationRepo.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            refreshTokenService.createRefreshToken("nonexistent@example.com");
        });
    }

    @Test
    public void testVerifyRefreshTokenSuccess() {
        when(refreshTokenRepo.findByRefreshToken("token123")).thenReturn(Optional.of(refreshToken));

        RefreshTokenEntity result = refreshTokenService.verifyRefreshToken("token123");

        assertNotNull(result);
        assertEquals("token123", result.getRefreshToken());
    }

    @Test
    public void testVerifyRefreshTokenNotFound() {
        when(refreshTokenRepo.findByRefreshToken("invalidtoken")).thenReturn(Optional.empty());

        assertThrows(TokenNotFoundException.class, () -> {
            refreshTokenService.verifyRefreshToken("invalidtoken");
        });
    }

    @Test
    public void testVerifyRefreshTokenExpired() {
        RefreshTokenEntity expiredToken = new RefreshTokenEntity();
        expiredToken.setRefreshToken("expiredtoken");
        expiredToken.setExpiry(Instant.now().minusSeconds(3600)); // Expired

        when(refreshTokenRepo.findByRefreshToken("expiredtoken")).thenReturn(Optional.of(expiredToken));
        doNothing().when(refreshTokenRepo).deleteByRefreshToken("expiredtoken");

        assertThrows(TokenExpiredException.class, () -> {
            refreshTokenService.verifyRefreshToken("expiredtoken");
        });

        verify(refreshTokenRepo, times(2)).deleteByRefreshToken("expiredtoken");
    }
}

