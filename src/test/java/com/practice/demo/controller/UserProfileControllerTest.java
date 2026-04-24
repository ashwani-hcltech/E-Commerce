package com.practice.demo.controller;

import com.practice.demo.dto.UserProfileDto;
import com.practice.demo.service.UserProfileService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserProfileControllerTest {

    @Mock
    private UserProfileService userProfileService;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private UserProfileController userProfileController;

    private UserDetails userDetails;
    private UserProfileDto userProfileDto;

    @BeforeEach
    public void setUp() {
        userDetails = new User("user@example.com", "password", new ArrayList<>());

        userProfileDto = new UserProfileDto();
        userProfileDto.setEmail("user@example.com");
        userProfileDto.setFirstName("John");
        userProfileDto.setLastName("Doe");
        userProfileDto.setPhoneNumber("1234567890");
        userProfileDto.setGender("Male");
    }

    @Test
    public void testCreateUserProfileSuccess() {
        when(userProfileService.userProfile(userProfileDto, "user@example.com"))
                .thenReturn(new com.practice.demo.entity.UserProfileEntity());

        ResponseEntity<?> response = userProfileController.createUserProfile(userDetails, userProfileDto);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(userProfileService, times(1)).userProfile(userProfileDto, "user@example.com");
    }

    @Test
    public void testCreateUserProfileUnauthorized() {
        ResponseEntity<?> response = userProfileController.createUserProfile(null, userProfileDto);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    public void testCreateUserProfileUserNotFound() {
        doThrow(new UsernameNotFoundException("User not found"))
                .when(userProfileService).userProfile(userProfileDto, "user@example.com");

        ResponseEntity<?> response = userProfileController.createUserProfile(userDetails, userProfileDto);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    public void testCreateUserProfileException() {
        doThrow(new RuntimeException("Database error"))
                .when(userProfileService).userProfile(userProfileDto, "user@example.com");

        ResponseEntity<?> response = userProfileController.createUserProfile(userDetails, userProfileDto);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    public void testUpdateUserProfileSuccess() {
        when(userProfileService.updateUserProfile(userProfileDto, "user@example.com"))
                .thenReturn(new com.practice.demo.entity.UserProfileEntity());

        ResponseEntity<?> response = userProfileController.updateUserProfile(userDetails, userProfileDto);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(userProfileService, times(1)).updateUserProfile(userProfileDto, "user@example.com");
    }

    @Test
    public void testUpdateUserProfileUnauthorized() {
        ResponseEntity<?> response = userProfileController.updateUserProfile(null, userProfileDto);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    public void testUpdateUserProfileNotFound() {
        doThrow(new UsernameNotFoundException("User profile not found"))
                .when(userProfileService).updateUserProfile(userProfileDto, "user@example.com");

        ResponseEntity<?> response = userProfileController.updateUserProfile(userDetails, userProfileDto);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    public void testGetUserProfileSuccess() {
        when(userProfileService.getUserProfile("user@example.com")).thenReturn(new com.practice.demo.entity.UserProfileEntity());

        ResponseEntity<?> response = userProfileController.getUserProfile(userDetails);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(userProfileService, times(1)).getUserProfile("user@example.com");
    }

    @Test
    public void testGetUserProfileUnauthorized() {
        ResponseEntity<?> response = userProfileController.getUserProfile(null);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    public void testGetUserProfileNotFound() {
        when(userProfileService.getUserProfile("user@example.com"))
                .thenThrow(new UsernameNotFoundException("User profile not found"));

        ResponseEntity<?> response = userProfileController.getUserProfile(userDetails);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
}

