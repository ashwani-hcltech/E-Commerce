package com.practice.demo.service;

import com.practice.demo.dto.ShippingAddressRequest;

import com.practice.demo.entity.ShippingAddress;
import com.practice.demo.entity.UserProfileEntity;
import com.practice.demo.entity.UserRegistrationEntity;
import com.practice.demo.repository.ShippingAddressRepository;
import com.practice.demo.repository.UserRegistrationRepo;
import com.practice.demo.utility.ShippingAddressResponse;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ShippingAddressServiceImpl implements ShippingAddressService {

    private final ShippingAddressRepository addressRepository;
    private final UserRegistrationRepo userRepository;
    private final ModelMapper modelMapper;

    public ShippingAddressServiceImpl(
            ShippingAddressRepository addressRepository,
            UserRegistrationRepo userRepository,
            ModelMapper modelMapper
    ) {
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public ShippingAddressResponse addAddress(String userEmail, ShippingAddressRequest request) {
        UserRegistrationEntity user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String mobileNumber = null;
        if (user.getProfile() != null) {
            mobileNumber = user.getProfile().getPhoneNumber();
        }

        ShippingAddress address = modelMapper.map(request, ShippingAddress.class);
        address.setPhoneNumber(mobileNumber);
        address.setUser(user);

        ShippingAddress saved = addressRepository.save(address);
        return modelMapper.map(saved, ShippingAddressResponse.class);
    }

    @Override
    public List<ShippingAddressResponse> getAllAddresses(String userEmail) {
        UserRegistrationEntity user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return addressRepository.findByUser(user)
                .stream()
                .map(address -> modelMapper.map(address, ShippingAddressResponse.class))
                .collect(Collectors.toList());
    }

    @Override
    public ShippingAddressResponse updateAddress(String userEmail, Long id, ShippingAddressRequest request) {
        UserRegistrationEntity user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ShippingAddress address = addressRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Address not found"));

        if (!address.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("You can't update another user's address");
        }

        // map updated fields
        modelMapper.map(request, address);
        ShippingAddress updated = addressRepository.save(address);

        return modelMapper.map(updated, ShippingAddressResponse.class);
    }

    @Override
    public void deleteAddress(String userEmail, Long id) {
        UserRegistrationEntity user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ShippingAddress address = addressRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Address not found"));

        if (!address.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("You can't delete another user's address");
        }

        addressRepository.delete(address);
    }
}

