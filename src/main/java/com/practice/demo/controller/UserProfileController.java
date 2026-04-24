package com.practice.demo.controller;

import com.practice.demo.dto.UserProfileDto;
import com.practice.demo.entity.UserProfileEntity;
import com.practice.demo.service.UserProfileService;
import com.practice.demo.utility.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

@RestController
@RequestMapping("/user/api/v1/profile")
@SecurityRequirement(name = "bearerAuth")
public class UserProfileController {

    private static final Logger logger = LoggerFactory.getLogger(UserProfileController.class);

    private final UserProfileService userProfileService;
    private final ModelMapper modelMapper;

    public UserProfileController(UserProfileService userProfileService, ModelMapper modelMapper) {
        this.userProfileService = userProfileService;
        this.modelMapper = modelMapper;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<String>> createUserProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody UserProfileDto dto) {
        if (userDetails == null) {
            ApiResponse<String> errorResponse = new ApiResponse<>("Unauthorized: no user principal", false, null);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }
        try {
            userProfileService.userProfile(dto, userDetails.getUsername());

            ApiResponse<String> response = new ApiResponse<>(
                    "User profile saved successfully", true, null);

            return ResponseEntity.ok(response);
        } catch (UsernameNotFoundException ex) {
            logger.warn("User not found while creating profile: {}", ex.getMessage());
            ApiResponse<String> errorResponse = new ApiResponse<>("User not found", false, null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        } catch (Exception ex) {
            logger.error("Error creating user profile", ex);
            ApiResponse<String> errorResponse = new ApiResponse<>("User profile failed to save", false, null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);


        }


    }

    @PatchMapping
    public ResponseEntity<ApiResponse<String>> updateUserProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody UserProfileDto dto) {

        if (userDetails == null) {
            ApiResponse<String> errorResponse = new ApiResponse<>("Unauthorized: no user principal", false, null);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }

        try {
            userProfileService.updateUserProfile(dto, userDetails.getUsername());

            ApiResponse<String> response = new ApiResponse<>(
                    "User profile updated successfully", true, null);

            return ResponseEntity.ok(response);
        } catch (UsernameNotFoundException ex) {
            logger.warn("User profile not found while updating: {}", ex.getMessage());
            ApiResponse<String> errorResponse = new ApiResponse<>("User profile not found", false, null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        } catch (Exception ex) {
            logger.error("Error updating user profile", ex);
            ApiResponse<String> errorResponse = new ApiResponse<>("User profile failed to update", false, null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<UserProfileDto>> getUserProfile(
            @AuthenticationPrincipal UserDetails userDetails) {

        if (userDetails == null) {
            ApiResponse<UserProfileDto> errorResponse = new ApiResponse<>("Unauthorized: no user principal", false, null);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }

        try {
            UserProfileEntity entity = userProfileService.getUserProfile(userDetails.getUsername());
            UserProfileDto dto = modelMapper.map(entity, UserProfileDto.class);

            ApiResponse<UserProfileDto> response = new ApiResponse<>(
                    "User profile fetched successfully", true, dto);

            return ResponseEntity.ok(response);

        } catch (UsernameNotFoundException e) {
            logger.warn("User profile not found: {}", e.getMessage());
            ApiResponse<UserProfileDto> errorResponse = new ApiResponse<>(
                    "User profile not found", false, null
            );
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        } catch (Exception e) {
            logger.error("Failed to fetch user profile", e);
            ApiResponse<UserProfileDto> errorResponse = new ApiResponse<>(
                    "Failed to fetch user profile: " + e.getMessage(),
                    false,
                    null
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
