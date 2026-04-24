package com.practice.demo.controller;

import com.practice.demo.dto.*;
import com.practice.demo.entity.RefreshTokenEntity;
import com.practice.demo.entity.UserRegistrationEntity;
import com.practice.demo.security.JwtUtils;
import com.practice.demo.security.UserDetailsServiceImpl;
import com.practice.demo.service.AuthService;
import com.practice.demo.service.LoginAttemptService;
import com.practice.demo.service.RefreshTokenService;
import com.practice.demo.utility.ApiResponse;
import com.practice.demo.utility.LoginResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;


@RestController
@RequestMapping("/user/api/v1")
@SecurityRequirement(name = "bearerAuth")
public class AuthController {

    private final AuthService authService;
    private final RefreshTokenService refreshTokenService;
    private final JwtUtils jwtUtils;
    private final UserDetailsServiceImpl userDetailsService;
    private final LoginAttemptService loginAttemptService;


    public AuthController(AuthService authService, RefreshTokenService refreshTokenService, JwtUtils jwtUtils, UserDetailsServiceImpl userDetailsService, LoginAttemptService loginAttemptService) {
        this.authService = authService;
        this.refreshTokenService = refreshTokenService;
        this.jwtUtils = jwtUtils;
        this.userDetailsService = userDetailsService;
        this.loginAttemptService = loginAttemptService;
    }

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);


    @PostMapping("/register")
    public ResponseEntity<ApiResponse<String>> createUser(@Valid @RequestBody RegistrationDto request) {
        try {
            String message = authService.createUser(request);
            return ResponseEntity.ok(new ApiResponse<>(message, true, null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(e.getMessage(), false, null));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginDto request) {

        String username = request.getEmail();

        if (loginAttemptService.isBlocked(username)) {

            long remaining = loginAttemptService.getRemainingBlockTime(username);
            String msg = "Too many failed attempts. Please try again after " + remaining + " seconds";

            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(new ApiResponse<>(msg, false, null));
        }
        try {
            LoginResponse response = authService.login(request);

            loginAttemptService.loginSucceeded(username);

            return ResponseEntity.ok(new ApiResponse<>("Login successful", true, response));
        } catch (Exception e) {
            loginAttemptService.loginFailed(username);
            return ResponseEntity.badRequest().body(new ApiResponse<>(e.getMessage(), false, null));
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<Map<String, Object>> refreshJwtToken(@RequestBody RefreshTokenDto refreshTokenDto) {
        try {
            // Validate refresh token
            RefreshTokenEntity refreshToken = refreshTokenService.verifyRefreshToken(refreshTokenDto.getRefreshToken());

            // Load user details for JWT generation
            UserRegistrationEntity user = refreshToken.getUser();
            UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());

            // Generate new JWT access token
            String accessToken = jwtUtils.generateToken(userDetails);

            // Prepare response
            Map<String, Object> responseBody = new LinkedHashMap<>();
            responseBody.put("status", true);
            responseBody.put("message", "Refresh token generated successfully");

            Map<String, String> dataMap = new HashMap<>();
            dataMap.put("token", accessToken); // new JWT token
            dataMap.put("refreshToken", refreshToken.getRefreshToken());
            responseBody.put("data", dataMap);

            return ResponseEntity.status(HttpStatus.OK).body(responseBody);
        } catch (Exception e) {
            Map<String, Object> errorBody = new LinkedHashMap<>();
            errorBody.put("status", false);
            errorBody.put("message", e.getMessage());
            errorBody.put("data", null);

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorBody);
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout(@RequestBody LogoutRequest request) {
        logger.info("Logout request received for token: {}", request.getRefreshToken());
        try {
            authService.logOut(request.getRefreshToken());
            return ResponseEntity.ok(new ApiResponse<>("User logged out successfully", true, null));
        } catch (RuntimeException e) {
            logger.warn("Logout failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body(new ApiResponse<>(e.getMessage(), false, null));
        }
    }

    @DeleteMapping("/delete-account")
    public ResponseEntity<ApiResponse<String>> deleteAccount(Authentication authentication) {
        String email = authentication.getName();
        String message = authService.deleteAccount(email);
        return ResponseEntity.ok(new ApiResponse<>(message, true, null));
    }

}
