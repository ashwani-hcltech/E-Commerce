package com.practice.demo.service;

import com.practice.demo.dto.UserProfileDto;
import com.practice.demo.entity.UserProfileEntity;
import com.practice.demo.entity.UserRegistrationEntity;
import com.practice.demo.repository.UserProfileRepository;
import com.practice.demo.repository.UserRegistrationRepo;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserProfileServiceImpl implements UserProfileService {

    private final UserProfileRepository userProfileRepository;
    private final UserRegistrationRepo userRegistrationRepo;
    private final ModelMapper modelMapper;

    public UserProfileServiceImpl(UserProfileRepository userProfileRepository,
                                  ModelMapper modelMapper,
                                  UserRegistrationRepo userRegistrationRepo) {
        this.userProfileRepository = userProfileRepository;
        this.modelMapper = modelMapper;
        this.userRegistrationRepo = userRegistrationRepo;
    }

    @Override
    public UserProfileEntity userProfile(UserProfileDto profileDtoRequest, String userEmail) {
        UserRegistrationEntity user = userRegistrationRepo.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + userEmail));

        UserProfileEntity userProfile = modelMapper.map(profileDtoRequest, UserProfileEntity.class);
        userProfile.setEmail(user.getEmail());
        userProfile.setUser(user);
        userProfile.setUpdate(LocalDateTime.now());

        return userProfileRepository.save(userProfile);
    }

    @Override
    public UserProfileEntity updateUserProfile(UserProfileDto profileDtoRequest, String userEmail) {
        UserProfileEntity existingProfile = userProfileRepository.findByUser_Email(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User profile not found for email: " + userEmail));

        if (profileDtoRequest.getFirstName() != null)
            existingProfile.setFirstName(profileDtoRequest.getFirstName());

        if (profileDtoRequest.getLastName() != null)
            existingProfile.setLastName(profileDtoRequest.getLastName());

        if (profileDtoRequest.getDateOfBirth() != null)
            existingProfile.setDateOfBirth(profileDtoRequest.getDateOfBirth());

        if (profileDtoRequest.getGender() != null)
            existingProfile.setGender(profileDtoRequest.getGender());

        existingProfile.setUpdate(LocalDateTime.now());

        return userProfileRepository.save(existingProfile);
    }

    @Override
    public UserProfileEntity getUserProfile(String userEmail) {
        return userProfileRepository.findByUser_Email(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User profile not found for email: " + userEmail));
    }
}
