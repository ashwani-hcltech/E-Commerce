package com.practice.demo.service;

import com.practice.demo.dto.UserProfileDto;
import com.practice.demo.entity.UserProfileEntity;
import com.practice.demo.entity.UserRegistrationEntity;
import com.practice.demo.repository.UserProfileRepository;
import com.practice.demo.repository.UserRegistrationRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserProfileServiceImplTest {

    @Mock
    private UserProfileRepository userProfileRepository;

    @Mock
    private UserRegistrationRepo userRegistrationRepo;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private UserProfileServiceImpl userProfileService;

    private UserRegistrationEntity user;
    private UserProfileEntity userProfile;
    private UserProfileDto userProfileDto;

    @BeforeEach
    public void setUp() {
        user = new UserRegistrationEntity();
        user.setId("user123");
        user.setEmail("user@example.com");

        userProfile = new UserProfileEntity();
        userProfile.setId(1L);
        userProfile.setEmail("user@example.com");
        userProfile.setFirstName("John");
        userProfile.setLastName("Doe");
        userProfile.setPhoneNumber("1234567890");
        userProfile.setGender("Male");
        userProfile.setUser(user);

        userProfileDto = new UserProfileDto();
        userProfileDto.setEmail("user@example.com");
        userProfileDto.setFirstName("John");
        userProfileDto.setLastName("Doe");
        userProfileDto.setPhoneNumber("1234567890");
        userProfileDto.setGender("Male");
        userProfileDto.setDateOfBirth(LocalDate.now());
    }

    @Test
    public void testCreateUserProfileSuccess() {
        when(userRegistrationRepo.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(modelMapper.map(userProfileDto, UserProfileEntity.class)).thenReturn(userProfile);
        when(userProfileRepository.save(any(UserProfileEntity.class))).thenReturn(userProfile);

        UserProfileEntity result = userProfileService.userProfile(userProfileDto, "user@example.com");

        assertNotNull(result);
        assertEquals("user@example.com", result.getEmail());
        verify(userProfileRepository, times(1)).save(any(UserProfileEntity.class));
    }

    @Test
    public void testCreateUserProfileUserNotFound() {
        when(userRegistrationRepo.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> {
            userProfileService.userProfile(userProfileDto, "nonexistent@example.com");
        });
    }

    @Test
    public void testUpdateUserProfileSuccess() {
        when(userProfileRepository.findByUser_Email("user@example.com")).thenReturn(Optional.of(userProfile));
        when(userProfileRepository.save(any(UserProfileEntity.class))).thenReturn(userProfile);

        UserProfileEntity result = userProfileService.updateUserProfile(userProfileDto, "user@example.com");

        assertNotNull(result);
        assertEquals("John", result.getFirstName());
        verify(userProfileRepository, times(1)).save(any(UserProfileEntity.class));
    }

    @Test
    public void testUpdateUserProfileNotFound() {
        when(userProfileRepository.findByUser_Email("nonexistent@example.com")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> {
            userProfileService.updateUserProfile(userProfileDto, "nonexistent@example.com");
        });
    }

    @Test
    public void testUpdateUserProfilePartialUpdate() {
        UserProfileDto partialUpdateDto = new UserProfileDto();
        partialUpdateDto.setFirstName("Jane");

        when(userProfileRepository.findByUser_Email("user@example.com")).thenReturn(Optional.of(userProfile));
        when(userProfileRepository.save(any(UserProfileEntity.class))).thenReturn(userProfile);

        UserProfileEntity result = userProfileService.updateUserProfile(partialUpdateDto, "user@example.com");

        assertNotNull(result);
        verify(userProfileRepository, times(1)).save(any(UserProfileEntity.class));
    }

    @Test
    public void testGetUserProfileSuccess() {
        when(userProfileRepository.findByUser_Email("user@example.com")).thenReturn(Optional.of(userProfile));

        UserProfileEntity result = userProfileService.getUserProfile("user@example.com");

        assertNotNull(result);
        assertEquals("John", result.getFirstName());
        assertEquals("Doe", result.getLastName());
    }

    @Test
    public void testGetUserProfileNotFound() {
        when(userProfileRepository.findByUser_Email("nonexistent@example.com")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> {
            userProfileService.getUserProfile("nonexistent@example.com");
        });
    }
}

