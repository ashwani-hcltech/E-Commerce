package com.practice.demo.repository;

import com.practice.demo.entity.UserRegistrationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRegistrationRepo extends JpaRepository<UserRegistrationEntity, String> {

    Optional<UserRegistrationEntity> findByEmail (String email);

}
