package com.practice.demo.service;

import com.practice.demo.dto.UserProfileDto;
import com.practice.demo.entity.UserProfileEntity;

public interface UserProfileService {

    UserProfileEntity userProfile(UserProfileDto profileDtoRequest, String userEmail);

    UserProfileEntity updateUserProfile(UserProfileDto profileDtoRequest, String userEmail);

    UserProfileEntity getUserProfile(String userEmail);

}
