package com.practice.demo.repository;

import com.practice.demo.entity.Cart;
import com.practice.demo.entity.UserRegistrationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {

    Optional<Cart> findByUser(UserRegistrationEntity user);
}
