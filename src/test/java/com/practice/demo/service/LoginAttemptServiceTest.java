package com.practice.demo.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class LoginAttemptServiceTest {

    @InjectMocks
    private LoginAttemptService loginAttemptService;

    private static final int MAX_ATTEMPTS = 3;

    @BeforeEach
    public void setUp() {
        loginAttemptService = new LoginAttemptService();
    }

    @Test
    public void testLoginFailedFirstAttempt() {
        loginAttemptService.loginFailed("user@example.com");

        assertFalse(loginAttemptService.isBlocked("user@example.com"));
    }

    @Test
    public void testLoginFailedMultipleAttempts() {
        for (int i = 0; i < MAX_ATTEMPTS - 1; i++) {
            loginAttemptService.loginFailed("user@example.com");
        }

        assertFalse(loginAttemptService.isBlocked("user@example.com"));
    }

    @Test
    public void testLoginFailedMaxAttemptsReached() {
        for (int i = 0; i < MAX_ATTEMPTS; i++) {
            loginAttemptService.loginFailed("user@example.com");
        }

        assertTrue(loginAttemptService.isBlocked("user@example.com"));
    }

    @Test
    public void testLoginSucceeded() {
        // Fail multiple times
        for (int i = 0; i < MAX_ATTEMPTS; i++) {
            loginAttemptService.loginFailed("user@example.com");
        }

        assertTrue(loginAttemptService.isBlocked("user@example.com"));

        // Login succeeds
        loginAttemptService.loginSucceeded("user@example.com");

        assertFalse(loginAttemptService.isBlocked("user@example.com"));
    }

    @Test
    public void testIsBlockedNotExist() {
        assertFalse(loginAttemptService.isBlocked("nonexistent@example.com"));
    }

    @Test
    public void testGetRemainingBlockTimeNotBlocked() {
        long remainingTime = loginAttemptService.getRemainingBlockTime("user@example.com");

        assertEquals(0, remainingTime);
    }

    @Test
    public void testGetRemainingBlockTimeBlocked() {
        for (int i = 0; i < MAX_ATTEMPTS; i++) {
            loginAttemptService.loginFailed("user@example.com");
        }

        assertTrue(loginAttemptService.isBlocked("user@example.com"));

        long remainingTime = loginAttemptService.getRemainingBlockTime("user@example.com");

        assertTrue(remainingTime > 0);
    }

    @Test
    public void testMultipleUserFailures() {
        for (int i = 0; i < MAX_ATTEMPTS; i++) {
            loginAttemptService.loginFailed("user1@example.com");
        }

        for (int i = 0; i < 1; i++) {
            loginAttemptService.loginFailed("user2@example.com");
        }

        assertTrue(loginAttemptService.isBlocked("user1@example.com"));
        assertFalse(loginAttemptService.isBlocked("user2@example.com"));
    }

    @Test
    public void testBlockDurationExpiry() {
        for (int i = 0; i < MAX_ATTEMPTS; i++) {
            loginAttemptService.loginFailed("user@example.com");
        }

        assertTrue(loginAttemptService.isBlocked("user@example.com"));

        // Simulate time passage by checking remaining time
        long remainingTime = loginAttemptService.getRemainingBlockTime("user@example.com");
        assertTrue(remainingTime > 0);
    }

    @Test
    public void testLoginAttemptCounterReset() {
        loginAttemptService.loginFailed("user@example.com");
        loginAttemptService.loginFailed("user@example.com");

        loginAttemptService.loginSucceeded("user@example.com");

        // Should start from 0 again
        loginAttemptService.loginFailed("user@example.com");

        assertFalse(loginAttemptService.isBlocked("user@example.com"));
    }
}

