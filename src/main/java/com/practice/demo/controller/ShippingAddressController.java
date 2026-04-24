package com.practice.demo.controller;

import com.practice.demo.dto.ShippingAddressRequest;
import com.practice.demo.service.ShippingAddressService;
import com.practice.demo.utility.ApiResponse;
import com.practice.demo.utility.ShippingAddressResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user/api/v1/shipping-address")
@SecurityRequirement(name = "bearerAuth")
public class ShippingAddressController {

    private final ShippingAddressService addressService;

    public ShippingAddressController(ShippingAddressService addressService) {
        this.addressService = addressService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ShippingAddressResponse>> addAddress(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody ShippingAddressRequest request) {

        ShippingAddressResponse response = addressService.addAddress(userDetails.getUsername(), request);
        return ResponseEntity.ok(new ApiResponse<>("Address added successfully", true, response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ShippingAddressResponse>>> getAllAddresses(
            @AuthenticationPrincipal UserDetails userDetails) {

        List<ShippingAddressResponse> addresses = addressService.getAllAddresses(userDetails.getUsername());
        return ResponseEntity.ok(new ApiResponse<>("Addresses fetched successfully", true, addresses));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ShippingAddressResponse>> updateAddress(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @Valid @RequestBody ShippingAddressRequest request) {

        ShippingAddressResponse response = addressService.updateAddress(userDetails.getUsername(), id, request);
        return ResponseEntity.ok(new ApiResponse<>("Address updated successfully", true, response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {

        addressService.deleteAddress(userDetails.getUsername(), id);
        return ResponseEntity.ok(new ApiResponse<>("Address deleted successfully", true, null));
    }
}
