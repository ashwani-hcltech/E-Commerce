package com.practice.demo.controller;

import com.practice.demo.dto.UserProfileDto;
import com.practice.demo.entity.UserProfileEntity;
import com.practice.demo.service.UserProfileService;
import com.practice.demo.utility.ApiResponse;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user/api/v1/profile")
public class UserProfileController {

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
        try {
            userProfileService.userProfile(dto, userDetails.getUsername());

            ApiResponse<String> response = new ApiResponse<>(
                    "User profile saved successfully", true, null);

            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            ApiResponse<String> errorResponse = new ApiResponse<>("User profile failed to save", true, null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);


        }


    }

    @PatchMapping
    public ResponseEntity<ApiResponse<String>> updateUserProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody UserProfileDto dto) {

        userProfileService.updateUserProfile(dto, userDetails.getUsername());

        ApiResponse<String> response = new ApiResponse<>(
                "User profile updated successfully", true, null);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<UserProfileDto>> getUserProfile(
            @AuthenticationPrincipal UserDetails userDetails) {

        try {
            UserProfileEntity entity = userProfileService.getUserProfile(userDetails.getUsername());
            UserProfileDto dto = modelMapper.map(entity, UserProfileDto.class);

            ApiResponse<UserProfileDto> response = new ApiResponse<>(
                    "User profile fetched successfully", true, dto);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            ApiResponse<UserProfileDto> errorResponse = new ApiResponse<>(
                    "Failed to fetch user profile: " + e.getMessage(),
                    false,
                    null
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
