package com.practice.demo.service;

import com.practice.demo.dto.ShippingAddressRequest;
import com.practice.demo.utility.ShippingAddressResponse;

import java.util.List;

public interface ShippingAddressService {
    ShippingAddressResponse addAddress(String userEmail, ShippingAddressRequest request);
    List<ShippingAddressResponse> getAllAddresses(String userEmail);
    ShippingAddressResponse updateAddress(String userEmail, Long id, ShippingAddressRequest request);
    void deleteAddress(String userEmail, Long id);
}
