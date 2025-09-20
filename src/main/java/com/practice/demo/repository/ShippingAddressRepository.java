package com.practice.demo.repository;

import com.practice.demo.entity.ShippingAddress;
import com.practice.demo.entity.UserRegistrationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ShippingAddressRepository extends JpaRepository<ShippingAddress, Long> {
    List<ShippingAddress> findByUser(UserRegistrationEntity user);
}
