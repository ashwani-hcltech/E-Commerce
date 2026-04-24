package com.practice.demo.controller;

import com.practice.demo.dto.ShippingAddressRequest;
import com.practice.demo.service.ShippingAddressService;
import com.practice.demo.utility.ShippingAddressResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ShippingAddressControllerTest {

    @Mock
    private ShippingAddressService addressService;

    @InjectMocks
    private ShippingAddressController addressController;

    private UserDetails userDetails;
    private ShippingAddressRequest addressRequest;
    private ShippingAddressResponse addressResponse;

    @BeforeEach
    public void setUp() {
        userDetails = new User("user@example.com", "password", new ArrayList<>());

        addressRequest = new ShippingAddressRequest();
        addressRequest.setAddress("123 Main St");
        addressRequest.setCity("New York");
        addressRequest.setState("NY");
        addressRequest.setCountry("USA");
        addressRequest.setZipCode("10001");

        addressResponse = new ShippingAddressResponse();
        addressResponse.setId(1L);
        addressResponse.setAddress("123 Main St");
        addressResponse.setCity("New York");
    }

    @Test
    public void testAddAddressSuccess() {
        when(addressService.addAddress("user@example.com", addressRequest))
                .thenReturn(addressResponse);

        ResponseEntity<?> response = addressController.addAddress(userDetails, addressRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(addressService, times(1)).addAddress("user@example.com", addressRequest);
    }


    @Test
    public void testGetAllAddressesSuccess() {
        List<ShippingAddressResponse> addresses = new ArrayList<>();
        addresses.add(addressResponse);

        when(addressService.getAllAddresses("user@example.com")).thenReturn(addresses);

        ResponseEntity<?> response = addressController.getAllAddresses(userDetails);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(addressService, times(1)).getAllAddresses("user@example.com");
    }

    @Test
    public void testGetAllAddressesEmpty() {
        when(addressService.getAllAddresses("user@example.com")).thenReturn(new ArrayList<>());

        ResponseEntity<?> response = addressController.getAllAddresses(userDetails);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    public void testUpdateAddressSuccess() {
        when(addressService.updateAddress("user@example.com", 1L, addressRequest))
                .thenReturn(addressResponse);

        ResponseEntity<?> response = addressController.updateAddress(userDetails, 1L, addressRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(addressService, times(1)).updateAddress("user@example.com", 1L, addressRequest);
    }


    @Test
    public void testDeleteAddressSuccess() {
        doNothing().when(addressService).deleteAddress("user@example.com", 1L);

        ResponseEntity<?> response = addressController.deleteAddress(userDetails, 1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(addressService, times(1)).deleteAddress("user@example.com", 1L);
    }
}

