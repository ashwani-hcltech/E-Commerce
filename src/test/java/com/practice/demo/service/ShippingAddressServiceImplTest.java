package com.practice.demo.service;

import com.practice.demo.dto.ShippingAddressRequest;
import com.practice.demo.entity.ShippingAddress;
import com.practice.demo.entity.UserRegistrationEntity;
import com.practice.demo.repository.ShippingAddressRepository;
import com.practice.demo.repository.UserRegistrationRepo;
import com.practice.demo.utility.ShippingAddressResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ShippingAddressServiceImplTest {

    @Mock
    private ShippingAddressRepository addressRepository;

    @Mock
    private UserRegistrationRepo userRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private ShippingAddressServiceImpl addressService;

    private UserRegistrationEntity user;
    private ShippingAddressRequest addressRequest;
    private ShippingAddress shippingAddress;
    private ShippingAddressResponse addressResponse;

    @BeforeEach
    public void setUp() {
        user = new UserRegistrationEntity();
        user.setId("user123");
        user.setEmail("user@example.com");

        addressRequest = new ShippingAddressRequest();
        addressRequest.setAddress("123 Main St");
        addressRequest.setCity("New York");
        addressRequest.setState("NY");
        addressRequest.setCountry("USA");
        addressRequest.setZipCode("10001");

        shippingAddress = new ShippingAddress();
        shippingAddress.setId(1L);
        shippingAddress.setAddress("123 Main St");
        shippingAddress.setCity("New York");
        shippingAddress.setUser(user);

        addressResponse = new ShippingAddressResponse();
        addressResponse.setId(1L);
        addressResponse.setAddress("123 Main St");
        addressResponse.setCity("New York");
    }

    @Test
    public void testAddAddressSuccess() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(modelMapper.map(addressRequest, ShippingAddress.class)).thenReturn(shippingAddress);
        when(addressRepository.save(any(ShippingAddress.class))).thenReturn(shippingAddress);
        when(modelMapper.map(shippingAddress, ShippingAddressResponse.class)).thenReturn(addressResponse);

        ShippingAddressResponse result = addressService.addAddress("user@example.com", addressRequest);

        assertNotNull(result);
        assertEquals("123 Main St", result.getAddress());
        verify(addressRepository, times(1)).save(any(ShippingAddress.class));
    }

    @Test
    public void testAddAddressUserNotFound() {
        when(userRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            addressService.addAddress("nonexistent@example.com", addressRequest);
        });
    }

    @Test
    public void testGetAllAddressesSuccess() {
        List<ShippingAddress> addressList = new ArrayList<>();
        addressList.add(shippingAddress);

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(addressRepository.findByUser(user)).thenReturn(addressList);
        when(modelMapper.map(any(ShippingAddress.class), eq(ShippingAddressResponse.class)))
                .thenReturn(addressResponse);

        List<ShippingAddressResponse> result = addressService.getAllAddresses("user@example.com");

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(addressRepository, times(1)).findByUser(user);
    }

    @Test
    public void testGetAllAddressesEmpty() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(addressRepository.findByUser(user)).thenReturn(new ArrayList<>());

        List<ShippingAddressResponse> result = addressService.getAllAddresses("user@example.com");

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    public void testGetAllAddressesUserNotFound() {
        when(userRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            addressService.getAllAddresses("nonexistent@example.com");
        });
    }

    @Test
    public void testUpdateAddressSuccess() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(addressRepository.findById(1L)).thenReturn(Optional.of(shippingAddress));
        when(addressRepository.save(any(ShippingAddress.class))).thenReturn(shippingAddress);
        doNothing().when(modelMapper).map(any(ShippingAddressRequest.class), any(ShippingAddress.class));
        when(modelMapper.map(shippingAddress, ShippingAddressResponse.class)).thenReturn(addressResponse);

        ShippingAddressResponse result = addressService.updateAddress("user@example.com", 1L, addressRequest);

        assertNotNull(result);
        verify(addressRepository, times(1)).save(any(ShippingAddress.class));
    }

    @Test
    public void testUpdateAddressNotFound() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(addressRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            addressService.updateAddress("user@example.com", 999L, addressRequest);
        });
    }

    @Test
    public void testUpdateAddressUnauthorized() {
        UserRegistrationEntity otherUser = new UserRegistrationEntity();
        otherUser.setId("otherUser123");

        shippingAddress.setUser(otherUser);

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(addressRepository.findById(1L)).thenReturn(Optional.of(shippingAddress));

        assertThrows(RuntimeException.class, () -> {
            addressService.updateAddress("user@example.com", 1L, addressRequest);
        });
    }

    @Test
    public void testDeleteAddressSuccess() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(addressRepository.findById(1L)).thenReturn(Optional.of(shippingAddress));
        doNothing().when(addressRepository).delete(shippingAddress);

        addressService.deleteAddress("user@example.com", 1L);

        verify(addressRepository, times(1)).delete(shippingAddress);
    }

    @Test
    public void testDeleteAddressNotFound() {
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(addressRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            addressService.deleteAddress("user@example.com", 999L);
        });
    }

    @Test
    public void testDeleteAddressUnauthorized() {
        UserRegistrationEntity otherUser = new UserRegistrationEntity();
        otherUser.setId("otherUser123");

        shippingAddress.setUser(otherUser);

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(addressRepository.findById(1L)).thenReturn(Optional.of(shippingAddress));

        assertThrows(RuntimeException.class, () -> {
            addressService.deleteAddress("user@example.com", 1L);
        });
    }
}

