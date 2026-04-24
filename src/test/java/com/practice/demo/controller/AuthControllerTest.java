package com.practice.demo.controller;

import com.practice.demo.dto.LoginDto;
import com.practice.demo.dto.LogoutRequest;
import com.practice.demo.dto.RefreshTokenDto;
import com.practice.demo.dto.RegistrationDto;
import com.practice.demo.entity.RefreshTokenEntity;
import com.practice.demo.entity.UserRegistrationEntity;
import com.practice.demo.security.JwtUtils;
import com.practice.demo.security.UserDetailsServiceImpl;
import com.practice.demo.service.AuthService;
import com.practice.demo.service.LoginAttemptService;
import com.practice.demo.service.RefreshTokenService;
import com.practice.demo.utility.LoginResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.ArrayList;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AuthService authService;

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private UserDetailsServiceImpl userDetailsService;

    @Mock
    private LoginAttemptService loginAttemptService;

    @InjectMocks
    private AuthController authController;

    @BeforeEach
    public void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(authController).build();
    }

    @Test
    public void testCreateUserSuccess() {
        RegistrationDto request = new RegistrationDto();
        request.setEmail("test@example.com");
        request.setPassword("password123");

        when(authService.createUser(request)).thenReturn("User registered successfully");

        var response = authController.createUser(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isStatus());
        assertEquals("User registered successfully", response.getBody().getMsg());
    }

    @Test
    public void testCreateUserFailure() {
        RegistrationDto request = new RegistrationDto();
        request.setEmail("existing@example.com");
        request.setPassword("password123");

        when(authService.createUser(request)).thenThrow(new RuntimeException("Email already exists"));

        var response = authController.createUser(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertFalse(response.getBody().isStatus());
        assertEquals("Email already exists", response.getBody().getMsg());
    }

    @Test
    public void testLoginSuccess() {
        LoginDto request = new LoginDto();
        request.setEmail("user@example.com");
        request.setPassword("password123");

        LoginResponse loginResponse = new LoginResponse();
        loginResponse.setId("user123");
        loginResponse.setEmail("user@example.com");
        loginResponse.setToken("jwt-token");
        loginResponse.setRefreshToken("refresh-token");

        when(loginAttemptService.isBlocked("user@example.com")).thenReturn(false);
        when(authService.login(request)).thenReturn(loginResponse);

        var response = authController.login(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isStatus());
        assertEquals("Login successful", response.getBody().getMsg());
        assertEquals(loginResponse, response.getBody().getData());
    }

    @Test
    public void testLoginBlocked() {
        LoginDto request = new LoginDto();
        request.setEmail("user@example.com");
        request.setPassword("password123");

        when(loginAttemptService.isBlocked("user@example.com")).thenReturn(true);
        when(loginAttemptService.getRemainingBlockTime("user@example.com")).thenReturn(300L);

        var response = authController.login(request);

        assertEquals(HttpStatus.TOO_MANY_REQUESTS, response.getStatusCode());
        assertFalse(response.getBody().isStatus());
    }

    @Test
    public void testLoginFailure() {
        LoginDto request = new LoginDto();
        request.setEmail("user@example.com");
        request.setPassword("wrongpassword");

        when(loginAttemptService.isBlocked("user@example.com")).thenReturn(false);
        when(authService.login(request)).thenThrow(new RuntimeException("Invalid credentials"));

        var response = authController.login(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertFalse(response.getBody().isStatus());
        verify(loginAttemptService, times(1)).loginFailed("user@example.com");
    }

    @Test
    public void testRefreshJwtTokenSuccess() {
        String refreshToken = "refresh-token";
        RefreshTokenDto dto = new RefreshTokenDto();
        dto.setRefreshToken(refreshToken);

        UserRegistrationEntity user = new UserRegistrationEntity();
        user.setEmail("user@example.com");
        user.setId("user123");

        RefreshTokenEntity refreshTokenEntity = new RefreshTokenEntity();
        refreshTokenEntity.setUser(user);
        refreshTokenEntity.setRefreshToken(refreshToken);

        UserDetails userDetails = new User("user@example.com", "password", new ArrayList<>());

        when(refreshTokenService.verifyRefreshToken(refreshToken)).thenReturn(refreshTokenEntity);
        when(userDetailsService.loadUserByUsername("user@example.com")).thenReturn(userDetails);
        when(jwtUtils.generateToken(userDetails)).thenReturn("new-jwt-token");

        var response = authController.refreshJwtToken(dto);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue((Boolean) response.getBody().get("status"));
        assertEquals("Refresh token generated successfully", response.getBody().get("message"));
    }

    @Test
    public void testRefreshJwtTokenFailure() {
        RefreshTokenDto dto = new RefreshTokenDto();
        dto.setRefreshToken("invalid-token");

        when(refreshTokenService.verifyRefreshToken("invalid-token"))
                .thenThrow(new RuntimeException("Invalid refresh token"));

        var response = authController.refreshJwtToken(dto);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertFalse((Boolean) response.getBody().get("status"));
    }

    @Test
    public void testLogoutSuccess() {
        LogoutRequest request = new LogoutRequest();
        request.setRefreshToken("refresh-token");

        doNothing().when(authService).logOut("refresh-token");

        var response = authController.logout(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isStatus());
        assertEquals("User logged out successfully", response.getBody().getMsg());
    }

    @Test
    public void testLogoutFailure() {
        LogoutRequest request = new LogoutRequest();
        request.setRefreshToken("invalid-token");

        doThrow(new RuntimeException("Invalid token")).when(authService).logOut("invalid-token");

        var response = authController.logout(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertFalse(response.getBody().isStatus());
    }

    @Test
    public void testDeleteAccountSuccess() {
        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn("user@example.com");
        when(authService.deleteAccount("user@example.com")).thenReturn("Account deleted successfully");

        var response = authController.deleteAccount(authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isStatus());
        assertEquals("Account deleted successfully", response.getBody().getMsg());
    }
}

