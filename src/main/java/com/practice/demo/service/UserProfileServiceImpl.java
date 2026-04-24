package com.practice.demo.service;

import com.practice.demo.dto.UserProfileDto;
import com.practice.demo.entity.UserProfileEntity;
import com.practice.demo.entity.UserRegistrationEntity;
import com.practice.demo.repository.UserProfileRepository;
import com.practice.demo.repository.UserRegistrationRepo;
import org.modelmapper.ModelMapper;
import org.springframework.dao.DataAccessException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class UserProfileServiceImpl implements UserProfileService {

    private static final Logger logger = LoggerFactory.getLogger(UserProfileServiceImpl.class);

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
        logger.info("Creating user profile for email={}, payload={}", userEmail, profileDtoRequest);
        UserRegistrationEntity user = userRegistrationRepo.findByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + userEmail));

        UserProfileEntity userProfile = modelMapper.map(profileDtoRequest, UserProfileEntity.class);
        userProfile.setEmail(user.getEmail());
        userProfile.setUser(user);
        userProfile.setUpdate(LocalDateTime.now());

        try {
            UserProfileEntity saved = userProfileRepository.save(userProfile);
            logger.info("User profile saved successfully for email={}, id={}", userEmail, saved.getId());
            return saved;
        } catch (DataAccessException dae) {
            logger.error("Database error while saving user profile for email={}", userEmail, dae);
            throw dae;
        } catch (Exception e) {
            logger.error("Unexpected error while saving user profile for email={}", userEmail, e);
            throw e;
        }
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

        try {
            UserProfileEntity updated = userProfileRepository.save(existingProfile);
            logger.info("User profile updated successfully for email={}, id={}", userEmail, updated.getId());
            return updated;
        } catch (DataAccessException dae) {
            logger.error("Database error while updating user profile for email={}", userEmail, dae);
            throw dae;
        } catch (Exception e) {
            logger.error("Unexpected error while updating user profile for email={}", userEmail, e);
            throw e;
        }
    }

    @Override
    public UserProfileEntity getUserProfile(String userEmail) {
        return userProfileRepository.findByUser_Email(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User profile not found for email: " + userEmail));
    }
}
