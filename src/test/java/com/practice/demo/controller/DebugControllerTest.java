package com.practice.demo.controller;

import com.practice.demo.repository.UserRegistrationRepo;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DebugControllerTest {

    @Mock
    private UserRegistrationRepo userRegistrationRepo;

    @InjectMocks
    private DebugController debugController;

    @BeforeEach
    public void setUp() {
    }

    @Test
    public void testPingSuccess() {
        ResponseEntity<String> response = debugController.ping();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("pong", response.getBody());
    }

    @Test
    public void testDbCountSuccess() {
        when(userRegistrationRepo.count()).thenReturn(5L);

        ResponseEntity<?> response = debugController.dbCount();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().toString().contains("user_registration_entity count=5"));
    }

    @Test
    public void testDbCountZero() {
        when(userRegistrationRepo.count()).thenReturn(0L);

        ResponseEntity<?> response = debugController.dbCount();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().toString().contains("count=0"));
    }

    @Test
    public void testDbCountException() {
        when(userRegistrationRepo.count()).thenThrow(new RuntimeException("Database error"));

        ResponseEntity<?> response = debugController.dbCount();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertTrue(response.getBody().toString().contains("DB connectivity test failed"));
    }

    @Test
    public void testWhoamiAuthenticated() {
        UserDetails userDetails = new User("user@example.com", "password", new ArrayList<>());

        ResponseEntity<?> response = debugController.whoami(userDetails);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("user@example.com", response.getBody());
    }

    @Test
    public void testWhoamiAnonymous() {
        ResponseEntity<?> response = debugController.whoami(null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("anonymous", response.getBody());
    }
}

